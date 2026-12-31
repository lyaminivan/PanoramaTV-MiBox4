package com.gathin.tvhome;

import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;

final class PrimeFeature {
    private static final String AMAZON="com.amazon.amazonvideo.livingroom";
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("shortcuts",0);}
    static String target(Context c){return prefs(c).getString("primeTarget",null);}
    static boolean supported(){
        return Build.VERSION.SDK_INT==28&&"MIBOX4".equals(Build.MODEL)&&"oneday".equals(Build.DEVICE)
                &&"PI.3933 release-keys".equals(Build.DISPLAY);
    }
    static boolean allowed(Context c){
        return supported()&&c.checkSelfPermission("android.permission.READ_LOGS")==PackageManager.PERMISSION_GRANTED;
    }
    // Temporary consent belongs to the running process, never to the saved shortcut.
    private static boolean session;
    static boolean autostart(Context c){return prefs(c).getBoolean("primeAutoStart",false);}
    static boolean enabled(Context c){return session||autostart(c);}
    static void endSession(){session=false;}
    static void persist(Context c,boolean value){
        endSession();
        prefs(c).edit().putBoolean("primeAutoStart",value).apply();
    }
    static boolean ready(Context c){
        if(!enabled(c)||!allowed(c))return false;
        String pkg=target(c);
        if(LauncherKeys.RECENT.equals(pkg))return true;
        if(pkg==null||pkg.isEmpty()||pkg.equals(c.getPackageName())||AMAZON.equals(pkg))return false;
        PackageManager pm=c.getPackageManager();
        return pm.getLeanbackLaunchIntentForPackage(pkg)!=null||pm.getLaunchIntentForPackage(pkg)!=null;
    }
    static boolean start(Context c){
        if(!ready(c))return false;
        try{
            return c.startForegroundService(new Intent(c,PrimeService.class))!=null;
        }catch(IllegalStateException|SecurityException ex){return false;}
    }
    static void add(PanoramaActivity a){
        if(!supported())return;
        String pkg=target(a);
        String status=pkg==null?a.getString(R.string.pano_remote_unset)
                :a.getString(PrimeService.active?R.string.pano_remote_on:R.string.pano_remote_off,a.actionName(pkg));
        a.option(a.getString(R.string.pano_remote_prime),status,()->new PrimeFeature(a).show());
    }
    private final PanoramaActivity a;
    private PrimeFeature(PanoramaActivity a){this.a=a;}
    private void show(){
        String pkg=target(a);
        if(!supported()){a.buttons();return;}
        boolean permitted=allowed(a);
        int summary=!permitted?R.string.pano_remote_setup:autostart(a)?R.string.pano_remote_auto_on:
                session?R.string.pano_remote_session:R.string.pano_remote_auto_off;
        a.beginList();
        String hint=pkg==null&&!permitted?a.getString(R.string.pano_remote_permission):a.actionName(pkg);
        a.option(a.getString(R.string.pano_remote_choose),hint,this::targets);
        if(pkg!=null){
            if(enabled(a)){
                a.option(a.getString(R.string.pano_remote_disable),a.getString(R.string.pano_remote_disable_hint),()->stop(false));
                if(!PrimeService.active&&permitted)
                    a.option(a.getString(R.string.pano_remote_retry),a.getString(R.string.pano_remote_stopped),()->enable(autostart(a)));
            }
            else if(permitted)a.option(a.getString(R.string.pano_remote_enable),a.getString(R.string.pano_remote_enable_hint),this::confirm);
            else a.option(a.getString(R.string.pano_remote_inactive),
                a.getString(R.string.pano_remote_access),
                ()->message(R.string.pano_remote_requires));
            a.option(a.getString(R.string.pano_remote_reset),a.getString(R.string.pano_remote_reset_hint),()->stop(true));
        }
        a.listPanel(a.getString(R.string.pano_remote_prime),a.getString(summary),a::buttons);
        privacyNote();
    }
    private void privacyNote(){
        a.listNote(R.string.pano_remote_privacy_1,R.string.pano_remote_privacy_2,
                R.string.pano_remote_privacy_3,R.string.pano_remote_privacy_4);
    }
    private void targets(){
        a.beginList();
        a.option(a.getString(R.string.pano_remote_recents),a.getString(R.string.pano_remote_recents_hint),()->save(LauncherKeys.RECENT));
        for(String pkg:a.order)if(a.discovered.containsKey(pkg)&&!AMAZON.equals(pkg))
            a.option(a.label(pkg),pkg,()->save(pkg));
        a.listPanel(a.getString(R.string.pano_remote_button),a.getString(R.string.pano_remote_save_hint),this::show);
    }
    private void save(String value){
        disable();
        prefs(a).edit().putString("primeTarget",value).apply();
        show();
    }
    private void confirm(){
        a.beginList();
        a.option(a.getString(R.string.pano_remote_cancel),a.getString(R.string.pano_remote_keep_off),this::show);
        a.option(a.getString(R.string.pano_remote_session),a.getString(R.string.pano_remote_session_hint),()->enable(false));
        a.option(a.getString(R.string.pano_remote_autostart),a.getString(R.string.pano_remote_autostart_hint),()->enable(true));
        a.listPanel(a.getString(R.string.pano_remote_access_title),a.getString(R.string.pano_remote_access_warning),this::show);
        privacyNote();
    }
    private void enable(boolean automatic){
        if(!allowed(a)||target(a)==null){show();return;}
        persist(a,automatic);
        session=!automatic;
        if(!start(a)){
            persist(a,false);
            show();
            message(R.string.pano_remote_check);
            return;
        }
        a.returnCenter(5);
        message(automatic?R.string.pano_remote_enabled:R.string.pano_remote_temporary);
    }
    private void disable(){
        persist(a,false);
        PrimeService.active=false;
        a.stopService(new Intent(a,PrimeService.class));
    }
    private void stop(boolean reset){
        disable();
        if(reset)prefs(a).edit().remove("primeTarget").apply();
        a.buttons();
    }
    private void message(int text){Toast.makeText(a,a.getString(text),Toast.LENGTH_SHORT).show();}
}
