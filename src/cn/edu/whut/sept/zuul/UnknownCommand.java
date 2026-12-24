package cn.edu.whut.sept.zuul;

/**
 * 无法识别的命令：当用户输入的命令字不在合法命令列表中时使用.
 * 执行时只打印提示信息，不做任何其他操作.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class UnknownCommand extends Command
{
    /**
     * 创建无法识别的命令对象.
     * @param secondWord 用户输入中第二个单词，可能为 null.
     */
    public UnknownCommand(String secondWord)
    {
        super(null, secondWord);
    }

    /**
     * 打印无法识别命令的提示信息.
     * @param game 当前游戏实例（本命令不使用）.
     * @return 固定返回 false，不结束游戏.
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("I don't know what you mean...");
        return false;
    }
}
