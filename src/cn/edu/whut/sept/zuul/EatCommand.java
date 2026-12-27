package cn.edu.whut.sept.zuul;

/**
 * eat 命令：吃掉背包中的 magic cookie，提升玩家的负重上限.
 * 目前只有 magic cookie 可以食用；吃掉后背包中不再有该物品，
 * 玩家的负重上限增加 5.0 kg，并提示新的负重上限.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class EatCommand extends Command
{
    /** 吃掉 magic cookie 后增加的负重上限（kg）. */
    public static final double COOKIE_BONUS = 5.0;

    /**
     * 创建 eat 命令对象.
     * @param secondWord 要吃的物品名称，可能为 null.
     */
    public EatCommand(String secondWord)
    {
        super("eat", secondWord);
    }

    /**
     * 尝试吃掉背包中的 magic cookie.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        Player player = game.getPlayer();
        String itemName = getSecondWord();

        if (itemName == null) {
            System.out.println("Eat what?");
            return false;
        }

        if (!itemName.equals("cookie")) {
            System.out.println("You cannot eat " + itemName + ".");
            return false;
        }

        if (!player.hasItem("cookie")) {
            System.out.println("You are not carrying a magic cookie.");
            return false;
        }

        player.dropItem("cookie");
        player.increaseMaxWeight(COOKIE_BONUS);
        System.out.println("You ate the magic cookie! Your max weight is now "
                + player.getMaxWeight() + " kg.");
        return false;
    }
}
