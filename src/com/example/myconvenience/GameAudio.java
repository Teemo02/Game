package com.example.myconvenience;
import javax.sound.sampled.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.prefs.Preferences;
/** Audio is independent of simulation; a missing audio device never prevents play. */
final class GameAudio {
    private static final Preferences prefs=Preferences.userNodeForPackage(GameAudio.class);
    private static final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"game-audio");t.setDaemon(true);return t;});
    private static final Map<String,Clip> effects=new HashMap<>();
    private static Clip music;
    private static String track="";
    static volatile int bgm=prefs.getInt("bgm",40),sfx=prefs.getInt("sfx",60);
    static volatile boolean mute=prefs.getBoolean("mute",false);
    private static Clip open(String key)throws Exception{
        try(var raw=GameAudio.class.getResourceAsStream("/audio/"+key+".wav")){
            if(raw==null)throw new IOException(key);
            try(var in=AudioSystem.getAudioInputStream(new BufferedInputStream(raw))){
                Clip c=AudioSystem.getClip();try{c.open(in);return c;}catch(Exception e){c.close();throw e;}
            }
        }
    }
    private static void volume(Clip c,int n){
        if(c!=null&&c.isControlSupported(FloatControl.Type.MASTER_GAIN)){
            FloatControl v=(FloatControl)c.getControl(FloatControl.Type.MASTER_GAIN);
            v.setValue(n==0?v.getMinimum():Math.max(v.getMinimum(),Math.min(v.getMaximum(),(float)(20*Math.log10(n/100.0)))));
        }
    }
    static void music(String key){worker.execute(()->{
        if(!track.equals(key)){if(music!=null){music.close();music=null;}track=key;}
        updateMusic();
    });}
    private static void updateMusic(){
        if(mute||bgm==0||track.isEmpty()){if(music!=null)music.stop();return;}
        try{if(music==null)music=open(track);volume(music,bgm);if(!music.isRunning())music.loop(Clip.LOOP_CONTINUOUSLY);}catch(Exception ignored){}
    }
    static void play(String key){if(mute||sfx==0)return;worker.execute(()->{
        if(mute||sfx==0)return;
        try{Clip c=effects.get(key);if(c==null){c=open(key);effects.put(key,c);}c.stop();c.setFramePosition(0);volume(c,sfx);c.start();}catch(Exception ignored){}
    });}
    static void configure(int b,int s,boolean m){
        bgm=b;sfx=s;mute=m;prefs.putInt("bgm",b);prefs.putInt("sfx",s);prefs.putBoolean("mute",m);
        worker.execute(()->{updateMusic();for(Clip c:effects.values()){if(mute||sfx==0)c.stop();else volume(c,sfx);}});
    }
}
