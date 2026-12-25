package cn.edu.whut.sept.zuul;

/** 显示游戏背景以及当前已注册的命令。 */
final class HelpCommand implements GameCommand {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Usage: help");
            return false;
        }
        System.out.println("寻找备用电源，解开门禁。");
        System.out.println("task 查看目标，hint 查看提示，map 查看路线，talk 对话。");
        System.out.println();
        System.out.println("use 物品名，code 四位数字，leave 确认离校。可用命令：");
        CommandWords.printCommands();
        System.out.println("Use go with east, west, north or south. Try:");
        for (ExploreCommand option : ExploreCommand.values()) {
            System.out.println("  " + option.usage());
        }
        return false;
    }
}
