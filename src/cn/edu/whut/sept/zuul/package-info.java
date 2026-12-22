/**
 * 提供 World of Zuul 校园探险游戏的命令行入口、命令解析和房间导航功能。
 *
 * <p>程序从 {@link cn.edu.whut.sept.zuul.Main} 启动。
 * {@link cn.edu.whut.sept.zuul.Game} 创建地图并控制游戏循环。
 * 每一轮由 {@link cn.edu.whut.sept.zuul.Parser} 读取一行输入，
 * 根据 {@link cn.edu.whut.sept.zuul.CommandWords} 中的命令词生成
 * {@link cn.edu.whut.sept.zuul.Command}，再交给游戏处理。</p>
 *
 * <p>从大学正门出发，依次输入以下命令可经过实验室到达办公室，
 * 查看帮助并退出游戏。</p>
 * <pre>{@code
 * go south
 * go east
 * help
 * quit
 * }</pre>
 *
 * <p>地图由相互连接的 {@link cn.edu.whut.sept.zuul.Room} 对象组成。
 * 方向取决于当前房间的出口，同一条移动命令在不同地点可能有不同结果。</p>
 */
package cn.edu.whut.sept.zuul;
