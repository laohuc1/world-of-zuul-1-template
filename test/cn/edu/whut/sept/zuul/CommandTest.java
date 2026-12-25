package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/** 无需额外依赖的命令回归测试，断言失败时进程以非零状态退出。 */
public final class CommandTest {
    /** 工具类无需实例化。 */
    private CommandTest() {
    }

    /**
     * 检查命令注册、移动、退出和输入边界。
     *
     * @param args 不使用命令行参数
     */
    public static void main(String[] args) {
        CommandWords words = new CommandWords();
        check(words.isCommand("help") && words.isCommand("go"), "registered commands");
        check(!words.isCommand(null) && !words.isCommand("GO"), "unknown commands");
        Game game = new Game();
        check(game.move("north").equals("There is no door!"), "blocked exit");
        check(game.move("south").contains("computing lab"), "position after failed move");
        GameCommand quit = CommandWords.find("quit");
        check(!quit.execute(game, new Command("quit", "now")), "unexpected argument");
        check(quit.execute(game, new Command("quit", null)), "quit");

        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream(new byte[] {10}));
            Parser parser = new Parser();
            check(parser.getCommand().isUnknown(), "blank line");
            check(parser.getCommand() == null, "end of input");
        } finally {
            System.setIn(original);
        }
        System.out.println("Command tests passed.");
    }

    /**
     * 即使未启用 JVM 断言，也验证每项条件。
     *
     * @param ok 预期条件
     * @param label 检查项名称
     */
    private static void check(boolean ok, String label) {
        if (!ok) {
            throw new AssertionError(label);
        }
    }
}
