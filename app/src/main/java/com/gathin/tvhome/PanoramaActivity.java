package com.gathin.tvhome;

import android.animation.ValueAnimator;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.util.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.text.Collator;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** A six-column, multi-row CleanYourTV front end for the Mi Box S. */
public final class PanoramaActivity extends Activity {
    static final String SETTINGS_TILE="@settings";
    // Default rotation for newly discovered apps. Reordering a tile never moves its background.
    static final int[] WALL={3,6,5,2,1,0,8,7,9,4,10,11};
    private Locale uiLocale;
    private DateTimeFormatter dateFormat;
    private String[] wallNames, iconStyles, gestures;
    private static final int LANGUAGE_ROW = 7;
    private final ExecutorService loader=Executors.newSingleThreadExecutor();
    private final Handler ui=new Handler(Looper.getMainLooper());
    // Explicit clipping also works in a software-rendered window.
    private final class Tile extends ImageView {
        int radius=24;
        private final Path corners=new Path();
        Tile(){super(PanoramaActivity.this);}
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){
            super.onSizeChanged(w,h,ow,oh);
            corners.reset();corners.addRoundRect(0,0,w,h,px(radius),px(radius),Path.Direction.CW);
        }
        @Override public void draw(Canvas canvas){
            int saved=canvas.save();canvas.clipPath(corners);super.draw(canvas);canvas.restoreToCount(saved);
        }
    }
    private SharedPreferences prefs(){return getSharedPreferences("backgrounds", MODE_PRIVATE);}
    private final LruCache<Integer,Bitmap> cache=new LruCache<>(3);
    private final ImageView[] tiles=new ImageView[24], tools=new ImageView[2];
    private final ImageView[] photos=new ImageView[2];
    private FrameLayout root,dock;
    private ImageView frost;
    private GlassView rim;
    private TextView title,date,more;
    private Config cfg;
    private float ratio;
    int selected=0, tool=-1;
    boolean expanded=false;
    private int visiblePhoto=0,current=-1;
    private volatile int request=0;
    private ValueAnimator slide;
    private int px(float x){return Math.round(ratio*x);}
    private <V extends View> V put(FrameLayout parent,V view,int x,int y,int w,int h){
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(w),px(h));
        lp.leftMargin=px(x);lp.topMargin=px(y);parent.addView(view,lp);return view;
    }
    private GradientDrawable round(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(px(radius));
        if(stroke!=0)d.setStroke(px(2),stroke);return d;
    }
    private <T extends TextView> T text(T v,int size){
        v.setTextColor(Color.WHITE);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px(size));
        v.setGravity(Gravity.CENTER);v.setSingleLine();v.setIncludeFontPadding(false);
        v.setShadowLayer(px(12),0,px(3),0x80020c18);return v;
    }
    @Override protected void attachBaseContext(Context base){super.attachBaseContext(LauncherLocale.wrap(base));}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        fromAppList=state==null ? appListIntent(getIntent()) : state.getBoolean("fromAppList");
        uiLocale=getResources().getConfiguration().getLocales().get(0);
        dateFormat=DateTimeFormatter.ofPattern(getString(R.string.pano_date),uiLocale);
        wallNames=getResources().getStringArray(R.array.pano_places);
        iconStyles=getResources().getStringArray(R.array.pano_styles);
        gestures=getResources().getStringArray(R.array.pano_gestures);
        NetflixLinkActivity.assign(this,NetflixLinkActivity.target(this));
        showRecentOnResume=state==null&&NetflixLinkActivity.consumeRecents(this,getIntent());
        cfg=Config.load(this);saver=new Saver(this);PlacesJob.plan(this,saver);
        if(state!=null){selected=state.getInt("tile");expanded=state.getBoolean("expanded");}
        DisplayMetrics dm=new DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(dm);
        ratio=Math.min(dm.widthPixels/1920f,dm.heightPixels/1080f);
        root=new FrameLayout(this);root.setBackgroundColor(0xff081727);
        root.setFocusableInTouchMode(true);root.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        setContentView(root);
        for(int i=0;i<2;i++){
            photos[i]=put(root,new ImageView(this),0,0,1920,1080);
            photos[i].setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
        View shade=put(root,new View(this),0,0,1920,1080);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xb0031223,0x47021223,0x05071a2d,0x18041320,0xac000815}));
        TextClock time=text(put(root,new TextClock(this),78,53,302,100),82);
        time.setFormat24Hour("HH:mm");time.setFormat12Hour("h:mm");ClockFormat.apply(time,cfg.clockFormat);
        time.setLetterSpacing(-.04f);
        date=text(put(root,new TextView(this),40,155,380,48),29);
        date.setAutoSizeTextTypeUniformWithConfiguration(px(21),px(29),1,TypedValue.COMPLEX_UNIT_PX);
        title=text(put(root,new TextView(this),418,56,1084,144),85);
        title.setLetterSpacing(-.025f);
        title.setAutoSizeTextTypeUniformWithConfiguration(px(48),px(85),2,TypedValue.COMPLEX_UNIT_PX);
        for(int i=0;i<2;i++){
            final int j=i;
            ImageView v=tools[i]=put(root,new ImageView(this),1652+i*94,92,76,76);
            v.setImageResource(i==0?R.drawable.ic_wifi:R.drawable.ic_settings);
            v.setPadding(px(19),px(19),px(19),px(19));
            v.setContentDescription(i==0?getString(R.string.pano_network):getString(R.string.pano_control));
            v.setOnClickListener(b->{tool=j;open();});
        }
        dock=put(root,new FrameLayout(this),90,357,1740,583);
        dock.setBackground(round(0x57102436,52,0));dock.setClipToOutline(true);
        frost=put(dock,new ImageView(this),0,0,1740,583);
        frost.setScaleType(ImageView.ScaleType.MATRIX);
        View tint=put(dock,new View(this),0,0,1740,583);
        GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0x6a60818c,0x6a152839,0x78446678});
        glass.setCornerRadius(px(52));glass.setStroke(px(2),0x80ffffff);tint.setBackground(glass);
        for(int i=0;i<tiles.length;i++){
            final int cell=i;
            ImageView v=tiles[i]=put(dock,new Tile(),43+280*(i%6),36,254,153);
            v.setBackground(round(0xff151b23,24,0));

            v.setOnClickListener(b->{if(tool<0&&selected==pos(cell))open();else pick(pos(cell));});
            v.setOnLongClickListener(b->{pick(pos(cell));edit();return true;});
        }
        rim=put(dock,new GlassView(this,null),0,0,304,198);
        rim.setRadius(px(32));
        more=text(put(root,new TextView(this),610,961,700,78),30);
        more.setOnClickListener(v->pick(selected/6*6+6<order.size()?Math.min(selected+6,order.size()-1):selected%6));
        layoutDock(0);
        scan();
        root.requestFocus();
    }
    // Three visible rows plus one entering or leaving the viewport. Recycle by logical row.
    float rowPosition;
    private int windowStart=-1;
    private boolean dirty=true;
    final ArrayList<String> order=new ArrayList<>();
    final Map<String,ResolveInfo> discovered=new LinkedHashMap<>();
    private final Map<String,String> labels=new HashMap<>();

    private final String[] mounted=new String[tiles.length];
    private String id(){return order.get(selected);}
    private int slot(){return selected%tiles.length;}
    private int pos(int slot){return windowStart*6+Math.floorMod(slot-windowStart*6,tiles.length);}
    String label(String key){
        if(SETTINGS_TILE.equals(key))return getString(R.string.pano_settings);
        ResolveInfo info=discovered.get(key);
        if(info==null)return key;
        if(!labels.containsKey(key)){
            CharSequence name=null;
            try{name=info.loadLabel(getPackageManager());}catch(RuntimeException ignored){}
            String title=name==null?"":name.toString().trim();
            labels.put(key,title.isEmpty()?key:title);
        }
        return labels.get(key);
    }
    private SharedPreferences layoutPrefs(){return getSharedPreferences("layout",MODE_PRIVATE);}
    private void storeOrder(){layoutPrefs().edit().putString("order",android.text.TextUtils.join(",",order)).apply();}
    private final Runnable rescan=this::scan;
    private final BroadcastReceiver packages=new BroadcastReceiver(){
        @Override public void onReceive(Context context,Intent intent){
            // Invalidate a pending action immediately, before the debounced package scan.
            Uri data=intent.getData();
            if(data!=null&&!order.isEmpty()&&id().equals(data.getSchemeSpecificPart())){
                pressed=false;
                ui.removeCallbacks(hold);
                if(inMenu()&&page==Page.UNINSTALL){
                    menuIndex=0;
                    highlight();
                    chooseRow=goBack=()->{clearPanel();scan();};
                }
            }
            if(Intent.ACTION_PACKAGE_REMOVED.equals(intent.getAction())&&intent.getBooleanExtra(Intent.EXTRA_REPLACING,false))return;
            ui.removeCallbacks(rescan);ui.postDelayed(rescan,350);
        }
    };
    private void scan(){
        String keep=order.isEmpty()?null:id();
        discovered.clear();
        Set<String> tvApps=new HashSet<>();
        for(String category:new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}){
            Intent query=new Intent(Intent.ACTION_MAIN).addCategory(category);
            for(ResolveInfo item:getPackageManager().queryIntentActivities(query,0)){
                ActivityInfo info=item.activityInfo;
                if(info==null||!info.exported||!info.enabled||info.applicationInfo==null||!info.applicationInfo.enabled)continue;
                String k=info.packageName;
                if(k==null||k.equals(getPackageName())||
                   k.equals("com.android.tv.settings")||k.equals("com.android.settings")||k.equals("com.google.android.tvlauncher"))continue;
                if(Intent.CATEGORY_LEANBACK_LAUNCHER.equals(category))tvApps.add(k);
                discovered.putIfAbsent(k,item);
            }
        }
        labels.clear();
        LinkedHashSet<String> sorted=new LinkedHashSet<>();
        SharedPreferences layout=layoutPrefs();
        String saved=layout.getString("order","");
        for(String k:saved.split(","))if(SETTINGS_TILE.equals(k)||discovered.containsKey(k))sorted.add(k);
        // Keep all user choices and sort only arrivals. Prefer TV apps, breaking label ties by package.
        List<String> arrivals=new ArrayList<>(discovered.keySet());
        arrivals.removeAll(sorted);
        if(!arrivals.isEmpty()){
            Collator alphabet=Collator.getInstance(uiLocale);
            arrivals.sort(Comparator.comparing((String key)->!tvApps.contains(key))
                .thenComparing(this::label,alphabet).thenComparing(Comparator.naturalOrder()));
            sorted.addAll(arrivals);
        }
        sorted.add(SETTINGS_TILE);
        order.clear();order.addAll(sorted);
        SharedPreferences.Editor changes=layout.edit();
        String updated=android.text.TextUtils.join(",",order);
        if(!updated.equals(saved))changes.putString("order",updated);
        for(int i=0;i<order.size();i++){
            String defaultKey="defaultWall."+order.get(i);
            if(!layout.contains(defaultKey))changes.putInt(defaultKey,WALL[i%WALL.length]);
        }
        changes.apply();
        Arrays.fill(mounted,null);dirty=true;
        int n=order.indexOf(keep);
        // Never keep a pending uninstall confirmation across a package change or resume.
        if(n<0||redraw!=null||(inMenu()&&page==Page.UNINSTALL))clearPanel();
        boolean rebuild=inMenu()&&page==Page.EDIT;
        pick(n>=0?n:Math.min(selected,order.size()-1));
        if(rebuild){menuIndex=0;showEditor();}
    }
    private void bind(){
        dirty=false;
        for(int i=0;i<tiles.length;i++){
            ImageView v=tiles[i];int idx=pos(i);
            if(idx>=order.size()){v.setVisibility(View.INVISIBLE);mounted[i]=null;continue;}

            String key=order.get(idx);
            if(key.equals(mounted[i]))continue;
            mounted[i]=key;
            v.setContentDescription(label(key));
            drawTile(v,key,style(key));
        }
    }
    void exchange(String from,String to){
        int a=order.indexOf(from),b=order.indexOf(to);
        if(a<0||b<0)return;
        Collections.swap(order,a,b);dirty=true;storeOrder();
        if(Math.abs(rowPosition-b/6)>1){
            if(slide!=null)slide.cancel();
            layoutDock(b/6);
        }
        pick(b);
    }
    enum Page { CENTER, EDIT, ICON, SWAP, PIN, SAVER, REMOTES, SHORTCUTS, UNINSTALL }
    Page page;
    int countRows;
    private int parentIndex;
    private void edit(){
        if(tool>=0){open();return;}
        target=id();menuIndex=0;showEditor();
    }
    private String tilePosition(int index,boolean star){
        String row=index<6?(star?"★  ":"")+getString(R.string.pano_favorites):
                getString(R.string.pano_row,index/6+1);
        return getString(R.string.pano_position,row,index%6+1);
    }
    private int uninstallRow=-1;
    private void showEditor(){
        page=Page.EDIT;
        FrameLayout box=panel(false);
        line(box,getString(R.string.pano_tile_editor),45,32,510,75,44);
        ImageView art=put(box,new Tile(),46,140,188,112);
        drawTile(art,target,style(target));
        line(box,label(target),260,145,360,55,37);
        line(box,tilePosition(selected,false),260,200,360,42,26).setAlpha(.78f);
        boolean lower=selected>=6;
        String[] names={getString(R.string.pano_background),getString(R.string.pano_icon),getString(R.string.pano_swap),lower?getString(R.string.pano_pin):getString(R.string.pano_replace)};
        String[] details={wallNames[originalOrSaved(target)],iconStyles[style(target)],getString(R.string.pano_another_tile),lower?getString(R.string.pano_top_row):getString(R.string.pano_choose_below)};
        int[] icons={R.drawable.pano_landscape,R.drawable.ic_apps,R.drawable.pano_swap,R.drawable.pano_star};
        countRows=lower||order.size()>6?4:3;
        uninstallRow=userApp(target)?countRows:-1;
        int spacing=uninstallRow==4?117:135;
        int top=uninstallRow==4?276:298;
        for(int i=0;i<countRows;i++)actionRow(box,i,top+spacing*i,names[i],details[i],icons[i]);
        if(uninstallRow>=0){
            actionRow(box,uninstallRow,top+spacing*uninstallRow,getString(R.string.pano_uninstall),
                    getString(R.string.pano_uninstall_hint),R.drawable.pano_trash);
            countRows++;
        }
        menuIndex=Math.min(menuIndex,countRows-1);
        line(box,getString(R.string.pano_close),48,865,560,56,26).setAlpha(.75f);
        highlight();
    }
    private int originalOrSaved(String key){return prefs().getInt(key,original(key));}
    private int style(String key){return layoutPrefs().getInt("style."+key,0);}
    private void drawTile(ImageView v,String key,int style){
        v.setBackground(round(0xff151b23,24,0));
        v.setPadding(0,0,0,0);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        PackageManager pm=getPackageManager();
        ResolveInfo ri=discovered.get(key);
        if(style==0&&ri!=null){
            Drawable banner=null;
            try{banner=ri.activityInfo.loadBanner(pm);}catch(RuntimeException ignored){}
            if(banner!=null){v.setImageDrawable(banner);return;}
        }
        if(style!=2){
            Drawable icon=null;
            try{
                if(SETTINGS_TILE.equals(key))icon=getDrawable(R.drawable.ic_settings);
                else if(ri!=null&&ri.getIconResource()!=0)icon=ri.loadIcon(pm);
            }catch(RuntimeException ignored){}
            if(icon!=null){
                int pad=px(12);v.setPadding(pad,pad,pad,pad);
                v.setImageDrawable(icon);return;
            }
        }
        // A missing icon should not turn every app into the same Android placeholder.
        Bitmap b=Bitmap.createBitmap(254,153,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float hue=Math.floorMod(key.hashCode(),360);
        p.setShader(new LinearGradient(0,0,254,153,Color.HSVToColor(new float[]{hue,.66f,.85f}),
            Color.HSVToColor(new float[]{(hue+38)%360,.84f,.42f}),Shader.TileMode.CLAMP));
        canvas.drawPaint(p);p.setShader(null);p.setColor(Color.WHITE);
        p.setTextSize(91);p.setFakeBoldText(true);p.setTextAlign(Paint.Align.CENTER);
        String name=label(key).trim();
        if(name.isEmpty())name="?";
        String initial=name.substring(0,name.offsetByCodePoints(0,1)).toUpperCase(uiLocale);
        canvas.drawText(initial,127,76-(p.ascent()+p.descent())/2,p);
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        v.setImageBitmap(b);
    }
    private void choices(){
        boolean icon=page==Page.ICON,pin=page==Page.PIN;
        FrameLayout box=panel(false);
        line(box,icon?getString(R.string.pano_icon):pin?getString(R.string.pano_favorites):getString(R.string.pano_swap),45,32,512,75,44);
        ArrayList<String> keys=new ArrayList<>();
        for(int i=0;i<order.size();i++){
            if(i!=selected&&(!pin||(i<6)!=(selected<6)))keys.add(order.get(i));
        }
        countRows=icon?3:keys.size();
        if(countRows==0){menuIndex=0;showEditor();return;}
        menuIndex=Math.min(menuIndex,countRows-1);
        line(box,label(target),47,112,560,55,32).setAlpha(.8f);
        FrameLayout list=put(box,new FrameLayout(this),0,188,665,660);
        TextView counter=line(box,"",46,858,570,65,27);
        Runnable render=new Runnable(){
            public void run(){
                list.removeAllViews();
                int first=Math.max(0,Math.min(menuIndex-2,countRows-5));
                counter.setText(getString(R.string.pano_choose_position,menuIndex+1,countRows));
                for(int i=first;i<Math.min(first+5,countRows);i++){
                    int n=i;
                    String key=icon?target:keys.get(i);
                    boolean active=i==menuIndex;
                    FrameLayout row=put(list,new FrameLayout(PanoramaActivity.this),42,132*(i-first),581,118);
                    row.setBackground(round(active?0xfff7fbff:0x19ffffff,30,0));
                    drawTile(put(row,new Tile(),17,16,143,86),key,icon?i:style(key));
                    int index=order.indexOf(key);
                    String detail=icon?(i==style(key)?getString(R.string.pano_selected):""):tilePosition(index,true);
                    TextView name=line(row,icon?iconStyles[i]:label(key),181,detail.isEmpty()?34:13,388,48,31);
                    TextView hint=line(row,detail,181,63,380,38,24);hint.setAlpha(.77f);
                    for(TextView t:new TextView[]{name,hint}){t.setShadowLayer(0,0,0,0);t.setTextColor(active?0xff12253b:Color.WHITE);}
                    row.setOnClickListener(v->{menuIndex=n;chooseRow.run();});
                }
            }
        };
        redraw=render;
        chooseRow=()->{
            if(icon){
                layoutPrefs().edit().putInt("style."+target,menuIndex).apply();
                Arrays.fill(mounted,null);dirty=true;clearPanel();pick(selected);
            }else{
                String dest=keys.get(menuIndex);
                clearPanel();exchange(target,dest);
            }
        };
        render.run();
    }
    private Runnable redraw,chooseRow;
    private boolean held,pressed;
    private final Runnable hold=()->{if(pressed){held=true;pressed=false;edit();}};
    @Override public boolean onKeyUp(int key,KeyEvent event){
        if(key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER){
            ui.removeCallbacks(hold);boolean launch=pressed&&!held&&!event.isCanceled();pressed=false;
            if(launch)open();return true;
        }
        return super.onKeyUp(key,event);
    }
    private void layoutDock(float row){
        rowPosition=row;
        float depth=Math.min(2f,row);
        int h=px(225+179*depth);
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)dock.getLayoutParams();
        if(lp.height!=h){
            lp.topMargin=px(940)-h;lp.height=h;dock.setLayoutParams(lp);
        }
        int start=Math.max(0,(int)row-2);
        if(start!=windowStart||dirty){windowStart=start;bind();}
        for(int i=0;i<tiles.length;i++){
            int idx=pos(i);
            int logical=idx/6;
            float offset=logical-row;
            float alpha=Math.min(1f,Math.min(1f-offset,3f+offset));
            ImageView tile=tiles[i];
            if(idx>=order.size()||alpha<=0){tile.setVisibility(View.INVISIBLE);continue;}
            tile.setVisibility(View.VISIBLE);
            tile.setTranslationY(px(179*(depth+offset)-25*Math.max(0f,offset)));
            tile.setAlpha(alpha);
        }
        rim.setTranslationY(px(14+179*depth));
        View tint=dock.getChildAt(1);
        if(tint.getLayoutParams().height!=h){tint.getLayoutParams().height=h;tint.requestLayout();}
        if(frost.getDrawable()!=null){
            Matrix m=new Matrix();m.setScale(px(1920)/(float)frost.getDrawable().getIntrinsicWidth(),px(1080)/(float)frost.getDrawable().getIntrinsicHeight());
            m.postTranslate(-px(90),-lp.topMargin);frost.setImageMatrix(m);
        }
    }
    void pick(int n){
        tool=-1;selected=Math.min(n,order.size()-1);n=selected;
        expanded=n>=6;
        int target=n/6;
        if(slide!=null)slide.cancel();
        layoutDock(rowPosition);
        if(Math.abs(rowPosition-target)>.001f){
            slide=ValueAnimator.ofFloat(rowPosition,target);
            slide.setDuration(cfg.reducedMotion?255:330);
            slide.setInterpolator(new android.view.animation.PathInterpolator(.25f,.1f,.25f,1f));
            slide.addUpdateListener(a->layoutDock((float)a.getAnimatedValue()));
            slide.start();
        }else layoutDock(target);
        update();
    }
    private void update(){
        title.setText(tool==0?getString(R.string.pano_network):tool==1?getString(R.string.pano_control):label(id()));
        int pages=(order.size()-1)/6;int page=selected/6-1;
        more.setText(expanded?getString(page+1<pages?R.string.pano_more_rows:R.string.pano_last_row,selected/6+1,pages+1)
                :getString(pages>0?R.string.pano_more_apps:R.string.pano_hold_ok));
        more.setOnLongClickListener(v->{edit();return true;});
        for(int i=0;i<2;i++){
            tools[i].setBackground(round(tool==i?0xd0ffffff:0x60102134,38,0x88ffffff));
            tools[i].setColorFilter(tool==i?0xff153040:Color.WHITE);
        }
        for(int i=0;i<tiles.length;i++){
            float s=tool<0&&i==slot()?1.065f:1;
            tiles[i].animate().scaleX(s).scaleY(s).setDuration(125).start();
        }
        rim.setVisibility(tool<0?View.VISIBLE:View.INVISIBLE);
        rim.setTranslationX(px(18+280*(selected%6)));
        if(gallery())return;
        int n=prefs().getInt(id(),original(id()));
        if(n!=current){current=n;loadWall(n);}
    }
    private Bitmap decode(int n,int width){return decodePhoto(this,n,width);}
    static Bitmap decodePhoto(Context ctx,int n,int width){
        return decodeAsset(ctx,"wall"+n+".jpg",width);
    }
    static Bitmap decodeAsset(Context ctx,String file,int width){
        try{
            BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
            try(InputStream in=ctx.getAssets().open(file)){BitmapFactory.decodeStream(in,null,o);}
            int w=o.outWidth,h=o.outHeight;
            if(!WallpaperSize.accepted(w,h))return null;
            o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.RGB_565;
            int height=width*9/16;
            o.inSampleSize=WallpaperSize.sampleSize(w,h,width,height);
            int[] scale=WallpaperSize.coverScale(w/o.inSampleSize,h/o.inSampleSize,width,height);
            if(scale!=null){o.inDensity=scale[0];o.inTargetDensity=scale[1];o.inScaled=true;}
            try(InputStream in=ctx.getAssets().open(file)){return BitmapFactory.decodeStream(in,null,o);}
        }catch(IOException e){return null;}
    }
    private void loadWall(int n){
        int ticket=++request;
        loader.execute(()->{
            if(ticket!=request)return;
            Bitmap cached=cache.get(n);
            if(cached==null){cached=decode(n,1280);if(cached!=null)cache.put(n,cached);}
            final Bitmap bitmap=cached;
            if(bitmap==null||ticket!=request)return;
            Bitmap tiny=Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(bitmap,144,80,true),36,20,true);
            ui.post(()->{
                if(ticket!=request||isDestroyed())return;
                ImageView old=photos[visiblePhoto],next=photos[1-visiblePhoto];
                old.animate().cancel();next.animate().cancel();old.setAlpha(1f);
                next.setImageBitmap(bitmap);
                // Only the two wallpaper layers trade places, below shade, header and dock.
                root.removeView(next);root.addView(next,1);
                next.setAlpha(old.getDrawable()==null?1f:0f);
                next.animate().alpha(1f).setDuration(390).start();visiblePhoto=1-visiblePhoto;
                frost.setImageBitmap(tiny);
                if(panelFrost!=null)panelFrost.setImageBitmap(tiny);
                layoutDock(rowPosition);
            });
        });
    }
    // One overlay owns remote events. Preview changes never write user preferences.
    private FrameLayout overlay,strip;
    private ImageView panelFrost;
    private TextView caption,count,reset;
    private final FrameLayout[] rows=new FrameLayout[8];
    private final FrameLayout[] shots=new FrameLayout[12];
    private final LruCache<Integer,Bitmap> thumbs=new LruCache<>(12);
    private String target;
    private boolean fromMenu,resetFocus;
    private float wifiAlpha=1;
    int menuIndex,preview;
    boolean gallery(){return overlay!=null && strip!=null;}
    boolean inMenu(){return overlay!=null && strip==null;}
    private TextView line(FrameLayout p,String s,int x,int y,int w,int h,int size){
        TextView t=text(put(p,new TextView(this),x,y,w,h),size);
        t.setText(s);t.setGravity(Gravity.CENTER_VERTICAL);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return t;
    }
    private void clearPanel(){
        if(overlay==null)return;
        root.removeView(overlay);
        overlay=null;panelFrost=null;strip=null;caption=count=reset=null;
        redraw=chooseRow=goBack=null;learning=false;
        Arrays.fill(rows,null);Arrays.fill(shots,null);
        for(int i=3;i<root.getChildCount();i++)root.getChildAt(i).setAlpha(1);
        tools[0].setAlpha(wifiAlpha);
    }
    private FrameLayout panel(boolean bottom){
        clearPanel();
        pressed=false;ui.removeCallbacks(hold);
        for(int i=3;i<root.getChildCount();i++)root.getChildAt(i).setAlpha(bottom?0:.69f);
        title.setAlpha(0);
        // ImageView.setAlpha(int) changes drawable opacity permanently. Use View alpha.
        tools[0].setAlpha(0f);tools[1].setAlpha(0f);
        overlay=put(root,new FrameLayout(this),0,0,1920,1080);
        if(!bottom&&page==Page.CENTER){
            TextView app=line(overlay,label(id()),740,56,440,144,80);
            app.setGravity(Gravity.CENTER);
            app.setAutoSizeTextTypeUniformWithConfiguration(px(36),px(80),2,TypedValue.COMPLEX_UNIT_PX);
            app.setAlpha(.7f);
        }
        overlay.setClickable(true);overlay.setOnClickListener(v->onBackPressed());
        overlay.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            bottom?new int[]{0x00000e22,0x10000e22,0x78000e22,0x22000e22}:new int[]{0x18000b18,0x51000b18}));

        int x=bottom?90:1190,y=bottom?585:55,w=bottom?1740:665,h=bottom?410:970;
        if(!bottom&&page==Page.UNINSTALL){h=460;y=(1080-h)/2;}
        if(!bottom&&page==Page.REMOTES){h=560;y=(1080-h)/2;}
        FrameLayout box=put(overlay,new FrameLayout(this),x,y,w,h);
        box.setClickable(true);
        panelFrost=put(box,new Tile(),0,0,w,h);
        ((Tile)panelFrost).radius=52;
        panelFrost.setScaleType(ImageView.ScaleType.MATRIX);
        Matrix matrix=new Matrix();matrix.setScale(px(1920)/36f,px(1080)/20f);
        matrix.postTranslate(-px(x),-px(y));panelFrost.setImageMatrix(matrix);
        if(frost.getDrawable() instanceof BitmapDrawable)panelFrost.setImageBitmap(((BitmapDrawable)frost.getDrawable()).getBitmap());
        box.setBackground(round(0x9913273c,52,0));box.setClipToOutline(true);
        GradientDrawable tint=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xca304962,0xdf0b192e,0xe6122134});
        tint.setCornerRadius(px(52));tint.setStroke(px(2),0x80ffffff);
        put(box,new View(this),0,0,w,h).setBackground(tint);
        TextView close=line(box,"×",w-102,40,58,58,42);
        close.setGravity(Gravity.CENTER);close.setBackground(round(0x28ffffff,29,0));
        close.setContentDescription(getString(R.string.pano_back));close.setOnClickListener(v->onBackPressed());
        box.setAlpha(0f);
        if(bottom)box.setTranslationY(px(70));else box.setTranslationX(px(80));
        box.animate().translationX(0).translationY(0).alpha(1).setDuration(255).start();
        return box;
    }
    // CleanYourTV MainActivity's Home-only idle clock, with runtime preferences.
    Saver saver;
    private boolean resumed;
    private final Runnable showIdleClock=()->{
        if(resumed&&!isFinishing()&&hasWindowFocus()&&saver.minutes()>0)startSaver();
    };
    void restartIdleClock(){
        ui.removeCallbacks(showIdleClock);
        if(resumed&&saver.minutes()>0)ui.postDelayed(showIdleClock,saver.minutes()*60000L);
    }
    @Override public void onUserInteraction(){super.onUserInteraction();restartIdleClock();}
    @Override public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(!focus&&bindings!=null)bindings.cancel();
        if(focus)restartIdleClock();else ui.removeCallbacks(showIdleClock);
    }
    private void startSaver(){
        ui.removeCallbacks(showIdleClock);
        startActivity(new Intent(this,ClockActivity.class));
        overridePendingTransition(android.R.anim.fade_in,android.R.anim.fade_out);
    }
    private String saverSummary(){return saver.title(saver.current())+"  ·  "+saver.delay();}
    private void saverPanel(){
        page=Page.SAVER;
        FrameLayout box=panel(false);
        line(box,getString(R.string.pano_saver),45,32,510,75,48);
        countRows=3;
        String[] names={getString(R.string.pano_gallery),getString(R.string.pano_start_after),getString(R.string.pano_preview)};
        int[] icons={R.drawable.ic_apps,R.drawable.pano_moon,R.drawable.pano_play};
        for(int i=0;i<countRows;i++)actionRow(box,i,135+i*132,names[i],"",icons[i]);
        saverLabels();
    }
    private void saverLabels(){
        String[] values={saver.title(saver.selected()),"‹  "+saver.delay()+"  ›",
            getString(R.string.pano_watch,saver.title(saver.current()))};
        for(int i=0;i<3;i++){
            TextView sub=(TextView)rows[i].getChildAt(2);
            sub.setText(values[i]);
            sub.setAutoSizeTextTypeUniformWithConfiguration(px(18),px(25),1,TypedValue.COMPLEX_UNIT_PX);
        }
        highlight();
    }
    private void changeSaver(int delta,boolean ok){
        if(menuIndex==0){if(ok)startActivity(new Intent(this,SeasonGallery.class));return;}
        if(menuIndex==2){if(ok)startSaver();return;}
        saver.changeDelay(delta);saverLabels();restartIdleClock();
    }
    private void accessories(){
        page=Page.REMOTES;menuIndex=0;countRows=2;
        FrameLayout box=panel(false);
        line(box,getString(R.string.pano_accessories),45,32,520,75,43);
        actionRow(box,0,135,getString(R.string.pano_add_device),getString(R.string.pano_bluetooth_search),R.drawable.pano_bt);
        actionRow(box,1,267,getString(R.string.pano_connected),getString(R.string.pano_via_android),R.drawable.ic_settings);
        line(box,getString(R.string.pano_settings_tip),48,421,560,48,28);
        line(box,getString(R.string.pano_remotes_tip),48,466,560,48,28);
        highlight();
    }
    private void openAccessories(){
        Intent it=menuIndex==0?new Intent().setClassName("com.android.tv.settings",
            "com.android.tv.settings.accessories.AddAccessoryActivity"):SystemSettings.intent(this,Settings.ACTION_SETTINGS);
        try{startActivity(it);}catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,getString(R.string.pano_remotes_toast),Toast.LENGTH_SHORT).show();
        }
    }
    private String languageSummary(){
        String tag=LauncherLocale.choice(this);
        if(tag.isEmpty())return getString(R.string.pano_follow_tv);
        return "ru".equals(tag)?getString(R.string.pano_russian):getString(R.string.pano_english);
    }
    private void languages(){
        beginList();
        String current=LauncherLocale.choice(this);
        String[] tags={"","ru","en"};
        int[] names={R.string.pano_follow_tv,R.string.pano_russian,R.string.pano_english};
        for(int i=0;i<tags.length;i++){
            String tag=tags[i];
            boolean active=tag.equals(current);
            option(getString(names[i]),active?getString(R.string.pano_selected):"",()->{
                if(active){returnCenter(LANGUAGE_ROW);return;}
                LauncherLocale.select(this,tag);
                recreate();
            });
        }
        listPanel(getString(R.string.pano_language),getString(R.string.pano_language_hint),()->returnCenter(LANGUAGE_ROW));
        menuIndex=Arrays.asList(tags).indexOf(current);
        redraw.run();
    }
    private void center(){
        page=Page.CENTER;
        FrameLayout box=panel(false);
        line(box,getString(R.string.pano_control),45,32,510,75,48);
        String[] names={"Wi-Fi",getString(R.string.pano_accessories),getString(R.string.pano_apps),getString(R.string.pano_saver),getString(R.string.pano_settings),getString(R.string.pano_buttons),getString(R.string.pano_recent),getString(R.string.pano_language)};
        String[] details={getString(R.string.pano_network_settings),getString(R.string.pano_bluetooth),getString(R.string.pano_app_list),saverSummary(),getString(R.string.pano_all_settings),getString(R.string.pano_gestures_hint),getString(R.string.pano_hold_menu),languageSummary()};
        int[] icons={R.drawable.ic_wifi,R.drawable.pano_bt,R.drawable.ic_apps,R.drawable.pano_moon,R.drawable.ic_settings,R.drawable.pano_bt,R.drawable.ic_apps,R.drawable.pano_language};
        countRows=names.length;
        for(int i=0;i<countRows;i++)actionRow(box,i,112+105*i,names[i],details[i],icons[i]);
        highlight();
    }
    private void actionRow(FrameLayout box,int i,int y,String name,String detail,int res){
        int height=page==Page.CENTER||(page==Page.EDIT&&uninstallRow==4)?102:116;
        int inset=(height-102)/2;
        FrameLayout r=rows[i]=put(box,new FrameLayout(this),42,y,581,height);
        ImageView icon=put(r,new ImageView(this),24,17+inset,68,68);
        icon.setImageResource(res);icon.setColorFilter(Color.WHITE);
        icon.setPadding(px(14),px(14),px(14),px(14));
        line(r,name,116,7+inset,407,48,33).setAutoSizeTextTypeUniformWithConfiguration(px(24),px(33),1,TypedValue.COMPLEX_UNIT_PX);
        TextView hint=line(r,detail,116,55+inset,396,39,25);
        hint.setAlpha(.77f);
        hint.setAutoSizeTextTypeUniformWithConfiguration(px(19),px(25),1,TypedValue.COMPLEX_UNIT_PX);
        line(r,"›",525,0,46,height,50);
        r.setOnClickListener(v->{menuIndex=i;activate();});
    }
    private void highlight(){highlight(0);}
    private void highlight(int first){
        for(int i=0;i<countRows;i++){
            FrameLayout r=rows[i];boolean active=i+first==menuIndex;
            r.setBackground(round(active?0xfff7fbff:0x18ffffff,30,0));
            r.getChildAt(0).setBackground(round(active?0xff246de5:0x23ffffff,34,0));
            for(int j=1;j<4;j++){
                TextView t=(TextView)r.getChildAt(j);
                t.setTextColor(active?0xff12253b:Color.WHITE);t.setShadowLayer(0,0,0,0);
            }
        }
    }
    private void activate(){
        if(chooseRow!=null){chooseRow.run();return;}
        if(page==Page.EDIT){
            if(menuIndex==uninstallRow){confirmUninstall(target);return;}
            parentIndex=menuIndex;
            if(menuIndex==0){choose();return;}
            if(menuIndex==2&&order.size()<2){
                Toast.makeText(this,getString(R.string.pano_no_tiles),Toast.LENGTH_SHORT).show();return;
            }
            page=menuIndex==1?Page.ICON:menuIndex==2?Page.SWAP:Page.PIN;
            menuIndex=page==Page.ICON?style(target):0;
            choices();return;
        }
        if(page==Page.SAVER){changeSaver(1,true);return;}
        if(page==Page.REMOTES){openAccessories();return;}
        if(menuIndex==LANGUAGE_ROW){languages();return;}
        if(menuIndex==5){buttons();return;}
        if(menuIndex==6){recents(true);return;}
        if(menuIndex==1){accessories();return;}
        if(menuIndex==3){menuIndex=0;saverPanel();return;}
        String[] actions={Settings.ACTION_WIFI_SETTINGS,null,
            Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,null,Settings.ACTION_SETTINGS};
        highlight();
        try{
            startActivity(SystemSettings.intent(this,actions[menuIndex]));
        }catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,getString(R.string.pano_no_section),Toast.LENGTH_SHORT).show();
        }
    }
    private int original(String key){
        return layoutPrefs().getInt("defaultWall."+key,Math.floorMod(key.hashCode(),WALL.length));
    }
    private void choose(){
        fromMenu=inMenu();target=id();resetFocus=false;
        int saved=prefs().getInt(target,original(target));
        FrameLayout box=panel(true);
        line(overlay,label(target),102,396,1600,55,33);
        caption=line(overlay,"",98,446,1700,100,70);
        caption.setLetterSpacing(-.025f);
        line(box,getString(R.string.pano_wallpaper_title,label(target)),48,34,1500,70,43);
        FrameLayout clip=put(box,new FrameLayout(this),38,114,1664,194);
        strip=put(clip,new FrameLayout(this),0,0,3890,194);
        FrameLayout owner=overlay;
        for(int i=0;i<12;i++){
            int n=i;
            FrameLayout f=shots[i]=put(strip,new FrameLayout(this),5+322*i,4,320,186);
            ImageView image=put(f,new Tile(),9,9,302,168);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackground(round(0xff1a293f,24,0));
            TextView name=line(f,wallNames[i],9,90,302,87,23);
            name.setPadding(px(14),px(29),px(5),0);
            GradientDrawable fade=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0xd9000712});
            float rad=px(24);fade.setCornerRadii(new float[]{0,0,0,0,rad,rad,rad,rad});name.setBackground(fade);
            if(n==saved){
                TextView check=line(f,"✓",257,22,40,40,28);
                check.setGravity(Gravity.CENTER);check.setBackground(round(Color.WHITE,20,0));check.setTextColor(0xff152438);
            }
            f.setOnClickListener(v->{preview=n;applyPhoto(false);});
        }
        reset=line(box,getString(R.string.pano_default),49,322,258,60,25);
        reset.setGravity(Gravity.CENTER);reset.setOnClickListener(v->applyPhoto(true));
        line(box,getString(R.string.pano_ok_back),355,322,1030,60,25).setGravity(Gravity.CENTER);
        count=line(box,"",1480,322,204,60,27);count.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
        showPhoto(saved,false);
        // Load the visible part first. Yield between thumbnails for full-size previews.
        loadThumb(owner,Math.min(6,Math.max(0,saved-2)),0);
    }
    private void loadThumb(FrameLayout owner,int first,int offset){
        if(overlay!=owner||offset==12||isDestroyed())return;
        int n=(first+offset)%12;
        loader.execute(()->{
            Bitmap b=thumbs.get(n);
            if(b==null){b=decode(n,320);if(b!=null)thumbs.put(n,b);}
            Bitmap image=b;
            ui.post(()->{
                if(overlay!=owner||isDestroyed())return;
                ((ImageView)shots[n].getChildAt(0)).setImageBitmap(image);
                loadThumb(owner,first,offset+1);
            });
        });
    }
    private void showPhoto(int n,boolean animate){
        preview=Math.max(0,Math.min(11,n));
        GradientDrawable focus=round(0,32,0);focus.setStroke(px(5),Color.WHITE);
        for(int i=0;i<12;i++)shots[i].setBackground(!resetFocus&&i==preview?focus:null);
        reset.setBackground(round(resetFocus?Color.WHITE:0x22ffffff,30,0));
        reset.setTextColor(resetFocus?0xff12253b:Color.WHITE);
        int next=resetFocus?original(target):preview;
        caption.setText(wallNames[next]);count.setText(getString(R.string.pano_count,next+1,wallNames.length));
        float tx=-px(Math.max(0,Math.min(2208,322*preview-666)));
        strip.animate().cancel();
        if(animate)strip.animate().translationX(tx).setDuration(185).start();else strip.setTranslationX(tx);
        if(current!=next){current=next;loadWall(next);}
    }
    private void applyPhoto(boolean restore){
        if(!target.equals(id()))return;
        SharedPreferences.Editor e=prefs().edit();
        if(restore)e.remove(target);else e.putInt(target,preview);
        e.apply();clearPanel();pick(selected);
    }
    private boolean panelKey(int key,KeyEvent event){
        boolean ok=key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER||key==KeyEvent.KEYCODE_DPAD_CENTER;
        int axis=(key==KeyEvent.KEYCODE_DPAD_RIGHT||key==KeyEvent.KEYCODE_DPAD_DOWN)?1:
                 (key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_DPAD_UP)?-1:0;
        if(ok){
            if(event.getRepeatCount()==0){if(gallery())applyPhoto(resetFocus);else activate();}
        }else if(axis!=0){
            if(inMenu()){
                if(page==Page.SAVER&&(key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_DPAD_RIGHT)){
                    if(event.getRepeatCount()==0)changeSaver(axis,false);return true;
                }
                menuIndex=Math.min((page==Page.SHORTCUTS?items.size():countRows)-1,Math.max(0,menuIndex+axis));
                if(redraw!=null)redraw.run();else highlight();
            }else if(key==KeyEvent.KEYCODE_DPAD_DOWN||key==KeyEvent.KEYCODE_DPAD_UP){
                resetFocus=axis==1;showPhoto(preview,false);
            }else{
                resetFocus=false;showPhoto(preview+axis,true);
            }
        }else if(key==KeyEvent.KEYCODE_MENU&&event.getRepeatCount()==0)onBackPressed();
        return true;
    }
    private SharedPreferences shortcuts(){return getSharedPreferences("shortcuts",MODE_PRIVATE);}
    private LauncherKeys bindings;
    private Runnable goBack;
    private boolean learning;
    private final List<Runnable> options=new ArrayList<>();
    private final List<String[]> items=new ArrayList<>();
    void option(String name,String hint,Runnable select){
        items.add(new String[]{name,hint});options.add(select);
    }
    void listPanel(String heading,String summary,Runnable back){
        page=Page.SHORTCUTS;
        FrameLayout box=panel(false);
        goBack=back;
        line(box,heading,45,33,507,72,43).setAutoSizeTextTypeUniformWithConfiguration(px(28),px(43),1,TypedValue.COMPLEX_UNIT_PX);
        line(box,summary,46,109,575,53,25).setAutoSizeTextTypeUniformWithConfiguration(px(19),px(25),1,TypedValue.COMPLEX_UNIT_PX);
        TextView position=line(box,"",48,893,570,50,24);
        menuIndex=0;
        countRows=Math.min(items.size(),6);
        for(int i=0;i<countRows;i++)actionRow(box,i,174+i*119,"","",R.drawable.ic_apps);
        chooseRow=()->options.get(menuIndex).run();
        redraw=()->{
            int first=Math.max(0,Math.min(menuIndex-2,items.size()-countRows));
            position.setText(getString(R.string.pano_list_position,menuIndex+1,items.size()));
            for(int i=0;i<countRows;i++){
                int n=first+i;
                FrameLayout r=rows[i];
                ((TextView)r.getChildAt(1)).setText(items.get(n)[0]);
                ((TextView)r.getChildAt(2)).setText(items.get(n)[1]);
                r.setOnClickListener(v->{menuIndex=n;activate();});
            }
            highlight(first);
        };
        redraw.run();
    }
    void listNote(int... lines){
        FrameLayout box=(FrameLayout)rows[0].getParent();
        int y=190+119*countRows;
        for(int id:lines){
            line(box,getString(id),48,y,570,43,24)
                .setAutoSizeTextTypeUniformWithConfiguration(px(18),px(24),1,TypedValue.COMPLEX_UNIT_PX);
            y+=43;
        }
    }
    void beginList(){items.clear();options.clear();}
    void returnCenter(int index){menuIndex=index;center();}
    private String button(String key){
        return key.replace("BUTTON_",getString(R.string.pano_key_prefix)+" ").replace("ALL_APPS",getString(R.string.pano_all_apps))
            .replace("PROG_RED",getString(R.string.pano_red)).replace("PROG_GREEN",getString(R.string.pano_green))
            .replace("PROG_BLUE",getString(R.string.pano_blue)).replace("PROG_YELLOW",getString(R.string.pano_yellow));
    }
    String actionName(String action){
        if(action==null)return getString(R.string.pano_unassigned);
        return LauncherKeys.RECENT.equals(action)?getString(R.string.pano_recent):label(action);
    }
    private void netflixTargets(){
        beginList();
        if(NetflixLinkActivity.target(this)!=null)
            option(getString(R.string.pano_reset_action),getString(R.string.pano_disable_link),()->setNetflix(null));
        option(getString(R.string.pano_recent),getString(R.string.pano_open_here),()->confirmNetflix(LauncherKeys.RECENT));
        for(String pkg:order)if(discovered.containsKey(pkg)&&!pkg.equals("com.netflix.ninja"))
            option(label(pkg),pkg,()->confirmNetflix(pkg));
        listPanel(getString(R.string.pano_netflix),getString(R.string.pano_single),this::buttons);
    }
    private void confirmNetflix(String value){
        beginList();
        option(getString(R.string.pano_save),actionName(value),()->setNetflix(value));
        option(getString(R.string.pano_cancel),getString(R.string.pano_back_to_choices),this::netflixTargets);
        listPanel(getString(R.string.pano_netflix),getString(R.string.pano_netflix_hint),this::netflixTargets);
        FrameLayout box=(FrameLayout)rows[0].getParent();
        line(box,getString(R.string.pano_link_from),48,463,570,48,28);
        line(box,NetflixLinkActivity.LINK,48,510,570,48,28);
        line(box,getString(R.string.pano_link_other),48,557,570,48,28);
    }
    private void setNetflix(String value){
        boolean saved=NetflixLinkActivity.assign(this,value);
        if(saved)buttons();
        Toast.makeText(this,!saved?getString(R.string.pano_action_failed):
            value==null?getString(R.string.pano_netflix_reset):"Netflix → "+actionName(value),Toast.LENGTH_SHORT).show();
    }
    void buttons(){
        beginList();
        String netflix=NetflixLinkActivity.target(this);
        option("Netflix",netflix!=null&&!LauncherKeys.RECENT.equals(netflix)&&!discovered.containsKey(netflix)?
            getString(R.string.pano_unavailable):actionName(netflix),this::netflixTargets);
        PrimeFeature.add(this);
        option(getString(R.string.pano_learn),getString(R.string.pano_learn_home),()->{
            beginList();
            option(getString(R.string.pano_cancel_learning),getString(R.string.pano_protected),this::buttons);
            listPanel(getString(R.string.pano_press),getString(R.string.pano_which_button),this::buttons);
            line((FrameLayout)rows[0].getParent(),getString(R.string.pano_intercept_1),48,347,570,48,28);
            line((FrameLayout)rows[0].getParent(),getString(R.string.pano_intercept_2),48,393,570,48,28);
            learning=true;
        });
        Set<String> keys=new TreeSet<>();
        for(String k:shortcuts().getAll().keySet())if(k.startsWith("bind."))keys.add(k.substring(5,k.lastIndexOf('.')));
        for(String key:keys)for(int i=0;i<3;i++){
            String value=bindings.get(key,i);
            if(value!=null){
                int gesture=i;
                option(button(key)+" · "+gestures[i],actionName(value),()->targets(key,gesture));
            }
        }
        listPanel(getString(R.string.pano_buttons),getString(R.string.pano_branded),()->returnCenter(5));
    }
    private void gestures(String key){
        beginList();
        String[] actions=getResources().getStringArray(R.array.pano_gesture_actions);
        for(int i=0;i<3;i++){
            int gesture=i;
            option(actions[i],actionName(bindings.get(key,i)),()->targets(key,gesture));
        }
        listPanel(button(key),getString(R.string.pano_choose_gesture),this::buttons);
    }
    private void targets(String key,int gesture){
        beginList();
        if(bindings.get(key,gesture)!=null)option(getString(R.string.pano_reset_action),getString(R.string.pano_only_gesture),()->save(key,gesture,null));
        option(getString(R.string.pano_recent),getString(R.string.pano_history),()->save(key,gesture,LauncherKeys.RECENT));
        for(String pkg:order)if(discovered.containsKey(pkg))
            option(label(pkg),pkg,()->save(key,gesture,pkg));
        listPanel(button(key),getString(R.string.pano_press_to_save,gestures[gesture]),()->gestures(key));
    }
    private void save(String key,int gesture,String action){
        bindings.set(key,gesture,action);buttons();
        Toast.makeText(this,action==null?getString(R.string.pano_reset_done):getString(R.string.pano_saved),Toast.LENGTH_SHORT).show();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event){
        if(bindings==null)bindings=new LauncherKeys(shortcuts(),ui,this::shortcut);
        if(learning){
            String key=LauncherKeys.id(event);
            if(key!=null){
                if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)gestures(key);
                return true;
            }
        }
        if(overlay==null&&!pressed&&bindings.handle(event))return true;
        return super.dispatchKeyEvent(event);
    }
    private void shortcut(String action){
        if(overlay!=null||!resumed||pressed)return;
        if(LauncherKeys.EDIT.equals(action))edit();
        else if(LauncherKeys.RECENT.equals(action))recents(false);
        else launchPackage(action);
    }
    private List<String> history(){
        List<String> result=new ArrayList<>();
        for(String pkg:shortcuts().getString("recent","").split(","))
            if(discovered.containsKey(pkg))result.add(pkg);
        return result;
    }
    private void launchPackage(String pkg){
        try{
            if(!discovered.containsKey(pkg))throw new ActivityNotFoundException();
            NetflixLinkActivity.launch(this,pkg);
            if(overlay!=null){clearPanel();pick(selected);}
        }catch(ActivityNotFoundException|SecurityException ex){
            Toast.makeText(this,getString(R.string.pano_unavailable),Toast.LENGTH_SHORT).show();
        }
    }
    boolean userApp(String pkg){
        try{
            if(!discovered.containsKey(pkg)||getPackageName().equals(pkg))return false;
            PackageManager pm=getPackageManager();
            ApplicationInfo info=pm.getApplicationInfo(pkg,0);
            int protectedFlags=ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP|ApplicationInfo.FLAG_PERSISTENT;
            if((info.flags&protectedFlags)!=0||!info.enabled)return false;
            Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(pkg);
            return pm.queryIntentActivities(home,PackageManager.MATCH_DISABLED_COMPONENTS).isEmpty();
        }catch(PackageManager.NameNotFoundException|SecurityException ex){return false;}
    }
    private void confirmUninstall(String pkg){
        if(!userApp(pkg)||!pkg.equals(id())){clearPanel();scan();return;}
        page=Page.UNINSTALL;
        FrameLayout box=panel(false);
        menuIndex=0;
        countRows=2;
        line(box,label(pkg),45,33,507,72,43).setAutoSizeTextTypeUniformWithConfiguration(px(24),px(43),1,TypedValue.COMPLEX_UNIT_PX);
        line(box,getString(R.string.pano_uninstall_warning),46,109,575,53,25)
                .setAutoSizeTextTypeUniformWithConfiguration(px(19),px(25),1,TypedValue.COMPLEX_UNIT_PX);
        actionRow(box,0,174,getString(R.string.pano_cancel),getString(R.string.pano_keep_app),R.drawable.ic_apps);
        actionRow(box,1,306,getString(R.string.pano_continue_uninstall),getString(R.string.pano_android_confirm),R.drawable.pano_trash);
        goBack=()->{menuIndex=0;showEditor();};
        chooseRow=()->{
            if(menuIndex==0){goBack.run();return;}
            clearPanel();
            update();
            if(userApp(pkg)&&pkg.equals(id()))requestUninstall(pkg);
            else scan();
        };
        highlight();
    }
    // Both operations must be handled by an exported system activity, never a third-party chooser.
    private boolean openSystemPanel(String action,String pkg){
        Intent intent=new Intent(action,Uri.fromParts("package",pkg,null));
        try{
            PackageManager pm=getPackageManager();
            for(ResolveInfo match:pm.queryIntentActivities(intent,PackageManager.MATCH_DEFAULT_ONLY|PackageManager.MATCH_SYSTEM_ONLY)){
                ActivityInfo activity=match.activityInfo;
                if(activity!=null&&activity.exported&&activity.enabled&&activity.applicationInfo!=null&&activity.applicationInfo.enabled&&
                        (activity.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)!=0){
                    intent.setClassName(activity.packageName,activity.name);
                    try{startActivity(intent);return true;}
                    catch(ActivityNotFoundException|SecurityException ignored){/* Try the next system handler. */}
                }
            }
        }catch(SecurityException ignored){}
        return false;
    }
    @SuppressWarnings("deprecation")
    private void requestUninstall(String pkg){
        // Some TV firmwares expose uninstall only in the system app details screen.
        if(!openSystemPanel(Intent.ACTION_UNINSTALL_PACKAGE,pkg))appDetails(pkg);
    }
    private void appDetails(String pkg){
        if(!userApp(pkg))return;
        if(!openSystemPanel(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,pkg)){
            Toast.makeText(this,getString(R.string.pano_no_details),Toast.LENGTH_SHORT).show();
        }
    }
    private void recents(boolean fromCenter){
        beginList();
        Runnable back=()->{if(fromCenter)returnCenter(6);else{clearPanel();pick(selected);}};
        for(String pkg:history())option(label(pkg),getString(R.string.pano_choose_action),()->{
            beginList();
            option(getString(R.string.pano_open),getString(R.string.pano_switch),()->launchPackage(pkg));
            if(userApp(pkg))option(getString(R.string.pano_stop),getString(R.string.pano_confirm_stop),()->appDetails(pkg));
            listPanel(label(pkg),getString(R.string.pano_app_actions),()->recents(fromCenter));
        });
        if(items.isEmpty())option(getString(R.string.pano_empty),getString(R.string.pano_open_home),back);
        listPanel(getString(R.string.pano_recent),getString(R.string.pano_recent_hint),back);
    }
    private void open(){
        if(tool==1){menuIndex=0;center();return;}
        try{
            Intent it;
            if(tool==0||SETTINGS_TILE.equals(id()))it=SystemSettings.intent(this,tool==0?Settings.ACTION_WIFI_SETTINGS:Settings.ACTION_SETTINGS);
            else{
                launchPackage(id());return;
            }
            if(it==null)throw new ActivityNotFoundException();
            startActivity(it);
        }catch(ActivityNotFoundException|SecurityException ex){
            Toast.makeText(this,getString(R.string.pano_launch_failed),Toast.LENGTH_SHORT).show();
        }
    }
    @Override public boolean onKeyDown(int key,KeyEvent event){
        if(overlay!=null && key!=KeyEvent.KEYCODE_BACK && (key==KeyEvent.KEYCODE_MENU||key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER||(key>=19&&key<=23)))return panelKey(key,event);
        switch(key){
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                boolean left=key==KeyEvent.KEYCODE_DPAD_LEFT;
                if(tool>=0){tool=1-tool;update();}
                else {
                    int cols=6;
                    int width=Math.min(cols,order.size()-selected/cols*cols);
                    boolean edge=GridNavigation.atHorizontalEdge(selected,order.size(),cols,false,left);
                    pick(selected+(left?-1:1)*(edge?1-width:1));
                }return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if(event.getRepeatCount()==0){
                    if(tool>=0)pick(selected);else if(selected/6*6+6<order.size())pick(selected+6);
                }return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                if(event.getRepeatCount()==0){
                    if(expanded)pick(selected-6);else{tool=1;update();}
                }return true;
            case KeyEvent.KEYCODE_ENTER:case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if(event.getRepeatCount()==0){held=false;pressed=true;ui.removeCallbacks(hold);ui.postDelayed(hold,550);}return true;
            case KeyEvent.KEYCODE_MENU:
                if(event.getRepeatCount()==0)edit();return true;
            default:return super.onKeyDown(key,event);
        }
    }
    @Override public void onBackPressed(){
        if(overlay!=null){
            if(goBack!=null){goBack.run();return;}
            if(page==Page.SAVER||page==Page.REMOTES){
                boolean photo=gallery();clearPanel();update();
                if(photo){menuIndex=2;saverPanel();}
                else{menuIndex=page==Page.SAVER?3:1;center();}
                return;
            }
            boolean returnToMenu=(gallery()&&fromMenu)||redraw!=null;
            clearPanel();update();
            if(returnToMenu){menuIndex=parentIndex;showEditor();}
            else pick(selected);
            return;
        }
        if(tool>=0||expanded)pick(selected%6);
        else if(fromAppList&&!isCurrentHome())finish();
        else pick(0);
    }
    // The same singleTask activity can be tried from another launcher or used as HOME.
    private boolean fromAppList;
    private static boolean appListIntent(Intent intent){
        return Intent.ACTION_MAIN.equals(intent.getAction())&&!intent.hasCategory(Intent.CATEGORY_HOME)
                &&(intent.hasCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                ||intent.hasCategory(Intent.CATEGORY_LAUNCHER));
    }
    private boolean isCurrentHome(){
        Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ComponentName current=home.resolveActivity(getPackageManager());
        return current!=null&&getPackageName().equals(current.getPackageName());
    }
    private boolean showRecentOnResume;
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);
        if(Intent.ACTION_MAIN.equals(intent.getAction()))fromAppList=appListIntent(intent);
        showRecentOnResume=NetflixLinkActivity.consumeRecents(this,intent);
        if(bindings!=null)bindings.cancel();clearPanel();pick(0);}
    String formatDate(LocalDate day){
        StringBuilder text=new StringBuilder();
        dateFormat.formatTo(day,text);
        // Capitalize the initial weekday only, retaining the localized month form.
        if(text.length()>0)text.setCharAt(0,Character.toTitleCase(text.charAt(0)));
        return text.toString();
    }
    private final Runnable refresh=new Runnable(){
        public void run(){
            date.setText(formatDate(LocalDate.now()));
            ConnectivityManager net=getSystemService(ConnectivityManager.class);
            NetworkCapabilities caps=net==null?null:net.getNetworkCapabilities(net.getActiveNetwork());
            wifiAlpha=caps==null?.45f:1f;
            if(overlay==null)tools[0].setAlpha(wifiAlpha);
            ui.postDelayed(this,30000);
        }
    };
    @Override protected void onStart(){
        super.onStart();
        IntentFilter f=new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addAction(Intent.ACTION_PACKAGE_CHANGED);f.addAction(Intent.ACTION_PACKAGE_REPLACED);
        f.addDataScheme("package");registerReceiver(packages,f);
    }
    @Override protected void onStop(){unregisterReceiver(packages);ui.removeCallbacks(rescan);super.onStop();}
    @Override protected void onResume(){super.onResume();resumed=true;restartIdleClock();scan();
        if(showRecentOnResume){showRecentOnResume=false;recents(false);}
        if(inMenu()&&page==Page.SAVER)saverLabels();ui.removeCallbacks(refresh);refresh.run();}
    @Override protected void onPause(){if(bindings!=null)bindings.cancel();resumed=false;ui.removeCallbacks(showIdleClock);pressed=false;ui.removeCallbacks(hold);ui.removeCallbacks(refresh);super.onPause();}
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putInt("tile",selected);out.putBoolean("expanded",expanded);
        out.putBoolean("fromAppList",fromAppList);
    }
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_RUNNING_LOW){cache.evictAll();thumbs.evictAll();}}
    @Override protected void onDestroy(){
        request++;loader.shutdownNow();ui.removeCallbacksAndMessages(null);cache.evictAll();
        if(slide!=null)slide.cancel();super.onDestroy();
    }
}
