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
 * EatCommand 命令的单元测试.
 * 验证吃掉 magic cookie 后负重上限提升 5.0 kg，以及各种不能吃的情况.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
class EatCommandTest
{
    /** 测试使用的游戏实例. */
    private Game game;

    /** 游戏中的玩家对象. */
    private Player player;

    /** 测试前的标准输出流，用于在捕获输出后恢复. */
    private PrintStream originalOut;

    /** 测试用的 magic cookie. */
    private Item cookie;

    /**
     * 每个测试方法执行前创建新的游戏实例并保存原始输出流.
     */
    @BeforeEach
    void setUp()
    {
        game = new Game();
        player = game.getPlayer();
        originalOut = System.out;
        cookie = new Item("cookie", "a magic cookie", 0.1);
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
     * 背包中有 cookie 时执行 eat cookie，负重上限应增加 5.0 kg 且 cookie 从背包消失.
     */
    @Test
    void testEatCookieIncreasesMaxWeight()
    {
        player.takeItem(cookie);

        String text = run(new EatCommand("cookie"));

        assertTrue(text.contains("You ate the magic cookie!"));
        assertEquals(Player.DEFAULT_MAX_WEIGHT + EatCommand.COOKIE_BONUS,
                player.getMaxWeight(), 0.0001);
        assertFalse(player.hasItem("cookie"));
        assertEquals(0.0, player.getTotalWeight(), 0.0001);
    }

    /**
     * cookie 只能吃一次，第二次执行应提示背包里没有 magic cookie.
     */
    @Test
    void testEatCookieTwiceOnlyWorksOnce()
    {
        player.takeItem(cookie);
        run(new EatCommand("cookie"));

        String text = run(new EatCommand("cookie"));

        assertTrue(text.contains("You are not carrying a magic cookie."));
        assertEquals(15.0, player.getMaxWeight(), 0.0001);
    }

    /**
     * 背包里没有 cookie 时执行 eat cookie 不应改变负重上限.
     */
    @Test
    void testEatCookieWhenNotCarrying()
    {
        String text = run(new EatCommand("cookie"));

        assertTrue(text.contains("You are not carrying a magic cookie."));
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight(), 0.0001);
    }

    /**
     * 不带参数执行 eat 应提示 Eat what?.
     */
    @Test
    void testEatWithoutArgument()
    {
        String text = run(new EatCommand(null));
        assertTrue(text.contains("Eat what?"));
    }

    /**
     * 尝试吃非 cookie 物品应提示不能吃，且该物品仍留在背包中.
     */
    @Test
    void testEatNonCookieItem()
    {
        player.takeItem(new Item("laptop", "a student laptop", 2.0));

        String text = run(new EatCommand("laptop"));

        assertTrue(text.contains("You cannot eat laptop."));
        assertTrue(player.hasItem("laptop"));
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight(), 0.0001);
    }

    /**
     * 吃掉 cookie 后，原本因超重不能携带的物品应变为可以携带.
     */
    @Test
    void testEatCookieThenCanCarryHeavyItem()
    {
        player.takeItem(new Item("server", "an old server", 8.0));
        player.takeItem(new Item("umbrella", "a black umbrella", 1.5));
        player.takeItem(cookie);
        Item laptop = new Item("laptop", "a student laptop", 2.0);

        assertFalse(player.canCarry(laptop));
        run(new EatCommand("cookie"));
        assertTrue(player.canCarry(laptop));
    }
}
