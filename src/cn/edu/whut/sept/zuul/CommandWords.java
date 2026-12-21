package cn.edu.whut.sept.zuul;

/**
 * 管理游戏支持的命令词。
 *
 * <p>解析输入和打印帮助使用同一份列表。方向由 {@link Room} 的出口决定，
 * 因此 {@code east} 等方向词不在命令列表中。</p>
 */
public class CommandWords {
    /** 按照帮助信息中的显示顺序排列的命令词。 */
    private static final String[] VALID_COMMANDS = {
        "go", "quit", "help"
    };

    /**
     * 创建命令词查询对象，所有实例共享同一份命令列表。
     */
    public CommandWords() {
        // 命令词在类加载时初始化，实例无需额外配置。
    }

    /**
     * 检查输入的第一个词是否与某个命令词完全一致。
     *
     * @param word 待检查的词，输入为空行时可传入 {@code null}
     * @return 区分大小写，匹配时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String word) {
        for (int i = 0; i < VALID_COMMANDS.length; i++) {
            // 从已知的命令词调用 equals，空行传入的 null 也能直接比较。
            if (VALID_COMMANDS[i].equals(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将全部命令词按列表顺序打印在同一行，随后换行。
     */
    public void showAll() {
        for (String command : VALID_COMMANDS) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
