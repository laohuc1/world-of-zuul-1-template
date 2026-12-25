package cn.edu.whut.sept.zuul;

import java.util.Random;

/** 用独立的房间测试负重和移动，再用真实地图检查饼干分布及命令注册。 */
public final class InventoryTest {
    /** 禁止实例化测试工具。 */
    private InventoryTest() {
    }

    /**
     * 执行所有测试，失败时以非零状态退出。
     * @param args 不使用命令行参数
     */
    public static void main(String[] args) {
        testMovement();
        testBag();
        testMap();
        System.out.println("Inventory tests passed.");
    }

    /** 失败移动不产生历史，单向出口也可以沿记录回退。 */
    private static void testMovement() {
        Room a = new Room("A");
        Room b = new Room("B");
        Room c = new Room("C");
        a.setExit("east", b);
        b.setExit("east", c);
        Player player = new Player("Lee", a);
        check(!player.back(), "empty history");
        check(player.move("east") && !player.move("north"), "blocked path");
        check(player.move("east") && player.getRoom() == c, "arrive at C");
        check(player.back() && player.getRoom() == b, "return to B");
        check(player.back() && player.getRoom() == a && !player.back(), "return to A");
    }

    /** 测试刚好满载、超重、消耗饼干和批量放下。 */
    private static void testBag() {
        Room start = new Room("start");
        Room end = new Room("end");
        start.setExit("east", end);
        Item box = new Item("box", "Tools", 10);
        Item cookie = new Item("cookie", "Magic", 1);
        Item lamp = new Item("lamp", "Lamp", 5);
        start.addItem(box);
        start.addItem(cookie);
        start.addItem(lamp);
        Player player = new Player("Lee", start);
        player.take("box");
        player.take("box");
        check(player.getWeight() == 10 && player.getItems().size() == 1, "exact limit");
        player.take("cookie");
        check(start.getItems().contains(cookie) && player.getWeight() == 10, "overweight");
        player.eat("cookie");
        check(player.getCapacity() == 10, "cookie on floor");
        player.drop("box");
        check(start.getItems().contains(box) && player.getWeight() == 0, "drop one");
        player.take("cookie");
        player.eat("cookie");
        player.eat("cookie");
        check(player.getCapacity() == 15 && player.getItems().isEmpty(), "eat once");
        player.take("box");
        player.take("lamp");
        check(player.getWeight() == 15, "increased limit");
        player.move("east");
        player.drop("all");
        player.drop("all");
        check(end.getItems().size() == 2 && end.getItems().contains(box)
                && end.getItems().contains(lamp) && player.getWeight() == 0, "drop all");
        check(start.getItems().isEmpty(), "no duplicated items");
    }

    /** 固定种子重复建图，检查饼干延迟出现且无法重复领取。 */
    private static void testMap() {
        for (String word : new String[] {"take", "drop", "items", "look", "eat", "back"}) {
            check(CommandWords.find(word) != null, word);
        }
        for (int seed = 0; seed < 20; seed++) {
            Campus campus = new Campus(new Random(seed));
            Room gate = campus.outside;
            check(campus.cookieRoom().isEmpty(), "initial cookie");
            campus.openPower();
            campus.unpack();
            campus.unpack();
            Room lab = gate.getExit("south");
            Room[] rooms = {gate, gate.getExit("east"), gate.getExit("west"),
                    lab, lab.getExit("east"), campus.workshop};
            int count = 0;
            for (Room room : rooms) {
                for (Item item : room.getItems()) {
                    if ("cookie".equals(item.getName())) {
                        count++;
                    }
                }
            }
            check(count == 1, "cookie count for seed " + seed);
        }
    }

    /**
     * 检查测试条件。
     * @param ok 是否符合预期
     * @param label 检查项名称
     */
    private static void check(boolean ok, String label) {
        if (!ok) {
            throw new AssertionError(label);
        }
    }
}
