package com.gathin.tvhome;

import android.content.SharedPreferences;
import android.os.Handler;
import android.view.InputDevice;
import android.view.KeyEvent;
import java.util.function.Consumer;
import static android.view.KeyEvent.*;

/** Foreground shortcuts only. Never installs an input filter. */
final class LauncherKeys {
    static final String RECENT="@recent", EDIT="@edit";
    static final int DOUBLE_MS=300;
    private final SharedPreferences prefs;
    private final Consumer<String> launch;
    private final Handler timer;
    private String down,waiting,tap;
    private int device;
    private long released;
    private boolean second, longPress;
    LauncherKeys(SharedPreferences prefs, Handler timer, Consumer<String> launch){
        this.prefs=prefs;this.timer=timer;this.launch=launch;
    }
    static String id(KeyEvent e){
        int k=e.getKeyCode();
        if(!e.hasNoModifiers())return null;
        if(k>=KEYCODE_BUTTON_1&&k<=KEYCODE_BUTTON_16)return "BUTTON_"+(k-KEYCODE_BUTTON_1+1);
        if(k>=KEYCODE_F1&&k<=KEYCODE_F12)return "F"+(k-KEYCODE_F1+1);
        if(k>=KEYCODE_PROG_RED&&k<=KEYCODE_PROG_BLUE)
            return new String[]{"PROG_RED","PROG_GREEN","PROG_YELLOW","PROG_BLUE"}[k-KEYCODE_PROG_RED];
        if(k==KEYCODE_ALL_APPS)return "ALL_APPS";
        // PI.3933 defines NETFLIX outside Android 9's standard key table.
        if(e.getScanCode()==393&&(k==KEYCODE_UNKNOWN||k>288)){
            InputDevice d=e.getDevice();
            if(d!=null&&d.getVendorId()==0x2717&&d.getProductId()==0x32b9)return "NETFLIX";
        }
        return null;
    }
    String get(String key,int gesture){return prefs.getString("bind."+key+"."+gesture,null);}
    void set(String key,int gesture,String action){
        cancel();
        prefs.edit().putString("bind."+key+"."+gesture,action).apply();
    }
    private final Runnable expire=this::flush;
    private void flush(){
        String action=tap;cancel();
        if(action!=null)launch.accept(action);
    }
    void cancel(){
        timer.removeCallbacks(expire);
        down=waiting=tap=null;second=longPress=false;
    }
    boolean handle(KeyEvent e){
        boolean menu=e.getKeyCode()==KEYCODE_MENU&&e.hasNoModifiers();
        String key=menu?"MENU":id(e);
        int input=e.getDeviceId();
        if(key==null){
            if(e.getAction()==ACTION_DOWN)cancel();
            return false;
        }
        String single=menu?EDIT:get(key,0),hold=menu?RECENT:get(key,1),twice=menu?null:get(key,2);
        if(single==null&&hold==null&&twice==null){cancel();return false;}
        if(e.isCanceled()){cancel();return true;}
        if(e.getAction()==ACTION_DOWN){
            if(e.getRepeatCount()!=0){
                if(key.equals(down)&&input==device&&e.isLongPress())longPress=true;
                return true;
            }
            longPress=e.isLongPress();
            second=key.equals(waiting)&&device==input&&e.getEventTime()-released<=DOUBLE_MS;
            timer.removeCallbacks(expire);
            waiting=tap=null;
            down=key;device=input;
        }else if(e.getAction()==ACTION_UP&&key.equals(down)&&input==device){
            long duration=longPress?RemoteKeys.HOLD_MS:e.getEventTime()-e.getDownTime();
            boolean held=duration>=RemoteKeys.HOLD_MS;
            String action=RemoteKeys.target(single,hold,duration);
            if(!held&&twice!=null&&!second){
                down=null;waiting=key;tap=single;released=e.getEventTime();
                timer.postDelayed(expire,DOUBLE_MS);
            }else{
                if(!held&&second)action=twice;
                cancel();
                if(action!=null)launch.accept(action);
            }
        }
        return true;
    }
}
