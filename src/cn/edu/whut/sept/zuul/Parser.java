package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从标准输入逐行读取玩家指令，并将每行解析为一个 {@link Command}。
 *
 * <p>解析器检查命令词并保留可选参数。移动方向是否可达，
 * 需要由游戏根据玩家当前所在的房间判断。</p>
 */
public class Parser {
    /** 用于识别命令词和显示帮助的命令列表。 */
    private CommandWords commands;

    /** 在多轮输入之间复用的标准输入读取器。 */
    private Scanner reader;

    /**
     * 初始化命令列表，并将读取器连接到标准输入。
     */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取命令词与一个可选参数，超出长度时提示并重新读取。
     * 空行和未注册的命令产生未知命令，具体参数要求由命令对象检查。
     *
     * @return 解析出的命令，输入结束时返回 {@code null}
     */
    public Command getCommand() {
        while (true) {
            System.out.print("> ");
            if (!reader.hasNextLine()) {
                return null;
            }
            try (Scanner line = new Scanner(reader.nextLine())) {
                String word = line.hasNext() ? line.next() : null;
                String argument = line.hasNext() ? line.next() : null;
                if (line.hasNext()) {
                    System.out.println("Too many arguments. Type help for usage.");
                    continue;
                }
                return new Command(commands.isCommand(word) ? word : null, argument);
            }
        }
    }

    /**
     * 将当前支持的命令词输出到终端。
     *
     * @see CommandWords#showAll()
     */
    public void showCommands() {
        commands.showAll();
    }
}
