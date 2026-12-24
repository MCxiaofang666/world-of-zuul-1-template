package cn.edu.whut.sept.zuul;

/**
 * 该类表示玩家输入的一条游戏指令。
 * 一条指令由命令字（第一个单词）和可选的第二参数（第二个单词）组成，
 * 例如 "go east" 中命令字为 "go"，第二参数为 "east"。
 * 当输入的单词不在合法命令列表中时，命令字为 null，可通过 isUnknown() 判断。
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Command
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
}
