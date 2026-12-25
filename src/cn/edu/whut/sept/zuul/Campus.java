package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** 每局独立的校园，锁住的通道只在解锁后建立，避免回退时被困。 */
final class Campus {
    /** 用于地图显示的地点名，迭代顺序与建图顺序一致。 */
    private final Map<Room, String> names = new LinkedHashMap<>();
    /** 大学正门。 */
    private final Room supply;
    private boolean unpacked;
    final Room outside;
    /** 阶梯教室。 */
    final Room theater;
    /** 校园酒吧。 */
    final Room pub;
    /** 计算机实验室。 */
    final Room lab;
    /** 行政办公室。 */
    final Room office;
    /** 雨庭。 */
    final Room garden;
    /** 图书馆。 */
    final Room library;
    /** 钟楼。 */
    final Room tower;
    /** 广播站。 */
    final Room radio;
    /** 维修间。 */
    final Room workshop;
    /** 配电室。 */
    final Room power;
    /** 旧录音室。 */
    final Room archive;

    /**
     * 建立校园的公共区域和待解锁区域。
     * @param random 选择魔法饼干所在地点
     */
    Campus(Random random) {
        outside = place("大学正门", "门禁上贴着应急操作规程。东边教室的钟停了，西边酒吧还有人影。");
        theater = place("阶梯教室", "黑板上有一行粉笔字：门锁先读钟点，再读分钟。北门通往钟楼。");
        pub = place("校园酒吧", "值班员林遥在烛光下拆一台收音机。北面是广播站，西面是雨庭。");
        lab = place("计算机实验室", "地板有拖动电池的痕迹，向南延伸到一扇铁门。钥匙在东边办公室。 (computing lab)");
        office = place("行政办公室", "抽屉里贴着标签：配电室备用钥匙。");
        garden = place("雨庭", "雨水不断灌进电缆井，石阶上的水线还在升高。");
        library = place("图书馆", "小满守着借阅台。借阅卡背面写着：广播站的应急密码，是校园停电的那一刻。");
        tower = place("钟楼", "时针卡在 21 点和 22 点之间，分针指向第 17 格。");
        radio = place("广播站", "话筒上贴着四位数密码提示：HHMM。门禁需要先恢复供电。");
        workshop = place("维修间", "周放在清点物资。检修单上写着：备用电池已送往实验室。绝缘手套还在台面上滴水。");
        power = place("配电室", "切换面板上空着一个电池槽，供电范围标着广播站和正门。");
        archive = place("旧录音室", "隔音门后，红色的录音灯还亮着。");

        link(pub, "east", outside, "west");
        link(outside, "east", theater, "west");
        link(outside, "south", lab, "north");
        link(lab, "east", office, "west");
        link(theater, "north", tower, "south");
        link(theater, "east", library, "west");
        link(pub, "north", radio, "south");
        link(pub, "west", garden, "east");
        link(pub, "south", workshop, "north");
        link(workshop, "east", lab, "west");

        archive.addItem(new Item("tape", "值班录音，带到广播站播放", 1));
        outside.addItem(new Item("map", "Campus map", 1));
        outside.addItem(new Item("torch", "Pocket flashlight", 2));
        theater.addItem(new Item("book", "Lecture notes", 3));
        pub.addItem(new Item("mug", "Campus souvenir", 1));
        lab.addItem(new Item("battery", "Backup power supply", 12));
        office.addItem(new Item("key", "Brass key", 1));

        Room[] rooms = {workshop, lab, office};
        supply = rooms[random.nextInt(rooms.length)];
    }

    /** 周放确认南门解锁后才开放补给，每局一次。 */
    void unpack() {
        if (!unpacked && lab.getExit("south") != null) {
            supply.addItem(new Item("cookie", "Magic cookie", 1));
            unpacked = true;
        }
    }

    /** @return 饼干当前落地的房间，未投放或已拿走时为空 */
    String cookieRoom() {
        for (Room room : names.keySet()) {
            if (room.getItems().stream().anyMatch(i -> i.getName().equals("cookie"))) {
                return name(room);
            }
        }
        return "";
    }

    /**
     * 注册地点名称和现场描述。
     * @param name 地名
     * @param detail 玩家能看到的细节
     * @return 新房间
     */
    private Room place(String name, String detail) {
        Room room = new Room("at " + name + " · " + detail);
        names.put(room, name);
        return room;
    }

    /**
     * 建立双向通道。
     * @param from 起点
     * @param direction 去程方向
     * @param to 终点
     * @param reverse 回程方向
     */
    private void link(Room from, String direction, Room to, String reverse) {
        from.setExit(direction, to);
        to.setExit(reverse, from);
    }

    /** 打开实验室南门。 */
    void openPower() {
        link(lab, "south", power, "north");
    }

    /** 打开广播站西侧的暗门。 */
    void openArchive() {
        link(radio, "west", archive, "east");
    }

    /**
     * 查询地图名称。
     * @param room 校园中的地点
     * @return 对应名称
     */
    String name(Room room) {
        return names.get(room);
    }
}
