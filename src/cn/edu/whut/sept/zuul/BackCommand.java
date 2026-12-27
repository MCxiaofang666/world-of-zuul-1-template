package cn.edu.whut.sept.zuul;

/**
 * back 命令：让玩家逐层回退到走过的房间.
 * 每执行一次 back，玩家回到上一步所在的房间并打印该房间的描述；
 * 若历史路径栈为空，说明已经退无可退，则给出提示.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class BackCommand extends Command
{
    /**
     * 创建 back 命令对象.
     * @param secondWord back 命令的参数（本命令不使用该参数）.
     */
    public BackCommand(String secondWord)
    {
        super("back", secondWord);
    }

    /**
     * 从历史路径栈中弹出上一步所在的房间，回到该房间并打印其描述.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        Player player = game.getPlayer();

        if (!player.hasHistory()) {
            System.out.println("You are already at the start. There is no way back.");
            return false;
        }

        Room previousRoom = player.popHistory();
        player.setCurrentRoom(previousRoom);
        System.out.println(player.getCurrentRoom().getLongDescription());
        return false;
    }
}
