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
     * 显示提示符并解析一行输入，最多取前两个以空白分隔的词。
     *
     * <p>空行和无法识别的命令都产生未知命令。若有第二个词，即使
     * 第一个词无效，也会保留第二个词。其余输入在当前版本中被忽略。</p>
     *
     * @return 本轮的解析结果，可通过 {@link Command#isUnknown()} 判断命令是否已识别
     * @throws java.util.NoSuchElementException 输入流结束且没有下一行可读时抛出
     */
    public Command getCommand() {
        String inputLine;
        String commandWord = null;
        String secondWord = null;

        System.out.print("> ");
        inputLine = reader.nextLine();

        // 只在当前行中取词，避免把下一行的命令误当作本次参数。
        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            commandWord = tokenizer.next();
            if (tokenizer.hasNext()) {
                secondWord = tokenizer.next();
            }
        }

        if (commands.isCommand(commandWord)) {
            return new Command(commandWord, secondWord);
        } else {
            return new Command(null, secondWord);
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
