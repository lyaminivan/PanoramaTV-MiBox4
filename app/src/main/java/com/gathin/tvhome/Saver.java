package com.gathin.tvhome;

import android.content.*;
import android.content.res.Resources;
import java.time.LocalDate;

/** Scene IDs are stored independently of grid order. */
final class Saver {
    // ID 5 was retired. Keep the remaining preference keys and asset names stable.
    static final int POND=6, ORRERY=7, CABIN=8, PLACES=9, CALENDAR=10;
    static final int[] GRID={PLACES,CALENDAR,0,1,2,3,4,POND,ORRERY,CABIN};
    static final int[] MINUTES={1,2,3,5,10,15,30,0};
    static final int[] SECONDS={5,10,15,20,30,60,120,300,600,1800,3600};
    // Tens are collections, units are file numbers. The two city panoramas belong in Places.
    private static final int[][] ALBUMS={{0,1,2},{10,11,12},{20,21,22},{30,31,32},{40,41,43,45,46}};
    private static final int[] WORLD={11,20,2,12,30,42,0,21,32,10,44,1,22,31};
    final SharedPreferences prefs;
    private final Resources resources;
    private final String[] titles, names, regions;
    Saver(Context c){
        resources=c.getResources();
        titles=resources.getStringArray(R.array.pano_saver_titles);
        names=resources.getStringArray(R.array.pano_saver_photos);
        regions=resources.getStringArray(R.array.pano_saver_regions);
        prefs=c.getSharedPreferences("panorama.saver",Context.MODE_PRIVATE);
        if(!prefs.contains("defaultScene")){
            int n=prefs.getBoolean("calendar",!prefs.getAll().isEmpty())?CALENDAR:prefs.getInt("scene",PLACES);
            select(n);
        }
    }
    static int position(int scene){
        for(int i=0;i<GRID.length;i++)if(GRID[i]==scene)return i;
        return 0; // Places
    }
    String title(int scene){return titles[position(scene)];}
    // Each of the four seasons has three local photos, followed by the seven holiday photos.
    private static int photoIndex(int id){return (id/10)*3+id%10;}
    String name(int id){return names[photoIndex(id)];}
    String region(int id){return regions[photoIndex(id)];}
    static int season(LocalDate day){
        int m=day.getMonthValue(),d=day.getDayOfMonth();
        if(m==12&&d>=15||m==1&&d<=14)return 4;
        if(m==12||m<=2)return 3;
        return m/3-1;
    }
    private static int available(int n){return GRID[position(n)];}
    int selected(){return available(prefs.getInt("defaultScene",PLACES));}
    boolean auto(){return selected()==CALENDAR;}
    static int resolve(int n){return n==CALENDAR?season(LocalDate.now()):available(n);}
    int current(){return resolve(selected());}
    void select(int n){prefs.edit().putInt("defaultScene",available(n)).apply();}
    static boolean photos(int n){return n<5||n==PLACES;}
    static int[] album(int n){return n==PLACES?WORLD:ALBUMS[n];}
    static String file(int n,int k){return "seasons/"+n+"-"+k+".jpg";}
    int minutes(){return MINUTES[prefs.getInt("delay",2)];}
    String delay(){
        int value=minutes();
        return value==0?resources.getString(R.string.pano_saver_never):resources.getString(R.string.pano_saver_minutes,value);
    }
    void changeDelay(int by){cycle("delay",by,2,MINUTES.length);}
    private void cycle(String key,int by,int initial,int count){
        prefs.edit().putInt(key,Math.floorMod(prefs.getInt(key,initial)+by,count)).apply();
    }
    int duration(int n){return prefs.getInt("duration."+n,new int[]{2,4,5,6,7}[prefs.getInt("duration",1)]);}
    int seconds(int n){return SECONDS[duration(n)];}
    int order(int n){return prefs.getInt("order."+n,prefs.getInt("order",0)==1?1:0);}
    int photo(int n){return Math.floorMod(prefs.getInt("pick."+n,0),album(n).length);}
    boolean motion(int n){return prefs.getBoolean("motion."+n,prefs.getInt("motion",1)==1);}
    boolean captions(int n){return prefs.getBoolean("caption."+n,n==PLACES||prefs.getInt("style",0)==0);}
    boolean online(){return prefs.getBoolean("placesOnline",false);}
    void change(String option,int n,int by){
        String key=option+"."+n;
        switch(option){
            case "order":cycle(key,by,order(n),3);break;
            case "duration":cycle(key,by,duration(n),SECONDS.length);break;
            case "pick":cycle(key,by,0,album(n).length);break;
            case "motion":prefs.edit().putBoolean(key,!motion(n)).apply();break;
            case "caption":prefs.edit().putBoolean(key,!captions(n)).apply();break;
            case "placesOnline":prefs.edit().putBoolean("placesOnline",!online()).apply();break;
            default:throw new IllegalArgumentException(option);
        }
    }
}
