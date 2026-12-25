package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.function.BiFunction;

/** 将剧情指令绑定到本局任务，界面也可直接调用任务方法。 */
enum StoryCommand implements GameCommand {
    /** 与附近的人交谈。 */
    TALK(null, (a, arg) -> a.talk()),
    /** 查看目标。 */
    TASK(null, (a, arg) -> a.task()),
    /** 当前提示。 */
    HINT(null, (a, arg) -> a.hint()),
    /** 查看足迹。 */
    MAP(null, (a, arg) -> a.map()),
    /** 使用物品。 */
    USE("item", Adventure::use),
    /** 输入密码。 */
    CODE("HHMM", Adventure::code),
    /** 确认离校。 */
    LEAVE(null, (a, arg) -> a.leave());

    /** 参数占位符。 */
    private final String parameter;
    /** 命令处理函数。 */
    private final BiFunction<Adventure, String, String> action;

    /**
     * 绑定操作和参数。
     * @param parameter 参数示例，空值代表无参数
     * @param action 任务操作
     */
    StoryCommand(String parameter, BiFunction<Adventure, String, String> action) {
        this.parameter = parameter;
        this.action = action;
    }

    /** @return 命令词 */
    String word() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord() != (parameter != null)) {
            System.out.println("Usage: " + word() + (parameter == null ? "" : " " + parameter));
            return false;
        }
        Adventure story = game.story();
        System.out.println(action.apply(story, command.getSecondWord()));
        return story.finished();
    }
}
