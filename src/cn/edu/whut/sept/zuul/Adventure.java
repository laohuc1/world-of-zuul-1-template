package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/** 管理停电事件。解锁和修复永久有效，丢下物品不会切断返程路线。 */
final class Adventure {
    /** @return 按补给进度及丢弃位置刷新提示 */
    private String supplyHint() {
        if (player.getItems().stream().anyMatch(i -> i.getName().equals("cookie")))
            return "打开背包食用魔法饼干（eat cookie）。";
        String location = campus.cookieRoom();
        if (location.isEmpty()) return "去实验室西侧的维修间找周放，输入 talk。";
        return "去" + location + "拾取魔法饼干（take cookie）。";
    }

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
    /** 林遥是否说出暗门的位置。 */
    private boolean informed;
    /** 值班录音是否已经播出。 */
    private boolean broadcast;

    /** @return 当前地点的对话，按任务状态更新 */
    String talk() {
        Room room = player.getRoom();
        if (room == campus.workshop) {
            if (powered) return "周放：广播灯亮了！等等，雨庭那条线路还没恢复，许师傅回来了吗？";
            if (campus.lab.getExit("south") == null)
                return "周放：先去实验室东边的办公室拿钥匙，打开实验室南门。搬电池的事，回来找我。";
            campus.unpack();
            if (player.getCapacity() < 12)
                return "周放：电池足有十二斤。许师傅留了块魔法饼干，吃完能多背五斤。" + supplyHint();
            return "周放：别碰总闸。把电池送到实验室南边的配电室，只接应急电源。";
        }
        if (room == campus.library) {
            if (released) return "小满：门禁灯变绿了。我去通知自习室里的人，咱们校门见。";
            if (player.getItems().stream().anyMatch(i -> i.getName().equals("book")))
                return "小满：是我落在教室的笔记！看这行，停电时是晚上九点，密码前两位要写成 21。分钟去钟楼看。";
            return "小满：停电时借阅机也停了。去西边教室拿上我的课堂笔记再来，我帮你读钟楼的时间。";
        }
        if (room == campus.pub) {
            informed = true;
            if (broadcast) {
                return "林遥：收到救援队的回电了。他们知道该往哪里走了。";
            }
            return "林遥：停电前，师傅去雨庭巡查了。他有个习惯，值班时总开着录音机。"
                    + "带上正门的 torch，在广播站 use torch 照一下西墙的接缝。";
        }
        if (room == campus.radio && powered) {
            return broadcast ? "对讲机：已找到被困的许师傅，正在撤离。"
                    : "对讲机：这里是救援队。我们需要确认最后一段值班录音。";
        }
        return "附近无人应答。酒吧还有烛光。";
    }

    /** @return 玩家已发现的支线线索 */
    private String clue() {
        if (broadcast) {
            return "录音已播出，救援队已收到坐标。";
        }
        if (campus.radio.getExit("west") != null) {
            return "旧录音室里有 tape。供电后在广播站 use tape。";
        }
        return informed ? "到广播站 use torch 照西墙。" : "去酒吧用 talk 向林遥打听求救声。";
    }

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
        return finished() ? objective() : objective() + "\n可选 · " + clue();
    }

    /** @return 主线进度 */
    private String objective() {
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
            if (player.getCapacity() < 12) return "1/4 " + supplyHint();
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
            return "正门向东到教室，北面钟楼停在断电时刻。看不懂就带课堂笔记去教室东面的图书馆找小满。";
        }
        if (campus.lab.getExit("south") == null) {
            return "从正门 go south，再 go east 到办公室。take key 后 back。";
        }
        if (player.getCapacity() < 12) {
            return supplyHint();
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
        if ("torch".equals(name) && here == campus.radio) {
            if (!informed) {
                return "西墙传来轻响。去酒吧问问林遥，输入 talk。";
            }
            campus.openArchive();
            return "光斑照出墙缝里的铜扣。西墙滑开，go west 进入旧录音室。";
        }
        if ("tape".equals(name) && here == campus.radio) {
            if (!powered) {
                return "磁带机还没有电。";
            }
            if (broadcast) {
                return "录音已经播出。";
            }
            broadcast = true;
            return "磁带沙沙响起。许师傅：雨庭的电缆井进水了，我切断了总闸。"
                    + "我在雨庭西侧，请派人来。\n救援队：收到，马上出发！";
        }
        if ("key".equals(name) && here == campus.lab) {
            if (here.getExit("south") != null) {
                return "南门已经打开。";
            }
            campus.openPower();
            return "铁门开了。电池太重，去实验室西边的维修间找周放。";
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
        if (broadcast) {
            ending = "隐藏结局 · 最后一盏灯。你和林遥在门口等到许师傅。他关掉手电，说：天亮了。";
            return ending;
        }
        ending = "普通结局 · 破晓。你走出校门，身后的广播还在重复那句警告。";
        return ending;
    }

    /**
     * 检查地图可见性。
     * @param room 待显示的房间
     * @return 已经到访时为真
     */
    boolean seen(Room room) {
        return visited.contains(room);
    }

    /** @return 应急电池是否已安装 */
    boolean powered() {
        return powered;
    }

    /** @return 门禁是否已解除 */
    boolean released() {
        return released;
    }
}
