package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Room 物品管理能力的单元测试.
 * 验证物品的添加、查找、移除以及总重量计算.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
class RoomItemTest
{
    /** 被测的房间对象. */
    private Room room;

    /** 测试用物品：雨伞 1.5 kg. */
    private Item umbrella;

    /** 测试用物品：笔记本电脑 2.0 kg. */
    private Item laptop;

    /**
     * 每个测试方法执行前创建新的房间和两件测试物品.
     */
    @BeforeEach
    void setUp()
    {
        room = new Room("in a computing lab");
        umbrella = new Item("umbrella", "a black umbrella", 1.5);
        laptop = new Item("laptop", "a student laptop", 2.0);
    }

    /**
     * 新建房间时物品列表应为空，总重量应为 0.
     */
    @Test
    void testNewRoomHasNoItems()
    {
        assertNotNull(room.getItems());
        assertTrue(room.getItems().isEmpty());
        assertEquals(0.0, room.getTotalWeight(), 0.0001);
    }

    /**
     * 放入物品后物品数量、hasItem 判断和列表内容应正确.
     */
    @Test
    void testAddItemAndHasItem()
    {
        room.addItem(umbrella);
        assertEquals(1, room.getItems().size());
        assertTrue(room.hasItem("umbrella"));
        assertFalse(room.hasItem("laptop"));
        assertSame(umbrella, room.getItems().get(0));
    }

    /**
     * removeItem 应返回被移除的物品并将其从房间中删除.
     */
    @Test
    void testRemoveItemReturnsAndDeletesItem()
    {
        room.addItem(umbrella);
        room.addItem(laptop);

        Item removed = room.removeItem("umbrella");

        assertSame(umbrella, removed);
        assertEquals(1, room.getItems().size());
        assertFalse(room.hasItem("umbrella"));
        assertTrue(room.hasItem("laptop"));
    }

    /**
     * 移除房间中不存在的物品时应返回 null，且不影响其他物品.
     */
    @Test
    void testRemoveMissingItemReturnsNull()
    {
        room.addItem(umbrella);
        assertNull(room.removeItem("laptop"));
        assertEquals(1, room.getItems().size());
    }

    /**
     * 房间总重量应为所有物品重量之和.
     */
    @Test
    void testTotalWeightSumsAllItems()
    {
        room.addItem(umbrella);
        room.addItem(laptop);
        assertEquals(3.5, room.getTotalWeight(), 0.0001);
    }

    /**
     * 移除物品后房间总重量应随之减少.
     */
    @Test
    void testTotalWeightUpdatesAfterRemoval()
    {
        room.addItem(umbrella);
        room.addItem(laptop);
        room.removeItem("laptop");
        assertEquals(1.5, room.getTotalWeight(), 0.0001);
    }
}
