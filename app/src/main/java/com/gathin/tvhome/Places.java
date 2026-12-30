package com.gathin.tvhome;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.StatFs;
import android.text.Html;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

final class Places {
    static final int LIMIT=24, MB=1024*1024, CAP=48*MB, MAX=4*MB;
    private static final int METADATA_MAX=16*1024;
    private static final long FREE_RESERVE=128L*MB;
    private static final String RU="ru.wikipedia.org", EN="en.wikipedia.org", COM="commons.wikimedia.org";
    private static final String RU_CACHE="places-v1", EN_CACHE="places-en-v1";
    final File dir;
    final Context app;
    private final boolean english;
    private final File other;
    Places(Context c){this(c,LauncherLocale.isEnglish(c));}
    Places(Context c,boolean english){
        app=c.getApplicationContext();
        this.english=english;
        // Wikipedia page IDs are local to a language. Preserve the existing Russian album.
        dir=new File(app.getCacheDir(),english?EN_CACHE:RU_CACHE);
        other=new File(app.getCacheDir(),english?RU_CACHE:EN_CACHE);
    }
    static File note(File f){return new File(f+".json");}
    static JSONObject read(File f){
        try{
            if(note(f).length()<METADATA_MAX)return new JSONObject(new String(Files.readAllBytes(note(f).toPath()),UTF_8));
        }catch(Exception ignored){}
        return new JSONObject();
    }
    static void remove(File f){f.delete();note(f).delete();}
    List<File> list(){return list(dir);}
    private static List<File> list(File directory){
        List<File> result=new ArrayList<>();
        File[] files=directory.listFiles();
        if(files!=null)for(File f:files)
            if(f.getName().endsWith(".jpg") && note(f).isFile())result.add(f);
        result.sort(Comparator.comparingLong(File::lastModified));
        return result;
    }
    static void cleanup(Context c){
        new Places(c).trim();
    }
    private static long clean(File directory){
        File[] files=directory.listFiles();
        if(files==null)return 0;
        long bytes=0;
        for(File f:files){
            String name=f.getName();
            if(name.endsWith(".part") || (name.endsWith(".jpg")&&!note(f).exists())
             || (name.endsWith(".json")&&!new File(directory,name.substring(0,name.length()-5)).exists()))f.delete();
            else bytes+=f.length();
        }
        return bytes;
    }
    void trim(){
        // One quota and one eviction order for both languages. Writes run on PlacesJob.worker.
        long bytes=clean(dir)+clean(other);
        List<File> entries=list();
        entries.addAll(list(other));
        entries.sort(Comparator.comparingLong(File::lastModified));
        int count=entries.size();
        // Keep room for one incoming JPEG and its metadata during a replacement.
        for(File f:entries){
            if(count<=LIMIT && bytes<=CAP-MAX-METADATA_MAX)break;
            bytes-=f.length()+note(f).length(); count--;remove(f);
        }
    }
    static final class Throttle extends IOException{
        final long waitMs;
        Throttle(int seconds){waitMs=Math.max(1800L,seconds)*1000;}
    }
    static void check() throws InterruptedIOException{
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
    }
    private static boolean secure(URL url){
        return "https".equals(url.getProtocol()) && url.getUserInfo()==null
            && (url.getPort()==-1||url.getPort()==443);
    }
    private static boolean imageHost(URL url){
        return "thumb.wikimedia.org".equals(url.getHost())||"upload.wikimedia.org".equals(url.getHost());
    }
    private static boolean imageUrl(String address,boolean original){
        try{
            URL url=new URL(address);
            return secure(url)&&imageHost(url)&&(!original||url.getPath().contains("/commons/"));
        }catch(MalformedURLException e){return false;}
    }
    static void fetch(String address,OutputStream out,int max)throws IOException{
        check();
        URL url=new URL(address);
        if(!secure(url)||(!imageHost(url)&&!Arrays.asList(RU,EN,COM).contains(url.getHost())))
            throw new IOException("Unexpected source");
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        c.setConnectTimeout(12000);c.setReadTimeout(16000);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent","PanoramaTV/"+BuildConfig.VERSION_NAME+" (Android TV)");
        try{
            int status=c.getResponseCode();
            if(status==429||status==503)throw new Throttle(c.getHeaderFieldInt("Retry-After",1800));
            if(status!=200 || c.getContentLengthLong()>max)throw new IOException("HTTP "+status);
            try(InputStream in=c.getInputStream()){
                byte[] buf=new byte[16384];
                for(int n;(n=in.read(buf))!=-1;){
                    check();max-=n;if(max<0)throw new IOException("Size limit");
                    out.write(buf,0,n);
                }
            }
        }finally{c.disconnect();}
    }
    static JSONObject api(String host,String query,String value)throws Exception{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        fetch("https://"+host+"/w/api.php?action=query&format=json&formatversion=2&"+query.replace("|","%7C")+
              URLEncoder.encode(value,"UTF-8"),bytes,3*MB);
        return new JSONObject(bytes.toString("UTF-8")).getJSONObject("query");
    }
    static String lead(String text){return lead(text,false);}
    static String lead(String text,boolean english){
        String s=text.split("\n",2)[0].replace("\u0301","").replace("\u00ad","");
        for(int i=0;i<4;i++)s=s.replaceAll("\\s*\\([^()]*\\)","");
        s=s.replaceAll("\\[\\d+\\]","").replaceAll("\\s+"," ").trim().split("(?<=[.!?]) (?=[А-ЯЁA-Z])",2)[0];
        if(s.length()<34||s.length()>195||s.contains("http"))return "";
        if(english)return s.matches("[A-Z0-9].*[a-z].*[.!?]")&&!s.matches(".*[А-Яа-яЁё].*")?s:"";
        if(!s.matches(".*[а-яё].*[.!?]"))return "";
        s=s.replaceFirst("^[A-Za-z ]+ — ","");
        int pos=s.indexOf(" — ");
        if(pos>0&&pos<90&&s.length()-pos>21&&Character.isLowerCase(s.charAt(pos+3)))
            s=Character.toUpperCase(s.charAt(pos+3))+s.substring(pos+4);
        if(!s.matches("[А-ЯЁ0-9«].*"))return "";
        return s;
    }
    static String field(JSONObject meta,String key){
        JSONObject x=meta.optJSONObject(key);
        if(x==null)return "";
        String raw=x.optString("value");
        if(raw.length()>5000)return "";
        return Html.fromHtml(raw,Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("\\s+"," ").trim();
    }
    static Map<String,JSONObject> articles(JSONArray pages,Map<String,String> countries)throws Exception{
        return articles(pages,countries,false);
    }
    static Map<String,JSONObject> articles(JSONArray pages,Map<String,String> countries,boolean english)throws Exception{
        Map<String,JSONObject> candidates=new LinkedHashMap<>();
        for(int i=0;i<pages.length();i++){
            JSONObject a=pages.getJSONObject(i),o=a.optJSONObject("original");
            String title=a.optString("title"),file=a.optString("pageimage"),desc=lead(a.optString("extract"),english);
            if(o==null||!countries.containsKey(title)||desc.isEmpty()||!a.has("coordinates")||
               !file.matches("(?i).+\\.jpe?g")||!imageUrl(o.optString("source"),true))continue;
            if(english&&(title+countries.get(title)).matches(".*[А-Яа-яЁё].*"))continue;
            double w=o.optInt("width"),h=o.optInt("height");
            if(w<1920||h<1080||w/h<1.29||w/h>1.78)continue;
            candidates.put(file.replace(' ','_'),new JSONObject().put("id",a.getLong("pageid"))
              .put("country",countries.get(title)).put("title",title.replaceAll(" \\([^()]*\\)$",""))
              .put("desc",desc).put("wiki","https://"+(english?EN:RU)+"/w/index.php?oldid="+a.getLong("lastrevid")));
        }
        return candidates;
    }
    static JSONObject photo(JSONObject page,Map<String,JSONObject> candidates)throws Exception{
        JSONObject row=candidates.get(page.optString("title").replaceFirst("^File:","").replace(' ','_'));
        JSONArray info=page.optJSONArray("imageinfo");
        if(row==null||info==null||info.length()==0)return null;
        JSONObject x=info.getJSONObject(0),m=x.optJSONObject("extmetadata");
        if(m==null||x.optInt("thumbwidth")<1920||x.optInt("thumbheight")<1080)return null;
        String lic=field(m,"LicenseShortName"),artist=field(m,"Attribution");
        if(artist.isEmpty())artist=field(m,"Artist");
        if(!lic.matches("CC BY(-SA)? ([1-4]\\.0|2\\.5)|CC0|Public domain")||artist.isEmpty()||
           artist.length()>52||artist.contains("No machine-readable")||!imageUrl(x.optString("thumburl"),false))return null;
        return row.put("artist",artist).put("license",lic).put("terms",field(m,"LicenseUrl"))
            .put("file",x.optString("descriptionurl")).put("url",x.getString("thumburl"));
    }
    boolean save(JSONObject row)throws Exception{
        File dst=new File(dir,row.getLong("id")+".jpg"),tmp=new File(dir,"image.part");
        if(dst.exists())return false;
        try{
            Thread.sleep(1100);
            try(OutputStream out=new FileOutputStream(tmp)){fetch(row.getString("url"),out,MAX);}
            return publish(tmp,row);
        }finally{tmp.delete();}
    }
    boolean publish(File tmp,JSONObject row)throws Exception{
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
        BitmapFactory.decodeFile(tmp.getPath(),opts);
        if(!"image/jpeg".equals(opts.outMimeType)||opts.outWidth<1920||opts.outHeight<1080||
           opts.outWidth>2560||opts.outHeight>1920||tmp.length()>MAX||tmp.length()<4)return false;
        try(RandomAccessFile r=new RandomAccessFile(tmp,"r")){
            r.seek(tmp.length()-2);if(r.readUnsignedShort()!=0xffd9)return false;
        }
        byte[] meta=row.toString().getBytes(UTF_8);
        if(meta.length>=METADATA_MAX)return false;
        check();
        File dst=new File(dir,row.getLong("id")+".jpg");
        Files.write(note(dst).toPath(),meta);
        if(!tmp.renameTo(dst)){note(dst).delete();return false;}
        trim();return true;
    }
    List<String> categories()throws IOException{
        List<String> categories=new ArrayList<>();
        String path=english?"seasons/places-en.txt":"seasons/places.txt";
        try(BufferedReader r=new BufferedReader(new InputStreamReader(app.getAssets().open(path),UTF_8))){
            for(String line;(line=r.readLine())!=null;)if(line.indexOf('|')>0)categories.add(line);
        }
        return categories;
    }
    // Photos are optional. Count only space available now, without reclaiming other apps' caches.
    boolean hasRoomForPhoto(){
        if(!dir.isDirectory())return false;
        try{
            return new StatFs(dir.getPath()).getAvailableBytes()>=FREE_RESERVE+MAX+METADATA_MAX;
        }catch(IllegalArgumentException|SecurityException unavailable){
            return false;
        }
    }
    boolean refresh()throws Exception{
        dir.mkdirs();trim();
        if(!hasRoomForPhoto())return false;
        List<File> current=list();
        // Avoid replacing an entire warm album on the first language switch.
        int goal=current.isEmpty()?(list(other).isEmpty()?LIMIT:LIMIT/2):4,added=0;
        String host=english?EN:RU;
        String exclude=english?".*(list of|heritage sites|history of|disaster|tourism|group of).*":
                ".*(список|наследие|история |катастроф|объекты |туризм|группа ).*";
        List<String> categories=categories();
        Collections.shuffle(categories);
        Set<String> seen=new HashSet<>();
        for(File f:current)seen.add(read(f).optString("url"));
        for(int start=0;start<Math.min(categories.size(),goal==4?8:24);start+=4){
            Map<String,String> titles=new LinkedHashMap<>();
            for(String line:categories.subList(start,Math.min(start+4,categories.size()))){
                String[] pair=line.split("[|]",2);
                JSONArray items=api(host,"list=categorymembers&cmnamespace=0&cmlimit=250&cmtitle=",(english?"Category:":"Категория:")+pair[1]).getJSONArray("categorymembers");
                List<String> names=new ArrayList<>();
                for(int j=0;j<items.length();j++){
                    String name=items.getJSONObject(j).getString("title");
                    if(name.length()<52&&!name.toLowerCase(Locale.ROOT).matches(exclude))names.add(name);
                }
                Collections.shuffle(names);
                for(String name:names.subList(0,Math.min(5,names.size())))titles.put(name,pair[0]);
            }
            if(titles.isEmpty())continue;
            JSONArray pages=api(host,"prop=pageimages|extracts|info|coordinates&pilimit=20&piprop=original|name&explaintext=1&exintro=1&exlimit=20&colimit=50&titles=",String.join("|",titles.keySet())).getJSONArray("pages");
            Map<String,JSONObject> cards=articles(pages,titles,english);
            if(cards.isEmpty())continue;
            List<String> files=new ArrayList<>();
            for(String name:cards.keySet())files.add("File:"+name);
            JSONArray results=api(COM,"prop=imageinfo&iiprop=url|size|extmetadata&iiextmetadatafilter=Artist|LicenseShortName|LicenseUrl|Attribution&iiurlwidth=1920&titles=",String.join("|",files)).getJSONArray("pages");
            for(int j=0;j<results.length();j++){
                JSONObject row=photo(results.getJSONObject(j),cards);
                if(row==null||!seen.add(row.getString("url")))continue;
                if(!hasRoomForPhoto())return added>0;
                try{if(save(row)&&++added>=goal)return true;}
                catch(Throttle e){throw e;}
                catch(IOException e){check();}
            }
        }
        return added>0;
    }
}
