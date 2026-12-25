package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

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
        testSession();
        System.out.println("Command tests passed.");
    }

    /** 从终端入口复现错误输入，再检查物品转移前后的两组重量。 */
    private static void testSession() {
        InputStream in = System.in;
        PrintStream out = System.out;
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        String input = "go east now\ntake torch now\nhelp now\nitems\n"
                + "  take   torch  \ntake map\nitems\ndrop all\nitems\ngo east now";
        Game game;
        try (PrintStream stream = new PrintStream(capture)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.US_ASCII)));
            System.setOut(stream);
            game = new Game();
            game.play();
        } finally {
            System.setIn(in);
            System.setOut(out);
        }
        String log = capture.toString().replace("\r", "");
        check(log.split("Too many arguments", -1).length == 4, "reject all extra arguments");
        check(log.contains("Usage: help"), "help takes no argument");
        check(!game.getPlayer().back(), "invalid move added history");
        String[] lists = log.split("Room items:");
        check(lists.length == 4, "three reports");
        check(lists[1].contains("Room weight: 3") && lists[1].contains("bag: (empty)")
                && lists[1].contains("Weight: 0/10"), "initial items");
        check(lists[2].contains("(empty)\nRoom weight: 0") && lists[2].contains("torch (2)")
                && lists[2].contains("map (1)") && lists[2].contains("Weight: 3/10"), "full transfer");
        check(lists[3].contains("Room weight: 3") && lists[3].contains("Weight: 0/10"), "drop all");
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
