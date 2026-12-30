package com.gathin.tvhome;

import android.app.Activity;
import android.content.Context;

import android.os.Bundle;
import android.view.*;
import com.gathin.winter.WinterCabinView;
import io.github.nottoobright.koipond.PondView;
import io.github.magicdude4eva.orrery.SceneView;

/** CleanYourTV's idle activity. Only the chosen renderer is constructed. */
public class ClockActivity extends Activity {
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(LauncherLocale.wrap(base));}
    PanoramaSlides slides;
    View renderer;
    private Runnable begin=()->{},end=()->{};
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        Saver saver=new Saver(this);
        int n=Saver.resolve(getIntent().getIntExtra("preview",saver.selected()));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE);
        switch(n){
            case Saver.POND:{PondView v=new PondView(this);renderer=v;begin=v::start;end=v::stop;break;}
            case Saver.ORRERY:{SceneView v=new SceneView(this);renderer=v;begin=v::start;end=v::stop;break;}
            case Saver.CABIN:{WinterCabinView v=new WinterCabinView(this);renderer=v;begin=v::start;end=v::stop;break;}
            default:slides=new PanoramaSlides(this,saver,n);renderer=slides.root;begin=slides::start;end=slides::stop;
        }
        setContentView(renderer);
    }
    @Override protected void onResume(){
        super.onResume();
        begin.run();
    }
    @Override protected void onPause(){
        end.run();
        super.onPause();
        if(!isFinishing())finish();
    }
    private int wakeKey=-1;
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        // The key that wakes the clock should not also act on Home, so it is consumed here.
        if(event.getAction()==KeyEvent.ACTION_DOWN)wakeKey=event.getKeyCode();
        if(event.getAction()==KeyEvent.ACTION_UP&&event.getKeyCode()==wakeKey){
            if(wakeKey==KeyEvent.KEYCODE_DPAD_UP&&slides!=null&&slides.showSource())return true;
            finish();
        }
        return true;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP)finish();return true;}

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        finish();
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
