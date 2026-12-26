package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 游戏移动流程的单元测试.
 * 验证 go 命令的移动、back 命令的逐层回退，以及移动失败不会记录历史路径.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
class GameFlowTest
{
    /** 测试使用的游戏实例. */
    private Game game;

    /** 测试前的标准输出流，用于在捕获输出后恢复. */
    private PrintStream originalOut;

    /**
     * 每个测试方法执行前创建新的游戏实例并保存原始输出流.
     */
    @BeforeEach
    void setUp()
    {
        game = new Game();
        originalOut = System.out;
    }

    /**
     * 每个测试方法执行后恢复标准输出流.
     */
    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    /**
     * 执行指定命令并返回其打印内容.
     * @param command 待执行的命令.
     * @return 命令执行期间打印到标准输出的文本.
     */
    private String run(Command command)
    {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        command.execute(game);
        System.setOut(originalOut);
        return buffer.toString();
    }

    /**
     * 游戏开始时玩家应在 outside，且历史路径为空.
     */
    @Test
    void testGameStartsOutsideWithNoHistory()
    {
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertFalse(game.getPlayer().hasHistory());
    }

    /**
     * 走一步后 back 应回到起点，并且历史路径清空.
     */
    @Test
    void testGoThenBackReturnsToStart()
    {
        run(new GoCommand("south"));
        assertEquals("in a computing lab", game.getCurrentRoom().getShortDescription());
        assertTrue(game.getPlayer().hasHistory());

        String text = run(new BackCommand(null));

        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertTrue(text.contains("outside the main entrance of the university"));
        assertFalse(game.getPlayer().hasHistory());
    }

    /**
     * 连续走两步后，应能通过两次 back 逐层回退到起点，再 back 时给出提示.
     */
    @Test
    void testBackWalksStepByStep()
    {
        run(new GoCommand("south"));   // outside -> lab
        run(new GoCommand("east"));    // lab -> office
        assertEquals("in the computing admin office",
                game.getCurrentRoom().getShortDescription());

        run(new BackCommand(null));
        assertEquals("in a computing lab", game.getCurrentRoom().getShortDescription());

        run(new BackCommand(null));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());

        String text = run(new BackCommand(null));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertTrue(text.contains("There is no way back"));
    }

    /**
     * 朝没有出口的方向移动应提示没有门，且不记录历史路径.
     */
    @Test
    void testInvalidGoDoesNotRecordHistory()
    {
        String text = run(new GoCommand("north"));

        assertTrue(text.contains("There is no door!"));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertFalse(game.getPlayer().hasHistory());
    }

    /**
     * go 命令不带方向时应提示 Go where?，且不记录历史路径.
     */
    @Test
    void testGoWithoutDirection()
    {
        String text = run(new GoCommand(null));

        assertTrue(text.contains("Go where?"));
        assertFalse(game.getPlayer().hasHistory());
    }

    /**
     * 来回走过同一房间后再 back，应按实际移动顺序逐层回退.
     */
    @Test
    void testBackAfterWalkingBackAndForth()
    {
        run(new GoCommand("east"));    // outside -> theater
        run(new GoCommand("west"));    // theater -> outside
        run(new GoCommand("south"));   // outside -> lab
        assertEquals("in a computing lab", game.getCurrentRoom().getShortDescription());

        run(new BackCommand(null));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        run(new BackCommand(null));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        run(new BackCommand(null));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertFalse(game.getPlayer().hasHistory());
    }
}
