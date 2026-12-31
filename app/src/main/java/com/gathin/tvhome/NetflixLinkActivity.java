package com.gathin.tvhome;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import java.util.*;

/** Adapted from EnnaKenT/cleanyourtv PR 4418 (MIT), for Xiaomi PI.3933. */
public final class NetflixLinkActivity extends Activity {
    static final String LINK="nflx://www.netflix.com/";
    static final String RECENTS=BuildConfig.APPLICATION_ID+".OPEN_RECENT_APPS";
    private static String pendingRequest;
    private static long issuedAt;

    private static boolean issuedByPrime;

    // The launcher, link activity and service share the main thread. A raw intent to
    // the exported launcher must not open the user's launch history.
    static Intent requestRecents(Context context,boolean prime){
        // Keep the source in-process. Never trust a source provided in an extra.
        issuedByPrime=prime;
        pendingRequest=UUID.randomUUID().toString();
        issuedAt=android.os.SystemClock.elapsedRealtime();
        return new Intent(context,PanoramaActivity.class).setAction(RECENTS)
                .putExtra("request",pendingRequest).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
    static boolean consumeRecents(Context context,Intent input){
        if(pendingRequest==null || !RECENTS.equals(input.getAction()))return false;
        if(android.os.SystemClock.elapsedRealtime()-issuedAt>5000){
            pendingRequest=null;
            return false;
        }
        try{
            if(!pendingRequest.equals(input.getStringExtra("request")))return false;
        }catch(android.os.BadParcelableException | ClassCastException malformed){
            return false;
        }
        pendingRequest=null;
        if(issuedByPrime)return PrimeFeature.ready(context)&&LauncherKeys.RECENT.equals(PrimeFeature.target(context));
        return LauncherKeys.RECENT.equals(target(context));
    }
    private static SharedPreferences prefs(Context c){
        return c.getSharedPreferences("shortcuts",MODE_PRIVATE);
    }
    static String target(Context c){return prefs(c).getString("netflixLink",null);}

    static boolean assign(Context c,String value){
        PackageManager pm=c.getPackageManager();
        ComponentName component=new ComponentName(c,NetflixLinkActivity.class);
        int state=value==null?PackageManager.COMPONENT_ENABLED_STATE_DEFAULT:
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        try{
            if(pm.getComponentEnabledSetting(component)!=state)
                pm.setComponentEnabledSetting(component,state,PackageManager.DONT_KILL_APP);
        }catch(SecurityException|IllegalArgumentException ex){return false;}
        if(!Objects.equals(value,target(c)))prefs(c).edit().putString("netflixLink",value).apply();
        return true;
    }

    static void launch(Context a,String pkg){
        PackageManager pm=a.getPackageManager();
        if(pkg.equals(a.getPackageName()))throw new ActivityNotFoundException();
        Intent it=pm.getLeanbackLaunchIntentForPackage(pkg);
        if(it==null)it=pm.getLaunchIntentForPackage(pkg);
        if(it==null)throw new ActivityNotFoundException();
        a.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        LinkedHashSet<String> recent=new LinkedHashSet<>();
        recent.add(pkg);
        for(String previous:prefs(a).getString("recent","").split(","))
            if(!previous.isEmpty()&&recent.size()<12)recent.add(previous);
        prefs(a).edit().putString("recent",TextUtils.join(",",recent)).apply();
    }

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        try{
            Intent input=getIntent();
            if(state!=null||!Intent.ACTION_VIEW.equals(input.getAction())||
                    !LINK.equals(input.getDataString()))return;
            // Never forward incoming extras, flags, or an external target.
            String pkg=target(this);
            if(pkg==null)return;
            if(LauncherKeys.RECENT.equals(pkg)){
                startActivity(requestRecents(this,false));
            }else launch(this,pkg);
        }catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,LauncherLocale.wrap(this).getString(R.string.pano_remote_netflix_error),
                    Toast.LENGTH_SHORT).show();
        }finally{finish();}
    }
}
