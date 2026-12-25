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
    /** Swing 面板的序列化版本号。 */
    private static final long serialVersionUID = 1L;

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
                    audio.play("click");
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

    /**
     * 两种结局用相同的校园天际线，分别表现雨幕与天光。
     * @param g 绘图上下文
     */
    void ending(Graphics2D g) {
        boolean rescued=message.startsWith("隐藏");
        g.setPaint(new GradientPaint(0,0,new Color(rescued?0x494675:0x0a2137),
                0,504,new Color(rescued?0xffb779:0x367d8e)));
        g.fillRect(0,0,1280,720);
        Random r=new Random(217);
        g.setColor(new Color(rescued?0xffeba6:0xa7d5dc));
        g.fillOval(906,186,138,138);
        for(int i=0;i<44;i++) {
            int x=r.nextInt(1280),y=r.nextInt(350);
            g.setColor(new Color(255,239,202,44));
            g.fillRect(x,y,20+r.nextInt(160),3+r.nextInt(5));
        }
        for(int j=0;j<2;j++) for(int x=0;x<1280;x+=80) {
            int y=365+j*91+r.nextInt(96);
            g.setColor(new Color(j==0?0x354360:0x19283e));
            g.fillRect(x,y,88,320);
            for(int i=0;i<7;i++) {
                g.setColor(new Color(r.nextInt(5)==0?0xffc373:0x54627b));
                g.fillRect(x+7+i*10,y+15,5,9);
            }
        }
        g.setColor(INK);
        g.fillRect(814,291,112,298);
        g.fillRect(801,281,138,14);
        g.fillPolygon(new int[]{798,870,941},new int[]{282,194,282},3);
        g.setColor(GOLD);
        g.fillOval(842,313,56,56);
        g.setColor(INK);
        g.drawLine(870,341,870,319);
        g.drawLine(870,341,882,353);
        for(int y=396;y<536;y+=40) for(int x=834;x<922;x+=30) {
            g.setColor(rescued?GOLD:EDGE);g.fillRect(x,y,12,22);
        }
        g.setColor(INK);g.fillRect(0,566,1280,154);
        if(!rescued) Stage.rain(g,1280,720,tick);
        g.setPaint(new GradientPaint(0,0,INK,860,0,new Color(8,19,33,0)));
        g.fillRect(0,0,1280,720);
        text(g,rescued?"02  /  隐藏结局":"01  /  普通结局",102,178,20,AQUA);
        text(g,rescued?"最后一盏灯":"破晓",99,277,64,GOLD);
        wrap(g,message.substring(message.indexOf("。")+1),105,352,536,20,WHITE);
        button(g,"再次夜巡",104,572,200,54,true,this::start);
        button(g,"返回标题",321,572,200,54,false,()->screen="title");
    }

    /**
     * 说话人头像与场景分离，避免遮挡出口。
     * @param g 绘图上下文
     */
    void dialogue(Graphics2D g) {
        boolean worker=message.startsWith("周放"), reader=message.startsWith("小满");
        boolean speaking=worker||reader||message.startsWith("林遥")||message.startsWith("对讲机")||message.startsWith("磁带");
        int leftEdge=speaking?125:38;
        if(speaking) {
            g.setColor(EDGE);
            g.fillRect(31,584,76,80);
            g.setColor(new Color(0x14273e));
            g.fillRect(33,586,72,76);
            if(worker||reader||message.startsWith("林遥")) {
                g.setColor(worker?new Color(0x629bda):reader?new Color(0xc392d8):AQUA);g.fillRect(46,638,47,24);
                g.setColor(new Color(0xefb889));g.fillRect(51,607,35,31);
                g.setColor(INK);g.fillRect(46,597,45,14);g.fillRect(43,605,10,37);
                g.fillRect(85,604,9,34);g.fillRect(58,618,5,5);g.fillRect(76,618,5,5);
                g.setColor(new Color(0xce665b));g.fillRect(51,636,37,7);
                if(worker) {
                    g.setColor(GOLD);g.fillRect(45,594,46,13);g.fillRect(41,607,55,5);
                } else if(reader) {
                    g.setColor(INK);g.drawRect(54,616,13,10);g.drawRect(72,616,13,10);g.drawLine(67,619,72,619);
                }
            } else icon(g,7,52,610);
        }
        wrap(g,message,leftEdge,606,918-leftEdge,message.length()>77?16:18,WHITE);
    }

    /**
     * 让提示文字与图形按钮对应。
     * @param s 待绘制或转换的文字
     * @return 处理后的界面文字
     */
    String guide(String s) {
        String[][] terms={
            {"go south","向南"},{"go north","向北"},{"go east","向东"},{"go west","向西"},
            {"take cookie","拾取饼干"},{"eat cookie","食用饼干"},{"take battery","拾取电池"},
            {"take key","拾取钥匙"},{"use key","使用钥匙"},{"use tape","播放磁带"},
            {"use battery","安装电池"},{"use torch","使用手电筒"},{"drop all","全部放下"},
            {"code 四位密码","四位密码"},{"输入 leave","选择离校"},{"输入 talk","点击交谈"},
            {"用 talk","通过交谈"},{"battery","电池"},{"cookie","饼干"},{"torch","手电筒"},
            {"tape","磁带"},{"key","钥匙"},{"items","背包"},{"look","查看物品"},{"back","回退"}
        };
        s=s.replace("在实验室输入 use key","在实验室打开背包，使用钥匙")
                .replace("去办公室拿 key","去办公室拿钥匙")
                .replace("去酒吧用 talk 向林遥打听求救声。","到酒吧与林遥交谈，打听求救声。")
                .replace("输入 use battery","在背包中安装电池")
                .replace("（eat cookie）","").replace("（take cookie）","")
                .replace("，输入 talk","，点击交谈");
        for(String[] pair:terms) s=s.replace(pair[0],pair[1]);
        return s.replace("输入使用","使用").replace("输入 安装","安装").replace("输入 使用","使用").replace("输入 四位","输入四位").replace("通过交谈 向","通过交谈向").replace("输入 向","向");
    }

    /**
     * 房间线索和任务按钮始终可用。
     * @param g 绘图上下文
     */
    void panel(Graphics2D g) {
        Adventure story=game.story();
        Player p=game.getPlayer();
        g.setColor(new Color(14,32,48));
        g.fillRect(948,90,302,604);
        text(g,"夜巡手记",970,132,24,WHITE);
        String[] tasks=guide(story.task()).split("\n");
        text(g,tasks[0].substring(0,3),1193,132,18,AQUA);
        for(int i=0;i<4;i++) {
            g.setColor(i<tasks[0].charAt(0)-'0'?GOLD:EDGE);
            g.fillRect(970+i*66,151,60,4);
        }
        wrap(g,tasks[0].substring(4),970,186,256,17,WHITE);
        if(tasks.length>1) wrap(g,tasks[1],970,276,256,16,AQUA);
        text(g,"现场物品   "+room().getItems().size(),970,382,17,SOFT);
        text(g,p.getWeight()+" / "+p.getCapacity(),1166,382,16,GOLD);
        button(g,"拾取  E",968,400,126,44,!room().getItems().isEmpty(),()->open("floor"));
        button(g,"背包  B",1104,400,126,44,false,()->open("bag"));
        button(g,"地图  M",968,456,126,44,false,()->open("map"));
        button(g,"回退  R",1104,456,126,44,false,this::back);
        button(g,"交谈  T",968,512,126,44,Stage.hasNpc(name(room())),()->say(story.talk()));
        button(g,"提示  H",1104,512,126,44,false,()->say(story.hint()));
        if(room()==game.campus().radio) button(g,"输入门禁密码",968,569,262,45,true,()->open("code"));
        else if(room()==game.campus().outside) button(g,"确认离校",968,569,262,45,true,()->open("leave"));
        else button(g,"查看现场",968,569,262,45,false,this::inspect);
        button(g,"暂停   ESC",968,631,262,43,false,()->open("pause"));
        button(g,full?"窗口  F11":"全屏  F11",860,24,126,40,false,this::toggleWindow);
        button(g,audio.label(),1120,24,130,40,false,audio::toggle);
        text(g,game.story().powered()?"应急供电":"停电中",1012,50,17,game.story().powered()?AQUA:GOLD);
        if(tick<noticeUntil) {
            g.setColor(INK);
            g.fillRect(265,158,425,56);
            text(g,"验证成功   /   正门门禁已解除",313,195,22,AQUA);
        }
        if(!overlay.isEmpty()) modal(g);
    }

    /** 重新查看场景。 */
    void inspect() {
        message=room().getShortDescription().split(" · ",2)[1].replace(" (computing lab)","");
    }

    /** 回退沿用玩家的移动栈。 */
    void back() {
        if(game.getPlayer().back()) arrive();
        else say("已经回到了最初的位置。");
    }

    /**
     * 打开浮层时停止移动。
     * @param page 打开的面板
     */
    void open(String page) {
        keys.clear();
        overlay=page;
        feedback="";
        code="";
    }

    /**
     * 返回场景并显示操作反馈。
     * @param line 交互结果
     */
    void say(String line) {
        open("");
        message=guide(line);
    }

    /** 只在正门执行离校判定。 */
    void leave() {
        say(game.story().leave());
        if(game.story().finished()) screen="ending";
    }

    /**
     * 处理密码键盘，输错可重试。
     * @param value 按键内容
     */
    void type(String value) {
        if(value.equals("确认")) {
            if(code.length()!=4) {
                feedback="请输入完整的四位数字";
                return;
            }
            String result=game.story().code(code);
            if(game.story().released()) {
                say("验证成功 · 门禁已解除。回到大学正门即可离校。");
                noticeUntil=tick+180;
            } else {
                feedback=result;
                code="";
            }
        } else {
            feedback="";
            if(value.equals("清除")) code="";
            else if(code.length()<4) code+=value;
        }

    }

    /**
     * 统一绘制背包、地图、暂停和密码面板。
     * @param g 绘图上下文
     */
    void modal(Graphics2D g) {
        targets.clear();
        g.setColor(new Color(1,7,16,190));
        g.fillRect(0,0,1280,720);
        g.setColor(EDGE);
        g.fillRect(214,50,852,620);
        g.setColor(INK);
        g.fillRect(216,52,848,616);
        button(g,"返回  Esc",919,75,118,38,false,()->open(""));
        switch(overlay) {
            case "map":
                text(g,"校园地图    /    已探索区域",252,108,25,GOLD);
                drawMap(g);
                break;
            case "pause":
                text(g,"夜巡暂停",252,108,25,GOLD);
                wrap(g,"方向键或 WASD 移动，也可以点击场景出口。拾取物品后，在背包中使用。任务卡会提示下一步。",310,212,640,19,WHITE);
                button(g,"继续游戏",484,322,312,52,true,()->open(""));
                button(g,"重新开始",484,397,312,52,false,this::start);
                button(g,"回到标题",484,472,312,52,false,()->{open("");screen="title";});
                break;
            case "leave":
                text(g,"大学正门   /   离校确认",252,108,25,GOLD);
                wrap(g,guide(game.story().task()),310,215,640,18,WHITE);
                text(g,"离校后将结束本次探索。",310,360,19,SOFT);
                button(g,"继续探索",310,430,260,54,false,()->open(""));
                button(g,"尝试离校",635,430,260,54,true,this::leave);
                break;
            case "code":
                text(g,"广播站    /    门禁控制台",252,108,25,GOLD);
                text(g,"停电时刻    HH MM",537,168,20,SOFT);
                text(g,(code+"____").substring(0,4),573,233,46,AQUA);
                text(g,feedback,432,262,17,new Color(255,158,111));
                for(int i=0;i<12;i++) {
                    String digit="123456789x0y".substring(i,i+1).replace("x","清除").replace("y","确认");
                    button(g,digit,431+142*(i%3),276+83*(i/3),132,72,i==11,()->type(digit));
                }
                break;
            default: inventory(g,overlay.equals("bag"));
        }
    }

    /**
     * 绘制已探索的房间和连接线，未解锁的暗门不显示。
     * @param g 绘图上下文
     */
    void drawMap(Graphics2D g) {
        Campus c=game.campus();
        Room[] rooms={c.archive,c.radio,c.tower,c.garden,c.pub,c.outside,c.theater,
                c.library,c.workshop,c.lab,c.office,c.power};
        int[] col={0,1,3,0,1,2,3,4,1,2,3,2},row={0,0,0,1,1,1,1,1,2,2,2,3};
        for(int i=0;i<rooms.length;i++) {
            if(!game.story().seen(rooms[i])) continue;
            for(String d:dirs) {
                int j=Arrays.asList(rooms).indexOf(rooms[i].getExit(d));
                if(j<0 || !game.story().seen(rooms[j])) continue;
                g.setColor(EDGE);
                g.drawLine(316+col[i]*162,219+row[i]*112,316+col[j]*162,219+row[j]*112);
            }
        }
        for(int i=0;i<rooms.length;i++) {
            if(!game.story().seen(rooms[i])) continue;
            int a=244+col[i]*162,b=193+row[i]*112;
            boolean here=room()==rooms[i];
            g.setColor(here?GOLD:EDGE);
            g.fillRect(a,b,144,52);
            text(g,name(rooms[i]),a+13,b+32,16,here?INK:WHITE);
        }
        text(g,"金色标记为当前位置。返回场景后点击方向牌移动。",255,631,16,SOFT);
    }

    /** 道具名称与图形标记共用同一顺序。 */
    static final String[] IDS={"map","torch","cookie","battery","key","book","mug","tape"};
    static final String[] NAMES={"校园地图","手电筒","魔法饼干","备用电池","铜钥匙","课堂笔记","纪念杯","值班磁带"};

    /**
     * 物品上限为全校八件，全部放在同一房间时仍可操作。
     * @param g 绘图上下文
     * @param bag 是否显示背包
     */
    void inventory(Graphics2D g,boolean bag) {
        Player p=game.getPlayer();
        text(g,bag?"随身背包":"现场物品   /   "+name(room()),250,108,25,GOLD);
        text(g,"负重   "+p.getWeight()+" / "+p.getCapacity(),710,105,17,AQUA);
        java.util.List<Item> list=bag?p.getItems():room().getItems();
        if(list.isEmpty()) text(g,bag?"背包还是空的。":"这里没有可拾取的物品。",251,203,20,SOFT);
        int y=142;
        for(Item item:list) {
            int id=Arrays.asList(IDS).indexOf(item.getName());
            g.setColor(new Color(17,37,53));
            g.fillRect(248,y,784,49);
            icon(g,id,268,y+9);
            text(g,NAMES[id],321,y+32,18,WHITE);
            text(g,"重量   "+item.getWeight(),507,y+31,16,SOFT);
            String key=item.getName();
            if(bag) {
                button(g,"放下",748,y+5,124,39,false,()->{p.drop(key);say("已放下"+NAMES[id]);});
                button(g,id==2?"食用":"使用",883,y+5,135,39,true,()->use(id));
            } else button(g,"拾取",883,y+5,135,39,true,()->{
                int weight=p.getWeight();
                p.take(key);
                say(p.getWeight()>weight?(id==2?"已拾取魔法饼干。在背包食用后，负重上限增加 5。":"已拾取"+NAMES[id]):"负重不足。请先放下一些物品。");
            });
            y+=55;
        }
        if(bag && !list.isEmpty()) button(g,"全部放下",864,599,166,44,false,()->{p.drop("all");say("物品已放到当前房间。");});
    }

    /**
     * 背包动作调用原有玩家和剧情逻辑。
     * @param id 物品编号
     */
    void use(int id) {
        switch(id) {
            case 0: open("map");break;
            case 2:
                game.getPlayer().eat("cookie");
                say("魔法饼干带来一阵暖意。负重上限提升至 15。");break;
            case 5: say("笔记上画着一只钟，旁边写着 HHMM。");break;
            case 6: say("杯底刻着一行小字：雨停之前，留一盏灯。");break;
            default: say(game.story().use(IDS[id]));
        }
    }

    /**
     * 八种独立的像素物品图标。
     * @param g 绘图上下文
     * @param id 物品编号
     * @param x 横坐标
     * @param y 纵坐标
     */
    static void icon(Graphics2D g,int id,int x,int y) {
        String[] sprites={"1110111/1211121/1221221/1211121/1110111","0000111/0001221/0001211/0011100/0111000/0110000",
                "0011100/0121110/1111211/1211111/0111210/0011100","0011100/0111110/0122210/0112110/0122210/0111110",
                "0111000/1101100/0111111/0000101","0111110/0122210/0111110/0122210/0111110/0222220",
                "1111100/1222111/1222101/1222111/0111000","1111111/1221221/1221221/1111111/0122210"};
        String[] rows=sprites[id].split("/");
        for(int j=0;j<rows.length;j++) for(int i=0;i<rows[j].length();i++) {
            char pixel=rows[j].charAt(i);
            if(pixel=='0') continue;
            g.setColor(pixel=='2'?INK:id%2==0?GOLD:AQUA);
            g.fillRect(x+5*i,y+5*j,5,5);
        }
    }

    final Soundscape audio=new Soundscape();
    String feedback="";
    private boolean full;
    private Rectangle previous;
    private int oldState, noticeUntil;

    /** 切换无边框全屏，退出时恢复原窗口。 */
    private void toggleWindow() {
        JFrame frame=(JFrame)SwingUtilities.getWindowAncestor(this);
        if(frame==null) return;
        Rectangle bounds=frame.getGraphicsConfiguration().getBounds();
        if(!full) {
            previous=frame.getBounds();
            oldState=frame.getExtendedState();
        }
        full=!full;
        frame.dispose();
        frame.setUndecorated(full);
        frame.setExtendedState(JFrame.NORMAL);
        frame.setBounds(full?bounds:previous);
        frame.setVisible(true);
        if(!full) frame.setExtendedState(oldState);
        requestFocusInWindow();
    }

    final Stage stage = new Stage();
    final String[] dirs={"north","east","south","west"};
    final String[] compass={"北","东","南","西"};
    int x=150, y=88, phase, cooldown;
    boolean left;
    String overlay="", code="", message="";
    /** @return 当前位置 */
    Room room() { return game.getPlayer().getRoom(); }
    /**
     * @return 指定地点的名称
     * @param r 半径
     */
    String name(Room r) { return game.campus().name(r); }

    /** 开始独立的新一局。 */
    void start() {
        noticeUntil=0;
        game=new Game();
        screen="play";
        keys.clear();
        overlay=code="";
        arrive();
        message="你是值班学生周澈。停电后，收音机里断断续续传来求救声。先去南边的实验室看看。";
    }

    /** 重设入场坐标并呈现房间线索。 */
    void arrive() {
        x=150;
        y=88;
        cooldown=10;
        keys.clear();
        message=room().getShortDescription().split(" · ",2)[1].replace(" (computing lab)","");
    }

    /**
     * 沿地图已有的出口移动。
     * @param index 方向序号
     */
    void travel(int index) {
        if(room().getExit(dirs[index])==null) return;
        audio.play("door");
        game.move(dirs[index]);
        arrive();
    }

    /** @param key 按下的键码 */
    void press(int key) {
        if(key==KeyEvent.VK_F11) { toggleWindow(); return; }
        if (screen.equals("title")) {
            if(key==KeyEvent.VK_ENTER) start();
            return;
        }
        if(screen.equals("ending")) { if(key==27 || key==10) screen="title"; return; }
        if(key==27) { open(overlay.isEmpty()?"pause":""); return; }
        if(overlay.equals("code")) {
            if(key>=96 && key<=105) type(""+(key-96));
            if(key>=48 && key<=57) type(""+(key-48));
            if(key==10) type("确认");
            if(key==8) type("清除");
        }
        if(!overlay.isEmpty()) return;
        switch(key) {
            case 69: open("floor");break;
            case 66: open("bag");break;
            case 77: open("map");break;
            case 82: back();break;
            case 84: say(game.story().talk());break;
            case 72: say(game.story().hint());break;
            case 32: inspect();break;
            default: break;
        }
    }

    /** 以人物脚下的位置做碰撞检测，按物件轮廓分轴滑动。 */
    void updateWalk() {
        phase=0;
        if(!screen.equals("play") || !overlay.isEmpty()) return;
        if(cooldown>0) { cooldown--; return; }
        int vx=(keys.contains(68)||keys.contains(39)?1:0)-(keys.contains(65)||keys.contains(37)?1:0);
        int vy=(keys.contains(83)||keys.contains(40)?1:0)-(keys.contains(87)||keys.contains(38)?1:0);
        if(vx==0 && vy==0) return;
        if(vx!=0) left=vx<0;
        if(tick%12==0) audio.play("step");
        phase=1+(tick/6)%2;
        int a=x+vx*2, b=y+vy*2;
        String here=name(room());
        a=Math.max(10,Math.min(290,a));
        b=Math.max(49,Math.min(147,b));
        if(stage.free(here,a,y)) x=a;
        if(stage.free(here,x,b)) y=b;
        if(Math.abs(x-150)<=24) {
            if(y==49 && vy<0) travel(0);
            else if(y==147 && vy>0) travel(2);
        }
        if(Math.abs(y-88)<=13) {
            if(x==290 && vx>0) travel(1);
            else if(x==10 && vx<0) travel(3);
        }
    }

    /**
     * 刷新房间、方向和当前位置。
     * @param g 绘图上下文
     */
    void play(Graphics2D g) {
        text(g,"最后一盏灯",30,53,27,GOLD);
        text(g,"/    "+name(room()),208,53,22,WHITE);
        stage.paint(g,name(room()),x,y,phase,left,tick,game.story().powered(),
                game.getPlayer().getItems().stream().anyMatch(i->i.getName().equals("torch")));
        if(Stage.hasNpc(name(room()))) targets.put(new Rectangle(579,240,60,90),()->say(game.story().talk()));
        int k=0;
        for(Item item:room().getItems()) {
            int ix=465+(int)((k-(room().getItems().size()-1)/2.0)*49);
            int iy=412+(int)(3*Math.sin(tick*.1+k));
            g.setColor(new Color(4,12,24,210));
            g.fillRect(ix-5,iy-5,44,43);
            icon(g,Arrays.asList(IDS).indexOf(item.getName()),ix,iy);
            targets.put(new Rectangle(ix-5,iy-5,44,43),()->open("floor"));
            k++;
        }
        int[] bx={410,786,410,38}, by={96,332,519,332};
        for(int i=0;i<4;i++) {
            Room next=room().getExit(dirs[i]);
            int direction=i;
            if(next!=null) button(g,compass[i]+" · "+name(next),bx[i],by[i],136,37,false,()->travel(direction));
        }
        dialogue(g);
        text(g,"WASD  移动     /     点击方向牌切换地点     /     空格  重看线索",38,694,16,SOFT);
        panel(g);
    }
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
        else if(screen.equals("ending")) ending(g);
        else title(g);
        g.dispose();
    }

    /**
     * 绘制文字，字号按逻辑像素指定。
     * @param g 绘图上下文
     * @param s 待绘制或转换的文字
     * @param x 横坐标
     * @param y 纵坐标
     * @param size 字号
     * @param color 绘制颜色
     */
    static void text(Graphics2D g,String s,int x,int y,int size,Color color) {
        g.setFont(new Font("Microsoft YaHei",size>=22 ? Font.BOLD : Font.PLAIN,size));
        g.setColor(color);
        g.drawString(s,x,y);
    }

    /**
     * 在限定宽度内逐字换行，返回下一个基线位置。
     * @param g 绘图上下文
     * @param s 待绘制或转换的文字
     * @param x 横坐标
     * @param y 纵坐标
     * @param width 画布宽度
     * @param size 字号
     * @param color 绘制颜色
     * @return 下一行基线
     */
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

    /**
     * 绘制可点击的像素边框按钮。
     * @param g 绘图上下文
     * @param label 按钮文字
     * @param x 横坐标
     * @param y 纵坐标
     * @param w 宽度
     * @param h 高度
     * @param primary 是否为重点操作
     * @param action 点击回调
     */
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

    /**
     * 将题名留在树影下，不遮挡钟楼和人物。
     * @param g 绘图上下文
     */
    void title(Graphics2D g) {
        g.drawImage(night,0,0,1280,720,null);
        g.setPaint(new GradientPaint(0,0,new Color(1,10,23,231),780,0,new Color(2,13,26,0)));
        g.fillRect(0,0,1280,720);
        Stage.rain(g,1280,720,tick);
        button(g,full?"窗口  F11":"全屏  F11",860,24,126,40,false,this::toggleWindow);
        button(g,audio.label(),1120,24,130,40,false,audio::toggle);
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
        text(g,"ENTER   开始     /     ESC   暂停",90,660,15,SOFT);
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
