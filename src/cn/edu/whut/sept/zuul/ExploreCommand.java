package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.function.BiFunction;
import java.util.Locale;

/** 每个枚举常量是一条探索命令，统一处理参数检查和终端输出。 */
enum ExploreCommand implements GameCommand {
    /** 查看房间和物品。 */
    LOOK(null, (p, arg) -> p.getRoom().getLongDescription()
            + "\nRoom items:" + describe(p.getRoom().getItems())),
    /** 分别列出房间与背包中的物品和重量。 */
    ITEMS(null, (p, arg) -> inventory(p)),
    /** 回到上一个地点。 */
    BACK(null, (p, arg) -> p.back() ? p.getRoom().getLongDescription() : "No earlier room."),
    /** 拾取物品。 */
    TAKE("item", Player::take),
    /** 放下物品。 */
    DROP("item|all", Player::drop),
    /** 食用饼干。 */
    EAT("cookie", Player::eat);

    /** 参数提示，空值表示无参数。 */
    private final String argument;
    /** 不直接读写终端的玩家操作。 */
    private final BiFunction<Player, String, String> action;

    /**
     * 绑定命令的用法和操作。
     * @param argument 参数提示
     * @param action 执行的操作
     */
    ExploreCommand(String argument, BiFunction<Player, String, String> action) {
        this.argument = argument;
        this.action = action;
    }

    /** @return 命令表中的小写名称 */
    String word() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** @return 帮助中显示的命令格式 */
    String usage() {
        return word() + (argument == null ? "" : " " + argument);
    }

    /**
     * 生成当前物品清单，地面的物品不计入玩家负重。
     * @param player 当前玩家
     * @return 房间总重量、玩家负重与两份清单
     */
    private static String inventory(Player player) {
        List<Item> floor = player.getRoom().getItems();
        int weight = floor.stream().mapToInt(Item::getWeight).sum();
        return "Room items:" + describe(floor) + "\nRoom weight: " + weight
                + "\n" + player.getName() + "'s bag:" + describe(player.getItems())
                + "\nWeight: " + player.getWeight() + "/" + player.getCapacity();
    }

    /**
     * 格式化物品列表。
     * @param items 房间或背包的物品
     * @return 每行一件物品的文本
     */
    private static String describe(List<Item> items) {
        if (items.isEmpty()) {
            return " (empty)";
        }
        StringBuilder text = new StringBuilder();
        for (Item item : items) {
            text.append("\n  ").append(item);
        }
        return text.toString();
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(Game game, Command command) {
        if (command.hasSecondWord() != (argument != null)) {
            System.out.println("Usage: " + usage());
        } else {
            System.out.println(action.apply(game.getPlayer(), command.getSecondWord()));
        }
        return false;
    }
}
