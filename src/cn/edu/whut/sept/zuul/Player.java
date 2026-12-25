package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** 保存一名玩家的位置、来路和背包。各局游戏独立维护这些状态。 */
public final class Player {
    /** 玩家姓名。 */
    private final String name;
    /** 当前房间。 */
    private Room room;
    /** 栈顶是最近一次成功移动前所在的房间。 */
    private final Deque<Room> history = new ArrayDeque<>();
    /** 已携带的物品。 */
    private final List<Item> bag = new ArrayList<>();
    /** 当前负重上限。 */
    private int capacity = 10;

    /**
     * 创建一名背包为空的玩家。
     * @param name 玩家姓名
     * @param start 出生地点
     */
    public Player(String name, Room start) {
        this.name = Objects.requireNonNull(name);
        room = Objects.requireNonNull(start);
    }

    /** @return 玩家姓名 */
    public String getName() {
        return name;
    }

    /** @return 当前位置 */
    public Room getRoom() {
        return room;
    }

    /** @return 背包的只读视图 */
    public List<Item> getItems() {
        return Collections.unmodifiableList(bag);
    }

    /** @return 负重上限 */
    public int getCapacity() {
        return capacity;
    }

    /** @return 当前物品总重量 */
    public int getWeight() {
        return bag.stream().mapToInt(Item::getWeight).sum();
    }

    /**
     * 尝试移动，只记录真实走过的路线。
     * @param direction 出口方向
     * @return 是否到达下一房间
     */
    boolean move(String direction) {
        Room next = room.getExit(direction);
        if (next == null) {
            return false;
        }
        history.push(room);
        room = next;
        return true;
    }

    /** @return 能沿来路退一步时返回 true，历史为空时保持原位 */
    boolean back() {
        if (history.isEmpty()) {
            return false;
        }
        room = history.pop();
        return true;
    }

    /**
     * 先检查负重再转移物品，同名时只取第一件。
     * @param name 物品名
     * @return 拾取结果
     */
    String take(String name) {
        Item item = room.getItems().stream().filter(i -> i.getName().equals(name))
                .findFirst().orElse(null);
        if (item == null) {
            return "No such item here.";
        }
        if (item.getWeight() > capacity - getWeight()) {
            return "Too heavy! Check items or eat a cookie.";
        }
        room.removeItem(item);
        bag.add(item);
        return "cookie".equals(name) ? "Taken: cookie. Eat it for +5 capacity." : "Taken: " + name;
    }

    /**
     * 在背包中查找同名物品。
     * @param name 物品名
     * @return 第一件匹配的物品，找不到则返回 null
     */
    private Item find(String name) {
        return bag.stream().filter(i -> i.getName().equals(name)).findFirst().orElse(null);
    }

    /**
     * 将一件或全部物品放到当前房间。
     * @param name 物品名或 all
     * @return 操作提示
     */
    String drop(String name) {
        if (bag.isEmpty()) {
            return "Your bag is empty.";
        }
        if ("all".equals(name)) {
            bag.forEach(room::addItem);
            bag.clear();
            return "Dropped all items.";
        }
        Item item = find(name);
        if (item == null) {
            return "Not in your bag.";
        }
        bag.remove(item);
        room.addItem(item);
        return "Dropped: " + name;
    }

    /**
     * 消耗一块魔法饼干，增加五点负重上限。
     * @param name 要吃的物品名
     * @return 负重变化或失败原因
     */
    String eat(String name) {
        if (!"cookie".equals(name)) {
            return "Only a cookie is edible.";
        }
        Item cookie = find(name);
        if (cookie == null) {
            return "Take a cookie first.";
        }
        bag.remove(cookie);
        capacity += 5;
        return "Magic cookie! Capacity: " + capacity;
    }

    /**
     * 移除被机关消耗的物品，释放背包重量。
     * @param name 物品名
     * @return 成功移除时为真
     */
    boolean consume(String name) {
        return bag.remove(find(name));
    }
}
