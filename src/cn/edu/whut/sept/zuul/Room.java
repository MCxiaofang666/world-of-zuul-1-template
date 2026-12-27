package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashMap;

/**
 * 该类表示游戏中的一个房间.
 * 每个房间有一个简短描述，并维护一张“方向 -> 相邻房间”的出口表，
 * 玩家可以通过方向从当前房间移动到与之相连的另一个房间；
 * 房间中还可以存放任意数量的物品，并记录这些物品的总重量.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Room
{
    /** 房间的简短描述，用于标识所在位置. */
    private String description;

    /** 房间的出口表，键为方向（如 east、west），值为该方向通往的房间. */
    private HashMap<String, Room> exits;

    /** 房间内当前存放的物品列表. */
    private List<Item> items;

    /**
     * 创建一个房间对象.
     * @param description 房间的简短描述.
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置房间在指定方向上的出口.
     * @param direction 出口方向，如 "east"、"west".
     * @param neighbor 该方向通往的相邻房间.
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述.
     * @return 房间描述文本.
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含房间描述和所有出口方向.
     * @return 形如 "You are ... .\nExits: east west" 的文本.
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接所有出口方向的字符串.
     * @return 以 "Exits:" 开头、各方向空格分隔的文本.
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 根据方向获取相邻房间.
     * @param direction 要查询的方向.
     * @return 该方向的相邻房间；若该方向没有出口则返回 null.
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向房间中放入一件物品.
     * @param item 要放入的物品.
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称从房间中取出并移除一件物品.
     * @param name 物品名称.
     * @return 被移除的物品；若房间中没有该物品则返回 null.
     */
    public Item removeItem(String name)
    {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equals(name)) {
                return items.remove(i);
            }
        }
        return null;
    }

    /**
     * 判断房间中是否存在指定名称的物品.
     * @param name 物品名称.
     * @return 存在时返回 true，否则返回 false.
     */
    public boolean hasItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取房间内的全部物品.
     * @return 物品列表.
     */
    public List<Item> getItems()
    {
        return items;
    }

    /**
     * 计算房间内所有物品的总重量.
     * @return 物品总重量，没有物品时返回 0.
     */
    public double getTotalWeight()
    {
        double total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}
