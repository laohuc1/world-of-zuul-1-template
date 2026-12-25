package cn.edu.whut.sept.zuul;

/** 检查方向参数，尝试移动并显示结果。 */
final class GoCommand implements GameCommand {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
        } else {
            System.out.println(game.move(command.getSecondWord()));
        }
        return false;
    }
}
