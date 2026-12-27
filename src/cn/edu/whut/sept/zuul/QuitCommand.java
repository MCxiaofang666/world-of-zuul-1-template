package cn.edu.whut.sept.zuul;

/**
 * quit 命令：退出游戏.
 * 若用户在 quit 后还输入了其他参数，则提示并取消退出.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class QuitCommand extends Command
{
    /**
     * 创建 quit 命令对象.
     * @param secondWord quit 命令的参数（本命令不使用该参数）.
     */
    public QuitCommand(String secondWord)
    {
        super("quit", secondWord);
    }

    /**
     * 执行退出逻辑.
     * @param game 当前游戏实例.
     * @return 需要退出游戏时返回 true；若带有额外参数则提示并返回 false.
     */
    @Override
    public boolean execute(Game game)
    {
        if (hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
