# 最后一盏灯 · The Last Light

[![Java Tests](https://github.com/laohuc1/world-of-zuul-1-template/actions/workflows/java-tests.yml/badge.svg?branch=master)](https://github.com/laohuc1/world-of-zuul-1-template/actions/workflows/java-tests.yml)　Java 8 · Swing · World of Zuul

**[下载游戏](https://github.com/laohuc1/world-of-zuul-1-template/releases/latest)**　·　[项目文档与三张 UML 类图](REPORT.md)　·　[自动化测试记录](https://github.com/laohuc1/world-of-zuul-1-template/actions/workflows/java-tests.yml)　·　[版本记录](https://github.com/laohuc1/world-of-zuul-1-template/tags)

![雨夜的钟楼与校园正门，游戏标题界面](docs/images/title.png)

暴雨切断了校园供电，广播里却传来一句求救声。你是值班学生周澈，手里只有一支从校门口拾来的手电筒。先去找备用电源，还是循着酒吧的烛光打听消息？

从正门出发，探索 12 个场景，与 3 名角色交谈。恢复供电、解开门禁后，你就能离校。能否查明求救声的来源，会改变最后的结局。

## 开始夜巡

- **直接试玩**　从发布页的 Assets 下载名称以 `LastLight-` 开头的 ZIP，完整解压。在已安装 Java 8 或更高版本的 Windows 电脑上双击 `Start.cmd`。也可以在解压目录执行 `java -jar LastLight.jar`。
- **运行当前源码**　安装 JDK 8，确认 `java -version` 和 `javac -version` 均可执行。在仓库根目录双击 [play.cmd](play.cmd)。源码版包含最新合并的改动，发布包以对应标签为准。

| 雨庭 · 沿亮起的路灯找出口 | 校园酒吧 · 向林遥打听求救声 |
|:---:|:---:|
| ![雨庭与夜巡手记](docs/images/rain.png) | ![与林遥交谈](docs/images/talk.png) |
| **随身背包 · 查看重量与使用物品** | **校园地图 · 回顾已经走过的路线** |
| ![背包中的手电筒和钥匙](docs/images/bag.png) | ![钟楼及已探索的校园区域](docs/images/map.png) |

点击场景边缘的方向牌切换地点。右侧的夜巡手记会随任务进度更新，卡住时可以按 **H** 获取提示。

| 操作 | 按键 | 操作 | 按键 |
|---|---|---|---|
| 场景内移动 | WASD / 方向键 | 查看场景线索 | 空格 |
| 拾取物品 | E | 打开背包 | B |
| 查看地图 | M | 回到上一地点 | R |
| 交谈 | T | 获取提示 | H |
| 暂停或返回 | Esc | 切换全屏 | F11 |

## 从课程样例到校园探险

保留了原来的命令行入口。命令行与图形界面共用玩家、地图和剧情状态。原始类图、命令分派重构及游戏状态关系见 [REPORT.md](REPORT.md)。

| 改进 | 实现与验证 |
|---|---|
| 命令模式 | [CommandWords](src/cn/edu/whut/sept/zuul/CommandWords.java) 注册命令，游戏通过 [GameCommand](src/cn/edu/whut/sept/zuul/GameCommand.java) 接口执行。输入 `go east now` 会收到参数提示，位置保持不变。 |
| 连续回退 | [Player](src/cn/edu/whut/sept/zuul/Player.java) 只在移动成功时记录旧房间。从正门依次输入 `go south`、`go east`、`go north`，最后一步无效。连续两次 `back` 应依次回到实验室和正门。 |
| 物品与负重 | 在正门执行 `items`、`take torch`、`items`。地面总重量从 3 降至 1，背包重量从 0 升至 2。执行 `drop all` 后可再次核对。 |
| 任务与探索 | [Campus](src/cn/edu/whut/sept/zuul/Campus.java) 建立场景连接，[Adventure](src/cn/edu/whut/sept/zuul/Adventure.java) 管理解锁、补给和救援进度。输入 `task` 查看当前目标。 |
| 图形交互 | [Lantern](src/cn/edu/whut/sept/zuul/Lantern.java) 处理窗口与输入，[Stage](src/cn/edu/whut/sept/zuul/Stage.java) 处理绘制、碰撞与遮挡，[Soundscape](src/cn/edu/whut/sept/zuul/Soundscape.java) 管理声音。 |

## 运行测试

[Java Tests 工作流](.github/workflows/java-tests.yml) 在分支推送和面向 `master` 的拉取请求中编译源码并运行四组测试。测试覆盖命令输入、背包边界、30 个随机种子下的两种结局，以及模拟鼠标操作的图形界面流程。

<details>
<summary>在 Windows PowerShell 中复测并启动命令行版</summary>

从仓库根目录执行。测试使用 JDK 自带工具，无需额外安装测试框架。

```powershell
$out = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $out | Out-Null
$src = Get-ChildItem src -Recurse -Filter *.java
$tests = Get-ChildItem test -Recurse -Filter *.java
javac -encoding UTF-8 -Xlint:all -Werror -d $out $src.FullName
if ($LASTEXITCODE -ne 0) { throw "游戏编译失败" }
javac -encoding UTF-8 -Xlint:all -Werror -cp $out -d $out $tests.FullName
if ($LASTEXITCODE -ne 0) { throw "测试编译失败" }
foreach ($suite in 'CommandTest','InventoryTest','AdventureTest','LanternTest') {
    java '-Djava.awt.headless=true' -cp $out "cn.edu.whut.sept.zuul.$suite"
    if ($LASTEXITCODE -ne 0) { throw "$suite 测试失败" }
}
```

测试通过后，在同一个窗口运行以下命令启动文本模式。输入 `help` 查看指令，输入 `quit` 退出。

```powershell
java -cp $out cn.edu.whut.sept.zuul.Main
```

</details>

## 开发记录

- 工程分析与设计　[原始分析](https://github.com/laohuc1/world-of-zuul-1-template/pull/2) · [代码注释](https://github.com/laohuc1/world-of-zuul-1-template/pull/4) · [命令模式](https://github.com/laohuc1/world-of-zuul-1-template/pull/6)
- 玩法与界面　[背包与回退](https://github.com/laohuc1/world-of-zuul-1-template/pull/8) · [校园剧情](https://github.com/laohuc1/world-of-zuul-1-template/pull/10) · [图形界面与试玩修复](https://github.com/laohuc1/world-of-zuul-1-template/pull/14)
- 文档与质量检查　[项目文档](https://github.com/laohuc1/world-of-zuul-1-template/pull/16) · [命令校验](https://github.com/laohuc1/world-of-zuul-1-template/pull/18) · [持续集成](https://github.com/laohuc1/world-of-zuul-1-template/pull/20)

---

以下保留课程模板原文。

## 软件工程实训任务一：代码规范与标注

### 任务目的
* 理解软件代码规范的重要性
* 理解代码变化对软件质量带来的影响
* 掌握基于Git的个人代码版本维护方法
* 掌握MarkDown文件编写方法

### 任务内容
* 阅读、理解和标注样例代码
* 分析和学习代码质量特征、设计方法和编程风格
* 运用所学方法，对开源代码进行标注
* 对样例工程进行简单功能扩充和维护

### 任务要求
1. 阅读和描述样例工程
    * fork样例工程，并clone到本地仓库；
    * 在本地开发环境上运行样例工程，理解样例工程的代码逻辑；
    * 精读样例工程软件代码，描述代码结构及部件组成；
    * 以UML图描述样例工程的组成及结构图（类及类之间的关系）
        * 可结合markdown语法和mermaid插件绘制所需图形

2. 标注样例工程中的代码
    * 基于javadoc规范标注代码，对包、类、方法、代码片段、参数和语句等代码层次进行注释（可参考Game类的标注样例）；
    * 注释后的代码提交到本地代码库后，同步推送到远程代码仓库；
    * 可参考ESLint、github/super-linter等开发插件了解关于代码规范的相关知识；

3. 扩充和维护样例工程
    * 对样例代码中的功能设计进行分析，找出若干设计缺陷和改进点，并进行修正或扩充，并集成到工程代码中；
    * 可借助代码质量分析工具或代码规范检查工具对代码质量进行分析，发现潜在问题；

    > 提示：样例工程的代码结构存在一些可以改进的功能点，可参考下列说明进行改进：
    >
    > 在Game类的processCommand()方法中，当用户输入的命令被辨认出来以后，有一系列的if语句用来分派程序到不同的地方去执行。从面向对象的设计原则来看，这种解决方案不太好，因为每当要加入一个新的命令时，就得在这一堆if语句中再加入一个if分支，最终会导致这个方法的代码膨胀得极其臃肿。如何改进程序中的这个设计，使得命令的处理更模块化，且新命令的加入能更轻松？请描述你的解决思路，并对你的解决方案进行实现和测试。

4. 功能扩充点
    * 样例工程“world-of-zuul”具备最基本的程序功能，该项目具有极大的扩展空间，各位同学可选择或自行设计系统结构优化或功能扩充需求，完成3项左右的功能扩充实现；

    > 可供参考的结构优化或功能扩充项包括但不限于以下内容：
    >
    > 1. 扩展游戏，使得一个房间里可以存放任意数量的物件，每个物件可以有一个描述和一个重量值，玩家进入一个房间后，可以通过“look”命令查看当前房间的信息以及房间内的所有物品信息；
    > 2. 在游戏中实现一个“back”命令，玩家输入该命令后会把玩家带回上一个房间；
    > 3. 在游戏中实现一个更高级的“back”命令，重复使用它就可以逐层回退几个房间，直到把玩家带回到游戏的起点；
    > 4. 在游戏中增加具有传输功能的房间，每当玩家进入这个房间，就会被随机地传输到另一个房间；
    > 5. 在游戏中新建一个独立的Player类用来表示玩家，并实现下列功能需求：
    >    * 一个玩家对象应该保存玩家的姓名等基本信息，也应该保存玩家当前所在的房间；
    >    * 玩家可以随身携带任意数量的物件，但随身物品的总重量不能操过某个上限值；
    >    * 在游戏中增加两个新的命令“take”和“drop”，使得玩家可以拾取房间内的指定物品或丢弃身上携带的某件或全部物品，当拾取新的物件时超过了玩家可携带的重量上限，系统应给出提示；
    >    * 在游戏中增加一个新的命令“items”, 可以打印出当前房间内所有的物件及总重量，以及玩家随身携带的所有物件及总重量；
    >    * 在某个或某些房间中随机增加一个magic cookie（魔法饼干）物件，并增加一个“eat cookie”命令，如果玩家找到并吃掉魔法饼干，就可以增长玩家的负重能力；
    > 6. 扩充游戏基本架构，使其支持网络多人游戏模式，具备玩家登陆等功能；
    > 7. 为单机或网络版游戏增加图形化用户界面，用过可以通过图形化界面执行游戏功能；
    > 8. 可以为游戏增加数据库功能，用于保存游戏状态和用户设置；
    > 9. ......

5. 编写测试用例
    * 针对功能改进和扩充，在项目结构中编写单元测试用例，对代码执行单元测试；


### 任务输出
1. 以UML图表示的样例工程软件结构；
2. 在所有源代码文件中完成源代码标注和扩充，并通过git提交到代码库；；
3. 每位同学在项目根目录下创建一个名称为REPORT.md的文件（与README.md文件同级），以markdown语法格式编写本实训任务的报告，主要包含样例工程的代码结构分析（可以用UML类图及文字进行说明），以及自己改进的功能实现说明；
