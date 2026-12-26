package cn.edu.whut.sept.zuul;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** 《最后一盏灯》的图形入口。绘制和点击统一使用 1280×720 逻辑坐标. */
public final class Lantern extends JPanel {

    /** Swing 面板的序列化版本号. */
    private static final long serialVersionUID = 1L;
    /** 逻辑画布宽度. */
    private static final int VIEW_WIDTH = 1280;

    /** 逻辑画布高度. */
    private static final int VIEW_HEIGHT = 720;

    /** 每帧间隔毫秒数. */
    private static final int FRAME_MS = 25;

    /** 门禁密码位数. */
    private static final int PIN_LENGTH = 4;

    /** 入场横坐标. */
    private static final int SPAWN_X = 150;

    /** 入场纵坐标. */
    private static final int SPAWN_Y = 88;

    /** 次要按钮底色. */
    private static final Color BUTTON_FILL = new Color(16, 37, 53);
    /** 固定天际线布局，避免重绘时闪动. */
    private static final int SKY_SEED = 217;

    /** 破晓天空色值. */
    private static final int DAWN_SKY = 0x494675;

    /** 雨夜天空色值. */
    private static final int RAIN_SKY = 0x0a2137;

    /** 破晓地平线色值. */
    private static final int DAWN_HORIZON = 0xffb779;

    /** 雨夜地平线色值. */
    private static final int RAIN_HORIZON = 0x367d8e;

    /** 朝阳色值. */
    private static final int SUN = 0xffeba6;

    /** 月亮色值. */
    private static final int MOON = 0xa7d5dc;

    /** 远处楼群色值. */
    private static final int FAR_BLOCK = 0x354360;

    /** 近处楼群色值. */
    private static final int NEAR_BLOCK = 0x19283e;

    /** 亮灯窗口色值. */
    private static final int LIT_WINDOW = 0xffc373;

    /** 暗窗色值. */
    private static final int DARK_WINDOW = 0x54627b;

    /** 周放外套色值. */
    private static final int WORKER_COAT = 0x629bda;

    /** 小满外套色值. */
    private static final int READER_COAT = 0xc392d8;

    /** 门禁解锁提示持续帧数. */
    private static final int NOTICE_FRAMES = 180;

    /** 墨蓝底色. */
    private static final Color INK = new Color(8, 19, 33);
    /** 正文字色. */
    private static final Color WHITE = new Color(240, 246, 235);
    /** 重点操作与标题色. */
    private static final Color GOLD = new Color(255, 199, 99);
    /** 线索提示色. */
    private static final Color AQUA = new Color(121, 226, 218);
    /** 辅助文字色. */
    private static final Color SOFT = new Color(163, 190, 204);
    /** 按钮边框色. */
    private static final Color EDGE = new Color(53, 81, 99);
    /** 道具名称与图形标记共用同一顺序. */
    private static final String[] IDS = {
        "map", "torch", "cookie", "battery", "key", "book", "mug", "tape"
    };
    /** 与物品编号对应的中文名. */
    private static final String[] NAMES = {
        "校园地图", "手电筒", "魔法饼干", "备用电池", "铜钥匙", "课堂笔记", "纪念杯", "值班磁带"
    };

    /** 标题背景. */
    private final BufferedImage night;
    /** 当前画面按绘制顺序登记的点击区域. */
    private final Map<Rectangle, Runnable> targets = new LinkedHashMap<>();
    /** 当前按住的按键. */
    private final Set<Integer> keys = new HashSet<>();
    /** 动画和移动计时器. */
    private final javax.swing.Timer clock;
    /** 鼠标逻辑横坐标. */
    private int mx = -1;
    /** 鼠标逻辑纵坐标. */
    private int my = -1;
    /** 动画帧序号. */
    private int tick;
    /** 当前游戏实例. */
    private Game game;
    /** 当前主页面. */
    private String screen = "title";
    /** 画面缩放比例. */
    private double scale;
    /** 画布水平偏移. */
    private int dx;
    /** 画布垂直偏移. */
    private int dy;

    /** 音乐和音效控制器. */
    private final Soundscape audio = new Soundscape();
    /** 门禁输入反馈. */
    private String feedback = "";
    /** 是否处于全屏模式. */
    private boolean full;
    /** 进入全屏前的窗口边界. */
    private Rectangle previous;
    /** 进入全屏前的窗口状态. */
    private int oldState;
    /** 验证成功提示的截止帧. */
    private int noticeUntil;

    /** 场景绘制与碰撞检测. */
    private final Stage stage = new Stage();
    /** 出口方向标识. */
    private final String[] dirs = {"north", "east", "south", "west"};
    /** 方向牌文字. */
    private final String[] compass = {"北", "东", "南", "西"};
    /** 玩家脚下横坐标. */
    private int playerX = SPAWN_X;
    /** 玩家脚下纵坐标. */
    private int playerY = SPAWN_Y;
    /** 行走动画相位. */
    private int phase;
    /** 进门后暂停移动的剩余帧数. */
    private int cooldown;
    /** 是否面向左侧. */
    private boolean left;
    /** 当前浮层名称. */
    private String overlay = "";
    /** 门禁输入缓冲区. */
    private String code = "";
    /** 当前对话或提示文字. */
    private String message = "";

    /** 文字在逻辑画布上的起点及字号. */
    private static final class Caption {
        /** 左侧横坐标. */
        private final int x;
        /** 第一行基线. */
        private final int y;
        /** 逻辑字号. */
        private final int size;
        /**
         * 记录文字排版参数.
         *
         * @param left 左边距
         * @param baseline 基线
         * @param pixels 字号
         */
        Caption(final int left, final int baseline, final int pixels) {
            x = left;
            y = baseline;
            size = pixels;
        }
        /**
         * 按固定位置绘制单行文字.
         *
         * @param g 绘图上下文
         * @param value 内容
         * @param color 文字颜色
         */
        void draw(final Graphics2D g, final String value, final Color color) {
            text(g, value, x, y, size, color);
        }
    }

    /** 加载封面并安装统一输入监听器，计时器仅在窗口显示时运行. */
    Lantern() {
        setPreferredSize(new Dimension(VIEW_WIDTH, VIEW_HEIGHT));
        setFocusable(true);
        setBackground(INK);
        try (InputStream in = asset("night.png")) {
            night = ImageIO.read(in);
        } catch (final IOException ex) {
            throw new IllegalStateException("无法读取 assets/night.png，请在游戏目录启动。",
                    ex);
        }
        MouseAdapter mouse =
                new MouseAdapter() {

                    @Override
                    public void mouseMoved(final MouseEvent e) {
                        mx = (int) ((e.getX() - dx) / scale);
                        my = (int) ((e.getY() - dy) / scale);
                        setCursor(
                                Cursor.getPredefinedCursor(
                                        hit() == null
                                                ? Cursor.DEFAULT_CURSOR
                                                : Cursor.HAND_CURSOR));
                    }

                    @Override
                    public void mousePressed(final MouseEvent e) {
                        requestFocusInWindow();
                        mouseMoved(e);
                        Runnable action = hit();
                        if (action != null) {
                            targets.clear();
                            audio.play("click");
                            action.run();
                            repaint();
                        }
                    }
                };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
        addKeyListener(
                new KeyAdapter() {

                    @Override
                    public void keyPressed(final KeyEvent e) {
                        if (keys.add(e.getKeyCode())) {
                            press(e.getKeyCode());
                        }
                    }

                    @Override
                    public void keyReleased(final KeyEvent e) {
                        keys.remove(e.getKeyCode());
                    }
                });
        addFocusListener(
                new FocusAdapter() {

                    @Override
                    public void focusLost(final FocusEvent e) {
                        keys.clear();
                    }
                });
        clock =
                new javax.swing.Timer(
                        FRAME_MS,
                        (e) -> {
                            tick++;
                            updateWalk();
                            repaint();
                        });
    }

    /**
     * 先读打包资源，再读项目目录.
     *
     * @param name 资源文件名
     * @return 由调用者关闭的输入流
     * @throws IOException 找不到文件时抛出
     */
    static InputStream asset(final String name) throws IOException {
        InputStream in = Lantern.class.getResourceAsStream("/assets/" + name);
        return in != null ? in : new FileInputStream("assets/" + name);
    }

    /**
     * 查找鼠标当前指向的操作.
     *
     * @return 指针下方的操作，没有则为空
     */
    Runnable hit() {
        for (Map.Entry<Rectangle, Runnable> entry : targets.entrySet()) {
            if (entry.getKey().contains(mx, my)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * 两种结局用相同的校园天际线，分别表现雨幕与天光.
     *
     * @param g 绘图上下文
     */
    void ending(final Graphics2D g) {
        final int cloudCount = 44;
        final int blockStep = 80;
        final int windows = 7;
        final int lightOdds = 5;
        final int centerX = 870;
        final int centerY = 341;
        final int minuteTipY = 319;
        final int hourTipX = 882;
        final int hourTipY = 353;
        final int topRow = 396;
        final int bottom = 536;
        final int rowStep = 40;
        final int firstColumn = 834;
        final int rightLimit = 922;
        final int columnStep = 30;
        final int storyX = 105;
        final int storyY = 352;
        final int storyWidth = 536;
        final int storySize = 20;

        boolean rescued = message.startsWith("隐藏");
        final GradientPaint sky =
                new GradientPaint(
                        0,
                        0,
                        new Color(rescued ? DAWN_SKY : RAIN_SKY),
                        0,
                        504,
                        new Color(rescued ? DAWN_HORIZON : RAIN_HORIZON));
        g.setPaint(sky);
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        Random r = new Random(SKY_SEED);
        final Color sunColor = new Color(rescued ? SUN : MOON);
        g.setColor(sunColor);
        final Ellipse2D sun = new Ellipse2D.Double(906, 186, 138, 138);
        g.fill(sun);
        for (int i = 0; i < cloudCount; i++) {
            int x = r.nextInt(VIEW_WIDTH);
            final int y = r.nextInt(350);
            final Color haze = new Color(255, 239, 202, 44);
            g.setColor(haze);
            final Rectangle cloud = new Rectangle(x, y, 20 + r.nextInt(160),
                    3 + r.nextInt(5));
            g.fill(cloud);
        }
        for (int j = 0; j < 2; j++) {
            for (int x = 0; x < VIEW_WIDTH; x += blockStep) {
                final int y = 365 + j * 91 + r.nextInt(96);
                final Color skyline =
                        new Color(j == 0 ? FAR_BLOCK : NEAR_BLOCK);
                g.setColor(skyline);
                final Rectangle building = new Rectangle(x, y, 88, 320);
                g.fill(building);
                for (int i = 0; i < windows; i++) {
                    final Color windowLight =
                            new Color(r.nextInt(lightOdds) == 0
                                    ? LIT_WINDOW : DARK_WINDOW);
                    g.setColor(windowLight);
                    final Rectangle window = new Rectangle(x + 7 + i * 10,
                            y + 15, 5, 9);
                    g.fill(window);
                }
            }
        }
        g.setColor(INK);
        final Rectangle tower = new Rectangle(814, 291, 112, 298);
        g.fill(tower);
        final Rectangle cornice = new Rectangle(801, 281, 138, 14);
        g.fill(cornice);
        final Polygon roof =
                new Polygon(new int[] {798, centerX, 941}, new int[] {282, 194,
                        282}, 3);
        g.fillPolygon(roof);
        g.setColor(GOLD);
        final Ellipse2D dial = new Ellipse2D.Double(842, 313, 56, 56);
        g.fill(dial);
        g.setColor(INK);
        g.drawLine(centerX, centerY, centerX, minuteTipY);
        g.drawLine(centerX, centerY, hourTipX, hourTipY);
        for (int y = topRow; y < bottom; y += rowStep) {
            for (int x = firstColumn; x < rightLimit; x += columnStep) {
                g.setColor(rescued ? GOLD : EDGE);
                final Rectangle towerWindow = new Rectangle(x, y, 12, 22);
                g.fill(towerWindow);
            }
        }
        g.setColor(INK);
        final Rectangle ground = new Rectangle(0, 566, VIEW_WIDTH, 154);
        g.fill(ground);
        if (!rescued) {
            Stage.rain(g, VIEW_WIDTH, VIEW_HEIGHT, tick);
        }
        final GradientPaint shade = new GradientPaint(0, 0, INK, 860, 0,
                new Color(8, 19, 33, 0));
        g.setPaint(shade);
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        final Caption endingNumber = new Caption(102, 178, 20);
        endingNumber.draw(g, rescued ? "02  /  隐藏结局" : "01  /  普通结局", AQUA);
        final Caption endingTitle = new Caption(99, 277, 64);
        endingTitle.draw(g, rescued ? "最后一盏灯" : "破晓", GOLD);
        wrap(
                g,
                message.substring(message.indexOf("。") + 1),
                storyX,
                storyY,
                storyWidth,
                storySize,
                WHITE);
        final Rectangle replayBox = new Rectangle(104, 572, 200, 54);
        button(g, "再次夜巡", replayBox, true, this::start);
        final Rectangle returnTitleBox = new Rectangle(321, 572, 200, 54);
        button(
                g,
                "返回标题",
                returnTitleBox,
                false,
                () -> {
                    screen = "title";
                });
    }

    /**
     * 说话人头像与场景分离，避免遮挡出口.
     *
     * @param g 绘图上下文
     */
    void dialogue(final Graphics2D g) {
        final int withPortrait = 125;
        final int noPortrait = 38;
        final int tapeId = 7;
        final int tapeX = 52;
        final int tapeY = 610;
        final int lineY = 606;
        final int rightEdge = 918;
        final int longMessage = 77;
        final int small = 16;
        final int normal = 18;

        boolean worker = message.startsWith("周放");
        boolean reader = message.startsWith("小满");
        boolean speaking =
                worker
                        || reader
                        || message.startsWith("林遥")
                        || message.startsWith("对讲机")
                        || message.startsWith("磁带");
        final int leftEdge = speaking ? withPortrait : noPortrait;
        if (speaking) {
            g.setColor(EDGE);
            final Rectangle frameBorder = new Rectangle(31, 584, 76, 80);
            g.fill(frameBorder);
            final Color portraitBackground = new Color(0x14273e);
            g.setColor(portraitBackground);
            final Rectangle portrait = new Rectangle(33, 586, 72, 76);
            g.fill(portrait);
            if (worker || reader || message.startsWith("林遥")) {
                final Color clothing =
                        worker ? new Color(WORKER_COAT) : reader
                                ? new Color(READER_COAT) : AQUA;
                g.setColor(clothing);
                final Rectangle coat = new Rectangle(46, 638, 47, 24);
                g.fill(coat);
                final Color skin = new Color(0xefb889);
                g.setColor(skin);
                final Rectangle face = new Rectangle(51, 607, 35, 31);
                g.fill(face);
                g.setColor(INK);
                final Rectangle fringe = new Rectangle(46, 597, 45, 14);
                g.fill(fringe);
                final Rectangle leftHair = new Rectangle(43, 605, 10, 37);
                g.fill(leftHair);
                final Rectangle rightHair = new Rectangle(85, 604, 9, 34);
                g.fill(rightHair);
                final Rectangle leftEye = new Rectangle(58, 618, 5, 5);
                g.fill(leftEye);
                final Rectangle rightEye = new Rectangle(76, 618, 5, 5);
                g.fill(rightEye);
                final Color collar = new Color(0xce665b);
                g.setColor(collar);
                final Rectangle scarf = new Rectangle(51, 636, 37, 7);
                g.fill(scarf);
                if (worker) {
                    g.setColor(GOLD);
                    final Rectangle hat = new Rectangle(45, 594, 46, 13);
                    g.fill(hat);
                    final Rectangle brim = new Rectangle(41, 607, 55, 5);
                    g.fill(brim);
                } else if (reader) {
                    g.setColor(INK);
                    final Rectangle leftLens = new Rectangle(54, 616, 13, 10);
                    g.draw(leftLens);
                    final Rectangle rightLens = new Rectangle(72, 616, 13, 10);
                    g.draw(rightLens);
                    final int bridgeY = 619;
                    g.drawLine(leftLens.x + leftLens.width, bridgeY,
                            rightLens.x, bridgeY);
                }
            } else {
                icon(g, tapeId, tapeX, tapeY);
            }
        }
        wrap(
                g,
                message,
                leftEdge,
                lineY,
                rightEdge - leftEdge,
                message.length() > longMessage ? small : normal,
                WHITE);
    }

    /**
     * 让提示文字与图形按钮对应.
     *
     * @param source 命令行提示
     * @return 处理后的界面文字
     */
    String guide(final String source) {
        final String[][] terms = {
            {"go south", "向南"},
            {"go north", "向北"},
            {"go east", "向东"},
            {"go west", "向西"},
            {"take cookie", "拾取饼干"},
            {"eat cookie", "食用饼干"},
            {"take battery", "拾取电池"},
            {"take key", "拾取钥匙"},
            {"use key", "使用钥匙"},
            {"use tape", "播放磁带"},
            {"use battery", "安装电池"},
            {"use torch", "使用手电筒"},
            {"drop all", "全部放下"},
            {"code 四位密码", "四位密码"},
            {"输入 leave", "选择离校"},
            {"输入 talk", "点击交谈"},
            {"用 talk", "通过交谈"},
            {"battery", "电池"},
            {"cookie", "饼干"},
            {"torch", "手电筒"},
            {"tape", "磁带"},
            {"key", "钥匙"},
            {"items", "背包"},
            {"look", "查看物品"},
            {"back", "回退"}
        };
        String s =
                source.replace("在实验室输入 use key", "在实验室打开背包，使用钥匙")
                        .replace("去办公室拿 key", "去办公室拿钥匙")
                        .replace("去酒吧用 talk 向林遥打听求救声。", "到酒吧与林遥交谈，打听求救声。")
                        .replace("输入 use battery", "在背包中安装电池")
                        .replace("（eat cookie）", "")
                        .replace("（take cookie）", "")
                        .replace("，输入 talk", "，点击交谈");
        for (String[] pair : terms) {
            s = s.replace(pair[0], pair[1]);
        }
        return s.replace("输入使用", "使用")
                .replace("输入 安装", "安装")
                .replace("输入 使用", "使用")
                .replace("输入 四位", "输入四位")
                .replace("通过交谈 向", "通过交谈向")
                .replace("输入 向", "向");
    }

    /**
     * 房间线索和任务按钮始终可用.
     *
     * @param g 绘图上下文
     */
    void panel(final Graphics2D g) {
        final int prefixLength = 3;
        final int stageCount = 4;
        final int taskLeft = 970;
        final int taskTop = 186;
        final int taskWidth = 256;
        final int taskSize = 17;
        final int hintTop = 276;
        final int hintSize = 16;

        Adventure story = game.story();
        Player p = game.getPlayer();
        final Color panelColor = new Color(14, 32, 48);
        g.setColor(panelColor);
        final Rectangle sidebar = new Rectangle(948, 90, 302, 604);
        g.fill(sidebar);
        final Caption journal = new Caption(taskLeft, 132, 24);
        journal.draw(g, "夜巡手记", WHITE);
        String[] tasks = guide(story.task()).split("\n");
        final Caption progressText = new Caption(1193, 132, 18);
        progressText.draw(g, tasks[0].substring(0, prefixLength), AQUA);
        for (int i = 0; i < stageCount; i++) {
            g.setColor(i < tasks[0].charAt(0) - '0' ? GOLD : EDGE);
            final Rectangle progress = new Rectangle(taskLeft + i * 66, 151, 60,
                    4);
            g.fill(progress);
        }
        wrap(
                g,
                tasks[0].substring(prefixLength + 1),
                taskLeft,
                taskTop,
                taskWidth,
                taskSize,
                WHITE);
        if (tasks.length > 1) {
            wrap(g, tasks[1], taskLeft, hintTop, taskWidth, hintSize, AQUA);
        }
        final Caption count = new Caption(taskLeft, 382, taskSize);
        count.draw(g, "现场物品   " + room().getItems().size(), SOFT);
        final Caption load = new Caption(1166, 382, hintSize);
        load.draw(g, p.getWeight() + " / " + p.getCapacity(), GOLD);
        final Rectangle pickupBox = new Rectangle(968, 400, 126, 44);
        button(g, "拾取  E", pickupBox, !room().getItems().isEmpty(),
                () -> open("floor"));
        final Rectangle bagBox = new Rectangle(1104, 400, 126, 44);
        button(g, "背包  B", bagBox, false, () -> open("bag"));
        final Rectangle mapBox = new Rectangle(968, 456, 126, 44);
        button(g, "地图  M", mapBox, false, () -> open("map"));
        final Rectangle historyBox = new Rectangle(1104, 456, 126, 44);
        button(g, "回退  R", historyBox, false, this::back);
        final Rectangle talkBox = new Rectangle(968, 512, 126, 44);
        button(g, "交谈  T", talkBox, Stage.hasNpc(name(room())),
                () -> say(story.talk()));
        final Rectangle hintBox = new Rectangle(1104, 512, 126, 44);
        button(g, "提示  H", hintBox, false, () -> say(story.hint()));
        if (room() == game.campus().radio) {
            final Rectangle unlockBox = new Rectangle(968, 569, 262, 45);
            button(g, "输入门禁密码", unlockBox, true, () -> open("code"));
        } else if (room() == game.campus().outside) {
            final Rectangle exitBox = new Rectangle(968, 569, 262, 45);
            button(g, "确认离校", exitBox, true, () -> open("leave"));
        } else {
            final Rectangle inspectBox = new Rectangle(968, 569, 262, 45);
            button(g, "查看现场", inspectBox, false, this::inspect);
        }
        final Rectangle pauseBox = new Rectangle(968, 631, 262, 43);
        button(g, "暂停   ESC", pauseBox, false, () -> open("pause"));
        final Rectangle fullscreenBox = new Rectangle(860, 24, 126, 40);
        button(g, full ? "窗口  F11" : "全屏  F11", fullscreenBox, false,
                this::toggleWindow);
        final Rectangle soundBox = new Rectangle(1120, 24, 130, 40);
        button(g, audio.label(), soundBox, false, audio::toggle);
        final Caption power = new Caption(1012, 50, 17);
        power.draw(
                g, game.story().powered() ? "应急供电" : "停电中",
                        game.story().powered() ? AQUA : GOLD);
        if (tick < noticeUntil) {
            g.setColor(INK);
            final Rectangle notice = new Rectangle(265, 158, 425, 56);
            g.fill(notice);
            final Caption status = new Caption(313, 195, 22);
            status.draw(g, "验证成功   /   正门门禁已解除", AQUA);
        }
        if (!overlay.isEmpty()) {
            modal(g);
        }
    }

    /** 重新查看场景. */
    void inspect() {
        message = room().getShortDescription().split(" · ", 2)[1]
                .replace(" (computing lab)", "");
    }

    /** 回退沿用玩家的移动栈. */
    void back() {
        if (game.getPlayer().back()) {
            arrive();
        } else {
            say("已经回到了最初的位置。");
        }
    }

    /**
     * 打开浮层时停止移动.
     *
     * @param page 打开的面板
     */
    void open(final String page) {
        keys.clear();
        overlay = page;
        feedback = "";
        code = "";
    }

    /**
     * 返回场景并显示操作反馈.
     *
     * @param line 交互结果
     */
    void say(final String line) {
        open("");
        message = guide(line);
    }

    /** 只在正门执行离校判定. */
    void leave() {
        say(game.story().leave());
        if (game.story().finished()) {
            screen = "ending";
        }
    }

    /**
     * 处理密码键盘，输错可重试.
     *
     * @param value 按键内容
     */
    void type(final String value) {
        if (value.equals("确认")) {
            if (code.length() != PIN_LENGTH) {
                feedback = "请输入完整的四位数字";
                return;
            }
            String result = game.story().code(code);
            if (game.story().released()) {
                say("验证成功 · 门禁已解除。回到大学正门即可离校。");
                noticeUntil = tick + NOTICE_FRAMES;
            } else {
                feedback = result;
                code = "";
            }
        } else {
            feedback = "";
            if (value.equals("清除")) {
                code = "";
            } else if (code.length() < PIN_LENGTH) {
                code += value;
            }
        }
    }

    /**
     * 统一绘制背包、地图、暂停和密码面板.
     *
     * @param g 绘图上下文
     */
    void modal(final Graphics2D g) {
        final int bodyX = 310;
        final int helpY = 212;
        final int bodyWidth = 640;
        final int helpSize = 19;
        final int objectiveY = 215;
        final int objectiveSize = 18;
        final int columns = 3;

        targets.clear();
        final Color veil = new Color(1, 7, 16, 190);
        g.setColor(veil);
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        g.setColor(EDGE);
        final Rectangle border = new Rectangle(214, 50, 852, 620);
        g.fill(border);
        g.setColor(INK);
        final Rectangle sheet = new Rectangle(216, 52, 848, 616);
        g.fill(sheet);
        final Rectangle closeBox = new Rectangle(919, 75, 118, 38);
        button(g, "返回  Esc", closeBox, false, () -> open(""));
        switch (overlay) {
            case "map":
                final Caption mapTitle = new Caption(252, 108, 25);
                mapTitle.draw(g, "校园地图    /    已探索区域", GOLD);
                drawMap(g);
                break;

            case "pause":
                final Caption pauseTitle = new Caption(252, 108, 25);
                pauseTitle.draw(g, "夜巡暂停", GOLD);
                wrap(
                        g,
                        "方向键或 WASD 移动，也可以点击场景出口。拾取物品后，在背包中使用。任务卡会提示下一步。",
                        bodyX,
                        helpY,
                        bodyWidth,
                        helpSize,
                        WHITE);
                final Rectangle resumeBox = new Rectangle(484, 322, 312, 52);
                button(g, "继续游戏", resumeBox, true, () -> open(""));
                final Rectangle restartBox = new Rectangle(484, 397, 312, 52);
                button(g, "重新开始", restartBox, false, this::start);
                final Rectangle homeBox = new Rectangle(484, 472, 312, 52);
                button(
                        g,
                        "回到标题",
                        homeBox,
                        false,
                        () -> {
                            open("");
                            screen = "title";
                        });
                break;

            case "leave":
                final Caption exitTitle = new Caption(252, 108, 25);
                exitTitle.draw(g, "大学正门   /   离校确认", GOLD);
                wrap(
                        g,
                        guide(game.story().task()),
                        bodyX,
                        objectiveY,
                        bodyWidth,
                        objectiveSize,
                        WHITE);
                final Caption warning = new Caption(bodyX, 360, helpSize);
                warning.draw(g, "离校后将结束本次探索。", SOFT);
                final Rectangle exploreBox = new Rectangle(bodyX, 430, 260, 54);
                button(g, "继续探索", exploreBox, false, () -> open(""));
                final Rectangle leaveBox = new Rectangle(635, 430, 260, 54);
                button(g, "尝试离校", leaveBox, true, this::leave);
                break;

            case "code":
                final Caption pinTitle = new Caption(252, 108, 25);
                pinTitle.draw(g, "广播站    /    门禁控制台", GOLD);
                final Caption prompt = new Caption(537, 168, 20);
                prompt.draw(g, "停电时刻    HH MM", SOFT);
                final Caption digits = new Caption(573, 233, 46);
                digits.draw(g, (code + "____").substring(0, PIN_LENGTH), AQUA);
                final Color errorColor = new Color(255, 158, 111);
                final Caption error = new Caption(432, 262, 17);
                error.draw(g, feedback, errorColor);
                final String[] labels = {
                    "1", "2", "3",
                    "4", "5", "6",
                    "7", "8", "9",
                    "清除", "0", "确认"
                };
                for (int i = 0; i < labels.length; i++) {
                    final String digit = labels[i];
                    final Rectangle keypadBox =
                            new Rectangle(
                                    431 + 142 * (i % columns),
                                    276 + 83 * (i / columns), 132, 72);
                    button(g, digit, keypadBox, i == labels.length - 1,
                            () -> type(digit));
                }
                break;

            default:
                inventory(g, overlay.equals("bag"));
        }
    }

    /**
     * 绘制已探索的房间和连接线，未解锁的暗门不显示.
     *
     * @param g 绘图上下文
     */
    void drawMap(final Graphics2D g) {
        final int centerX = 316;
        final int centerY = 219;
        final int columnStep = 162;
        final int rowStep = 112;

        Campus c = game.campus();
        Room[] rooms = {
            c.archive,
            c.radio,
            c.tower,
            c.garden,
            c.pub,
            c.outside,
            c.theater,
            c.library,
            c.workshop,
            c.lab,
            c.office,
            c.power
        };
        final int[] col = {0, 1, 3, 0, 1, 2, 3, 4, 1, 2, 3, 2};
        final int[] row = {0, 0, 0, 1, 1, 1, 1, 1, 2, 2, 2, 3};
        for (int i = 0; i < rooms.length; i++) {
            if (!game.story().seen(rooms[i])) {
                continue;
            }
            for (String d : dirs) {
                int j = Arrays.asList(rooms).indexOf(rooms[i].getExit(d));
                if (j < 0 || !game.story().seen(rooms[j])) {
                    continue;
                }
                g.setColor(EDGE);
                g.drawLine(
                        centerX + col[i] * columnStep,
                        centerY + row[i] * rowStep,
                        centerX + col[j] * columnStep,
                        centerY + row[j] * rowStep);
            }
        }
        for (int i = 0; i < rooms.length; i++) {
            if (!game.story().seen(rooms[i])) {
                continue;
            }
            final int a = 244 + col[i] * columnStep;
            final int b = 193 + row[i] * rowStep;
            boolean here = room() == rooms[i];
            g.setColor(here ? GOLD : EDGE);
            final Rectangle tile = new Rectangle(a, b, 144, 52);
            g.fill(tile);
            final Caption roomLabel = new Caption(a + 13, b + 32, 16);
            roomLabel.draw(g, name(rooms[i]), here ? INK : WHITE);
        }
        final Caption legend = new Caption(255, 631, 16);
        legend.draw(g, "金色标记为当前位置。返回场景后点击方向牌移动。", SOFT);
    }

    /**
     * 物品上限为全校八件，全部放在同一房间时仍可操作.
     *
     * @param g 绘图上下文
     * @param bag 是否显示背包
     */
    void inventory(final Graphics2D g, final boolean bag) {
        final int iconX = 268;
        final int iconInset = 9;
        final int rowStep = 55;

        Player p = game.getPlayer();
        final Caption inventoryTitle = new Caption(250, 108, 25);
        inventoryTitle.draw(g, bag ? "随身背包" : "现场物品   /   " + name(room()),
                GOLD);
        final Caption loadLabel = new Caption(710, 105, 17);
        loadLabel.draw(g, "负重   " + p.getWeight() + " / " + p.getCapacity(),
                AQUA);
        java.util.List<Item> list = bag ? p.getItems() : room().getItems();
        if (list.isEmpty()) {
            final Caption empty = new Caption(251, 203, 20);
            empty.draw(g, bag ? "背包还是空的。" : "这里没有可拾取的物品。", SOFT);
        }
        final int firstRow = 142;
        int y = firstRow;
        for (Item item : list) {
            int id = Arrays.asList(IDS).indexOf(item.getName());
            final Color rowColor = new Color(17, 37, 53);
            g.setColor(rowColor);
            final Rectangle itemRow = new Rectangle(248, y, 784, 49);
            g.fill(itemRow);
            icon(g, id, iconX, y + iconInset);
            final Caption itemName = new Caption(321, y + 32, 18);
            itemName.draw(g, NAMES[id], WHITE);
            final Caption itemWeight = new Caption(507, y + 31, 16);
            itemWeight.draw(g, "重量   " + item.getWeight(), SOFT);
            String key = item.getName();
            if (bag) {
                final Rectangle dropBox = new Rectangle(748, y + 5, 124, 39);
                button(
                        g,
                        "放下",
                        dropBox,
                        false,
                        () -> {
                            p.drop(key);
                            say("已放下" + NAMES[id]);
                        });
                final Rectangle useBox = new Rectangle(883, y + 5, 135, 39);
                button(g, id == 2 ? "食用" : "使用", useBox, true, () -> use(id));
            } else {
                final Rectangle takeBox = new Rectangle(883, y + 5, 135, 39);
                button(
                        g,
                        "拾取",
                        takeBox,
                        true,
                        () -> {
                            int weight = p.getWeight();
                            p.take(key);
                            say(
                                    p.getWeight() > weight
                                            ? (id == 2
                                                    ? "已拾取魔法饼干。在背包食用后，负重上限增加 5。"
                                                    : "已拾取" + NAMES[id])
                                            : "负重不足。请先放下一些物品。");
                        });
            }
            y += rowStep;
        }
        if (bag && !list.isEmpty()) {
            final Rectangle dropAllBox = new Rectangle(864, 599, 166, 44);
            button(
                    g,
                    "全部放下",
                    dropAllBox,
                    false,
                    () -> {
                        p.drop("all");
                        say("物品已放到当前房间。");
                    });
        }
    }

    /**
     * 背包动作调用原有玩家和剧情逻辑.
     *
     * @param id 物品编号
     */
    void use(final int id) {
        final int bookId = 5;
        final int mugId = 6;

        switch (id) {
            case 0:
                open("map");
                break;

            case 2:
                game.getPlayer().eat("cookie");
                say("魔法饼干带来一阵暖意。负重上限提升至 15。");
                break;

            case bookId:
                say("笔记上画着一只钟，旁边写着 HHMM。");
                break;

            case mugId:
                say("杯底刻着一行小字：雨停之前，留一盏灯。");
                break;

            default:
                say(game.story().use(IDS[id]));
        }
    }

    /**
     * 八种独立的像素物品图标.
     *
     * @param g 绘图上下文
     * @param id 物品编号
     * @param x 横坐标
     * @param y 纵坐标
     */
    static void icon(final Graphics2D g, final int id, final int x,
            final int y) {
        final int pixelSize = 5;

        final String[] sprites = {
            "1110111/1211121/1221221/1211121/1110111",
            "0000111/0001221/0001211/0011100/0111000/0110000",
            "0011100/0121110/1111211/1211111/0111210/0011100",
            "0011100/0111110/0122210/0112110/0122210/0111110",
            "0111000/1101100/0111111/0000101",
            "0111110/0122210/0111110/0122210/0111110/0222220",
            "1111100/1222111/1222101/1222111/0111000",
            "1111111/1221221/1221221/1111111/0122210"
        };
        String[] rows = sprites[id].split("/");
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                char pixel = rows[j].charAt(i);
                if (pixel == '0') {
                    continue;
                }
                g.setColor(pixel == '2' ? INK : id % 2 == 0 ? GOLD : AQUA);
                g.fillRect(x + pixelSize * i, y + pixelSize * j, pixelSize,
                        pixelSize);
            }
        }
    }
    /** 切换无边框全屏，退出时恢复原窗口. */
    private void toggleWindow() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame == null) {
            return;
        }
        Rectangle bounds = frame.getGraphicsConfiguration().getBounds();
        if (!full) {
            previous = frame.getBounds();
            oldState = frame.getExtendedState();
        }
        full = !full;
        frame.dispose();
        frame.setUndecorated(full);
        frame.setExtendedState(JFrame.NORMAL);
        frame.setBounds(full ? bounds : previous);
        frame.setVisible(true);
        if (!full) {
            frame.setExtendedState(oldState);
        }
        requestFocusInWindow();
    }
    /**
     * 读取当前房间.
     *
     * @return 当前位置
     */
    Room room() {
        return game.getPlayer().getRoom();
    }

    /**
     * 查询房间的显示名称.
     *
     * @return 指定地点的名称
     * @param r 待查询的房间
     */
    String name(final Room r) {
        return game.campus().name(r);
    }

    /** 开始独立的新一局. */
    void start() {
        noticeUntil = 0;
        game = new Game();
        screen = "play";
        keys.clear();
        overlay = "";
        code = "";
        arrive();
        message = "你是值班学生周澈。停电后，收音机里断断续续传来求救声。先去南边的实验室看看。";
    }

    /** 重设入场坐标并呈现房间线索. */
    void arrive() {
        final int arrivalDelay = 10;

        playerX = SPAWN_X;
        playerY = SPAWN_Y;
        cooldown = arrivalDelay;
        keys.clear();
        message = room().getShortDescription().split(" · ", 2)[1]
                .replace(" (computing lab)", "");
    }

    /**
     * 沿地图已有的出口移动.
     *
     * @param index 方向序号
     */
    void travel(final int index) {
        if (room().getExit(dirs[index]) == null) {
            return;
        }
        audio.play("door");
        game.move(dirs[index]);
        arrive();
    }

    /**
     * 处理当前页面的按键.
     *
     * @param input 按下的键码
     */
    void press(final int input) {
        if (input == KeyEvent.VK_F11) {
            toggleWindow();
            return;
        }
        if (screen.equals("title")) {
            if (input == KeyEvent.VK_ENTER) {
                start();
            }
            return;
        }
        if (screen.equals("ending")) {
            if (input == KeyEvent.VK_ESCAPE
                    || input == KeyEvent.VK_ENTER) {
                screen = "title";
            }
            return;
        }
        if (input == KeyEvent.VK_ESCAPE) {
            open(overlay.isEmpty() ? "pause" : "");
            return;
        }
        if (overlay.equals("code")) {
            if (input >= KeyEvent.VK_NUMPAD0
                    && input <= KeyEvent.VK_NUMPAD9) {
                type("" + (input - KeyEvent.VK_NUMPAD0));
            }
            if (input >= KeyEvent.VK_0 && input <= KeyEvent.VK_9) {
                type("" + (input - KeyEvent.VK_0));
            }
            if (input == KeyEvent.VK_ENTER) {
                type("确认");
            }
            if (input == KeyEvent.VK_BACK_SPACE) {
                type("清除");
            }
        }
        if (!overlay.isEmpty()) {
            return;
        }
        switch (input) {
            case KeyEvent.VK_E:
                open("floor");
                break;

            case KeyEvent.VK_B:
                open("bag");
                break;

            case KeyEvent.VK_M:
                open("map");
                break;

            case KeyEvent.VK_R:
                back();
                break;

            case KeyEvent.VK_T:
                say(game.story().talk());
                break;

            case KeyEvent.VK_H:
                say(game.story().hint());
                break;

            case KeyEvent.VK_SPACE:
                inspect();
                break;

            default:
                break;
        }
    }

    /**
     * 将同一方向的两个按键合并，即使同时按下也只移动一步.
     *
     * @param letter 字母键
     * @param arrow 方向键
     * @return 任一按下时为 1，否则为 0
     */
    private int held(final int letter, final int arrow) {
        return keys.contains(letter) || keys.contains(arrow) ? 1 : 0;
    }

    /** 以人物脚下的位置做碰撞检测，按物件轮廓分轴滑动. */
    void updateWalk() {
        final int stepFrames = 12;
        final int strideFrames = stepFrames / 2;
        final int westEdge = 10;
        final int eastEdge = 290;
        final int northEdge = 49;
        final int southEdge = 147;
        final int verticalTolerance = 24;
        final int horizontalTolerance = 13;
        final int westIndex = 3;

        phase = 0;
        if (!screen.equals("play") || !overlay.isEmpty()) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int vx = held(KeyEvent.VK_D, KeyEvent.VK_RIGHT)
                - held(KeyEvent.VK_A, KeyEvent.VK_LEFT);
        int vy = held(KeyEvent.VK_S, KeyEvent.VK_DOWN)
                - held(KeyEvent.VK_W, KeyEvent.VK_UP);
        if (vx == 0 && vy == 0) {
            return;
        }
        if (vx != 0) {
            left = vx < 0;
        }
        if (tick % stepFrames == 0) {
            audio.play("step");
        }
        phase = 1 + (tick / strideFrames) % 2;
        int a = playerX + vx * 2;
        int b = playerY + vy * 2;
        String here = name(room());
        a = Math.max(westEdge, Math.min(eastEdge, a));
        b = Math.max(northEdge, Math.min(southEdge, b));
        if (stage.free(here, a, playerY)) {
            playerX = a;
        }
        if (stage.free(here, playerX, b)) {
            playerY = b;
        }
        if (Math.abs(playerX - SPAWN_X) <= verticalTolerance) {
            if (playerY == northEdge && vy < 0) {
                travel(0);
            } else if (playerY == southEdge && vy > 0) {
                travel(2);
            }
        }
        if (Math.abs(playerY - SPAWN_Y) <= horizontalTolerance) {
            if (playerX == eastEdge && vx > 0) {
                travel(1);
            } else if (playerX == westEdge && vx < 0) {
                travel(westIndex);
            }
        }
    }

    /**
     * 刷新房间、方向和当前位置.
     *
     * @param g 绘图上下文
     */
    void play(final Graphics2D g) {
        final Caption logo = new Caption(30, 53, 27);
        logo.draw(g, "最后一盏灯", GOLD);
        final Caption location = new Caption(208, 53, 22);
        location.draw(g, "/    " + name(room()), WHITE);
        stage.paint(
                g,
                name(room()),
                playerX,
                playerY,
                phase,
                left,
                tick,
                game.story().powered(),
                game.getPlayer().getItems().stream()
                        .anyMatch(item -> item.getName().equals("torch")));
        if (Stage.hasNpc(name(room()))) {
            final Rectangle npcBox = new Rectangle(579, 240, 60, 90);
            targets.put(npcBox, () -> say(game.story().talk()));
        }
        int k = 0;
        final double middle = (room().getItems().size() - 1) / 2.0;
        for (Item item : room().getItems()) {
            final int ix = 465 + (int) ((k - middle) * 49);
            final int iy = 412 + (int) (3 * Math.sin(tick * 0.1 + k));
            final Color itemShade = new Color(4, 12, 24, 210);
            g.setColor(itemShade);
            final Rectangle itemBox = new Rectangle(ix - 5, iy - 5, 44, 43);
            g.fill(itemBox);
            icon(g, Arrays.asList(IDS).indexOf(item.getName()), ix, iy);
            targets.put(itemBox, () -> open("floor"));
            k++;
        }
        final int[] bx = {410, 786, 410, 38};
        final int[] by = {96, 332, 519, 332};
        for (int i = 0; i < dirs.length; i++) {
            Room next = room().getExit(dirs[i]);
            int direction = i;
            if (next != null) {
                final Rectangle directionSignBox = new Rectangle(bx[i], by[i],
                        136, 37);
                button(
                        g,
                        compass[i] + " · " + name(next),
                        directionSignBox,
                        false,
                        () -> travel(direction));
            }
        }
        dialogue(g);
        final Caption controls = new Caption(38, 694, 16);
        controls.draw(g, "WASD  移动     /     点击方向牌切换地点     /     空格  重看线索",
                SOFT);
        panel(g);
    }

    /** {@inheritDoc} */
    @Override
    protected void paintComponent(final Graphics raw) {
        super.paintComponent(raw);
        Graphics2D g = (Graphics2D) raw.create();
        scale = Math.min(getWidth() / (double) VIEW_WIDTH,
                getHeight() / (double) VIEW_HEIGHT);
        dx = (int) ((getWidth() - VIEW_WIDTH * scale) / 2);
        dy = (int) ((getHeight() - VIEW_HEIGHT * scale) / 2);
        g.translate(dx, dy);
        g.scale(scale, scale);
        g.clipRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        targets.clear();
        if (screen.equals("play")) {
            play(g);
        } else if (screen.equals("ending")) {
            ending(g);
        } else {
            title(g);
        }
        g.dispose();
    }

    /**
     * 绘制文字，字号按逻辑像素指定.
     *
     * @param g 绘图上下文
     * @param s 待绘制或转换的文字
     * @param x 横坐标
     * @param y 纵坐标
     * @param size 字号
     * @param color 绘制颜色
     */
    static void text(
            final Graphics2D g,
            final String s,
            final int x,
            final int y,
            final int size,
            final Color color) {
        final int boldThreshold = 22;

        g.setFont(
                new Font("Microsoft YaHei", size >= boldThreshold
                        ? Font.BOLD : Font.PLAIN, size));
        g.setColor(color);
        g.drawString(s, x, y);
    }

    /**
     * 在限定宽度内逐字换行，返回下一个基线位置.
     *
     * @param g 绘图上下文
     * @param s 待绘制或转换的文字
     * @param x 横坐标
     * @param baseline 首行基线
     * @param width 画布宽度
     * @param size 字号
     * @param color 绘制颜色
     * @return 下一行基线
     */
    static int wrap(
            final Graphics2D g,
            final String s,
            final int x,
            final int baseline,
            final int width,
            final int size,
            final Color color) {
        final int lineSpacing = 9;

        int y = baseline;
        String line = "";
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, size));
        for (char c : s.toCharArray()) {
            if (c == '\n' || g.getFontMetrics().stringWidth(line + c) > width) {
                text(g, line, x, y, size, color);
                y += size + lineSpacing;
                line = "";
            }
            if (c != '\n') {
                line += c;
            }
        }
        text(g, line, x, y, size, color);
        return y + size + lineSpacing;
    }

    /**
     * 绘制可点击的像素边框按钮.
     *
     * @param g 绘图上下文
     * @param label 按钮文字
     * @param box 共享的绘制和点击边界
     * @param primary 是否为重点操作
     * @param action 点击回调
     */
    void button(
            final Graphics2D g,
            final String label,
            final Rectangle box,
            final boolean primary,
            final Runnable action) {
        final int tallHeight = 50;
        final int largeFont = 20;
        final int smallFont = 16;
        final int baselineDivisor = 3;

        int x = box.x;
        int y = box.y;
        int w = box.width;
        int h = box.height;
        targets.put(box, action);
        boolean hot = box.contains(mx, my);
        g.setColor(hot ? WHITE : primary ? GOLD : EDGE);
        g.fillRect(x, y, w, h);
        final Color buttonFill = hot ? WHITE : primary ? GOLD : BUTTON_FILL;
        g.setColor(buttonFill);
        g.fillRect(x + 1, y + 1, w - 2, h - 2);
        final int size = h >= tallHeight ? largeFont : smallFont;
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, size));
        text(
                g,
                label,
                x + (w - g.getFontMetrics().stringWidth(label)) / 2,
                y + h / 2 + size / baselineDivisor,
                size,
                hot || primary ? INK : WHITE);
    }

    /**
     * 将题名留在树影下，不遮挡钟楼和人物.
     *
     * @param g 绘图上下文
     */
    void title(final Graphics2D g) {
        final int headingSize = 83;
        final int headingX = 81;
        final int headingY = 255;

        g.drawImage(night, 0, 0, VIEW_WIDTH, VIEW_HEIGHT, null);
        final GradientPaint titleShade =
                new GradientPaint(0, 0, new Color(1, 10, 23, 231), 780, 0,
                        new Color(2, 13, 26, 0));
        g.setPaint(titleShade);
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        Stage.rain(g, VIEW_WIDTH, VIEW_HEIGHT, tick);
        final Rectangle fullscreenBox = new Rectangle(860, 24, 126, 40);
        button(g, full ? "窗口  F11" : "全屏  F11", fullscreenBox, false,
                this::toggleWindow);
        final Rectangle soundBox = new Rectangle(1120, 24, 130, 40);
        button(g, audio.label(), soundBox, false, audio::toggle);
        final Caption subtitle = new Caption(88, 125, 16);
        subtitle.draw(g, "WORLD OF ZUUL    /    夜 巡 档 案", AQUA);
        g.setColor(GOLD);
        final Rectangle underline = new Rectangle(90, 154, 48, 4);
        g.fill(underline);
        g.setFont(new Font("SimSun", Font.BOLD, headingSize));
        g.setColor(WHITE);
        g.drawString("最后一盏灯", headingX, headingY);
        final Caption englishTitle = new Caption(91, 303, 21);
        englishTitle.draw(g, "T H E    L A S T    L I G H T", GOLD);
        final Caption intro = new Caption(90, 372, 18);
        intro.draw(g, "暴雨切断了校园的电源。广播里，还有人在呼救。", WHITE);
        final Rectangle startBox = new Rectangle(90, 432, 234, 56);
        button(g, "开始夜巡     ›", startBox, true, this::start);
        final Rectangle quitBox = new Rectangle(90, 504, 234, 52);
        button(g, "退出游戏", quitBox, false, () -> System.exit(0));
        final Caption shortcuts = new Caption(90, 660, 15);
        shortcuts.draw(g, "ENTER   开始     /     ESC   暂停", SOFT);
    }

    /**
     * 在事件线程中创建主窗口.
     *
     * @param args 不使用命令行参数，命令行模式仍从 Main 启动
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(
                () -> {
                    JFrame frame = new JFrame("最后一盏灯   /   The Last Light");
                    Lantern app = new Lantern();
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    frame.setContentPane(app);
                    frame.pack();
                    Rectangle bounds =
                            GraphicsEnvironment.getLocalGraphicsEnvironment()
                                    .getMaximumWindowBounds();
                    frame.setSize(
                            Math.min(bounds.width, frame.getWidth()),
                            Math.min(bounds.height, frame.getHeight()));
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    app.requestFocusInWindow();
                    app.clock.start();
                });
    }

    /**
     * 读取当前游戏实例.
     *
     * @return 当前游戏实例
     */
    Game game() {
        return game;
    }

    /**
     * 读取场景绘制与碰撞检测.
     *
     * @return 场景绘制与碰撞检测
     */
    Stage stage() {
        return stage;
    }

    /**
     * 读取当前对话或提示文字.
     *
     * @return 当前对话或提示文字
     */
    String message() {
        return message;
    }

    /**
     * 读取门禁输入反馈.
     *
     * @return 门禁输入反馈
     */
    String feedback() {
        return feedback;
    }

    /**
     * 读取门禁输入缓冲区.
     *
     * @return 门禁输入缓冲区
     */
    String code() {
        return code;
    }

    /**
     * 读取当前主页面.
     *
     * @return 当前主页面
     */
    String screen() {
        return screen;
    }
}
