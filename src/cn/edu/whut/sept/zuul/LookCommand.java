package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * look 命令：查看当前所在房间的信息.
 * 输出现有房间的完整描述（含出口方向），以及房间内所有物品的清单和总重量.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class LookCommand extends Command
{
    /**
     * 创建 look 命令对象.
     * @param secondWord look 命令的参数（本命令不使用该参数）.
     */
    public LookCommand(String secondWord)
    {
        super("look", secondWord);
    }

    /**
     * 打印当前房间描述、出口以及房间内物品列表和总重量.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        Room currentRoom = game.getCurrentRoom();
        System.out.println(currentRoom.getLongDescription());

        List<Item> items = currentRoom.getItems();
        if (items.isEmpty()) {
            System.out.println("There are no items here.");
        } else {
            System.out.println("Items in this room:");
            for (Item item : items) {
                System.out.println("  " + item);
            }
            System.out.println("Total weight: " + currentRoom.getTotalWeight() + " kg");
        }
        return false;
    }
}
