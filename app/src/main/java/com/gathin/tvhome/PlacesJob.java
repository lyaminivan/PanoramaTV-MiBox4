package com.gathin.tvhome;

import android.app.job.*;
import android.content.*;
import android.os.PersistableBundle;
import java.util.concurrent.*;

/** One network-constrained job. Recreate it after reboot on the next launcher start. */
public final class PlacesJob extends JobService {
    static final int ID=3811;
    static final String ENGLISH="places.english";
    static final long DAY=86400000L;
    static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private Future<?> running;
    private static boolean cleaned;
    static boolean enabled(Saver s){return s.online() && s.order(Saver.PLACES)!=2;}
    static long delay(long now,long last){
        return last<=0 || last>now ? 0 : Math.max(0,DAY-(now-last));
    }
    static String lastKey(boolean english){return english?"places.last.en":"places.last";}
    static void plan(Context context,Saver s){
        Context app=context.getApplicationContext();
        if(!cleaned){
            cleaned=true;
            worker.execute(()->Places.cleanup(app));
        }
        enqueue(app,s,LauncherLocale.isEnglish(context));
    }
    static void enqueue(Context app,Saver s,boolean english){
        JobScheduler js=app.getSystemService(JobScheduler.class);
        if(js==null)return;
        if(!enabled(s)){js.cancel(ID);js.cancel(ID+1);return;}
        JobInfo pending=js.getPendingJob(ID);
        if(pending==null)pending=js.getPendingJob(ID+1);
        // Jobs scheduled by older releases have no extras and belong to the Russian album.
        if(pending!=null&&pending.getExtras().getBoolean(ENGLISH,false)==english)return;
        if(pending!=null)js.cancel(pending.getId());
        // Recheck the selected album on the worker. The other language may have evicted it.
        schedule(app,pending!=null&&pending.getId()==ID?ID+1:ID,0,english);
    }
    private static void schedule(Context c,int id,long wait,boolean english){
        JobScheduler js=c.getSystemService(JobScheduler.class);
        PersistableBundle extras=new PersistableBundle();
        extras.putBoolean(ENGLISH,english);
        js.schedule(new JobInfo.Builder(id,new ComponentName(c,PlacesJob.class))
            .setExtras(extras)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setRequiresStorageNotLow(true).setMinimumLatency(wait)
            .setBackoffCriteria(1800000L,JobInfo.BACKOFF_POLICY_EXPONENTIAL).build());
    }
    @Override public boolean onStartJob(JobParameters args){
        Saver s=new Saver(this);
        if(!enabled(s))return false;
        boolean english=LauncherLocale.isEnglish(this);
        if(args.getExtras().getBoolean(ENGLISH,false)!=english){
            enqueue(this,s,english);
            return false;
        }
        String key=lastKey(english);
        running=worker.submit(()->{
            Places places=new Places(this,english);
            long wait=places.list().isEmpty()?0:delay(System.currentTimeMillis(),s.prefs.getLong(key,0));
            try{
                if(wait==0 && places.refresh()){
                    s.prefs.edit().putLong(key,System.currentTimeMillis()).apply();
                    wait=DAY;
                }
            }catch(Places.Throttle e){wait=e.waitMs;}
            catch(InterruptedException e){Thread.currentThread().interrupt();return;}
            catch(Exception ignored){ /* JobScheduler retries without losing the offline album. */ }
            if(Thread.currentThread().isInterrupted())return;
            long next=wait;
            new android.os.Handler(getMainLooper()).post(()->{
                if(active!=args)return;
                active=null;
                if(english!=LauncherLocale.isEnglish(this)){
                    jobFinished(args,false);
                    plan(this,s);
                    return;
                }
                if(enabled(s)&&next>0)schedule(this,args.getJobId()==ID?ID+1:ID,next,english);
                jobFinished(args,enabled(s)&&next==0);
            });
        });
        active=args;
        return true;
    }
    private JobParameters active;
    @Override public boolean onStopJob(JobParameters args){
        if(active==args){active=null;running.cancel(true);}
        return enabled(new Saver(this))&&args.getExtras().getBoolean(ENGLISH,false)==LauncherLocale.isEnglish(this);
    }
}
