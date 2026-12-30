package com.gathin.tvhome;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.util.TypedValue;
import android.view.*;
import android.view.animation.LinearInterpolator;
import android.widget.*;
import java.io.File;
import java.util.*;
import java.util.concurrent.*;

/** Two-frame renderer adapted from CleanYourTV addons/photo-screensaver Slides.crossfade (MIT).
 * Local albums with an optional, bounded Wikimedia cache. */
final class PanoramaSlides {
    private static final long FADE_MS=2000;
    private static final float ZOOM=1.066f;
    private final Context context;
    private final Locale locale;
    private final Saver settings;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService loader=Executors.newSingleThreadExecutor();
    private final Random random=new Random();
    final FrameLayout root;
    private final FrameLayout photos;
    private final ImageView[] images=new ImageView[2];
    private final Animator[] anim=new Animator[2];
    private final int scene;
    private final PhotoDeck deck;

    private Places web;
    private TextView source;
    private String sourceText="";
    boolean showSource(){
        if(sourceText.isEmpty())return false;
        if(source==null){
            source=label(new TextView(context),102,120,1716,300,26,false);
            source.setSingleLine(false);
            source.setMaxLines(7);
            source.setAutoSizeTextTypeUniformWithConfiguration(px(16),px(26),1,TypedValue.COMPLEX_UNIT_PX);
            source.setPadding(px(38),px(20),px(38),px(20));
            GradientDrawable bg=new GradientDrawable();bg.setColor(0xe6112032);
            bg.setCornerRadius(px(32));source.setBackground(bg);
            source.setVisibility(View.GONE);
        }
        source.setText(sourceText);
        source.setVisibility(source.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);
        return true;
    }
    private final TextView region,place,author,description;
    private final float scale;
    private int slot=0;
    int shown=-1;
    private volatile boolean stopped;

    PanoramaSlides(Context c,Saver saver,int scene){
        this.scene=scene;
        deck=new PhotoDeck(this.scene);
        context=c;settings=saver;
        locale=c.getResources().getConfiguration().getLocales().get(0);
        android.util.DisplayMetrics dm=c.getResources().getDisplayMetrics();
        scale=Math.min(dm.widthPixels/1920f,dm.heightPixels/1080f);
        root=new FrameLayout(c);root.setBackgroundColor(0xff071322);
        photos=new FrameLayout(c);root.addView(photos,-1,-1);
        for(int i=0;i<2;i++){
            images[i]=new ImageView(c);images[i].setScaleType(ImageView.ScaleType.CENTER_CROP);
            photos.addView(images[i],-1,-1);
        }
        View shade=new View(c);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x08000c19,0x00000c19,0x02000c19,0x38000c19,0xd0010b18}));
        root.addView(shade,-1,-1);
        author=label(new TextView(c),850,44,986,50,22,true);
        author.setAlpha(0f);
        author.setAutoSizeTextTypeUniformWithConfiguration(px(14),px(22),1,TypedValue.COMPLEX_UNIT_PX);
        boolean places=settings.captions(this.scene);
        region=label(new TextView(c),108,791,1700,50,23,false);
        region.setLetterSpacing(.19f);region.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        place=label(new TextView(c),104,844,1680,140,94,false);
        place.setTypeface(Typeface.create("serif",Typeface.ITALIC));place.setLetterSpacing(-.034f);
        place.setAutoSizeTextTypeUniformWithConfiguration(px(21),px(94),2,TypedValue.COMPLEX_UNIT_PX);
        description=label(new TextView(c),108,844,1390,132,28,false);
        description.setSingleLine(false);description.setMaxLines(3);
        description.setAutoSizeTextTypeUniformWithConfiguration(px(19),px(28),1,TypedValue.COMPLEX_UNIT_PX);
        description.setGravity(Gravity.TOP);
        if(!places){description.setVisibility(View.GONE);place.setVisibility(View.GONE);region.setVisibility(View.GONE);}
    }
    private int px(float v){return Math.round(scale*v);}
    private <T extends TextView> T label(T t,int x,int y,int w,int h,int size,boolean right){
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(w),px(h));
        lp.leftMargin=px(x);lp.topMargin=px(y);root.addView(t,lp);
        t.setTextColor(Color.WHITE);t.setSingleLine();t.setIncludeFontPadding(false);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX,px(size));t.setTextLocale(locale);
        t.setShadowLayer(px(12),0,px(3),0x80020c18);
        t.setGravity(Gravity.CENTER_VERTICAL|(right?Gravity.END:Gravity.START));return t;
    }
    void start(){
        if(scene==Saver.PLACES && settings.online() && settings.order(scene)!=2){
            Context app=context.getApplicationContext();
            web=new Places(app);
            PlacesJob.plan(app,settings);
        }
        advance();
    }
    void stop(){
        stopped=true;ui.removeCallbacksAndMessages(null);loader.shutdownNow();
        for(Animator a:anim)if(a!=null)a.cancel();
        author.animate().cancel();region.animate().cancel();place.animate().cancel();description.animate().cancel();
    }
    private void advance(){
        if(stopped)return;
        loader.execute(()->{
            if(stopped)return;
            File file=deck.next(settings.order(scene),settings.photo(scene),
                web==null?Collections.emptyList():web.list());
            int w=Math.min(1920,px(1920)),h=Math.min(1080,px(1080));
            Bitmap b;
            int index;
            String label,subtitle,credit,detail,origin;
            if(file.isAbsolute()){
                b=Photos.decode(file,w,h);
                index=deck.local.size();
                org.json.JSONObject caption=Places.read(file);
                label=caption.optString("title");
                subtitle=caption.optString("country");
                detail=caption.optString("desc");
                credit=context.getString(R.string.pano_saver_credit,caption.optString("artist"),caption.optString("license"));
                origin=context.getString(R.string.pano_saver_source,credit,android.net.Uri.decode(caption.optString("file")),
                    caption.optString("terms"),caption.optString("wiki"),"https://creativecommons.org/licenses/by-sa/4.0/");
                if(b==null || label.isEmpty()){Places.remove(file);if(!stopped)ui.postDelayed(this::advance,150);return;}
            }else{
                credit="";detail="";origin="";
                int id=deck.ids.get(file);
                index=deck.local.indexOf(file);
                b=PanoramaActivity.decodeAsset(context,file.getPath(),w);
                label=settings.name(id);
                subtitle=settings.region(id);
            }
            final String name=label,creditLine=subtitle;
            if(!stopped)ui.post(()->{
                if(stopped)return;
                if(b==null){ui.postDelayed(this::advance,500);return;}
                sourceText=origin;
                if(source!=null)source.setVisibility(View.GONE);
                crossfade(b,index,name,creditLine,credit,detail);
                if(settings.order(scene)!=2)ui.postDelayed(this::advance,settings.seconds(scene)*1000L);
            });
        });
    }
    private void captions(String name,String subtitle,String credit,String detail){
        region.setTranslationY(detail.isEmpty()?0:-px(150));
        place.setTranslationY(detail.isEmpty()?0:-px(150));
        description.setText(detail);
        region.setText(context.getString(R.string.pano_saver_region,subtitle.toUpperCase(locale)));
        place.setText(name);author.setText(credit);
        for(TextView t:new TextView[]{region,place,author,description})t.animate().alpha(1f).setDuration(650).start();
    }
    private void crossfade(Bitmap bitmap,int index,String name,String subtitle,String credit,String detail){
        boolean first=shown<0;shown=index;
        if(first)captions(name,subtitle,credit,detail);
        else{
            for(TextView t:new TextView[]{region,place,author,description})t.animate().alpha(0f).setDuration(650).start();
            ui.postDelayed(()->captions(name,subtitle,credit,detail),900);
        }
        slot=1-slot;
        ImageView incoming=images[slot];
        if(anim[slot]!=null)anim[slot].cancel();
        incoming.setImageBitmap(bitmap);
        incoming.bringToFront();
        incoming.setAlpha(0f);
        ObjectAnimator fade=ObjectAnimator.ofFloat(incoming,View.ALPHA,0f,1f).setDuration(first?500:FADE_MS);
        if(settings.motion(scene)){
            boolean zoomIn=random.nextBoolean();
            float from=zoomIn?1f:ZOOM,to=zoomIn?ZOOM:1f;
            float dx=(random.nextFloat()-.5f)*px(1920)*(ZOOM-1f);
            float dy=(random.nextFloat()-.5f)*px(1080)*(ZOOM-1f);
            ObjectAnimator drift=ObjectAnimator.ofPropertyValuesHolder(incoming,
                PropertyValuesHolder.ofFloat(View.SCALE_X,from,to),
                PropertyValuesHolder.ofFloat(View.SCALE_Y,from,to),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_X,zoomIn?0f:dx,zoomIn?dx:0f),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y,zoomIn?0f:dy,zoomIn?dy:0f))
                .setDuration(settings.order(scene)==2?60000:settings.seconds(scene)*1000L+FADE_MS);
            drift.setInterpolator(new LinearInterpolator());
            if(settings.order(scene)==2){drift.setRepeatCount(ValueAnimator.INFINITE);drift.setRepeatMode(ValueAnimator.REVERSE);}
            AnimatorSet set=new AnimatorSet();set.playTogether(fade,drift);anim[slot]=set;
        }else anim[slot]=fade;
        anim[slot].start();
    }
}
