package cn.edu.whut.sept.zuul;

/** 仅允许不带参数的退出命令结束游戏。 */
final class QuitCommand implements GameCommand {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
