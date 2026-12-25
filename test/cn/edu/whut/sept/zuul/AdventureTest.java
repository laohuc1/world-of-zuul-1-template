package cn.edu.whut.sept.zuul;

import java.util.Random;

/** 从正门出发，使用真实地图和背包走完两条路线。 */
public final class AdventureTest {
    /** 禁止实例化。 */
    private AdventureTest() {
    }

    /**
     * 对多组固定随机种子分别验证两种结局。
     * @param args 不使用命令行参数
     */
    public static void main(String[] args) {
        for (int seed = 0; seed < 30; seed++) {
            play(seed, false);
            play(seed, true);
        }
        System.out.println("Adventure tests passed: 60 routes.");
    }

    /**
     * 走一条完整路线，验证失败操作不推进任务。
     * @param seed 控制饼干位置
     * @param rescue 是否完成救援支线
     */
    private static void play(int seed, boolean rescue) {
        Game game = new Game(new Random(seed));
        Player player = game.getPlayer();
        Adventure story = game.story();
        Room start = player.getRoom();
        story.leave();
        check(!story.finished() && !story.map().contains("旧录音室"), "early ending or spoiler");
        player.take("torch");
        game.move("east");
        player.take("book");
        game.move("east");
        check(story.talk().contains("21"), "library note");
        game.move("west");
        player.drop("book");
        game.move("west");
        game.move("south");
        game.move("west");
        story.talk();
        check(game.campus().cookieRoom().isEmpty(), "early cookie");
        game.move("east");
        Room lab = player.getRoom();
        story.use("key");
        game.move("south");
        check(player.getRoom() == lab, "locked door");
        game.move("east");
        player.take("key");
        check(player.back() && player.getRoom() == lab, "back to lab");
        player.take("battery");
        check(player.getWeight() < 12, "heavy battery");
        story.use("key");
        check(game.campus().cookieRoom().isEmpty(), "must talk first");
        game.move("west");
        story.talk();
        story.talk();
        String location = game.campus().cookieRoom();
        check(!location.isEmpty() && story.task().contains(location), "supply location");
        player.take("cookie");
        game.move("east");
        player.take("cookie");
        game.move("east");
        player.take("cookie");
        player.drop("cookie");
        check(story.hint().contains("行政办公室"), "dropped cookie");
        player.take("cookie");
        game.move("west");
        player.eat("cookie");
        game.move("west");
        story.talk();
        check(game.campus().cookieRoom().isEmpty(), "duplicate cookie");
        game.move("east");
        player.take("battery");
        check(player.getWeight() == 15, "full bag");
        story.use("battery");
        check(player.getWeight() == 15, "wrong room");
        game.move("south");
        check(player.getRoom() != lab, "unlocked door");
        story.use("battery");
        check(player.getWeight() == 3, "battery installed");
        story.code("2117");
        check(story.task().startsWith("2/4"), "wrong terminal");
        game.move("north");
        game.move("north");
        game.move("west");
        if (rescue) {
            story.talk();
        }
        game.move("north");
        story.code("0000");
        check(story.task().startsWith("2/4"), "bad code");
        story.use("torch");
        if (rescue) {
            game.move("west");
            check(story.map().contains("旧录音室"), "hidden passage");
            player.take("tape");
            game.move("east");
            story.use("tape");
        } else {
            check(player.getRoom().getExit("west") == null, "hidden passage too early");
        }
        story.code("2117");
        story.leave();
        check(!story.finished(), "leave away from gate");
        game.move("south");
        game.move("east");
        check(player.getRoom() == start, "return to gate");
        String result = story.leave();
        check(story.finished() && result.startsWith(rescue ? "隐藏结局" : "普通结局"), "ending");
    }

    /**
     * 检查任务条件。
     * @param ok 是否符合预期
     * @param label 检查项名称
     */
    private static void check(boolean ok, String label) {
        if (!ok) {
            throw new AssertionError(label);
        }
    }
}
