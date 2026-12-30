package com.gathin.tvhome;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.concurrent.*;

/** Gallery and per-scene choices. Previews never commit a manual selection. */
public class SeasonGallery extends Activity {
    private static final int COLUMNS=2;
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(LauncherLocale.wrap(base));}
    private final ExecutorService decoder=Executors.newSingleThreadExecutor();
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final FrameLayout[] tiles=new FrameLayout[Saver.GRID.length];
    private final TextView[] buttons=new TextView[7];
    private FrameLayout root;
    private TextView type,title,hint,keys,number;
    private ImageView bg;
    private final ImageView[] art=new ImageView[Saver.GRID.length];
    private Bitmap poster(int n,boolean background){
        int width=background?1280:512;
        if(n==Saver.ORRERY)return io.github.magicdude4eva.orrery.SceneView.poster(this,width);
        String file;
        if(n==Saver.CALENDAR&&background)n=Saver.resolve(n);
        if(n==Saver.CALENDAR)return PanoramaActivity.decodeAsset(this,Saver.file(3,1),width);
        else if(Saver.photos(n)){
            int id=Saver.album(n)[saver.order(n)==2?saver.photo(n):0];
            file=Saver.file(id/10,id%10);
        }else file=Saver.file(n,0);
        return PanoramaActivity.decodeAsset(this,file,width);
    }
    private final class Rounded extends FrameLayout {
        Rounded(){super(SeasonGallery.this);}
        @Override protected void dispatchDraw(Canvas c){
            int save=c.save();Path path=new Path();
            path.addRoundRect(0,0,getWidth(),getHeight(),px(25),px(25),Path.Direction.CW);
            c.clipPath(path);super.dispatchDraw(c);c.restoreToCount(save);
        }
    }
    private float unit;
    int index,row=-1;
    private final TextView[] checks=new TextView[Saver.GRID.length];
    private String[] actions, orders, descriptions;
    Saver saver;
    private volatile int generation;
    private int px(int x){return Math.round(unit*x);}
    private <T extends View>T add(FrameLayout p,T v,int x,int y,int w,int h){
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(w),px(h));lp.leftMargin=px(x);lp.topMargin=px(y);p.addView(v,lp);return v;
    }
    private GradientDrawable shape(int fill,int r,int edge){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(px(r));if(edge!=0)d.setStroke(px(2),edge);return d;
    }
    private TextView text(FrameLayout p,int x,int y,int w,int h,int size,String str){
        TextView t=add(p,new TextView(this),x,y,w,h);t.setSingleLine();t.setText(str);
        t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);
        t.setAutoSizeTextTypeUniformWithConfiguration(px(17),px(size),1,TypedValue.COMPLEX_UNIT_PX);t.setShadowLayer(px(8),0,2,0x88000817);
        return t;
    }
    @Override protected void onCreate(Bundle s){
        super.onCreate(s);saver=new Saver(this);index=saver.selected();
        orders=getResources().getStringArray(R.array.pano_saver_orders);
        descriptions=getResources().getStringArray(R.array.pano_saver_descriptions);
        android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
        unit=Math.min(dm.widthPixels/1920f,dm.heightPixels/1080f);
        root=new FrameLayout(this);setContentView(root);root.setBackgroundColor(0xff091427);
        root.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        bg=add(root,new ImageView(this),0,0,1920,1080);bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        add(root,new View(this),0,0,1920,1080).setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xb4010c19,0x40041221}));
        add(root,new View(this),0,0,1920,1080).setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x46051320,0x00000310,0xac010817}));
        text(root,90,48,1060,85,42,getString(R.string.pano_saver_heading));
        number=text(root,1290,57,540,65,29,"");number.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        FrameLayout panel=add(root,new FrameLayout(this),765,155,1067,801);
        panel.setBackground(shape(0x83142439,54,0x80ffffff));
        for(int i=0;i<Saver.GRID.length;i++){
            int n=Saver.GRID[i];
            FrameLayout tile=tiles[i]=add(panel,new FrameLayout(this),25+i%COLUMNS*513,19+i/COLUMNS*153,504,151);
            FrameLayout inner=add(tile,new Rounded(),10,10,484,131);
            inner.setBackground(shape(0xff102235,25,0));inner.setClipToOutline(true);
            ImageView im=art[i]=add(inner,new ImageView(this),0,0,484,131);im.setScaleType(ImageView.ScaleType.CENTER_CROP);
            decoder.execute(()->{
                Bitmap bitmap=poster(n,false);
                if(bitmap!=null&&!isDestroyed())ui.post(()->im.setImageBitmap(bitmap));
            });
            add(inner,new View(this),0,0,484,131).setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0x30000915,0xee010713}));
            text(inner,20,70,444,54,28,saver.title(n));
            TextView mark=checks[i]=text(inner,423,14,45,45,28,"✓");
            mark.setGravity(Gravity.CENTER);mark.setTextColor(0xff112033);
            mark.setBackground(shape(Color.WHITE,24,0));
            tile.setOnClickListener(v->{index=n;row=0;paint(true);});
        }
        type=text(root,90,160,630,52,25,"");type.setLetterSpacing(.11f);
        title=text(root,85,207,646,100,80,"");title.setLetterSpacing(-.04f);
        hint=text(root,90,310,643,58,28,"");
        for(int i=0;i<buttons.length;i++){
            int n=i;
            TextView t=buttons[i]=text(root,90,386+i*72,615,63,28,"");
            t.setPadding(px(25),0,px(25),0);t.setShadowLayer(0,0,0,0);
            t.setOnClickListener(v->{row=n;act(1,true);});
        }
        keys=text(root,90,969,1740,68,27,"");
        paint(true);
    }
    private String[] menu(){
        if(!Saver.photos(index))return new String[]{"play","default"};
        boolean fixed=saver.order(index)==2;
        String[] base={"play","default","order",fixed?"pick":"duration","motion","caption"};
        if(index!=Saver.PLACES||fixed)return base;
        return new String[]{"play","default","order","duration","motion","caption","placesOnline"};
    }
    private String enabled(boolean on){return getString(on?R.string.pano_saver_on:R.string.pano_saver_off);}
    private String label(String action){
        int name;
        String value;
        switch(action){
            case "play":return getString(R.string.pano_saver_watch);
            case "default":return getString(index==saver.selected()?R.string.pano_saver_default_selected:R.string.pano_saver_default_select);
            case "order":name=R.string.pano_saver_order;value=orders[saver.order(index)];break;
            case "pick":
                int id=Saver.album(index)[saver.photo(index)];
                name=R.string.pano_saver_photo;value=saver.name(id);break;
            case "duration":
                int seconds=saver.seconds(index);
                name=R.string.pano_saver_interval;
                value=seconds<60?getString(R.string.pano_saver_seconds,seconds):getString(R.string.pano_saver_minutes,seconds/60);break;
            case "motion":name=R.string.pano_saver_motion;value=enabled(saver.motion(index));break;
            case "caption":name=R.string.pano_saver_captions;value=enabled(saver.captions(index));break;
            case "placesOnline":name=R.string.pano_saver_online;value=enabled(saver.online());break;
            default:throw new IllegalArgumentException(action);
        }
        return getString(R.string.pano_saver_option,getString(name),value);
    }
    private String description(){
        if(index==Saver.CALENDAR)return getString(R.string.pano_saver_now,saver.title(Saver.resolve(index)));
        if(Saver.photos(index)){
            if(saver.order(index)==2)return getString(R.string.pano_saver_single);
            if(index==Saver.PLACES&&saver.online())return getString(R.string.pano_saver_wikimedia);
            int count=Saver.album(index).length;
            return getResources().getQuantityString(R.plurals.pano_saver_slides,count,count);
        }
        return descriptions[index-Saver.POND];
    }
    private void paint(boolean changed){
        actions=menu();
        if(changed){
            int ticket=++generation,n=index;
            decoder.execute(()->{
                if(ticket!=generation)return;
                Bitmap image=poster(n,true);
                ui.post(()->{if(ticket==generation&&image!=null&&!isDestroyed()){
                    bg.setImageBitmap(image);bg.setAlpha(.42f);bg.animate().alpha(1f).setDuration(320).start();
                }});
            });
        }
        int selected=saver.selected();
        for(int i=0;i<Saver.GRID.length;i++){
            int scene=Saver.GRID[i];
            GradientDrawable edge=shape(0,34,0);if(scene==index)edge.setStroke(px(5),Color.WHITE);
            tiles[i].setBackground(edge);
            checks[i].setVisibility(scene==selected?View.VISIBLE:View.GONE);
        }
        number.setText(getString(R.string.pano_saver_default_label,saver.title(selected)));
        type.setText(index==Saver.CALENDAR?R.string.pano_saver_automatic:index==Saver.PLACES?R.string.pano_saver_collection:
            index<4?R.string.pano_saver_seasons:index==4?R.string.pano_saver_holiday:R.string.pano_saver_live);
        title.setText(saver.title(index));
        hint.setText(description());
        for(int i=0;i<buttons.length;i++){
            TextView t=buttons[i];t.setVisibility(i<actions.length?View.VISIBLE:View.GONE);
            if(i>=actions.length)continue;
            t.setText(label(actions[i]));t.setTextColor(i==row?0xff08162b:Color.WHITE);
            t.setBackground(shape(i==row?Color.WHITE:0xab1d3048,32,0x62ffffff));
        }
        keys.setText(row<0?R.string.pano_saver_choose_hint:
            actions[row].equals("placesOnline")?R.string.pano_saver_online_hint:R.string.pano_saver_edit_hint);
    }
    private void act(int d,boolean ok){
        if(row<0){row=0;paint(false);return;}
        int n=index;
        String action=actions[row];
        switch(action){
            case "play":
                if(ok)startActivity(new Intent(this,ClockActivity.class).putExtra("preview",Saver.resolve(n)));
                return;
            case "default":
                if(ok){
                    saver.select(n);
                    Toast.makeText(this,getString(R.string.pano_saver_chosen,saver.title(n)),Toast.LENGTH_SHORT).show();
                }
                break;
            default:saver.change(action,n,d);
        }
        if(n==Saver.PLACES)PlacesJob.plan(this,saver);
        boolean refresh=action.equals("pick")||action.equals("order");
        if(refresh)decoder.execute(()->{
            Bitmap bitmap=poster(n,false);
            ui.post(()->{if(!isDestroyed())art[Saver.position(n)].setImageBitmap(bitmap);});
        });
        paint(refresh);
    }
    private final Runnable idle=()->{
        if(hasWindowFocus()&&!isFinishing())startActivity(new Intent(this,ClockActivity.class));
    };
    private void resetIdle(){
        ui.removeCallbacks(idle);
        if(saver!=null&&saver.minutes()>0)ui.postDelayed(idle,saver.minutes()*60000L);
    }
    @Override public void onUserInteraction(){super.onUserInteraction();resetIdle();}
    @Override protected void onResume(){super.onResume();resetIdle();}
    @Override protected void onPause(){ui.removeCallbacks(idle);super.onPause();}
    @Override public boolean onKeyDown(int key,KeyEvent e){
        if(key==23||key==66||key==160){if(e.getRepeatCount()==0)act(1,true);return true;}
        if(key<19||key>22)return super.onKeyDown(key,e);
        if(row>=0){
            if(key<21){row=Math.floorMod(row+(key==19?-1:1),actions.length);paint(false);}
            else act(key==21?-1:1,false);
        }else{
            int pos=Saver.position(index);
            if(key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_DPAD_DOWN){
                int column=pos%COLUMNS;
                int rows=(Saver.GRID.length-column+COLUMNS-1)/COLUMNS;
                int delta=key==KeyEvent.KEYCODE_DPAD_UP?-1:1;
                pos=column+COLUMNS*Math.floorMod(pos/COLUMNS+delta,rows);
            }else pos=Math.floorMod(pos+(key==KeyEvent.KEYCODE_DPAD_LEFT?-1:1),Saver.GRID.length);
            index=Saver.GRID[pos];
            paint(true);
        }
        return true;
    }
    @Override public void onBackPressed(){if(row>=0){row=-1;paint(false);}else finish();}
    @Override protected void onDestroy(){generation++;decoder.shutdownNow();ui.removeCallbacksAndMessages(null);super.onDestroy();}
}
