package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * drop 命令：把背包中的物品放到当前房间.
 * 支持 drop 物品名 丢弃指定物品，以及 drop all 丢弃背包中的全部物品.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class DropCommand extends Command
{
    /**
     * 创建 drop 命令对象.
     * @param secondWord 要丢弃的物品名称，或 all 表示全部，可能为 null.
     */
    public DropCommand(String secondWord)
    {
        super("drop", secondWord);
    }

    /**
     * 按名称丢弃一件物品，或丢弃背包中的全部物品.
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
            System.out.println("Drop what? (You can also type 'drop all')");
            return false;
        }

        if (itemName.equals("all")) {
            List<Item> all = player.dropAllItems();
            if (all.isEmpty()) {
                System.out.println("You are not carrying anything.");
                return false;
            }
            for (Item item : all) {
                room.addItem(item);
                System.out.println("You dropped " + item + ".");
            }
            return false;
        }

        Item item = player.dropItem(itemName);
        if (item == null) {
            System.out.println("You are not carrying " + itemName + ".");
            return false;
        }
        room.addItem(item);
        System.out.println("You dropped " + item + ".");
        return false;
    }
}
