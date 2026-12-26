# 软件工程实践一 · World of Zuul 实训报告

## 1　样例工程分析

原始版本为 `9c68839`，运行环境为 Windows 和 OpenJDK 8（Temurin 1.8.0_492）。游戏有 5 个地点，支持移动（`go`）、查看帮助（`help`）和退出（`quit`）。从大学正门出发，输入 `go south` 可以进入计算机实验室，再输入 `go east` 就到了办公室。办公室只有西侧出口，原路返回正门需要先向西走，再向北走。

### 1.1　六个类的分工

源代码位于 `src/cn/edu/whut/sept/zuul`。以一条移动命令为例，识别命令词、判断方向是否可走、更新位置分别由不同的类负责。

| 类 | 主要职责 | 与其他类的关系 |
| --- | --- | --- |
| `Main` | 提供程序入口 | 创建 `Game` 并调用 `play()`。 |
| `Game` | 建立地图、记录当前位置、循环执行指令 | 从 `Parser` 取得 `Command`，向当前 `Room` 查询出口。 |
| `Parser` | 读取一行输入，提取命令词和第二个词 | 调用 `CommandWords` 判断命令词是否合法，返回 `Command`。 |
| `CommandWords` | 保存合法命令词，支持查询和列出命令 | 供 `Parser` 在解析输入和显示帮助时使用。 |
| `Command` | 保存一次输入的解析结果 | 由 `Parser` 创建，供 `Game` 读取。遇到未知命令时，命令词为 `null`。 |
| `Room` | 保存地点描述和各个方向的出口 | 通过出口表引用相邻的 `Room`，供 `Game` 查询。 |

### 1.2　原始 UML 类图

```mermaid
classDiagram
    direction TB
    class Main {
        +main(String[] args) void$
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +play() void
        -createRooms() void
        -processCommand(Command command) boolean
        -goRoom(Command command) void
        -printHelp() void
        -quit(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands$
        +isCommand(String aString) boolean
        +showAll() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap exits
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getLongDescription() String
    }
    Main ..> Game : 创建并启动
    Game --> "1" Parser : 读取命令
    Game --> "1" Room : 记录当前位置
    Game ..> Command : 处理
    Parser --> "1" CommandWords : 检查命令词
    Parser ..> Command : 创建并返回
    Room --> "0..*" Room : 出口通向相邻房间
```

图中保留了主要字段和方法。实线箭头表示对象通过字段保持的关联，虚线箭头表示创建或使用其他对象时产生的依赖。房间之间的自关联表示同一个房间可以有多个出口，每个方向对应一个相邻的房间。

### 1.3　从输入命令到改变位置

以从大学正门执行 `go south` 为例，可以看到 6 个类如何配合。

1. `Main.main()` 创建 `Game` 对象。构造方法调用 `createRooms()` 建立地图，把 `currentRoom` 设为大学正门，并创建解析器。随后 `main()` 调用 `play()` 进入循环。
2. `Parser.getCommand()` 从输入中读出 `go` 和 `south`。它调用 `CommandWords.isCommand()` 检查第一个词，再创建 `Command` 对象保存命令词和方向。
3. `Game.processCommand()` 识别出 `go`，调用 `goRoom()`。该方法从命令对象取得方向，再调用当前房间的 `getExit("south")`。
4. `Room` 用 `HashMap<String, Room>` 保存出口。正门的南侧出口指向计算机实验室，`Game` 因此更新 `currentRoom` 并输出新房间的描述。若查不到出口，位置保持不变。
5. 移动结束后，`processCommand()` 返回 `false`，游戏继续等待输入。只有执行不带参数的 `quit` 时才返回 `true`，结束循环。

从正门到办公室需要经过实验室。原版只保存当前位置，抵达办公室后，程序已经没有记录可以直接说明玩家走过哪条路线。这是后续增加连续回退功能时需要补充的状态。

### 1.4　原版运行检查

以下记录来自原版程序的命令行运行。每组从大学正门重新开始，箭头表示依次分行输入。这些检查用于对照改造前后的行为，后续还需为新增功能编写单元测试。

| 编号 | 输入或操作 | 实际结果 |
| --- | --- | --- |
| S1 | `help` → `quit` | 列出 `go`、`quit`、`help`，随后正常退出。 |
| S2 | 依次用 `go` 向东、西、西、东、南、东、西、北移动，再输入 `quit` | 走遍 5 个地点，经过演讲厅、校园酒吧、实验室和办公室，最后回到大学正门。 |
| S3 | `go north` → `go south` → `quit` | 先提示 `There is no door!`，随后仍能从正门进入实验室。 |
| S4 | `go` → `quit` | 缺少方向时提示 `Go where?`，程序继续接收命令。 |
| S5 | `look` → `back` → `quit` | 两条命令均被判为未知命令，说明原版尚未提供这两项功能。 |
| S6 | `quit now` → `help` → `quit` | 提示 `Quit what?`，随后仍能查看帮助，最后正常退出。 |
| S7 | `go east now` → `quit` | 第三个词被忽略，玩家进入演讲厅。 |
| S8 | 通过标准输入传入一行 `help` 后关闭输入流 | 打印帮助后，`Parser.java` 第 24 行抛出 `NoSuchElementException`，进程以状态码 1 结束。 |

### 1.5　设计问题与改进思路

**命令分派。** 原版的 `Command` 只保存输入的两个词。要增加 `look`，需要同时修改 `CommandWords` 的合法命令列表和 `Game.processCommand()` 的条件分支。如果漏改一处，帮助列表与实际能执行的命令就可能不一致。计划将命令词和对应的处理对象放在同一张注册表中，解析、帮助显示和执行都使用这张表。原有的 `Command` 可以继续表示输入数据。

**输入处理。** S7 和 S8 分别暴露出参数检查和输入结束处理的问题。计划让每条命令检查自己的参数数量。例如 `go east now` 应提示格式错误，并保持玩家的位置不变。读取下一行之前先检查是否还有输入，以便输入结束时正常退出。

**移动历史。** 计划将当前位置和移动历史交给玩家对象管理。只有找到有效出口后才保存旧房间。可用 `go south` → `go east` → `go north` → `back` → `back` 验证这一点。办公室没有北侧出口，所以第一次回退应到实验室，第二次回退应到大学正门。

## 2　从命令分派到命令模式

修改前，增加一个命令需要同时维护合法命令列表和 `Game.processCommand()` 的分支。修改后，`Command` 仍然保存玩家输入的命令词和第二个词，执行动作则由 `GameCommand` 接口规定。这样可以继续使用原来的输入格式。

以 `go south` 为例，`Parser` 读取输入，查询命令表后生成 `Command`。接着，`Game.processCommand()` 从 `CommandWords` 的注册表中找到 `GoCommand`，调用它的 `execute` 方法。命令对象把移动请求交给游戏处理，返回值告诉主循环是否结束本局。查询不到命令时，游戏提示输入无效，继续等待下一条命令。

`CommandWords` 用 `LinkedHashMap` 保存命令词与处理对象的对应关系。帮助信息按注册顺序列出命令。增加背包和剧情功能时，分别将相关操作写进 `ExploreCommand` 和 `StoryCommand` 两个枚举，再遍历枚举值进行注册。这样增加同类操作时，无须再修改主循环。

### 2.1　改进后的核心类关系

第 1 章保留了原始工程的类图。下面按命令执行和游戏状态分成两张图，只列出与改动有关的成员。`+` 表示公开，`-` 表示私有，`~` 表示包内可见。集合类型省略部分泛型参数。

#### 命令的解析与执行

`Command` 保存输入，`GameCommand` 定义执行操作。图中用 `GoCommand` 代表单独实现的命令，帮助和退出命令采用相同的方式。移动命令从传入的游戏对象获取本局状态，因此不需要保存玩家或房间属性。

```mermaid
classDiagram
    direction TB
    class Game {
        -Parser parser
        +play() void
        -processCommand(Command command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
    }
    class CommandWords {
        -Map ACTIONS$
        ~find(String word) GameCommand$
        +isCommand(String word) boolean
    }
    class GameCommand {
        <<interface>>
        +execute(Game game, Command command) boolean
    }
    class GoCommand {
        +execute(Game game, Command command) boolean
    }
    class ExploreCommand {
        <<enumeration>>
        -String argument
        -BiFunction action
        ~word() String
        ~usage() String
    }
    class StoryCommand {
        <<enumeration>>
        -String parameter
        -BiFunction action
        ~word() String
    }
    Game --> Parser : 读取输入
    Parser ..> Command : 创建
    Parser --> CommandWords : 识别命令
    Game ..> CommandWords : 查找操作
    CommandWords --> GameCommand : 注册
    Game ..> GameCommand : 调用
    GameCommand <|.. GoCommand
    GameCommand <|.. ExploreCommand
    GameCommand <|.. StoryCommand
```

#### 游戏状态与图形界面

与原版相比，`Game` 将当前位置和移动历史交给 `Player` 管理。图中 `Player` 指向 `Room` 的连线只表示当前位置，过去到访的房间由 `history` 保存。界面中的人物坐标用于场景内移动，跨房间移动则由游戏逻辑处理。

```mermaid
classDiagram
    direction TB
    class Lantern {
        -Game game
        -Stage stage
        -Soundscape audio
        -String screen
        ~start() void
        ~travel(int index) void
    }
    class Stage {
        -List obstacles
        -int foot
        ~free(String room, int x, int y) boolean
    }
    class Soundscape {
        -Map sounds
        -boolean on
        ~toggle() void
        ~play(String id) void
    }
    class Game {
        -Player player
        -Campus campus
        -Adventure adventure
        +getPlayer() Player
        ~move(String direction) String
    }
    class Adventure {
        -Set visited
        -boolean powered
        -boolean released
        -String ending
        ~task() String
        ~use(String name) String
        ~leave() String
    }
    class Campus {
        -Map names
        -Room supply
        -boolean unpacked
        ~openPower() void
        ~openArchive() void
    }
    class Player {
        -String name
        -Room room
        -Deque history
        -List bag
        -int capacity
        ~move(String direction) boolean
        ~back() boolean
        ~take(String name) String
        ~drop(String name) String
        +getWeight() int
    }
    class Room {
        -String description
        -List items
        +getExit(String direction) Room
        ~addItem(Item item) void
        ~removeItem(Item item) boolean
    }
    class Item {
        -String name
        -String description
        -int weight
        +getName() String
        +getWeight() int
    }
    Lantern --> Stage : 绘制场景
    Lantern --> Game : 操作游戏
    Lantern --> Soundscape : 播放声音
    Game --> Adventure
    Game --> Player
    Game --> Campus
    Adventure --> Player
    Adventure --> Campus
    Campus --> "12" Room : 构建地图
    Player --> "1" Room : 当前位置
    Player --> "0..*" Item : 携带
    Room --> "0..*" Item : 存放
```

### 2.2　对原有问题的复查

重新执行第 1 章的 S8 时，`Parser` 在读取前先调用 `hasNextLine()`。输入流结束时返回 `null`，游戏正常退出。空行仍按未知命令处理，两种情况可以区分。

在 v0.5.0 中，S7 的第三个词仍会被忽略。现在解析器发现第三个词就提示 `Too many arguments` 并重新读取，整行不会交给命令对象。再次输入 `go east now`，玩家仍在原房间，移动历史也没有增加。像 `help now` 这样只有两个词的错误输入，由具体命令给出用法。

## 3　功能扩充与实现

### 3.1　玩家与连续回退

原来由 `Game` 直接记录当前房间。现在 `Player` 保存玩家姓名、当前位置、背包、负重上限和移动历史。历史记录采用 `ArrayDeque<Room>`。只有目标出口存在时，程序才把原房间压栈并更新位置。执行 `back` 时弹出最近的房间，回退本身不会再次压栈。

例如从正门向南进入实验室，向东进入办公室，再尝试向北走。最后一次移动失败，历史中仍然只有正门和实验室。连续两次回退依次到达实验室和正门。若失败的移动也被记录，第一次回退就会停在办公室。

### 3.2　房间物品和背包

`Item` 保存物品名称、描述和重量。房间与玩家分别维护地面物品和随身物品列表。执行 `take` 时先查找物品并检查剩余负重，满足条件后才从房间移除并放入背包。这样即使拾取失败，物品也还在原处。`drop` 可以放下单件物品，`drop all` 可以一次放下全部物品。

执行 `items` 会分别列出房间物品及总重量、背包物品及负重。以大学正门为例，拾取手电筒和地图后，地面总重量由 3 变成 0，背包负重由 0 变成 3。执行 `drop all` 后两项恢复原值。

备用电池重 12，玩家初始负重上限为 10。试玩时发现，如果开局就能拿到魔法饼干，玩家可能还没遇到超重问题就已经解决了它。调整后，打开实验室南门并与维修间的周放交谈，才会在维修间、实验室或办公室中的一处出现饼干。任务提示会指出地点。重复交谈不会再生成饼干。

食用饼干后上限升至 15。此时手电筒重 2、钥匙重 1，加上电池正好为 15。若还带着其他物品，就需要先整理背包。安装电池后，背包重量随之减少 12。

### 3.3　校园探索与结局

`Campus` 负责创建 12 个场景并设置出口，`Adventure` 负责记录探索、供电、门禁与救援进度。使用钥匙后才连接实验室与配电室。打开通道和恢复供电属于本局进度，回退房间不会撤销这些操作。

主线要求玩家恢复应急供电，根据钟楼时间在广播站解除门禁，最后回到正门。图书馆的小满可以结合课堂笔记解释时间格式。支线从酒吧的林遥处获得线索，使用手电筒找到旧录音室，再把值班磁带带回广播站播放。离校时根据录音是否播出，分别进入普通结局或隐藏结局。

### 3.4　图形界面与试玩修改

保留 `Main` 作为命令行入口，增加 `Lantern` 作为 Swing 图形入口。鼠标和键盘事件直接调用玩家和剧情对象的操作，两种入口共用负重、开门与结局判定规则。`Stage` 绘制人物和场景，`Soundscape` 管理背景音乐及交互音效。

试玩中，人物走到雨庭路灯后面时，身体仍会盖住灯杆。只检查脚底能否落脚可以避免穿过障碍，却无法决定重叠部分应显示谁。修改后，绘制布景时记录物体各像素对应的落地点，再按人物脚底位置裁剪被挡住的部分。树叶间的空隙仍然可以看到人物。测试选取广播站麦克风、雨庭路灯和树木三个位置，比较角色靠近前后的前景像素。

## 4　测试与运行

在 Windows、OpenJDK 8 环境下，从 `v0.5.0`（`faecab6`）提取源码，重新编译并运行以下四组测试。测试类位于 `test/cn/edu/whut/sept/zuul`，各自提供 `main` 入口，检查失败时抛出断言错误。

| 测试类 | 主要检查内容 | 本次结果 |
|---|---|---|
| `CommandTest` | 未知命令、空行、输入结束、无效出口、退出参数 | 通过 |
| `InventoryTest` | 连续回退、负重边界、物品转移、饼干生成与消耗 | 通过 |
| `AdventureTest` | 锁门、重复领取、丢弃后定位、错误密码和结局条件 | 30 个随机种子各跑两种结局，共 60 次通过 |
| `LanternTest` | 模拟鼠标操作，检查碰撞、遮挡、密码反馈及两种结局 | 两种结局均通过 |

60 次通关运行使用相同的主线步骤和不同的随机种子，主要检查随机补给位置是否会阻断流程。它们没有穷举玩家可能采取的全部操作。图形自动化测试以无窗口模式执行，另外在 Windows 上解压发行包并运行 `Start.cmd`，确认可以进入游戏。

后续回归测试还覆盖键盘启动、主键盘和小键盘混合输入、四位长度限制、清空及退出密码面板。

在仓库根目录打开 PowerShell，可以用以下命令复测。源码目录和测试目录各有一份包说明，因此分两次编译，第二次通过类路径引用游戏类。

```powershell
$out = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $out | Out-Null
$src = Get-ChildItem src -Recurse -Filter *.java
$tests = Get-ChildItem test -Recurse -Filter *.java
javac -encoding UTF-8 -Xlint:all -Werror -d $out $src.FullName
if ($LASTEXITCODE -ne 0) { throw "游戏编译失败" }
javac -encoding UTF-8 -Xlint:all -Werror -cp $out -d $out $tests.FullName
if ($LASTEXITCODE -ne 0) { throw "测试编译失败" }
foreach ($name in 'CommandTest','InventoryTest','AdventureTest','LanternTest') {
    java '-Djava.awt.headless=true' -cp $out "cn.edu.whut.sept.zuul.$name"
    if ($LASTEXITCODE -ne 0) { throw "$name 测试失败" }
}
```

运行源码版时，在安装 JDK 的电脑上双击仓库根目录的 `play.cmd`。体验发行版时，从 [v0.5.0 发布页](https://github.com/laohuc1/world-of-zuul-1-template/releases/tag/v0.5.0) 下载 `LastLight-v0.5.0.zip`，完整解压后双击 `Start.cmd`，需要 Java 8 或更高版本。

## 5　版本记录与总结

| 标签 | 主要改动 | 合并记录 |
|---|---|---|
| v0.1.0 | 分析原工程，绘制类图，补充 JavaDoc | [#2](https://github.com/laohuc1/world-of-zuul-1-template/pull/2)、[#4](https://github.com/laohuc1/world-of-zuul-1-template/pull/4) |
| v0.2.0 | 建立命令注册表，处理输入结束 | [#6](https://github.com/laohuc1/world-of-zuul-1-template/pull/6) |
| v0.3.0 | 分离玩家类，增加物品、负重与回退功能 | [#8](https://github.com/laohuc1/world-of-zuul-1-template/pull/8) |
| v0.4.0 | 扩充校园地图，增加任务和结局测试 | [#10](https://github.com/laohuc1/world-of-zuul-1-template/pull/10) |
| v0.5.0 | 接入 Swing 界面，根据两轮试玩反馈修改 | [#14](https://github.com/laohuc1/world-of-zuul-1-template/pull/14) |

这次改动中，最能说明职责划分作用的是移动和回退。命令行和图形界面都可以让玩家更换房间，如果两个入口各自保存历史，就需要分别处理出口无效、回到起点等情况。将规则放入 `Player` 后，只需在玩家类里保证移动成功才记录历史，再分别测试两个入口能否正确调用它。新增的命令回归测试还通过连续输入检查了多余参数、物品转移和输入结束，避免只验证单条命令而漏掉状态变化。
