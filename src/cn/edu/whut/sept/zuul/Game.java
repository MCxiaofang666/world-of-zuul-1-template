/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.Random;

public class Game
{
    private Parser parser;
    private Player player;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     * 同时在部分房间中放置初始物品，随机在一个房间中放入 magic cookie，并创建玩家对象.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 在各房间中放置初始物品
        outside.addItem(new Item("umbrella", "a black umbrella", 1.5));
        theater.addItem(new Item("note", "a note about the lecture", 0.1));
        pub.addItem(new Item("mug", "a glass beer mug", 0.8));
        lab.addItem(new Item("laptop", "a student laptop", 2.0));
        lab.addItem(new Item("cable", "a network cable", 0.5));
        office.addItem(new Item("book", "a programming book", 1.2));
        office.addItem(new Item("server", "an old server", 8.0));

        // 随机选择一个房间放置 magic cookie，吃掉后可以提升负重上限
        Room[] rooms = {outside, theater, pub, lab, office};
        Random random = new Random();
        Room cookieRoom = rooms[random.nextInt(rooms.length)];
        cookieRoom.addItem(new Item("cookie", "a magic cookie", 0.1));

        // 创建玩家，起点设在 outside
        player = new Player("Player", outside);
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * 命令的具体逻辑由命令对象自身的 execute() 方法完成，
     * 本方法只负责调用并返回是否需要结束游戏.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        return command.execute(this);
    }

    /**
     * 获取玩家对象.
     * @return 当前玩家对象.
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 获取玩家当前所在的房间.
     * @return 当前房间对象.
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 设置玩家当前所在的房间.
     * @param room 要进入的房间.
     */
    public void setCurrentRoom(Room room)
    {
        player.setCurrentRoom(room);
    }

    /**
     * 获取游戏的解析器，供帮助命令展示命令列表使用.
     * @return 解析器对象.
     */
    public Parser getParser()
    {
        return parser;
    }
}
