package cn.edu.whut.sept.zuul;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.imageio.ImageIO;

/** 《最后一盏灯》的图形入口。绘制和点击统一使用 1280×720 逻辑坐标。 */
public final class Lantern extends JPanel {
    static final Color INK = new Color(8,19,33), WHITE = new Color(240,246,235),
            GOLD = new Color(255,199,99), AQUA = new Color(121,226,218),
            SOFT = new Color(163,190,204), EDGE = new Color(53,81,99);
    final BufferedImage night;
    final Map<Rectangle,Runnable> targets = new LinkedHashMap<>();
    final Set<Integer> keys = new HashSet<>();
    final javax.swing.Timer clock;
    int mx = -1, my = -1, tick;
    Game game;
    String screen = "title";
    double scale;
    int dx, dy;

    /** 加载封面并安装统一输入监听器，计时器仅在窗口显示时运行。 */
    Lantern() {
        setPreferredSize(new Dimension(1280,720));
        setFocusable(true);
        setBackground(INK);
        try (InputStream in = asset("night.png")) {
            night = ImageIO.read(in);
        } catch (IOException ex) {
            throw new IllegalStateException("无法读取 assets/night.png，请在游戏目录启动。",ex);
        }
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                mx = (int)((e.getX()-dx)/scale);
                my = (int)((e.getY()-dy)/scale);
                setCursor(Cursor.getPredefinedCursor(hit()==null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            }
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                mouseMoved(e);
                Runnable action = hit();
                if (action != null) {
                    targets.clear();
                    action.run();
                    repaint();
                }
            }
        };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (keys.add(e.getKeyCode())) press(e.getKeyCode());
            }
            public void keyReleased(KeyEvent e) { keys.remove(e.getKeyCode()); }
        });
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) { keys.clear(); }
        });
        clock = new javax.swing.Timer(25,e -> { tick++; updateWalk(); repaint(); });
    }

    /**
     * 先读打包资源，再读项目目录。
     * @param name 资源文件名
     * @return 由调用者关闭的输入流
     * @throws IOException 找不到文件时抛出
     */
    static InputStream asset(String name) throws IOException {
        InputStream in = Lantern.class.getResourceAsStream("/assets/"+name);
        return in != null ? in : new FileInputStream("assets/"+name);
    }

    /** @return 指针下方的操作，没有则为空 */
    Runnable hit() {
        for (Map.Entry<Rectangle,Runnable> entry : targets.entrySet()) {
            if (entry.getKey().contains(mx,my)) return entry.getValue();
        }
        return null;
    }

    /** 开始独立的新一局。 */
    void start() {
        game = new Game();
        screen = "play";
        keys.clear();
    }

    /** @param key 按下的键码 */
    void press(int key) {
        if (key==KeyEvent.VK_ENTER && screen.equals("title")) start();
        if (key==KeyEvent.VK_ESCAPE) screen="title";
    }

    /** 更新移动。 */
    void updateWalk() { }

    /** {@inheritDoc} */
    @Override protected void paintComponent(Graphics raw) {
        super.paintComponent(raw);
        Graphics2D g=(Graphics2D)raw.create();
        scale=Math.min(getWidth()/1280.0,getHeight()/720.0);
        dx=(int)((getWidth()-1280*scale)/2);
        dy=(int)((getHeight()-720*scale)/2);
        g.translate(dx,dy);
        g.scale(scale,scale);
        g.clipRect(0,0,1280,720);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        targets.clear();
        if (screen.equals("play")) play(g);
        else title(g);
        g.dispose();
    }

    /** 绘制文字，字号按逻辑像素指定。 */
    static void text(Graphics2D g,String s,int x,int y,int size,Color color) {
        g.setFont(new Font("Microsoft YaHei",size>=22 ? Font.BOLD : Font.PLAIN,size));
        g.setColor(color);
        g.drawString(s,x,y);
    }

    /** 在限定宽度内逐字换行，返回下一个基线位置。 */
    static int wrap(Graphics2D g,String s,int x,int y,int width,int size,Color color) {
        String line="";
        g.setFont(new Font("Microsoft YaHei",Font.PLAIN,size));
        for (char c:s.toCharArray()) {
            if (c=='\n' || g.getFontMetrics().stringWidth(line+c)>width) {
                text(g,line,x,y,size,color);
                y+=size+9;
                line="";
            }
            if (c!='\n') line+=c;
        }
        text(g,line,x,y,size,color);
        return y+size+9;
    }

    /** 绘制可点击的像素边框按钮。 */
    void button(Graphics2D g,String label,int x,int y,int w,int h,boolean primary,Runnable action) {
        Rectangle box=new Rectangle(x,y,w,h);
        targets.put(box,action);
        boolean hot=box.contains(mx,my);
        g.setColor(hot?WHITE:primary?GOLD:EDGE);
        g.fillRect(x,y,w,h);
        g.setColor(hot?WHITE:primary?GOLD:new Color(16,37,53));
        g.fillRect(x+1,y+1,w-2,h-2);
        int size=h>=50?20:16;
        g.setFont(new Font("Microsoft YaHei",Font.PLAIN,size));
        text(g,label,x+(w-g.getFontMetrics().stringWidth(label))/2,y+h/2+size/3,size,
                hot||primary?INK:WHITE);
    }

    /** 将题名留在树影下，不遮挡钟楼和人物。 */
    void title(Graphics2D g) {
        g.drawImage(night,0,0,1280,720,null);
        g.setPaint(new GradientPaint(0,0,new Color(1,10,23,231),780,0,new Color(2,13,26,0)));
        g.fillRect(0,0,1280,720);
        text(g,"WORLD OF ZUUL    /    夜 巡 档 案",88,125,16,AQUA);
        g.setColor(GOLD);
        g.fillRect(90,154,48,4);
        g.setFont(new Font("SimSun",Font.BOLD,83));
        g.setColor(WHITE);
        g.drawString("最后一盏灯",81,255);
        text(g,"T H E    L A S T    L I G H T",91,303,21,GOLD);
        text(g,"暴雨切断了校园的电源。广播里，还有人在呼救。",90,372,18,WHITE);
        button(g,"开始夜巡     ›",90,432,234,56,true,this::start);
        button(g,"退出游戏",90,504,234,52,false,()->System.exit(0));
        text(g,"ENTER   开始     /     ESC   菜单",90,660,15,SOFT);
    }

    /** 显示游戏画面。 */
    void play(Graphics2D g) {
        text(g,"大学正门",80,125,40,GOLD);
        wrap(g,game.story().task(),80,200,820,20,WHITE);
        button(g,"返回",80,500,160,48,false,()->screen="title");
    }

    /** @param args 不使用命令行参数，命令行模式仍从 Main 启动 */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            JFrame frame=new JFrame("最后一盏灯   /   The Last Light");
            Lantern app=new Lantern();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(app);
            frame.pack();
            Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            frame.setSize(Math.min(bounds.width,frame.getWidth()),Math.min(bounds.height,frame.getHeight()));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            app.requestFocusInWindow();
            app.clock.start();
        });
    }
}
