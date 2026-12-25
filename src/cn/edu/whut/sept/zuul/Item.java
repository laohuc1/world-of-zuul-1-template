package cn.edu.whut.sept.zuul;

import java.util.Objects;

/** 不可变的物品。名称是玩家输入的单词，重量以游戏中的负重单位计。 */
public final class Item {
    /** 命令中使用的名称。 */
    private final String name;
    /** 查看时显示的用途说明。 */
    private final String description;
    /** 占用的负重。 */
    private final int weight;

    /**
     * 创建一件物品，保留 all 作为批量丢弃的参数。
     * @param name 单词形式的物品名
     * @param description 物品描述
     * @param weight 正整数重量
     * @throws IllegalArgumentException 名称不合法或重量非正时抛出
     */
    public Item(String name, String description, int weight) {
        if (!name.matches("[a-z]+") || name.equals("all") || weight <= 0) {
            throw new IllegalArgumentException("Invalid item name or weight");
        }
        this.name = name;
        this.description = Objects.requireNonNull(description);
        this.weight = weight;
    }

    /** @return 物品名 */
    public String getName() {
        return name;
    }

    /** @return 物品描述 */
    public String getDescription() {
        return description;
    }

    /** @return 物品重量 */
    public int getWeight() {
        return weight;
    }

    /** @return 显示在房间和背包中的物品信息 */
    @Override
    public String toString() {
        return name + " (" + weight + ") - " + description;
    }
}
