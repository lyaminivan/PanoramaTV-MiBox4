package com.gathin.tvhome;

import android.app.*;
import android.content.*;
import android.os.*;
import java.lang.Process;
import android.widget.Toast;
import java.io.*;

/** Optional shortcut for Xiaomi PI.3933. No polling, file logging or wake lock. */
public class PrimeService extends Service {
    private static final String CHANNEL="prime_button";
    static volatile boolean active;
    private final Handler main=new Handler(Looper.getMainLooper());
    private ReaderThread reader;
    private final BroadcastReceiver screen=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent intent){
            if(Intent.ACTION_SCREEN_OFF.equals(intent.getAction()))pause();
            else if(Intent.ACTION_SCREEN_ON.equals(intent.getAction())&&active)listen();
        }
    };
    @Override public void onCreate(){
        super.onCreate();
        IntentFilter events=new IntentFilter(Intent.ACTION_SCREEN_ON);
        events.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screen,events);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(Build.VERSION.SDK_INT!=28||!PrimeFeature.ready(this)){
            active=false;pause();stopSelf(id);return START_NOT_STICKY;
        }
        showAndroid9Notification();
        active=true;
        listen();
        return PrimeFeature.autostart(this)?START_STICKY:START_NOT_STICKY;
    }
    // Only API 28 can resolve this service (prime_supported) or pass onStartCommand.
    // Lint checks targetSdk 34 even for this Android 9 path. No modern FGS type applies.
    @android.annotation.SuppressLint("ForegroundServiceType")
    private void showAndroid9Notification(){
        NotificationManager nm=getSystemService(NotificationManager.class);
        Context localized=LauncherLocale.wrap(this);
        String title=localized.getString(R.string.pano_remote_button);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,title,NotificationManager.IMPORTANCE_LOW));
        startForeground(14,new Notification.Builder(this,CHANNEL)
            .setSmallIcon(R.drawable.pano_play).setContentTitle(title)
            .setContentText(localized.getString(R.string.pano_remote_notification)).setOngoing(true).build());
    }
    private void message(int text){
        Toast.makeText(this,LauncherLocale.wrap(this).getString(text),Toast.LENGTH_SHORT).show();
    }
    private void listen(){
        if(reader!=null||!getSystemService(PowerManager.class).isInteractive())return;
        if(!PrimeFeature.ready(this)){active=false;stopSelf();return;}
        reader=newReader();
        reader.start();
    }
    ReaderThread newReader(){return new ReaderThread();}
    private void pause(){
        ReaderThread old=reader;reader=null;
        if(old!=null)old.shutdown();
    }
    @Override public void onDestroy(){
        active=false;pause();PrimeFeature.endSession();unregisterReceiver(screen);
        main.removeCallbacksAndMessages(null);stopForeground(true);super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}

    void press(ReaderThread source,long detected){
        if(source==null||source!=reader||!active||SystemClock.elapsedRealtime()-detected>1500||
            !getSystemService(PowerManager.class).isInteractive())return;
        String target=PrimeFeature.target(this);
        if(!PrimeFeature.ready(this)){pause();stopSelf();return;}
        try{
            if(LauncherKeys.RECENT.equals(target))
                startActivity(NetflixLinkActivity.requestRecents(this,true));
            else NetflixLinkActivity.launch(this,target);
        }catch(ActivityNotFoundException|SecurityException ex){
            message(R.string.pano_remote_prime_error);
            stopSelf();
        }
    }

    // Streaming approach inspired by bycop/remote-mapper KeyReader (MIT).
    class ReaderThread extends Thread {
        private volatile boolean closed;
        private volatile Process child;
        ReaderThread(){super("PrimeButton");}
        void shutdown(){
            closed=true;
            Process current=child;
            if(current!=null)current.destroy();
            interrupt();
        }
        @Override public void run(){
            try{
                PrimeFilter filter=new PrimeFilter(System.currentTimeMillis());
                if(closed)return;
                child=new ProcessBuilder(filter.command()).redirectErrorStream(true).start();
                if(closed)return;
                try(BufferedReader in=new BufferedReader(new InputStreamReader(child.getInputStream()))){
                    String line;
                    while(!closed&&(line=in.readLine())!=null){
                        if(filter.accept(line,System.currentTimeMillis())){
                            long detected=SystemClock.elapsedRealtime();
                            main.post(()->press(this,detected));
                        }
                    }
                }
            }catch(IOException|SecurityException ignored){
                // Stop on unavailable logcat instead of retrying in the background.
            }finally{
                if(child!=null)child.destroy();
                if(!closed)main.post(()->{
                    if(reader==this){
                        message(R.string.pano_remote_log_stopped);
                        stopSelf();
                    }
                });
            }
        }
    }
}
