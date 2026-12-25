package cn.edu.whut.sept.zuul;

/**
 * 该类表示游戏中的一件物品.
 * 每件物品有唯一的名称（用于在命令中指定）、一段描述和重量，
 * 可以放置在房间中，也可以被玩家拾取放入背包.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Item
{
    /** 物品名称，用于在命令中指定物品. */
    private String name;

    /** 物品的描述信息. */
    private String description;

    /** 物品的重量. */
    private double weight;

    /**
     * 创建一件物品.
     * @param name 物品名称.
     * @param description 物品描述.
     * @param weight 物品重量.
     */
    public Item(String name, String description, double weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称.
     * @return 物品名称.
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述.
     * @return 物品描述.
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量.
     * @return 物品重量.
     */
    public double getWeight()
    {
        return weight;
    }

    /**
     * 返回物品的文本表示，用于在控制台展示.
     * @return 形如 "name (description, weight kg)" 的字符串.
     */
    @Override
    public String toString()
    {
        return name + " (" + description + ", " + weight + " kg)";
    }
}
