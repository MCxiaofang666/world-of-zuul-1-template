package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 命令字工厂：维护合法命令字与对应命令对象构造器之间的映射。
 * 解析器把用户输入的命令字和参数交给本类，由本类创建对应的命令对象；
 * 新增命令时只需编写命令子类，并在此处注册一行映射即可，无需修改分发逻辑.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class CommandWords
{
    /** 命令字到命令对象构造器的映射，使用 LinkedHashMap 保持命令展示顺序. */
    private final Map<String, Function<String, Command>> factory = new LinkedHashMap<>();

    /**
     * 创建命令工厂并注册所有合法命令字.
     */
    public CommandWords()
    {
        factory.put("go", GoCommand::new);
        factory.put("quit", QuitCommand::new);
        factory.put("help", HelpCommand::new);
        factory.put("look", LookCommand::new);
        factory.put("take", TakeCommand::new);
        factory.put("drop", DropCommand::new);
        factory.put("items", ItemsCommand::new);
        factory.put("eat", EatCommand::new);
        factory.put("back", BackCommand::new);
    }

    /**
     * 根据命令字创建对应的命令对象.
     * @param word 命令字，可能为 null 或未注册的单词.
     * @param secondWord 命令参数，可能为 null.
     * @return 对应命令对象；若命令字未注册，则返回 UnknownCommand 对象.
     */
    public Command getCommand(String word, String secondWord)
    {
        Function<String, Command> creator = factory.get(word);
        if (creator == null) {
            return new UnknownCommand(secondWord);
        }
        return creator.apply(secondWord);
    }

    /**
     * 判断给定字符串是否为已注册的合法命令字.
     * @param aString 待判断的字符串，可能为 null.
     * @return 是合法命令字时返回 true，否则返回 false.
     */
    public boolean isCommand(String aString)
    {
        return factory.containsKey(aString);
    }

    /**
     * 在终端打印所有合法的命令字，每个命令后跟两个空格.
     */
    public void showAll()
    {
        for (String command : factory.keySet()) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
