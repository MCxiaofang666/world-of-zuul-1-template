package cn.edu.whut.sept.zuul;

/**
 * go 命令：向当前房间的指定方向出口移动.
 * 若该方向没有出口则打印错误提示；移动成功前把原房间压入历史路径栈，
 * 移动成功后打印新房间的描述.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class GoCommand extends Command
{
    /**
     * 创建 go 命令对象.
     * @param secondWord 要前往的方向，如 "east"；未提供时为 null.
     */
    public GoCommand(String secondWord)
    {
        super("go", secondWord);
    }

    /**
     * 执行移动逻辑.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            // 没有给出方向，无法移动
            System.out.println("Go where?");
            return false;
        }

        String direction = getSecondWord();

        // 尝试离开当前房间
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            // 记录移动前所在的房间，供 back 命令回退使用
            game.getPlayer().pushHistory(game.getCurrentRoom());
            game.setCurrentRoom(nextRoom);
            System.out.println(game.getCurrentRoom().getLongDescription());
        }
        return false;
    }
}
