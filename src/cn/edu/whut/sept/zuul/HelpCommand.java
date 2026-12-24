package cn.edu.whut.sept.zuul;

/**
 * help 命令：在终端打印游戏帮助信息及所有可用命令字.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class HelpCommand extends Command
{
    /**
     * 创建 help 命令对象.
     * @param secondWord help 命令的参数（本命令不使用该参数）.
     */
    public HelpCommand(String secondWord)
    {
        super("help", secondWord);
    }

    /**
     * 打印游戏帮助信息和当前所有合法命令字.
     * @param game 当前游戏实例.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        game.getParser().showCommands();
        return false;
    }
}
