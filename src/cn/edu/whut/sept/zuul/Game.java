package cn.edu.whut.sept.zuul;

/**
 * 管理 World of Zuul 的校园地图、当前位置和游戏循环。
 *
 * <p>创建游戏时，玩家位于大学正门。调用 {@link #play()} 后，游戏逐条
 * 处理 {@link Parser} 返回的命令，直到输入流结束或玩家输入不带参数的 {@code quit}。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 读取玩家输入并提供可用命令列表的解析器。 */
    private Parser parser;

    /** 负责记录位置与背包的玩家。 */
    private final Player player;
    /** 本局的校园地图。 */
    private final Campus campus;

    /**
     * 建立校园地图、设置起点并准备读取玩家输入。
     */
    public Game() {
        this(new java.util.Random());
    }

    /**
     * 使用指定随机源布置物品，便于在测试中重现地图。
     * @param random 决定饼干的初始位置
     */
    Game(java.util.Random random) {
        campus = new Campus(random);
        player = new Player("周澈", campus.outside);
        parser = new Parser();
    }

    /**
     * 打印欢迎信息，循环读取和执行命令，正常退出时打印结束语。
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = command == null || processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出游戏名称、帮助提示、当前位置和可用出口。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("Explore the campus. Type 'look' to inspect a room.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getRoom().getLongDescription());
    }

    /**
     * 查找并执行命令表中注册的操作。
     *
     * @param command 解析器返回的本轮命令
     * @return 玩家输入不带参数的退出命令时返回 {@code true}，其余情况返回 {@code false}
     */
    private boolean processCommand(Command command) {
        GameCommand action = CommandWords.find(command.getCommandWord());
        if (action == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return action.execute(this, command);
    }

    /**
     * 按方向移动，仅在出口存在时更新当前位置。
     *
     * @param direction 玩家选择的方向
     * @return 新房间的描述或无法移动的提示
     */
    String move(String direction) {
        return player.move(direction) ? player.getRoom().getLongDescription() : "There is no door!";
    }

    /** @return 本局玩家 */
    public Player getPlayer() {
        return player;
    }
}
