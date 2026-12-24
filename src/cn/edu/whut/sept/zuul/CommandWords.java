package cn.edu.whut.sept.zuul;

/**
 * 该类维护游戏中所有合法的命令字.
 * 解析器通过 isCommand() 判断用户输入的第一个单词是否为本游戏支持的命令，
 * 帮助命令通过 showAll() 向玩家展示全部可用命令.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class CommandWords
{
	/** 游戏支持的所有命令字. */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令字管理器.
     * 当前命令字为静态常量，构造方法无需做额外初始化.
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为合法的命令字.
     * @param aString 待判断的字符串，可能为 null.
     * @return 是合法命令字时返回 true，否则返回 false.
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在终端打印所有合法的命令字，每个命令后跟两个空格.
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
