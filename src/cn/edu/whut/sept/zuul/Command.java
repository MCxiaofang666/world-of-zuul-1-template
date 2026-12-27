package cn.edu.whut.sept.zuul;

/**
 * 抽象命令类，表示玩家输入的一条游戏指令。
 * 一条指令由命令字（第一个单词）和可选的参数（第二个单词）组成，
 * 例如 "go east" 中命令字为 "go"，参数为 "east"。
 * 每种具体命令通过继承本类并实现 execute() 方法来完成各自的处理逻辑。
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public abstract class Command
{
    /** 命令字，如 go、help、quit；若输入无法识别则为 null. */
    private String commandWord;

    /** 命令的第二个单词，作为命令参数，如 go 的方向；没有参数时为 null. */
    private String secondWord;

    /**
     * 创建一个指令对象.
     * @param firstWord 命令字，无法识别时为 null.
     * @param secondWord 命令参数，没有时为 null.
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令字.
     * @return 命令字，若指令无法识别则返回 null.
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个单词（参数）.
     * @return 第二参数，不存在时返回 null.
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该指令是否无法被识别.
     * @return 命令字为 null 时返回 true，否则返回 false.
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断该指令是否带有第二参数.
     * @return 第二参数不为 null 时返回 true，否则返回 false.
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }

    /**
     * 执行该命令所对应的游戏逻辑.
     * @param game 当前游戏实例，命令通过它访问房间、解析器等游戏状态.
     * @return 若该命令要求结束游戏则返回 true，否则返回 false.
     */
    public abstract boolean execute(Game game);
}
