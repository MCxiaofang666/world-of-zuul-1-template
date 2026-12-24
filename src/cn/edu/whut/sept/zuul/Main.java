package cn.edu.whut.sept.zuul;

/**
 * 该类的 main 方法是“World of Zuul”游戏的启动入口.
 * 创建 Game 对象并调用其 play() 方法，进入游戏主循环.
 *
 * @author  MCxiaofang666
 * @version 1.0
 */
public class Main {

    /**
     * 程序入口方法，创建游戏实例并开始游戏.
     * @param args 命令行参数（本程序未使用）.
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
