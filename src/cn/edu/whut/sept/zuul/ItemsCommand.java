package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * items 命令：查看当前房间中的物品和玩家背包中的物品.
 * 分别列出两处的物品清单与总重量，并显示玩家当前的负重上限.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class ItemsCommand extends Command
{
    /**
     * 创建 items 命令对象.
     * @param secondWord items 命令的参数（本命令不使用该参数）.
     */
    public ItemsCommand(String secondWord)
    {
        super("items", secondWord);
    }

    /**
     * 打印房间物品清单、房间物品总重、背包物品清单、背包总重与负重上限.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();

        System.out.println("Items in this room:");
        List<Item> roomItems = room.getItems();
        if (roomItems.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (Item item : roomItems) {
                System.out.println("  " + item);
            }
        }
        System.out.println("Room total weight: " + room.getTotalWeight() + " kg");
        System.out.println();

        System.out.println("Items you are carrying:");
        List<Item> inventory = player.getInventory();
        if (inventory.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (Item item : inventory) {
                System.out.println("  " + item);
            }
        }
        System.out.println("Inventory total weight: " + player.getTotalWeight() + " kg");
        System.out.println("Max weight: " + player.getMaxWeight() + " kg");
        return false;
    }
}
