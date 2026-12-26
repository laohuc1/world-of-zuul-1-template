package cn.edu.whut.sept.zuul;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.SwingUtilities;

/** 在无显示器的环境中绘制窗口并按实际按钮位置点击，验证两条路线. */
public final class LanternTest {
    /** 待测窗口. */
    private final Lantern app = new Lantern();
    /** 无显示器环境下的离屏画布. */
    private final BufferedImage image = new BufferedImage(1280, 720,
            BufferedImage.TYPE_INT_RGB);

    /** 创建独立的图形测试窗口. */
    private LanternTest() {
        app.setSize(image.getWidth(), image.getHeight());
    }

    /**
     * 点击控件前重新渲染，确保命中当前界面的操作.
     *
     * @param point 控件内部的测试点
     */
    private void click(final Point point) {
        Graphics2D g = image.createGraphics();
        app.paint(g);
        g.dispose();
        app.dispatchEvent(
                new MouseEvent(app, MouseEvent.MOUSE_PRESSED, 1, 0, point.x,
                        point.y, 1, false));
    }

    /**
     * 按名称定位当前页面中的物品.
     *
     * @param name 物品标识
     * @param use 是否从背包使用物品
     */
    private void item(final String name, final boolean use) {
        Player p = app.game().getPlayer();
        List<Item> items = use ? p.getItems() : p.getRoom().getItems();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equals(name)) {
                final int bagX = 1150;
                final int floorX = 1020;
                final Point listButton = new Point(use ? bagX : floorX, 425);
                click(listButton);
                final Point row = new Point(947, 166 + 55 * i);
                click(row);
                return;
            }
        }
        if (!name.equals("cookie") || use) {
            throw new AssertionError(name);
        }
    }

    /**
     * 从菜单出发，使用方向牌、背包和密码面板完成一局.
     *
     * @param rescue 是否尝试救援
     */
    private void route(final boolean rescue) {
        final Point start = new Point(151, 455);
        final Point map = new Point(1020, 481);
        final Point close = new Point(943, 89);
        final Point east = new Point(840, 351);
        final Point npc = new Point(604, 293);
        final Point west = new Point(92, 351);
        final Point south = new Point(470, 535);
        final Point back = new Point(1160, 480);
        final Point talk = new Point(1020, 533);
        final Point north = new Point(470, 111);
        final Point action = new Point(1050, 588);
        final Point confirm = new Point(765, 553);
        final Point one = new Point(471, 302);
        final Point two = new Point(605, 302);
        final Point seven = new Point(471, 470);
        final Point leave = new Point(735, 456);
        final Point title = new Point(389, 597);
        click(start);
        click(map);
        click(close);
        item("torch", false);
        click(east);
        click(east);
        click(npc);
        if (!app.message().startsWith("小满")) {
            throw new AssertionError("library");
        }
        click(west);
        click(west);
        click(south);
        click(east);
        item("key", false);
        click(back);
        item("key", true);
        click(west);
        click(talk);
        if (!app.message().startsWith("周放")) {
            throw new AssertionError("workshop");
        }
        item("cookie", false);
        click(east);
        item("cookie", false);
        click(east);
        item("cookie", false);
        click(west);
        item("cookie", true);
        item("battery", false);
        click(south);
        item("battery", true);
        click(north);
        click(north);
        click(west);
        if (rescue) {
            click(talk);
        }
        click(north);
        if (rescue) {
            item("torch", true);
            click(west);
            item("tape", false);
            click(east);
            item("tape", true);
        }
        click(action);
        click(confirm);
        if (!app.feedback().contains("四位")) {
            throw new AssertionError("short code");
        }
        final int digits = 4;
        for (int n = 0; n < digits; n++) {
            click(one);
        }
        click(confirm);
        if (!app.feedback().contains("错误") || !app.code().isEmpty()) {
            throw new AssertionError("bad code");
        }
        click(two);
        click(one);
        click(one);
        click(seven);
        click(confirm);
        if (!app.message().contains("验证成功")) {
            throw new AssertionError("success notice");
        }
        click(south);
        click(east);
        click(action);
        click(leave);
        if (!app.screen().equals("ending") || !app.message().startsWith(rescue
                ? "隐藏" : "普通")) {
            throw new AssertionError(app.message());
        }
        click(title);
    }

    /**
     * 对比同一前景在玩家走近前后的像素.
     *
     * @param room 场景
     * @param x 前景横坐标
     * @param feet 玩家落脚点
     * @param sample 取样纵坐标
     */
    private void depth(final String room, final int x, final int feet,
            final int sample) {
        Graphics2D g = image.createGraphics();
        final Point origin = new Point(150, 90);
        app.stage().paint(g, room, origin.x, origin.y, 0, false, 0, false,
                false);
        final int before = image.getRGB(31 + 3 * x, 91 + 3 * sample);
        app.stage().paint(g, room, x, feet, 0, false, 0, false, false);
        final int after = image.getRGB(31 + 3 * x, 91 + 3 * sample);
        g.dispose();
        final int mask = 255;
        final int redShift = 16;
        final int blueTolerance = 55;
        final int redTolerance = 65;
        int blueDelta = Math.abs((before & mask) - (after & mask));
        int redDelta = Math.abs(((before >> redShift) & mask)
                - ((after >> redShift) & mask));
        if (blueDelta > blueTolerance || redDelta > redTolerance) {
            throw new AssertionError("foreground " + room + x);
        }
    }

    /** 覆盖主键盘、小键盘、位数限制及退出输入后的状态. */
    private void keyboard() {
        app.press(KeyEvent.VK_ENTER);
        if (!"play".equals(app.screen())) {
            throw new AssertionError("enter from title");
        }
        app.open("code");
        app.press(KeyEvent.VK_0);
        app.press(KeyEvent.VK_NUMPAD9);
        app.press(KeyEvent.VK_8);
        app.press(KeyEvent.VK_NUMPAD1);
        app.press(KeyEvent.VK_5);
        if (!"0981".equals(app.code())) {
            throw new AssertionError("digit entry or limit");
        }
        app.press(KeyEvent.VK_BACK_SPACE);
        if (!app.code().isEmpty()) {
            throw new AssertionError("clear code");
        }
        app.press(KeyEvent.VK_1);
        app.press(KeyEvent.VK_ENTER);
        if (!app.feedback().contains("四位")) {
            throw new AssertionError("short PIN from keyboard");
        }
        app.press(KeyEvent.VK_ESCAPE);
        app.press(KeyEvent.VK_2);
        if (!app.code().isEmpty() || !app.feedback().isEmpty()) {
            throw new AssertionError("close keypad");
        }
    }

    /**
     * 在 Swing 事件线程中执行.
     *
     * @param args 不读取命令行参数
     * @throws Exception 图形测试异常时向调用者报告
     */
    public static void main(final String[] args) throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    LanternTest test = new LanternTest();
                    Stage stage = test.app.stage();
                    final Point studioDoor = new Point(47, 109);
                    final Point console = new Point(240, 108);
                    final Point courtyardPath = new Point(44, 122);
                    final Point shrub = new Point(99, 131);
                    final Point gate = new Point(90, 134);
                    final Point labDesk = new Point(59, 123);
                    final boolean collisionMismatch =
                            !stage.free("广播站", studioDoor.x, studioDoor.y)
                                    || !stage.free("广播站", console.x, console.y)
                                    || !stage.free("雨庭", courtyardPath.x,
                                            courtyardPath.y)
                                    || stage.free("雨庭", shrub.x, shrub.y)
                                    || stage.free("大学正门", gate.x, gate.y)
                                    || stage.free("计算机实验室", labDesk.x,
                                            labDesk.y);
                    if (collisionMismatch) {
                        throw new AssertionError("furniture collision");
                    }
                    final int[] radio = {263, 119, 104};
                    test.depth("广播站", radio[0], radio[1], radio[2]);
                    final int[] right = {230, 115, 103};
                    test.depth("雨庭", right[0], right[1], right[2]);
                    final int[] left = {18, 120, 106};
                    test.depth("雨庭", left[0], left[1], left[2]);
                    test.route(false);
                    test.route(true);
                    test.keyboard();
                    System.out.println(
                            "GUI tests passed: both endings and keyboard.");
                });
    }
}
