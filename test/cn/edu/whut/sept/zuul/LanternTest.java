package cn.edu.whut.sept.zuul;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.SwingUtilities;

/** 在无显示器的环境中绘制窗口并按实际按钮位置点击，验证两条路线。 */
public final class LanternTest {
    private final Lantern app=new Lantern();
    private final BufferedImage image=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);

    /** 创建独立的图形测试窗口。 */
    private LanternTest() {
        app.setSize(1280,720);
    }

    /**
     * 点击控件前重新渲染，确保命中当前界面的操作。
     * @param x 横坐标
     * @param y 纵坐标
     */
    private void click(int x,int y) {
        Graphics2D g=image.createGraphics();
        app.paint(g);
        g.dispose();
        app.dispatchEvent(new MouseEvent(app,MouseEvent.MOUSE_PRESSED,1,0,x,y,1,false));
    }

    /**
     * 按名称定位当前页面中的物品。
     * @param name 地点名称
     * @param use 参数
     */
    private void item(String name,boolean use) {
        Player p=app.game.getPlayer();
        List<Item> items=use?p.getItems():p.getRoom().getItems();
        for(int i=0;i<items.size();i++) {
            if(items.get(i).getName().equals(name)) {
                click(use?1150:1020,425);
                click(947,166+55*i);
                return;
            }
        }
        if(!name.equals("cookie") || use) throw new AssertionError(name);
    }

    /**
     * 从菜单出发，使用方向牌、背包和密码面板完成一局。
     * @param rescue 是否尝试救援
     */
    private void route(boolean rescue) {
        click(151,455);
        click(1020,481);
        click(943,89);
        item("torch",false);
        click(840,351);
        click(840,351);
        click(604,293);
        if(!app.message.startsWith("小满")) throw new AssertionError("library");
        click(92,351);
        click(92,351);
        click(470,535);
        click(840,351);
        item("key",false);
        click(1160,480);
        item("key",true);
        click(92,351);
        click(1020,533);
        if(!app.message.startsWith("周放")) throw new AssertionError("workshop");
        item("cookie",false);
        click(840,351);
        item("cookie",false);
        click(840,351);
        item("cookie",false);
        click(92,351);
        item("cookie",true);
        item("battery",false);
        click(470,535);
        item("battery",true);
        click(470,111);
        click(470,111);
        click(92,351);
        if(rescue) click(1020,533);
        click(470,111);
        if(rescue) {
            item("torch",true);
            click(92,351);
            item("tape",false);
            click(840,351);
            item("tape",true);
        }
        click(1050,588);
        click(765,553);
        if(!app.feedback.contains("四位")) throw new AssertionError("short code");
        for(int n=0;n<4;n++) click(471,302);
        click(765,553);
        if(!app.feedback.contains("错误") || !app.code.isEmpty()) throw new AssertionError("bad code");
        click(605,302);
        click(471,302);
        click(471,302);
        click(471,470);
        click(765,553);
        if(!app.message.contains("验证成功")) throw new AssertionError("success notice");
        click(470,535);
        click(840,351);
        click(1050,588);
        click(735,456);
        if(!app.screen.equals("ending") || !app.message.startsWith(rescue?"隐藏":"普通")) {
            throw new AssertionError(app.message);
        }
        click(389,597);
    }

    /** 对比同一前景在玩家走近前后的像素。
     * @param room 场景
     * @param x 前景横坐标
     * @param feet 玩家落脚点
     * @param sample 取样纵坐标
     */
    private void depth(String room,int x,int feet,int sample) {
        Graphics2D g=image.createGraphics();
        app.stage.paint(g,room,150,90,0,false,0,false,false);
        int before=image.getRGB(31+3*x,91+3*sample);
        app.stage.paint(g,room,x,feet,0,false,0,false,false);
        int after=image.getRGB(31+3*x,91+3*sample);
        g.dispose();
        if(Math.abs((before&255)-(after&255))>55 || Math.abs((before>>16&255)-(after>>16&255))>65)
            throw new AssertionError("foreground "+room+x);
    }

    /**
     * 在 Swing 事件线程中执行。
     * @param args 不读取命令行参数
     * @throws Exception 图形测试异常时向调用者报告
     */
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            LanternTest test=new LanternTest();
            Stage stage=test.app.stage;
            if(!stage.free("广播站",47,109) || !stage.free("广播站",240,108)
                    || !stage.free("雨庭",44,122) || stage.free("雨庭",99,131)
                    || stage.free("大学正门",90,134) || stage.free("计算机实验室",59,123)) {
                throw new AssertionError("furniture collision");
            }
            test.depth("广播站",263,119,104);
            test.depth("雨庭",230,115,103);
            test.depth("雨庭",18,120,106);
            test.route(false);
            test.route(true);
            System.out.println("GUI tests passed: both endings.");
        });
    }
}
