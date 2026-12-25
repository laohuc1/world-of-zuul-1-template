package cn.edu.whut.sept.zuul;

import java.io.BufferedInputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.*;

/** 在后台预装短音效和循环主题；没有声卡时保持游戏可用。 */
final class Soundscape {
    private final Map<String,Clip> sounds=new HashMap<>();
    private boolean on=true;
    private boolean ready;

    /** 异步初始化，避免阻塞事件线程。 */
    Soundscape() {
        Thread loader=new Thread(this::load,"lantern-audio");
        loader.setDaemon(true);
        loader.start();
    }

    /** 将音频读入可重复播放的剪辑。 */
    private void load() {
        for(String id:new String[]{"theme","click","step","door"}) {
            try(BufferedInputStream stream=new BufferedInputStream(Lantern.asset(id+".wav"));
                    AudioInputStream audio=AudioSystem.getAudioInputStream(stream)) {
                Clip clip=AudioSystem.getClip();
                clip.open(audio);
                synchronized(this) {
                    sounds.put(id,clip);
                    if(on && id.equals("theme")) clip.loop(Clip.LOOP_CONTINUOUSLY);
                }
            } catch(Exception ex) {
                System.err.println("Audio unavailable: "+id+" "+ex.getMessage());
            }
        }
        synchronized(this) { ready=true; }
    }

    /** @return 当前声音按钮标签 */
    synchronized String label() {
        if(ready && sounds.isEmpty()) return "无音频设备";
        return on?"声音  开":"声音  关";
    }

    /** 暂停或恢复游戏声音，不改变系统音量。 */
    synchronized void toggle() {
        on=!on;
        if(!on) sounds.values().forEach(Clip::stop);
        else if(sounds.containsKey("theme")) sounds.get("theme").loop(Clip.LOOP_CONTINUOUSLY);
    }

    /** @param id 音效名称 */
    synchronized void play(String id) {
        Clip clip=sounds.get(id);
        if(on && clip!=null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }
}
