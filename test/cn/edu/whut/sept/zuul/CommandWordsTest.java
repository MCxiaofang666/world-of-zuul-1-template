package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CommandWords 命令工厂的单元测试.
 * 验证命令字注册判断、命令对象创建、第二参数传递以及帮助信息输出.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
class CommandWordsTest
{
    /** 被测的命令工厂对象. */
    private CommandWords commandWords;

    /** 测试前的标准输出流，用于在捕获输出后恢复. */
    private PrintStream originalOut;

    /**
     * 每个测试方法执行前创建新的命令工厂并保存原始输出流.
     */
    @BeforeEach
    void setUp()
    {
        commandWords = new CommandWords();
        originalOut = System.out;
    }

    /**
     * 每个测试方法执行后恢复标准输出流，避免影响其他测试.
     */
    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    /**
     * 所有已注册的命令字都应被 isCommand 识别为合法命令.
     */
    @Test
    void testIsCommandRecognizesAllRegisteredWords()
    {
        String[] words = {"go", "quit", "help", "look", "take", "drop", "items", "eat", "back"};
        for (String word : words) {
            assertTrue(commandWords.isCommand(word), word + " 应该是合法命令字");
        }
    }

    /**
     * 未注册的单词、空串和 null 都不应被识别为合法命令.
     */
    @Test
    void testIsCommandRejectsUnknownWords()
    {
        assertFalse(commandWords.isCommand("dance"));
        assertFalse(commandWords.isCommand(""));
        assertFalse(commandWords.isCommand(null));
    }

    /**
     * getCommand 应根据命令字创建对应类型的命令对象.
     */
    @Test
    void testGetCommandCreatesMatchingCommandType()
    {
        assertTrue(commandWords.getCommand("go", "east") instanceof GoCommand);
        assertTrue(commandWords.getCommand("quit", null) instanceof QuitCommand);
        assertTrue(commandWords.getCommand("help", null) instanceof HelpCommand);
        assertTrue(commandWords.getCommand("look", null) instanceof LookCommand);
        assertTrue(commandWords.getCommand("take", "umbrella") instanceof TakeCommand);
        assertTrue(commandWords.getCommand("drop", "all") instanceof DropCommand);
        assertTrue(commandWords.getCommand("items", null) instanceof ItemsCommand);
        assertTrue(commandWords.getCommand("eat", "cookie") instanceof EatCommand);
        assertTrue(commandWords.getCommand("back", null) instanceof BackCommand);
    }

    /**
     * 创建出的命令对象应保存命令字与第二个单词.
     */
    @Test
    void testGetCommandPassesWordAndSecondWord()
    {
        Command command = commandWords.getCommand("take", "umbrella");
        assertNotNull(command);
        assertTrue(command.getCommandWord().equals("take"));
        assertTrue(command.getSecondWord().equals("umbrella"));
        assertTrue(command.hasSecondWord());
    }

    /**
     * 未注册的命令字应创建 UnknownCommand 对象.
     */
    @Test
    void testGetCommandReturnsUnknownCommandForUnknownWord()
    {
        Command command = commandWords.getCommand("dance", null);
        assertTrue(command instanceof UnknownCommand);
        assertTrue(command.isUnknown());
    }

    /**
     * 命令字为 null 时也应返回 UnknownCommand，而不是抛出异常.
     */
    @Test
    void testGetCommandReturnsUnknownCommandForNullWord()
    {
        Command command = commandWords.getCommand(null, null);
        assertTrue(command instanceof UnknownCommand);
    }

    /**
     * showAll 应打印出全部已注册的命令字.
     */
    @Test
    void testShowAllPrintsEveryCommandWord()
    {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        commandWords.showAll();

        String output = buffer.toString();
        String[] words = {"go", "quit", "help", "look", "take", "drop", "items", "eat", "back"};
        for (String word : words) {
            assertTrue(output.contains(word), "showAll 的输出应包含 " + word);
        }
    }
}
