package cn.edu.whut.sept.zuul;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/** 300×158 的像素舞台。静态布景按房间缓存，角色和天气逐帧重绘。 */
final class Stage {
    /**
     * 分别布置混音台、工具架和成排的终端。
     * @param room 房间名称
     */
    private void studio(String room) {
        boolean radio=room.equals("广播站"), lab=room.equals("计算机实验室");
        int wall=radio?0x482437:lab?0x183d55:0x524234;
        rect(0,0,300,44,wall);
        if(radio) {
            for(int x=0;x<300;x+=5) rect(x,0,2,43,0x321a2c);
            rect(82,4,136,35,DARK);
            for(int x=88;x<214;x+=3) {
                int h=1+rng.nextInt(14);
                rect(x,21-h,2,2*h,0xf59385);
            }
            window(22,6,false);
            window(249,6,false);
            desk(17,56,72,false);
            desk(207,56,72,false);
            for(int x:new int[]{26,217}) {
                foot=71; rect(x,51,52,14,DARK);
                for(int j=0;j<12;j++) {
                    rect(x+2+j*4,53,2,10,0x426484);
                    rect(x+2+j*4,53+rng.nextInt(8),2,3,j<6?TEAL:LAMP);
                }
                foot=0;
            }
            desk(223,122,52,true);
            foot=137; rect(263,100,2,25,DARK);
            rect(259,99,10,9,0xd24755);
            foot=0; halo(263,102,22,0xf94954,96);
        } else if(lab) {
            for(int x=10;x<292;x+=47) window(x,6,false);
            for(int x:new int[]{20,203}) for(int y:new int[]{55,117}) {
                desk(x,y,77,true);
                for(int i=0;i<2;i++) {
                    int a=x+6+i*25;
                    foot=y+15; rect(a,y-7,19,12,DARK);
                    rect(a+1,y-6,17,9,0x17617c);
                    for(int k=0;k<3;k++) rect(a+3,y-5+k*2,4+rng.nextInt(8),1,TEAL);
                    rect(a,y+6,16,2,DARK);
                    foot=0; halo(a+8,y,21,TEAL,71);
                }
            }
        } else {
            for(int x=7;x<300;x+=7) for(int y=3;y<41;y+=6) rect(x,y,2,2,DARK);
            for(int x=16;x<284;x+=17) {
                int h=12+rng.nextInt(15);
                rect(x,10,3,h,0xb2bbc1);
                rect(x-3,8,10,5,0x969fac);
                rect(x-1,h+5,5,8,0xe07836);
            }
            desk(24,53,96,false);
            desk(214,120,64,false);
            for(int x:new int[]{28,54,233,259}) {
                int y=x<90?119:55;
                foot=y+20; rect(x,y,23,20,0x6d4130);
                rect(x+2,y+2,19,8,0xbb663c);
                rect(x+8,y+7,7,5,0xffbd58);
                foot=0; obstacles.add(new Rectangle(x,y,23,20));
            }
            for(int x=0;x<300;x+=10) rect(x,43,6,4,0xdeb242);
        }
        for(int x:new int[]{44,256}) halo(x,52,60,lab?TEAL:LAMP,58);
    }

    private final BufferedImage layer=new BufferedImage(300,158,BufferedImage.TYPE_INT_RGB);
    // 布景像素记录物体落地点，光晕和倒影不参与遮挡。
    private final int[][] depth=new int[158][300];
    private int foot;

    /** 只裁掉被前景覆盖的角色像素，保留枝叶间隙和设备边缘。
     * @param x 角色中心
     * @param y 角色脚底
     * @param phase 动画帧
     * @param left 朝向
     */
    private void drawPlayer(int x,int y,int phase,boolean left) {
        Graphics2D scene=g;
        g=(Graphics2D)scene.create();
        java.awt.geom.Path2D visible=new java.awt.geom.Path2D.Double();
        int end=Math.min(300,x+11);
        for(int row=Math.max(0,y-27);row<Math.min(158,y+4);row++) {
            int start=-1;
            for(int col=Math.max(0,x-11);col<=end;col++) {
                if(col<end && depth[row][col]<=y) {
                    if(start<0) start=col;
                } else if(start>=0) {
                    visible.append(new Rectangle(start,row,col-start,1),false);
                    start=-1;
                }
            }
        }
        g.clip(visible);
        person(x,y,phase,false,left);
        g.dispose();
        g=scene;
    }

    /** @param room 场景名
     * @return 是否有可直接点击的角色
     */
    static boolean hasNpc(String room) {
        return room.equals("校园酒吧") || room.equals("维修间") || room.equals("图书馆");
    }

    private String last="";
    private final java.util.List<Rectangle> obstacles=new java.util.ArrayList<>();

    /**
     * 绘制家具的同时登记占地，仅检查人物脚下的矩形。
     * @param room 场景名
     * @param x 脚下横坐标
     * @param y 脚下纵坐标
     * @return 能否落脚
     */
    boolean free(String room,int x,int y) {
        prepare(room);
        for(Rectangle block:obstacles) {
            if(block.intersects(x-4,y-2,9,4)) return false;
        }
        return true;
    }

    /**
     * 共享绘图与碰撞缓存。
     * @param room 场景名
     */
    private void prepare(String room) {
        if(last.equals(room)) return;
        obstacles.clear();
        for(int[] row:depth) java.util.Arrays.fill(row,0);
        g=layer.createGraphics();
        build(room);
        g.dispose();
        last=room;
    }
    private Graphics2D g;
    private Random rng;
    private static final int DARK=0x0a1424, TEAL=0x68d5d4, LAMP=0xffce76;

    /**
     * 填充一个整像素矩形。
     * @param x 横坐标
     * @param y 纵坐标
     * @param w 宽度
     * @param h 高度
     * @param color 绘制颜色
     */
    private void rect(int x,int y,int w,int h,int color) {
        g.setColor(new Color(color));
        g.fillRect(x,y,w,h);
        if(foot>0 && x<300 && x+w>0) {
            for(int row=Math.max(0,y);row<Math.min(y+h,158);row++)
                java.util.Arrays.fill(depth[row],Math.max(0,x),Math.min(300,x+w),foot);
        }
    }

    /**
     * 用同心渐变模拟光源衰减。
     * @param x 横坐标
     * @param y 纵坐标
     * @param r 半径
     * @param rgb 光源颜色
     * @param alpha 中心亮度
     */
    private void halo(int x,int y,int r,int rgb,int alpha) {
        g.setPaint(new RadialGradientPaint(x,y,r,new float[]{0,1},
                new Color[]{new Color(rgb|(alpha<<24),true),new Color(rgb,true)}));
        g.fillRect(x-r,y-r,r*2,r*2);
    }

    /**
     * 图书馆书柜或酒吧瓶架。
     * @param x 横坐标
     * @param y 纵坐标
     * @param bottles 是否绘制瓶架
     */
    private void shelf(int x,int y,boolean bottles) {
        obstacles.add(new Rectangle(x,y,46,38));
        foot=y+38;
        rect(x-1,y-1,48,40,DARK);
        for (int j=0;j<3;j++) {
            rect(x,y+12*j,46,2,0x956052);
            for (int i=2;i<44;i+=4) {
                int h=4+rng.nextInt(6), c=new int[]{0x42788f,0x9e5265,0xad8257,0x4c9187}[rng.nextInt(4)];
                rect(x+i,y+12*j+12-h,3,h,c);
                rect(x+i,y+12*j+13-h,2,1,0xd1ac81);
                if (bottles) rect(x+i+1,y+10+12*j-h,1,3,c);
            }
        }
        rect(x,y+36,46,2,0x794d44);
        foot=0;
    }

    /**
     * 有反光的窗格。
     * @param x 横坐标
     * @param y 纵坐标
     * @param light 窗内是否有灯光
     */
    private void window(int x,int y,boolean light) {
        rect(x-2,y-2,33,33,0x142136);
        for(int i=0;i<3;i++) for(int j=0;j<2;j++) {
            int a=x+i*10,b=y+j*15;
            rect(a,b,8,13,light?0xf7b561:0x295078);
            rect(a,b,8,3,light?0xffe9a2:0x386d92);
            rect(a+2,b+4,1,6,light?0xffd697:0x4682a4);
        }
        rect(x-3,y+29,35,2,0x557088);
        halo(x+14,y+14,36,light?LAMP:0x46abff,55);
    }

    /**
     * 带阴影、抽屉和桌面物件的长桌。
     * @param x 横坐标
     * @param y 纵坐标
     * @param w 宽度
     * @param pc 是否放置电脑
     */
    private void desk(int x,int y,int w,boolean pc) {
        obstacles.add(new Rectangle(x,y,w,15));
        foot=y+15;
        rect(x-2,y+4,w+6,14,0x102134);
        rect(x,y,w,15,DARK);
        rect(x+1,y+1,w-2,8,0x926359);
        rect(x+1,y,w-2,2,0xcb9070);
        rect(x+2,y+10,w-4,4,0x563e49);
        for(int j=4;j<w-7;j+=15) rect(x+j,y+11,5,1,0xb28264);
        rect(x+4,y+3,8,5,0xa6b5b8);
        rect(x+5,y+4,5,1,0x536486);
        if(pc) {
            rect(x+w-20,y-8,16,12,DARK);
            rect(x+w-19,y-7,14,8,0x207287);
            rect(x+w-18,y-6,9,1,TEAL);
            rect(x+w-18,y-4,5,1,TEAL);
            rect(x+w-18,y+5,13,2,0x273849);
            halo(x+w-12,y,18,TEAL,63);
        }
        foot=0;
    }

    /**
     * 路灯和地面倒影。
     * @param x 横坐标
     * @param y 纵坐标
     */
    private void lamp(int x,int y) {
        obstacles.add(new Rectangle(x-4,y-4,9,6));
        foot=y+2; rect(x-4,y,9,2,DARK);
        rect(x-1,y-30,3,31,DARK);
        rect(x-4,y-37,9,10,DARK);
        rect(x-6,y-38,13,2,0x375575);
        rect(x-3,y-35,7,7,0xffb94b);
        rect(x-2,y-35,4,6,0xfff6c8);
        foot=0; halo(x,y-31,35,LAMP,115);
        halo(x,y,25,LAMP,70);
        for(int i=0;i<14;i++) rect(x-5+rng.nextInt(9),y+3+rng.nextInt(20),rng.nextInt(6),1,0xd59b60);
    }

    /**
     * 用多层色块绘制枝叶。
     * @param x 横坐标
     * @param y 纵坐标
     */
    private void tree(int x,int y) {
        obstacles.add(new Rectangle(x-5,y-6,10,9));
        foot=y+3;
        rect(x-4,y-30,9,32,0x112034);
        rect(x+2,y-26,2,25,0x374260);
        for(int i=0;i<160;i++) {
            int a=rng.nextInt(39)-19,b=rng.nextInt(33)-16;
            if(a*a+b*b<330) {
                rect(x+a-4,y+b-38,9,7,b>4?0x0b2538:0x144359);
                rect(x+a-3,y+b-38,5,2,b>4?0x195065:0x276879);
            }
        }
        foot=0;
    }

    /**
     * 按地点布置墙面、远景和两侧家具，中间十字走道始终畅通。
     * @param name 地点名称
     */
    private void build(String name) {
        rng=new Random(name.hashCode());
        boolean outside=name.equals("大学正门")||name.equals("雨庭");
        boolean wood=name.equals("校园酒吧")||name.equals("图书馆")||name.equals("阶梯教室");
        rect(0,0,300,158,wood?0x302435:0x142235);
        for(int y=0;y<158;y+=8) for(int x=-16;x<300;x+=32) {
            int tone=rng.nextInt(7)*0x010101;
            rect(x+(y%16),y,31,7,(wood?0x553746:outside?0x1b3c55:0x283c54)+tone);
        }
        for(int i=0;i<650;i++) rect(rng.nextInt(300),rng.nextInt(158),rng.nextInt(7),1,
                wood?0x674554:outside?0x315676:0x324961);
        rect(0,0,300,44,wood?0x302433:0x17283e);
        for(int y=0;y<44;y+=5) for(int x=-10;x<300;x+=20)
            rect(x+(y%10)*2,y,19,4,(wood?0x422e3a:0x20344e)+rng.nextInt(6)*0x010101);
        rect(0,42,300,4,DARK);
        for(int x:new int[]{10,58,210,258}) window(x,7,false);
        if(name.equals("雨庭")) {
            rect(0,0,300,49,0x102938);
            for(int j=0;j<340;j++) {
                int x=rng.nextInt(300),y=rng.nextInt(45);
                rect(x,y,10,4,y<20?0x19514e:0x256153);
                if(j%13==0) rect(x,y,3,3,0xa699cb);
            }
            for(int x=0;x<300;x+=12) rect(x,44,11,4,0x5c827d);
            for(int x:new int[]{15,48,260,285}) tree(x,58);
            for(int j=0;j<240;j++) {
                int x=rng.nextInt(300),y=48+rng.nextInt(110);
                rect(x,y,3+rng.nextInt(14),1,0x38737b);
            }
            for(int j=0;j<4;j++) {
                int x=132+j*18;
                rect(x,52,16,10,0x11232f);
                for(int k=0;k<4;k++) rect(x+4*k,53,2,8,0x537780);
            }
            desk(59,125,44,false);
            lamp(230,123);
            for(int x:new int[]{18,267}) tree(x,155);
            return;
        }
        if(outside) {
            for(int x=98;x<=200;x+=4) rect(x,14,2,32,DARK);
            rect(98,17,104,3,DARK);
            rect(98,35,104,2,DARK);
            for(int x:new int[]{93,196}) {
                rect(x,8,11,40,0x435877);
                rect(x-2,6,15,4,0x6a7b92);
                lamp(x+4,49);
            }
            for(int x:new int[]{15,48,260,285}) {
                tree(x,64);
                tree(x,164);
            }
            for(int i=0;i<60;i++) {
                int x=rng.nextInt(300),y=52+rng.nextInt(105);
                rect(x,y,6+rng.nextInt(17),1,0x3c7091);
                rect(x+4,y+2,5,1,0x5688a1);
            }
            desk(59,125,44,false);
            lamp(230,123);
        } else {
            rect(0,46,6,112,DARK);
            rect(294,46,6,112,DARK);
            rect(0,152,300,6,DARK);
            if(wood) {
                for(int x:new int[]{5,55,198,248}) shelf(x,5,name.equals("校园酒吧"));
                if(name.equals("阶梯教室")) {
                    rect(38,7,80,33,0x8a6651);
                    rect(40,9,76,29,0x164047);
                    for(int i=0;i<12;i++) rect(48+rng.nextInt(45),14+rng.nextInt(17),10,1,0x89afa7);
                }
            }
            if(hasNpc(name)) obstacles.add(new Rectangle(187,73,12,7));
            if(name.equals("广播站") || name.equals("维修间") || name.equals("计算机实验室")) {
                studio(name);
                return;
            }
            for(int x:new int[]{18,219}) {
                desk(x,56,61,name.equals("计算机实验室")||name.equals("行政办公室"));
                desk(x,122,61,name.equals("广播站")||name.equals("旧录音室"));
                if(name.equals("阶梯教室")) desk(x+3,103,55,false);
                if(name.equals("图书馆")) shelf(x+6,104,false);
            }
            if(name.equals("钟楼")) {
                g.setColor(new Color(0x855536)); g.fillOval(122,-9,56,56);
                g.setColor(new Color(0xffda86)); g.fillOval(125,-6,50,50);
                for(int j=0;j<12;j++) rect(149+(int)(20*Math.cos(j*Math.PI/6)),18+(int)(20*Math.sin(j*Math.PI/6)),2,2,DARK);
                g.setColor(new Color(DARK)); g.drawLine(150,19,137,17);g.drawLine(150,19,168,23);
                halo(150,19,52,LAMP,48);
            } else if(name.equals("校园酒吧")) {
                desk(172,53,91,false);
                window(110,7,true);
            } else if(name.equals("行政办公室")) {
                window(101,6,true);
                shelf(155,6,false);
            } else if(!wood) {
                int face=name.equals("配电室")?0x895538:name.equals("维修间")?0x3e5864:0x294965;
                for(int i=0;i<4;i++) {
                    int x=78+36*i;
                    rect(x,6,32,39,DARK);
                    rect(x+2,8,28,35,face);
                    for(int j=0;j<5;j++) {
                        rect(x+5,12+j*6,16,3,DARK);
                        rect(x+24,12+j*6,2,2,rng.nextBoolean()?TEAL:0xe87756);
                    }
                    if(name.equals("旧录音室")||name.equals("广播站")) {
                        g.setColor(new Color(0xa0a7b6));g.fillOval(x+4,10,24,24);
                        g.setColor(new Color(DARK));g.fillOval(x+10,16,12,12);
                    }
                }
            }
            // 远景之外，房间地面的设备也标识场景用途。
            if(name.equals("配电室")) {
                for(int i=0;i<6;i++) {
                    rect(100+i*17,49,9,3,0xe9ac39);
                    rect(108+i*17,49,8,3,DARK);
                }
                for(int i=0;i<4;i++) {
                    rect(19+i*5,72,2,31,0x78503d);
                    rect(19+i*5,101,51,2,0x78503d);
                }
            }
            if(name.equals("旧录音室")) {
                for(int i=0;i<5;i++) {
                    foot=71; rect(222+i*10,52,9,9,DARK);
                    rect(223+i*10,53,7,3,0xb3855a);
                }
                for(int i=0;i<3;i++) {
                    foot=137; rect(28+i*18,109,16,22,DARK);
                    g.setColor(new Color(0x627694)); g.fillOval(31+i*18,115,10,10);
                    foot=0;
                }
            }
            if(name.equals("校园酒吧")) {
                for(int x=40;x<270;x+=55) {
                    rect(x,0,1,18,DARK);
                    rect(x-4,18,9,4,0xaa5644);
                    rect(x-2,22,5,2,LAMP);
                    halo(x,23,25,LAMP,86);
                }
            }
            for(int x:new int[]{18,280}) halo(x,42,55,wood?LAMP:TEAL,61);
        }
    }

    /**
     * 绘制雨衣、深色头发和两帧交替的靴子。
     * @param x 横坐标
     * @param y 纵坐标
     * @param phase 行走帧
     * @param npc 是否为非玩家角色
     * @param left 是否朝左
     */
    private void person(int x,int y,int phase,boolean npc,boolean left) {
        g.setColor(new Color(0,0,0,95));g.fillOval(x-9,y-3,18,6);
        int step=phase==0?0:phase%2==0?1:-1;
        rect(x-5,y-6,4,7+step,DARK);
        rect(x+1,y-6,4,7-step,DARK);
        y-=Math.abs(step);
        boolean worker=npc && last.equals("维修间"), reader=npc && last.equals("图书馆");
        int coat=worker?0x629bda:reader?0xc392d8:npc?0x8bc6c1:0xffbb37;
        rect(x-7,y-14,14,11,DARK);
        rect(x-6,y-13,12,9,npc?0x428d94:0xc06829);
        rect(x-4,y-13,8,8,coat);
        rect(x-6,y-12,12,2,coat);
        rect(x-7,y-23,14,11,0x11182b);
        rect(x-5,y-25,10,3,0x172038);
        rect(x-5,y-22,9,2,0x344765);
        rect(x-4,y-19,9,6,0xffc297);
        rect(x-4,y-19,3,2,0x15192c);
        int f=left?-1:1;
        rect(x-2+f,y-17,1,2,DARK);
        rect(x+2+f,y-17,1,2,DARK);
        rect(x-5,y-14,10,2,npc?0xb45752:0xffda72);
        rect(x-6,y-21,2,7,0x111728);
        rect(x+4,y-21,2,6,0x111728);
        rect(x-2,y-21,3,3,0x111728);
        rect(x-4,y-23,5,1,0x41516a);
        if(worker) {
            rect(x-6,y-26,12,5,0xf2a537);
            rect(x-9,y-22,16,2,LAMP);
            rect(x-5,y-26,2,4,0xffdf99);
        } else if(reader) {
            rect(x+5,y-23,4,5,0x503455);
            rect(x-5,y-18,10,3,DARK);
            rect(x-4,y-18,3,2,0xa9dcf5);
            rect(x+1,y-18,3,2,0xa9dcf5);
        }
        rect(x-f*6-1,y-11,3,6,0x223958);
        rect(x-1,y-12,1,7,0x89502a);
        rect(x-4,y-7,2,1,0xffebb3);
        rect(x+2,y-7,2,1,0xffebb3);
        rect(x+f*7-2,y-9,4,2,npc?0xba7978:0xfffbd0);
    }

    /**
     * 按画布比例绘制两层有视差的斜雨。
     * @param g 绘图上下文
     * @param width 画布宽度
     * @param height 画布高度
     * @param tick 动画时钟
     */
    static void rain(Graphics2D g,int width,int height,int tick) {
        int factor=width>400?3:1;
        for(int i=0;i<135;i++) {
            int speed=2+i%4;
            int a=Math.floorMod(131*i+37*(i%7)-factor*tick/2,width);
            int b=Math.floorMod(i*103+i*i*17+tick*speed*factor,height);
            g.setColor(new Color(161,213,246,22+speed*9));
            g.drawLine(a,b,a-factor,b+speed*factor);
        }
    }

    /**
     * 合成当前房间和人物。
     * @param target 输出画布
     * @param room 场景名称
     * @param x 横坐标
     * @param y 纵坐标
     * @param phase 行走帧
     * @param left 是否朝左
     * @param tick 动画时钟
     * @param power 备用供电状态
     * @param torch 是否持有手电筒
     */
    void paint(Graphics2D target,String room,int x,int y,int phase,boolean left,int tick,boolean power,boolean torch) {
        prepare(room);
        g=(Graphics2D)target.create(30,90,900,474);
        g.scale(3,3);
        g.drawImage(layer,0,0,null);

        boolean wet=room.equals("大学正门")||room.equals("雨庭");
        g.setColor(new Color(1,5,30,power?16:65));
        g.fillRect(0,0,300,158);
        if(power) {
            for(int a:new int[]{28,272}) halo(a,29,91,LAMP,85);
        }
        if(wet) {
            rain(g,300,158,tick);
            for(int i=0;i<9;i++) {
                int radius=(tick+i*53)%36;
                g.setColor(new Color(136,213,255,115-3*radius));
                g.drawOval(12+(i*83)%272-radius/3,60+(i*59)%90,radius*2/3,radius/5);
            }
        }
        if(hasNpc(room) && y>=78) person(193,78,0,true,true);
        halo(x,y-10,30,LAMP,56);
        drawPlayer(x,y,phase,left);
        if(hasNpc(room) && y<78) person(193,78,0,true,true);
        if(torch) {
            int dir=left?-1:1;
            for(int i=0;i<5;i++) halo(x+dir*(9+9*i),y-9,7+i*4,LAMP,48-i*5);
        }
        if(room.equals("广播站")||room.equals("旧录音室"))
            halo(101,19,13,0xff4841,105+(int)(60*Math.sin(tick*.12)));
        g.dispose();
    }
}
