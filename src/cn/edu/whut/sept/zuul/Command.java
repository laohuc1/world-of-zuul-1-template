package cn.edu.whut.sept.zuul;

/**
 * 保存 {@link Parser} 从一行输入中解析出的命令词和可选参数。
 *
 * <p>例如，输入 {@code go south} 时，命令词为 {@code go}，参数为
 * {@code south}。输入 {@code go} 时命令仍然有效，但没有方向参数。
 * {@link Game} 负责判断该命令是否需要参数。</p>
 */
public class Command {
    /** 解析器识别出的命令词，未识别时为 {@code null}。 */
    private String commandWord;

    /** 输入中的第二个词，省略时为 {@code null}。 */
    private String secondWord;

    /**
     * 保存解析结果，命令词的合法性由调用方检查。
     *
     * @param firstWord 已识别的命令词，未知命令传入 {@code null}
     * @param secondWord 输入中的第二个词，没有时传入 {@code null}
     */
    public Command(String firstWord, String secondWord) {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 读取命令词。
     *
     * @return 命令词，未知命令返回 {@code null}
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 读取命令的参数。
     *
     * @return 输入中的第二个词，未提供时返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断输入是否未被识别为有效命令。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown() {
        return commandWord == null;
    }

    /**
     * 判断玩家是否输入了第二个词。
     *
     * @return 存在第二个词时返回 {@code true}，不检查该参数是否有效
     */
    public boolean hasSecondWord() {
        return secondWord != null;
    }
}
