package cn.edu.whut.sept.zuul;

/**
 * 管理 World of Zuul 的校园地图、当前位置和游戏循环。
 *
 * <p>创建游戏时，玩家位于大学正门。调用 {@link #play()} 后，游戏逐条
 * 处理 {@link Parser} 返回的命令，直到玩家输入不带参数的 {@code quit}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 读取玩家输入并提供可用命令列表的解析器。 */
    private Parser parser;

    /** 玩家当前所在的房间，移动失败时保持不变。 */
    private Room currentRoom;

    /**
     * 建立校园地图、设置起点并准备读取玩家输入。
     */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建五个地点并连接各个出口。正门通向演讲厅、校园酒吧和实验室，
     * 办公室需要经过实验室才能到达。
     */
    private void createRooms() {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // setExit 只建立单向连接，往返路线需要分别指定两个方向。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        currentRoom = outside;
    }

    /**
     * 打印欢迎信息，循环读取和执行命令，正常退出时打印结束语。
     *
     * @throws java.util.NoSuchElementException 游戏结束前输入流耗尽且没有下一行可读时抛出
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出游戏名称、帮助提示、当前位置和可用出口。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 根据命令词执行帮助、移动或退出操作。
     *
     * @param command 解析器返回的本轮命令
     * @return 玩家输入不带参数的退出命令时返回 {@code true}，其余情况返回 {@code false}
     */
    private boolean processCommand(Command command) {
        boolean wantToQuit = false;

        // 未知命令的命令词为 null，先处理这种情况再比较字符串。
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        return wantToQuit;
    }

    /**
     * 显示游戏背景并请解析器列出可用命令。
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 按玩家给出的方向移动。未指定方向或找不到对应出口时，
     * 游戏给出提示，玩家留在原处。
     *
     * @param command 移动命令，第二个词表示方向
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        // 先查出口，确认可达后再更新位置，避免用 null 覆盖当前房间。
        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 检查退出命令是否带有多余参数。输入 {@code quit now} 时，
     * 程序会提示 {@code Quit what?} 并继续等待下一条命令。
     *
     * @param command 待检查的退出命令
     * @return 命令没有第二个词时返回 {@code true}，表示结束本局游戏
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}
