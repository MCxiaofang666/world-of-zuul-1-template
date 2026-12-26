package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Player 玩家类的单元测试.
 * 验证玩家初始状态、背包物品管理、负重上限判断、吃掉 cookie 后上限提升以及历史路径栈.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
class PlayerTest
{
    /** 被测的玩家对象. */
    private Player player;

    /** 玩家初始所在的房间. */
    private Room room;

    /** 测试用物品：雨伞 1.5 kg. */
    private Item umbrella;

    /** 测试用物品：笔记本电脑 2.0 kg. */
    private Item laptop;

    /** 测试用物品：旧服务器 8.0 kg. */
    private Item server;

    /**
     * 每个测试方法执行前创建新的玩家和三件测试物品.
     */
    @BeforeEach
    void setUp()
    {
        room = new Room("outside the main entrance of the university");
        player = new Player("Player", room);
        umbrella = new Item("umbrella", "a black umbrella", 1.5);
        laptop = new Item("laptop", "a student laptop", 2.0);
        server = new Item("server", "an old server", 8.0);
    }

    /**
     * 新建玩家的姓名、所在房间、背包、总重、负重上限和历史栈应为默认状态.
     */
    @Test
    void testNewPlayerDefaults()
    {
        assertEquals("Player", player.getName());
        assertSame(room, player.getCurrentRoom());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0.0, player.getTotalWeight(), 0.0001);
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight(), 0.0001);
        assertFalse(player.hasHistory());
    }

    /**
     * setCurrentRoom 应能更新玩家所在房间.
     */
    @Test
    void testSetCurrentRoom()
    {
        Room lab = new Room("in a computing lab");
        player.setCurrentRoom(lab);
        assertSame(lab, player.getCurrentRoom());
    }

    /**
     * 背包总重和 canCarry 判断应随拾取物品正确变化.
     */
    @Test
    void testCanCarryAndTakeItem()
    {
        assertTrue(player.canCarry(server));
        player.takeItem(server);
        assertEquals(8.0, player.getTotalWeight(), 0.0001);
        assertTrue(player.hasItem("server"));

        assertTrue(player.canCarry(umbrella));
        player.takeItem(umbrella);
        assertEquals(9.5, player.getTotalWeight(), 0.0001);

        // 9.5 + 8.0 = 17.5 > 10.0，不能再携带
        assertFalse(player.canCarry(server));
    }

    /**
     * 背包总重恰好等于负重上限时仍允许携带，超过则不允许.
     */
    @Test
    void testCanCarryBoundaryExactlyMaxWeight()
    {
        player.takeItem(new Item("a", "first", 4.0));
        player.takeItem(new Item("b", "second", 4.0));
        Item last = new Item("c", "third", 2.0);

        assertTrue(player.canCarry(last));
        player.takeItem(last);
        assertEquals(10.0, player.getTotalWeight(), 0.0001);
        assertFalse(player.canCarry(new Item("d", "tiny", 0.1)));
    }

    /**
     * dropItem 应返回被取出的物品并从背包移除.
     */
    @Test
    void testDropItemByName()
    {
        player.takeItem(umbrella);
        player.takeItem(laptop);

        Item dropped = player.dropItem("umbrella");

        assertSame(umbrella, dropped);
        assertFalse(player.hasItem("umbrella"));
        assertTrue(player.hasItem("laptop"));
        assertEquals(2.0, player.getTotalWeight(), 0.0001);
    }

    /**
     * 背包中没有指定物品时 dropItem 应返回 null，且不影响其他物品.
     */
    @Test
    void testDropMissingItemReturnsNull()
    {
        player.takeItem(umbrella);
        assertNull(player.dropItem("laptop"));
        assertEquals(1, player.getInventory().size());
    }

    /**
     * dropAllItems 应取出所有物品并清空背包.
     */
    @Test
    void testDropAllItems()
    {
        player.takeItem(umbrella);
        player.takeItem(laptop);

        List<Item> all = player.dropAllItems();

        assertEquals(2, all.size());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0.0, player.getTotalWeight(), 0.0001);
        assertTrue(player.dropAllItems().isEmpty());
    }

    /**
     * 增加负重上限后，原先超重的物品应变为可以携带.
     */
    @Test
    void testIncreaseMaxWeightAllowsHeavierLoad()
    {
        player.takeItem(server);
        player.takeItem(umbrella);
        assertFalse(player.canCarry(laptop));

        player.increaseMaxWeight(EatCommand.COOKIE_BONUS);

        assertEquals(15.0, player.getMaxWeight(), 0.0001);
        assertTrue(player.canCarry(laptop));
    }

    /**
     * 历史路径栈应按后进先出的顺序记录和弹出房间.
     */
    @Test
    void testHistoryStack()
    {
        Room lab = new Room("in a computing lab");

        player.pushHistory(room);
        player.pushHistory(lab);
        assertTrue(player.hasHistory());

        assertSame(lab, player.popHistory());
        assertSame(room, player.popHistory());
        assertFalse(player.hasHistory());
        assertNull(player.popHistory());
    }
}
