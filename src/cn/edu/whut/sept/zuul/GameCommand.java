package cn.edu.whut.sept.zuul;

/** 将玩家输入的参数和具体操作分开，让各条命令独立实现执行规则。 */
@FunctionalInterface
interface GameCommand {
    /**
     * 在指定的游戏中执行一次操作。
     *
     * @param game 本局游戏，负责保存游戏状态
     * @param command 解析后的命令及其参数
     * @return 本轮操作要求退出游戏时返回 {@code true}
     */
    boolean execute(Game game, Command command);
}
