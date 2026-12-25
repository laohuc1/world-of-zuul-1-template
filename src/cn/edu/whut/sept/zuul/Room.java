package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 表示地图上的一个地点，保存地点描述和按方向查找的出口。
 *
 * <p>每个出口都从当前房间指向另一个房间。若希望玩家能沿原路返回，
 * 还需在相邻房间中设置反向出口。</p>
 */
public class Room {
    /** 用于描述玩家所在位置的短语。 */
    private String description;

    /** 以方向为键、相邻房间为值的出口表。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个尚未连接任何出口的房间。
     *
     * @param description 地点描述，例如 {@code in a computing lab}
     */
    public Room(String description) {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置当前房间在指定方向上的单向出口。
     * 再次设置同一方向时，新的目标房间会替换旧的目标房间。
     *
     * @param direction 出口方向，例如 {@code north}
     * @param neighbor 沿该方向进入的房间
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 取得创建房间时给出的地点描述。
     *
     * @return 不包含出口信息的描述短语
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 生成玩家到达房间时看到的位置说明。
     *
     * @return 两行文本，第一行描述地点，第二行列出出口
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 从当前出口表中提取方向，出口的显示顺序不固定。
     *
     * @return 以 {@code Exits:} 开头的方向列表，没有出口时只返回该前缀
     */
    private String getExitString() {
        String exitList = "Exits:";
        Set<String> directions = exits.keySet();
        for (String direction : directions) {
            exitList += " " + direction;
        }
        return exitList;
    }

    /**
     * 查询沿指定方向可以到达的房间，查询本身不改变玩家位置。
     *
     * @param direction 玩家输入的方向，按原字符串匹配
     * @return 该方向对应的房间，没有对应房间时返回 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /** 按放入顺序保存物品，同名物品分别存放。 */
    private final List<Item> items = new ArrayList<>();

    /**
     * 在房间中放置一件物品。
     * @param item 要放入的物品
     */
    void addItem(Item item) {
        items.add(Objects.requireNonNull(item));
    }

    /**
     * 从房间移走已选中的物品。
     * @param item 被拾取的物品
     * @return 是否成功移除
     */
    boolean removeItem(Item item) {
        return items.remove(item);
    }

    /** @return 房间物品的只读视图 */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }
}
