package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/** 管理停电事件。解锁和修复永久有效，丢下物品不会切断返程路线。 */
final class Adventure {
    /** 当前校园。 */
    private final Campus campus;
    /** 参与任务的玩家。 */
    private final Player player;
    /** 已到访的地点。 */
    private final Set<Room> visited = new LinkedHashSet<>();
    /** 应急电源状态。 */
    private boolean powered;
    /** 门禁状态。 */
    private boolean released;
    /** 结局文字，空串表示仍在探索。 */
    private String ending = "";

    /**
     * 从正门开始记录足迹。
     * @param campus 本局地图
     * @param player 本局玩家
     */
    Adventure(Campus campus, Player player) {
        this.campus = campus;
        this.player = player;
        visit();
    }

    /** 记录玩家到达的地点。 */
    void visit() {
        visited.add(player.getRoom());
    }

    /** @return 已经离开校园时为真 */
    boolean finished() {
        return !ending.isEmpty();
    }

    /** @return 已探索的地点和当前可见的出口 */
    String map() {
        StringBuilder result = new StringBuilder("已探索 " + visited.size() + " 处");
        for (Room room : visited) {
            result.append(room == player.getRoom() ? "\n▶ " : "\n  ").append(campus.name(room));
            for (String dir : new String[] {"north", "east", "south", "west"}) {
                Room next = room.getExit(dir);
                if (next != null) {
                    result.append("  ").append(dir).append("→")
                            .append(visited.contains(next) ? campus.name(next) : "?");
                }
            }
        }
        return result.toString();
    }

    /** @return 主线阶段和下一目标 */
    String task() {
        if (finished()) {
            return "4/4 " + ending;
        }
        if (released) {
            return "3/4 门禁已解除。回到大学正门输入 leave。";
        }
        if (powered) {
            return "2/4 在广播站输入 code 四位密码，解除门禁。";
        }
        if (campus.lab.getExit("south") != null) {
            return "1/4 把实验室的 battery 带到配电室，输入 use battery。";
        }
        return "0/4 去办公室拿 key，在实验室输入 use key 打开南门。";
    }

    /** @return 对当前任务的额外提示 */
    String hint() {
        if (released || finished()) {
            return task();
        }
        if (powered) {
            return "教室北侧的钟楼记下了停电时间。广播站在酒吧北面。";
        }
        if (campus.lab.getExit("south") == null) {
            return "从正门 go south，再 go east 到办公室。take key 后 back。";
        }
        if (player.getCapacity() < 12) {
            return "在正门、教室、酒吧、实验室或办公室 look。找到 cookie 后 take cookie，再 eat cookie。";
        }
        return "电池重 12。用 items 查负重，在实验室 drop all 后 take battery，再 go south。";
    }

    /**
     * 在正确位置使用玩家携带的道具。
     * @param name 道具名
     * @return 交互反馈
     */
    String use(String name) {
        if (player.getItems().stream().noneMatch(i -> i.getName().equals(name))) {
            return "背包中没有 " + name + "。";
        }
        Room here = player.getRoom();
        if ("key".equals(name) && here == campus.lab) {
            if (here.getExit("south") != null) {
                return "南门已经打开。";
            }
            campus.openPower();
            return "铁门开了。go south 进入配电室。";
        }
        if ("battery".equals(name) && here == campus.power) {
            if (powered) {
                return "应急电源已接通。";
            }
            player.consume(name);
            powered = true;
            return "广播灯亮了。一个声音说：“别合总闸……井里有水。”\n" + task();
        }
        return "这里用不上它。";
    }

    /**
     * 校验广播站门禁密码。
     * @param digits 玩家输入的时间
     * @return 校验结果
     */
    String code(String digits) {
        if (player.getRoom() != campus.radio) {
            return "请在广播站操作。";
        }
        if (!powered) {
            return "控制台没有电。";
        }
        if (released) {
            return "门禁已解除。";
        }
        if (!"2117".equals(digits)) {
            return "密码错误。四位数字，先小时再分钟。";
        }
        released = true;
        return task();
    }

    /** @return 离校结果，条件不满足时可以继续游戏 */
    String leave() {
        if (player.getRoom() != campus.outside || !released) {
            return task();
        }
        ending = "普通结局 · 破晓。你走出校门，身后的广播还在重复那句警告。";
        return ending;
    }
}
