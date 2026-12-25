package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/**
 * 该类表示游戏中的玩家.
 * 玩家对象保存姓名、当前所在房间、随身携带的物品列表以及负重上限；
 * 玩家可以携带任意数量的物品，但背包中物品的总重量不能超过负重上限.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Player
{
    /** 玩家默认的负重上限（kg）. */
    public static final double DEFAULT_MAX_WEIGHT = 10.0;

    /** 玩家姓名. */
    private String name;

    /** 玩家当前所在的房间. */
    private Room currentRoom;

    /** 玩家随身携带的物品列表. */
    private List<Item> inventory;

    /** 玩家可携带物品的总重量上限（kg）. */
    private double maxWeight;

    /**
     * 创建一名玩家.
     * @param name 玩家姓名.
     * @param currentRoom 玩家初始所在的房间.
     */
    public Player(String name, Room currentRoom)
    {
        this.name = name;
        this.currentRoom = currentRoom;
        this.inventory = new ArrayList<>();
        this.maxWeight = DEFAULT_MAX_WEIGHT;
    }

    /**
     * 获取玩家姓名.
     * @return 玩家姓名.
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在的房间.
     * @return 当前房间对象.
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在的房间.
     * @param room 要进入的房间.
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 获取玩家随身携带的所有物品.
     * @return 背包物品列表.
     */
    public List<Item> getInventory()
    {
        return inventory;
    }

    /**
     * 获取玩家当前的负重上限.
     * @return 负重上限（kg）.
     */
    public double getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 计算玩家随身携带物品的总重量.
     * @return 背包总重量（kg），背包为空时返回 0.
     */
    public double getTotalWeight()
    {
        double total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家在不超过负重上限的前提下能否再携带指定物品.
     * @param item 待判断的物品.
     * @return 当前背包总重加上该物品重量不超过上限时返回 true，否则返回 false.
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 将一件物品放入玩家背包（调用前应先用 canCarry 判断是否超重）.
     * @param item 要拾取的物品.
     */
    public void takeItem(Item item)
    {
        inventory.add(item);
    }

    /**
     * 按名称从背包中取出一件物品.
     * @param name 物品名称.
     * @return 被取出的物品；若背包中没有该物品则返回 null.
     */
    public Item dropItem(String name)
    {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getName().equals(name)) {
                return inventory.remove(i);
            }
        }
        return null;
    }

    /**
     * 取出背包中的全部物品并清空背包.
     * @return 被取出的所有物品列表.
     */
    public List<Item> dropAllItems()
    {
        List<Item> all = new ArrayList<>(inventory);
        inventory.clear();
        return all;
    }

    /**
     * 判断背包中是否存在指定名称的物品.
     * @param name 物品名称.
     * @return 存在时返回 true，否则返回 false.
     */
    public boolean hasItem(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 增加玩家的负重上限（例如吃掉 magic cookie 之后调用）.
     * @param amount 增加的量（kg）.
     */
    public void increaseMaxWeight(double amount)
    {
        maxWeight += amount;
    }
}
