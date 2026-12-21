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
