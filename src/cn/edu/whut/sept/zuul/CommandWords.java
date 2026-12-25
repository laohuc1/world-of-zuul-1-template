package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;

/** 解析、执行和帮助使用同一份命令表，按注册顺序显示命令。 */
public class CommandWords {
    /** 命令对象不保存单局游戏的状态，可在游戏之间共享。 */
    private static final Map<String, GameCommand> ACTIONS = new LinkedHashMap<>();

    static {
        ACTIONS.put("go", new GoCommand());
        ACTIONS.put("quit", new QuitCommand());
        ACTIONS.put("help", new HelpCommand());
        for (StoryCommand story : StoryCommand.values()) {
            ACTIONS.put(story.word(), story);
        }
        for (ExploreCommand option : ExploreCommand.values()) {
            ACTIONS.put(option.word(), option);
        }
    }

    /** 创建命令词查询对象。 */
    public CommandWords() {
    }

    /**
     * 查找命令对应的操作。
     *
     * @param word 输入的命令词，允许为空
     * @return 对应的操作，未注册时返回 {@code null}
     */
    static GameCommand find(String word) {
        return ACTIONS.get(word);
    }

    /**
     * 检查命令词，区分大小写。
     *
     * @param word 待检查的命令词
     * @return 已注册时返回 {@code true}
     */
    public boolean isCommand(String word) {
        return find(word) != null;
    }

    /** 按注册顺序打印所有命令。 */
    public void showAll() {
        printCommands();
    }

    /** 输出命令列表，供帮助命令及原有解析器使用。 */
    static void printCommands() {
        for (String word : ACTIONS.keySet()) {
            System.out.print(word + "  ");
        }
        System.out.println();
    }
}
