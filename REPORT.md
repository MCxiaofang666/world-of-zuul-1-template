# 软件工程实训任务一：代码规范与标注 实训报告

## 1 任务概述

本次实训以开源教学项目 world-of-zuul-1-template 为样例工程，即教材中的 World of Zuul 文本冒险游戏，完成从代码阅读、规范标注、结构重构、功能扩充到单元测试和版本管理的全流程训练。

任务目的包括：理解软件代码规范的重要性；理解代码变化对软件质量带来的影响；掌握基于 Git 的个人代码版本维护方法；掌握 Markdown 文件编写方法。

主要工作内容如下：

1. 将样例工程 fork 到个人 GitHub 账号并 clone 到本地，在 Eclipse 中运行并读懂原有代码逻辑；
2. 用 UML 类图描述工程的组成及结构，并用文字说明类之间的关系；
3. 按 Javadoc 规范对包、类、方法、参数、返回值等进行注释；
4. 针对原工程 `Game.processCommand()` 中冗长的 if 分派链，采用命令模式重构命令分发结构；
5. 完成 3 项功能扩充：房间物品与 `look` 命令；玩家 `Player` 与背包系统，包括 `take`、`drop`、`items`、magic cookie 和 `eat cookie`；`back` 逐层回退命令；
6. 使用 JUnit 5 编写单元测试；
7. 使用 Git 小步提交并推送，最后通过 Pull Request 合并回 `master` 分支。

最终工程包含 18 个源代码文件和 5 个单元测试类共 34 个测试用例，开发过程产生 12 次功能提交和 1 次 Pull Request 合并提交。

## 2 样例工程代码结构分析

### 2.1 工程部件组成

原始样例工程包含 6 个类。`Main` 创建 `Game` 并启动；`Game` 创建房间、维护当前房间与解析器、循环读取并分派命令；`Parser` 把用户输入的一行文本拆成命令字和第二个单词；`Command` 表示一条命令，并带有一个内部命令字枚举；`CommandWords` 保存合法命令字数组并判断命令字是否合法；`Room` 表示房间，维护描述和方向到相邻房间的出口表。

扩充维护后的工程按职责分为四类部件：

- 启动与核心控制：`Main`、`Game`、`Parser`、`CommandWords`。
- 命令抽象与具体命令：抽象类 `Command`，以及 `GoCommand`、`QuitCommand`、`HelpCommand`、`LookCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`、`BackCommand`、`UnknownCommand` 共 10 个子类。
- 领域实体：`Room` 表示房间、出口与房间物品；`Item` 表示物品；`Player` 表示玩家、背包、负重上限和移动历史。
- 单元测试：`CommandWordsTest`、`RoomItemTest`、`PlayerTest`、`EatCommandTest`、`GameFlowTest`。

### 2.2 软件结构类图

扩展后的软件结构如图 1 所示。

```mermaid
classDiagram
    class Main {
        +main(String[] args)$
    }
    class Game {
        -Parser parser
        -Player player
        +Game()
        +play() void
        +getPlayer() Player
        +getCurrentRoom() Room
        +setCurrentRoom(Room room) void
        +getParser() Parser
    }
    class Parser {
        -CommandWords reader
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -Map factory
        +getCommand(String word, String secondWord) Command
        +isCommand(String aString) boolean
        +showAll() void
    }
    class Command {
        <<abstract>>
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
        +execute(Game game)* boolean
    }
    class GoCommand
    class QuitCommand
    class HelpCommand
    class LookCommand
    class TakeCommand
    class DropCommand
    class ItemsCommand
    class EatCommand
    class BackCommand
    class UnknownCommand
    class Player {
        -String name
        -Room currentRoom
        -List inventory
        -double maxWeight
        -Deque history
        +canCarry(Item item) boolean
        +takeItem(Item item) void
        +dropItem(String name) Item
        +dropAllItems() List
        +getTotalWeight() double
        +increaseMaxWeight(double amount) void
        +pushHistory(Room room) void
        +popHistory() Room
        +hasHistory() boolean
    }
    class Room {
        -String description
        -HashMap exits
        -List items
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getLongDescription() String
        +addItem(Item item) void
        +removeItem(String name) Item
        +hasItem(String name) boolean
        +getItems() List
        +getTotalWeight() double
    }
    class Item {
        -String name
        -String description
        -double weight
        +getName() String
        +getDescription() String
        +getWeight() double
        +toString() String
    }

    Main --> Game : 创建并启动
    Game --> Parser : 创建并持有
    Game --> Player : 持有
    Parser --> CommandWords : 持有
    CommandWords ..> Command : 工厂创建
    Command <|-- GoCommand
    Command <|-- QuitCommand
    Command <|-- HelpCommand
    Command <|-- LookCommand
    Command <|-- TakeCommand
    Command <|-- DropCommand
    Command <|-- ItemsCommand
    Command <|-- EatCommand
    Command <|-- BackCommand
    Command <|-- UnknownCommand
    Command ..> Game : execute(game)
    GoCommand ..> Room : 查找出口
    LookCommand ..> Room : 读取描述与物品
    TakeCommand ..> Player : 放入背包
    TakeCommand ..> Room : 移除物品
    DropCommand ..> Player : 取出物品
    DropCommand ..> Room : 放入房间
    ItemsCommand ..> Player : 读取背包
    ItemsCommand ..> Room : 读取房间物品
    EatCommand ..> Player : 提升负重上限
    BackCommand ..> Player : 弹出历史房间
    Player "1" --> "1" Room : currentRoom
    Player "1" o-- "*" Item : inventory
    Player "1" o-- "*" Room : history
    Room "1" o-- "*" Item : items
    Room "1" -- "*" Room : exits
```

### 2.3 类之间的关系说明

- `Main` 只依赖 `Game`，负责创建游戏实例并调用 `play()`。
- `Game` 组合了 `Parser` 和 `Player`，对外提供当前房间的读取与设置方法，供各命令通过参数 `Game` 访问游戏状态。
- `Parser` 持有 `CommandWords`，把输入的第一个单词和第二个单词交给工厂。
- `CommandWords` 内部是一张 `LinkedHashMap<String, Function<String, Command>>` 映射表，根据命令字用构造器引用创建对应的 `Command` 子类，未注册的命令字返回 `UnknownCommand`。
- 所有具体命令继承抽象类 `Command` 并实现 `execute(Game)`，通过 `Game` 拿到 `Player` 与当前 `Room`，进而操作背包、房间物品和历史栈。
- `Player` 聚合背包物品列表和历史房间双端队列；`Room` 聚合物品列表，并且房间之间通过出口表相互引用。

## 3 代码标注与编码规范

### 3.1 Javadoc 标注

代码标注遵循 Javadoc 规范，对包、类、方法、参数、返回值和关键语句进行注释，主要约定如下：

- 每个类头部使用 Javadoc 注释说明类的职责，并标注 `@author`、`@version`。
- 所有 `public` 方法使用 Javadoc 注释，写明用途并用 `@param`、`@return` 说明参数和返回值，可能为 `null` 的参数特意注明"可能为 null"。
- 关键算法与边界判断处使用 `//` 行内注释说明原因，例如"记录移动前所在的房间，供 back 命令回退使用"。

标注工作覆盖原样例工程和后续新增的全部类，分 2 次 `docs` 提交推送到 GitHub。

### 3.2 编码与命名约定

编码方面：

- 缩进使用 4 个空格；左大括号另起一行，沿用样例工程原有的 Allman 风格。
- 每行只写一条语句，`if`、`else`、`for` 分支均带大括号。
- 类的成员变量全部声明为 `private`，通过公有方法访问。
- 字符串比较使用 `equals()`，可能为 `null` 的值先判空再调用方法。
- 所有源文件统一为 UTF-8 编码，不混用制表符。

命名方面：

- 类名使用大驼峰，命令类统一以 `Command` 结尾，例如 `LookCommand`、`TakeCommand`。
- 方法与变量使用小驼峰；常量使用全大写加下划线，例如 `Player.DEFAULT_MAX_WEIGHT`、`EatCommand.COOKIE_BONUS`。
- 命令字使用小写单词：`go`、`quit`、`help`、`look`、`take`、`drop`、`items`、`eat`、`back`。
- 物品名称使用小写英文单词，便于在命令中直接输入：`umbrella`、`note`、`mug`、`laptop`、`cable`、`book`、`server`、`cookie`。
- 测试类统一命名为被测类名加 `Test`，测试方法以 `test` 开头并描述被测行为。

### 3.3 版本忽略规则

`.gitignore` 在样例工程原有规则基础上追加 Eclipse 工程配置和编译输出，最终内容为：

```
/out/*
/.idea/*
*.iml
.DS_Store
bin/
.project
.classpath
.settings/
```

其中 `bin/` 是 Eclipse 编译输出目录，`.project`、`.classpath`、`.settings/` 属于本机 IDE 配置，不应进入远程仓库。

## 4 功能改进与实现说明

设计上采用的主要思想有四点。

- 命令模式。把每一条命令封装为一个对象，由抽象命令类声明统一接口 `execute(Game game)`，命令的创建交给命令工厂。
- 单一职责。`Item` 只描述物品；`Player` 只管理玩家自身状态，包括所在房间、背包、负重上限和移动历史；各命令类只负责一条命令的逻辑；`Game` 只负责游戏组装与主循环。
- 开闭原则。新增命令只需编写命令子类，并在 `CommandWords` 工厂中注册一行映射，不需要修改已有的分发代码。
- 封装与信息隐藏。物品、背包、历史路径等集合都通过玩家或房间提供的成对方法访问，外部不直接操作内部列表。

### 4.1 命令模式重构

原有问题：原工程 `Game.processCommand()` 根据 `Command.CommandWord` 枚举值连续使用 if-else 分派，`printHelp()`、`goRoom()`、`quit()` 等行为都堆在 `Game` 类里。每新增一个命令就要在 if 链中加分支、在枚举中加常量、在 `CommandWords` 数组中加单词，`Game` 类会不断膨胀，违背单一职责和开闭原则。

解决思路：把每条命令封装成对象，让命令自己知道怎么执行，把命令的创建集中到命令工厂中。

具体实现：

1. `Command` 改为抽象类，只保留命令字、第二参数以及 `getCommandWord()`、`getSecondWord()`、`hasSecondWord()`、`isUnknown()` 等公共方法，新增抽象方法 `public abstract boolean execute(Game game)`。
2. 新增 `GoCommand`、`QuitCommand`、`HelpCommand`、`UnknownCommand` 四个命令子类，把原来 `Game` 中的移动、退出、帮助、未知命令提示逻辑分别迁入各自的 `execute()`。
3. 删除 `Command` 内部的命令字枚举，`CommandWords` 改为命令工厂：使用 `LinkedHashMap` 保存命令字到构造器引用的映射，提供 `getCommand(word, secondWord)` 创建命令对象、`isCommand(aString)` 判断合法命令字、`showAll()` 按注册顺序打印全部命令字。
4. `Parser` 只负责拆分输入并调用工厂创建命令；`Game.processCommand()` 精简为一行 `return command.execute(this);`，并新增 `getCurrentRoom()`、`setCurrentRoom(Room)`、`getParser()` 供命令类访问游戏状态。

重构后新增一条命令只需要两步：编写一个继承 `Command` 的子类并实现 `execute(Game)`，再在 `CommandWords` 构造方法中增加一行 `factory.put("命令字", XxxCommand::new);`。本次后续扩充的 `look`、`take`、`drop`、`items`、`eat`、`back` 六个命令都是按这个方式接入，`Game` 与 `Parser` 均未再改动分发逻辑。

### 4.2 功能扩充一：房间物品与 look 命令

- 新增 `Item` 类，包含名称 `name`、描述 `description`、重量 `weight` 三个属性，名称用于在命令中指定，提供对应的 getter，并重写 `toString()` 输出 `name (description, weight kg)`。
- `Room` 增加 `List<Item> items` 属性及 `addItem(Item)`、`removeItem(String name)`、`hasItem(String)`、`getItems()`、`getTotalWeight()` 方法。`removeItem` 返回被移除的物品，不存在时返回 null。
- 新增 `LookCommand`，执行时先输出当前房间的完整描述和出口，再输出房间物品清单和总重量；房间没有物品时输出 `There are no items here.`。
- 在 `Game.createRooms()` 中为各房间放置初始物品：

| 房间      | 物品名称     | 描述                       | 重量，kg |
| ------- | -------- | ------------------------ | ----- |
| outside | umbrella | a black umbrella         | 1.5   |
| theater | note     | a note about the lecture | 0.1   |
| pub     | mug      | a glass beer mug         | 0.8   |
| lab     | laptop   | a student laptop         | 2.0   |
| lab     | cable    | a network cable          | 0.5   |
| office  | book     | a programming book       | 1.2   |
| office  | server   | an old server            | 8.0   |

其中 `server` 重 8.0 kg，使全部物品总重 14.1 kg 超过玩家默认负重上限，保证超重分支在游戏中能够实际触发。

### 4.3 功能扩充二：Player 背包系统、magic cookie 与 eat 命令

`Player` 类保存玩家姓名、当前所在房间、背包物品列表、负重上限和移动历史栈，默认负重上限 `DEFAULT_MAX_WEIGHT = 10.0` kg。主要方法包括：`getInventory()`；`getTotalWeight()` 实时遍历背包求和；`canCarry(Item)` 判断当前总重加上该物品重量是否不超过上限，不超过返回 true；`takeItem(Item)` 放入背包；`dropItem(String)` 按名称取出，找不到返回 null；`dropAllItems()` 清空背包并返回全部物品；`hasItem(String)` 判断是否携带某物品；`increaseMaxWeight(double)` 提升负重上限；以及供 `back` 使用的 `pushHistory`、`popHistory`、`hasHistory`。`Game` 改为持有 `Player` 对象，`getCurrentRoom()`、`setCurrentRoom()` 都委托给玩家对象。

新增命令与行为如下表：

| 命令         | 正常情况                                | 异常与边界情况                                                                                                                                 |
| ---------- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- |
| take 物品名   | 从房间移除该物品并放入背包，输出 You took 物品名。      | 未给物品名输出 `Take what?`；房间没有该物品输出 `There is no 物品名 here.`；超重输出 `You cannot carry 物品名. It is too heavy for you.` 并给出当前重量与上限。三种失败均不改变房间和背包内容 |
| drop 物品名   | 从背包取出并放入当前房间，输出 You dropped 物品名。    | 未给物品名提示 `Drop what?`；背包没有该物品输出 `You are not carrying 物品名.`                                                                              |
| drop all   | 依次把背包中全部物品放入当前房间并逐件输出               | 背包为空输出 `You are not carrying anything.`                                                                                                 |
| items      | 打印房间物品清单与总重、背包物品清单与总重、负重上限          | 任一处为空时该处显示 `(none)`                                                                                                                     |
| eat cookie | 把 cookie 从背包移除，负重上限增加 5.0 kg，输出新的上限 | 未给物品名输出 `Eat what?`；不是 cookie 输出 `You cannot eat 物品名.` 且物品保留；背包里没有 cookie 输出 `You are not carrying a magic cookie.`                     |

magic cookie 随机放置的实现：在 `Game.createRooms()` 中把 5 个房间放入数组，使用 `java.util.Random` 的 `nextInt(rooms.length)` 随机选一个房间，放入一件 `cookie (a magic cookie, 0.1 kg)` 物品。玩家需要自己用 `look` 或 `items` 在各房间中找到它，`take cookie` 后再 `eat cookie`。`EatCommand` 中定义常量 `COOKIE_BONUS = 5.0`，吃一次后上限由 10.0 kg 提升为 15.0 kg，cookie 被消耗，不能重复食用。

### 4.4 功能扩充三：back 命令逐层回退

- `Player` 增加 `Deque<Room> history` 属性，以 `ArrayDeque` 实现并作为栈使用，同时增加 `pushHistory(Room)`、`popHistory()`、`hasHistory()` 三个方法。
- `GoCommand` 在确认目标方向有出口之后、真正改变房间之前，调用 `game.getPlayer().pushHistory(game.getCurrentRoom())`，把刚刚离开的房间压栈；方向不存在或未给方向时直接返回，不记录历史。
- 新增 `BackCommand`：历史栈为空时输出 `You are already at the start. There is no way back.`；否则弹出栈顶房间并设置为玩家当前房间，打印该房间的完整描述。
- `back` 自身不再压栈，因此不会在两个房间之间反复横跳；来回路过同一房间时，按实际移动顺序逐层回退。

### 4.5 功能完成情况汇总

| 任务要求                    | 完成情况                                                                                        |
| ----------------------- | ------------------------------------------------------------------------------------------- |
| fork 并 clone 样例工程，在本地运行 | 已完成，原工程在 Eclipse 中正常运行                                                                      |
| 描述代码结构并用 UML 图表示        | 已完成，见 2.2 节类图与 2.3 节说明                                                                      |
| Javadoc 标注全部源代码         | 已完成，所有类和方法均有 Javadoc 注释                                                                     |
| 命令模式重构                  | 已完成，抽象命令类、10 个命令子类和命令工厂                                                                     |
| 功能扩充 3 项左右              | 已完成 3 项：房间物品与 `look`；Player 背包与 `take`、`drop`、`items`、magic cookie、`eat cookie`；`back` 逐层回退 |
| 编写单元测试                  | 已完成，5 个测试类 34 个用例全部通过                                                                       |
| 根目录 `REPORT.md` 报告      | 已完成                                                                                         |
| GitHub 开发过程与合并          | 12 次规范提交已推送，最后通过 Pull Request 合并到 `master`                                                  |

## 5 单元测试

### 5.1 测试工具与环境

- 测试框架：JUnit 5，Eclipse 自带 `junit-jupiter-api`、`junit-jupiter-engine` 5.14.4。
- 测试目录：项目根目录下 `test` 源文件夹，包名 `cn.edu.whut.sept.zuul`，与源码同包，便于访问被测试类。
- 运行方式：Eclipse 的"运行方式 → JUnit 测试"，或在 `test` 源文件夹上整体运行。

### 5.2 测试策略

按命令工厂、房间物品、玩家、吃饼干命令、游戏移动流程由底向上安排测试，综合运用等价类划分、边界值分析和状态流程验证。

| 测试类                | 用例数 | 被测对象                        | 主要测试点                                                                                           |
| ------------------ | --- | --------------------------- | ----------------------------------------------------------------------------------------------- |
| `CommandWordsTest` | 7   | `CommandWords` 命令工厂         | 9 个命令字的识别；未知单词、空串和 null 被拒绝；各命令字创建出的对象类型；第二参数传递；未知命令返回 `UnknownCommand`；`showAll` 输出包含全部命令字     |
| `RoomItemTest`     | 6   | `Room` 物品管理                 | 新房间物品为空且总重为 0；添加物品与 `hasItem`；`removeItem` 返回并删除物品；移除不存在物品返回 null；多件物品总重求和；移除后总重更新              |
| `PlayerTest`       | 9   | `Player` 玩家                 | 构造默认值；切换房间；拾取与背包总重；负重上限边界，恰好 10.0 kg 允许、超过拒绝；按名称丢弃；丢弃不存在物品；`dropAllItems`；增加上限后原超重物品可携带；历史栈后进先出 |
| `EatCommandTest`   | 6   | `EatCommand`                | 吃 cookie 后上限增加 5.0 kg 且 cookie 消失；重复吃只生效一次；未携带时提示；无参数提示；吃非 cookie 物品被拒绝且物品保留；吃 cookie 后可携带更重物品  |
| `GameFlowTest`     | 6   | `GoCommand` 与 `BackCommand` | 初始在 outside 且无历史；走一步后 back 回起点；连续两步 back 逐层回退到起点并提示；无效方向不记录历史；不带方向提示；来回行走后按实际顺序回退               |

### 5.3 测试规范

- 每个测试方法只验证一个行为，使用 `@BeforeEach` 创建初始对象，避免用例之间共享状态。
- 需要捕获控制台输出时，用 `ByteArrayOutputStream` 替换 `System.out`，并在 `@AfterEach` 中恢复原始输出流。
- 断言使用 JUnit 5 的 `assertEquals`、`assertTrue`、`assertFalse`、`assertSame`、`assertNull` 等，浮点数比较统一带误差参数 `0.0001`。

### 5.4 测试结果与问题修正

使用 Eclipse 的 JUnit 测试运行器运行 `test` 源文件夹下全部 5 个测试类，运行结果如下：

```
Test run finished after 125 ms
[         6 containers found      ]
[         6 containers successful ]
[        34 tests found           ]
[        34 tests successful      ]
[         0 tests failed          ]
```

全部 34 个用例一次通过，其中 `CommandWordsTest` 7 个、`RoomItemTest` 6 个、`PlayerTest` 9 个、`EatCommandTest` 6 个、`GameFlowTest` 6 个。在编码与验证过程中修正或明确了以下问题：

1. 负重边界。`canCarry` 改为当前总重加物品重量小于等于上限时允许携带，恰好等于上限 10.0 kg 时仍然允许，并用 `PlayerTest.testCanCarryBoundaryExactlyMaxWeight` 专门验证。
2. 超重时状态不变。`TakeCommand` 先查找物品，再判断 `canCarry`，只有两项都通过才从房间移除并放入背包，失败分支不修改任何状态。
3. 无法触发超重。最初全部物品加起来只有约 6 kg，低于 10 kg 上限，超重分支在游戏中永远不会发生，因此在 office 增加 8.0 kg 的 `server`，使 `take server` 在背包较重时被拒绝。
4. `drop all` 空背包。`Player.dropAllItems()` 对空列表返回空列表，命令据此提示 `You are not carrying anything.`，不会出现空指针或误输出。
5. `back` 历史污染。通过 `GameFlowTest.testInvalidGoDoesNotRecordHistory` 确认朝无出口方向移动、不带方向的 `go` 都不会向历史栈写入房间。
6. 测试输出隔离。捕获 `System.out` 的测试都在 `@AfterEach` 中恢复原始输出流，避免影响后续测试的控制台内容。

## 6 Git 提交与开发过程

### 6.1 开发分支与提交规范

全部开发在 `feature/code-quality` 分支完成，`master` 保持样例工程原始状态。采用 Conventional Commits 风格，提交信息格式为 `类型: 中文描述`，使用的类型包括 chore、docs、refactor、feat 和 test。每完成一个独立目标就提交一次并立即推送到 GitHub，提交前核对暂存列表，只勾选本次相关的源码、测试或报告文件，不提交无关的临时文件和 IDE 配置。

### 6.2 软件代码提交情况

项目共完成 12 次提交，每次提交后都推送到 GitHub 远程仓库。

| 序号  | 提交哈希    | 提交时间             | 提交信息                                              |
| --- | ------- | ---------------- | ------------------------------------------------- |
| 1   | e620095 | 2026-12-24 16:11 | chore: 忽略 Eclipse 工程配置与编译输出                       |
| 2   | f09b35e | 2026-12-24 16:31 | docs: 标注 Command、CommandWords、Parser 的 Javadoc 注释 |
| 3   | b8ffb02 | 2026-12-24 16:37 | docs: 标注 Room 与 Main 的 Javadoc 注释                 |
| 4   | 16afb64 | 2026-12-24 17:11 | refactor: 采用命令模式重构命令分发（抽象 Command、命令子类与命令工厂）      |
| 5   | 4fed0ce | 2026-12-25 17:15 | feat: 新增 Item 类并让 Room 支持存放物品                     |
| 6   | 702a336 | 2026-12-25 18:19 | feat: 新增 look 命令查看当前房间及物品                         |
| 7   | e793c5b | 2026-12-25 18:43 | feat: 新增 Player 类管理所在房间、背包与负重上限                   |
| 8   | 8e25828 | 2026-12-25 20:20 | feat: 新增 take/drop/items 命令支持拾取、丢弃与查看物品           |
| 9   | a821b45 | 2026-12-26 14:30 | feat: 增加 magic cookie 与 eat 命令提升负重上限              |
| 10  | 2483430 | 2026-12-26 19:27 | feat: 新增 back 命令支持逐层回退到起点                         |
| 11  | 984c455 | 2026-12-26 20:37 | test: 添加 CommandWords 与 Room 物品单元测试               |
| 12  | 8e479c7 | 2026-12-26 22:09 | test: 添加 Player、eat cookie 与 back 回退单元测试          |

在此基础上再提交本报告 `REPORT.md`，提交信息为 `docs: 编写实训报告 REPORT.md（结构分析、重构思路、功能扩充与测试）`。最后在 GitHub 网页上由 `feature/code-quality` 向 `master` 提交 Pull Request，使用 Create a merge commit 方式合并，保留完整的分支历史与合并记录。

## 7 运行示例

在 Eclipse 中运行 `Main` 启动游戏，以下截图来自实际运行过程。

### 7.1 启动、帮助与房间物品查看

运行后玩家位于 outside。输入 `help` 可看到全部 9 个命令字：go、quit、help、look、take、drop、items、eat、back。输入 `look` 查看当前房间的出口、物品清单和总重量；随后拾取 outside 的 umbrella，进入 south 方向的 lab，查看 lab 内的 laptop、cable 和随机出现的 cookie，并依次拾取 laptop 与 cable。

![图7-1 启动、help、look 与 take 命令运行截图](images/runtime-01.png)

### 7.2 超重拒绝、物品查看、丢弃与逐层回退

继续进入 east 方向的 office，拾取 book 后背包总重达到 5.2 kg，此时尝试拾取 8.0 kg 的 server 被拒绝，提示当前重量 5.2 kg、上限 10.0 kg，server 仍留在房间中。`items` 同时列出房间物品与背包物品，`drop cable` 后背包总重降为 4.7 kg，`drop all` 将剩余物品全部放回房间。连续执行 `back` 从 office 回到 lab、再回到 outside，历史栈为空时给出无法继续回退的提示。

![图7-2 超重拒绝、items、drop 与 back 运行截图](images/runtime-02.png)

### 7.3 magic cookie 与 eat 命令

由于 magic cookie 每次启动时随机放在五个房间之一，图7-3 来自另一次运行，cookie 随机出现在 outside。执行 `take cookie` 后背包获得 0.1 kg 的 magic cookie；`eat cookie` 消耗该物品并把负重上限从 10.0 kg 提高到 15.0 kg；再次执行 `items` 可以看到背包为空、负重上限为 15.0 kg。

![图7-3 magic cookie 与 eat 命令运行截图](images/runtime-03.png)

## 8 总结

本次实训完成了 World of Zuul 样例工程的全部要求：在 fork 的个人仓库中完成了 Javadoc 标注、命令模式重构、3 项功能扩充、JUnit 5 单元测试和实训报告。3 项功能扩充分别是房间物品与 `look` 命令，`Player` 背包与 `take`、`drop`、`items`、magic cookie、`eat cookie`，以及 `back` 逐层回退。最终工程包含 18 个源代码文件和 5 个测试类共 34 个测试用例，全部测试通过；整个开发过程在 `feature/code-quality` 分支上以 12 次规范提交逐步推进并推送，最后以 Pull Request 合并回 `master`。

主要收获：

1. 规范意识。统一的编码、注释、命名和提交规范让代码更易读，也让 Git 记录本身成为一份可读的开发文档。
2. 设计意识。通过命令模式重构，体会到封装变化和开闭原则的实际作用，后续新增六个命令都没有修改 `Game` 的分发逻辑。
3. 测试意识。编写 34 个用例的过程中，主动考虑了空参数、物品不存在、超重边界、重复吃饼干、无效移动、空背包等异常情况，测试反过来帮助发现并修正了设计上的漏洞，例如超重分支不可达、历史栈被无效移动污染。
4. 工程流程意识。掌握了一个完整的 GitHub 个人开发流程：fork、clone、分支开发、小步提交、推送、Pull Request、合并提交。

不足与展望：目前游戏仍是单机命令行模式，房间固定为 5 个，magic cookie 只出现一次，界面没有图形化。后续可以增加具有随机传送功能的房间、更多可交互物品和命令，或者引入图形界面与存档功能，进一步提升工程的复杂度与可维护性。

## 9 参考文献

[1] Kölling M, Barnes D J. Objects First with Java: A Practical Introduction Using BlueJ[M]. 6th ed. Boston: Pearson, 2016.

[2] Oracle. Javadoc Tool Documentation[EB/OL]. https://docs.oracle.com/en/java/javase/21/javadoc-guide/index.html.

[3] JUnit Team. JUnit 5 User Guide[EB/OL]. https://junit.org/junit5/docs/current/user-guide/.

[4] Conventional Commits. Conventional Commits 1.0.0 规范[EB/OL]. https://www.conventionalcommits.org/zh-hans/v1.0.0/.

[5] Chacon S, Straub B. Pro Git[M/OL]. 2nd ed. https://git-scm.com/book/zh/v2.

[6] Mermaid. Mermaid Documentation[EB/OL]. https://mermaid.js.org/intro/.
