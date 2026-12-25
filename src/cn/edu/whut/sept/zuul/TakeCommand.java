package cn.edu.whut.sept.zuul;

/**
 * take 命令：从当前房间拾取指定物品放入背包.
 * 若未给出物品名、房间中没有该物品，或拾取后背包总重将超过负重上限，
 * 则拒绝拾取并给出提示；否则把物品从房间移除并放入玩家背包.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class TakeCommand extends Command
{
    /**
     * 创建 take 命令对象.
     * @param secondWord 要拾取的物品名称，可能为 null.
     */
    public TakeCommand(String secondWord)
    {
        super("take", secondWord);
    }

    /**
     * 尝试拾取当前房间中的指定物品.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();
        String itemName = getSecondWord();

        if (itemName == null) {
            System.out.println("Take what?");
            return false;
        }

        Item item = findItem(room, itemName);
        if (item == null) {
            System.out.println("There is no " + itemName + " here.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println("You cannot carry " + itemName + ". It is too heavy for you.");
            System.out.println("Current weight: " + player.getTotalWeight()
                    + " kg, max weight: " + player.getMaxWeight() + " kg");
            return false;
        }

        room.removeItem(itemName);
        player.takeItem(item);
        System.out.println("You took " + item + ".");
        return false;
    }

    /**
     * 在当前房间中按名称查找物品.
     * @param room 当前房间.
     * @param name 物品名称.
     * @return 找到的物品；若房间中没有该物品则返回 null.
     */
    private Item findItem(Room room, String name)
    {
        for (Item item : room.getItems()) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }
}
