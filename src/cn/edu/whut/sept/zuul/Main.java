package cn.edu.whut.sept.zuul;

/**
 * World of Zuul 的命令行入口。
 *
 * <p>启动时创建一局游戏，后续输入和移动由 {@link Game} 处理。</p>
 */
public class Main {

    /**
     * 创建游戏并进入命令循环。
     *
     * @param args 命令行参数，当前版本不使用
     * @see Game#play()
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
