package cn.edu.whut.sept.zuul;

/** 显示游戏背景以及当前已注册的命令。 */
final class HelpCommand implements GameCommand {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        CommandWords.printCommands();
        return false;
    }
}
