package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类负责从终端读取玩家输入，并将其解析为命令对象.
 * 输入行最多取前两个单词：第一个作为命令字，第二个作为参数；
 * 若第一个单词不是合法命令字，则生成一条无法识别的命令.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Parser
{
	/** 命令字集合，用于校验输入的单词是否为合法命令. */
    private CommandWords commands;
    /** 从标准输入读取用户输入行的扫描器. */
    private Scanner reader;

    /**
     * 创建解析器，初始化命令字集合和标准输入扫描器.
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从终端读取一行输入并解析成命令对象.
     * 先打印提示符 "> "，再将输入行按空白切分为单词，
     * 取第一个单词作为命令字、第二个单词作为参数（多余单词忽略）.
     * 若第一个单词不是合法命令字，则命令字置为 null.
     * @return 解析得到的命令对象；无法识别时 isUnknown() 返回 true.
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

     // 将输入行按空白分词，只取前两个单词
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

     // 校验命令字合法性，非法时将命令字置空
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 打印所有合法的命令字，供 help 命令展示.
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
