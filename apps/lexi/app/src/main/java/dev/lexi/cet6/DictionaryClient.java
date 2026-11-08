package dev.lexi.cet6;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class DictionaryClient {
    static final class Entry {
        String word="", chinese="", phonetic="", english="", example="", synonyms="", antonyms="", tag="";
        boolean offline=false, online=false;
    }
    private final Context context;
    private SQLiteDatabase offlineDb;
    DictionaryClient(Context context){this.context=context.getApplicationContext();}
    synchronized Entry lookup(String term) {
        Entry e=new Entry();e.word=term.toLowerCase(Locale.ROOT).trim();
        try { openOffline();
            if(offlineDb != null) {
                String[] fields={e.word};
                try(Cursor c=offlineDb.rawQuery("SELECT translation,phonetic,definition,tag FROM entries WHERE word=? LIMIT 1",fields)) {
                    if(c.moveToFirst()) {
                        e.chinese=clean(c.getString(0));e.phonetic=clean(c.getString(1));e.english=clean(c.getString(2));e.tag=clean(c.getString(3));e.offline=true;
                    }
                }
            }
        } catch(Exception ignored) { /* leave online fallback available */ }
        fetchEnglish(e);
        return e;
    }
    private String clean(String s){return s==null?"":s.trim();}
    private void openOffline() throws Exception {
        if(offlineDb!=null&&offlineDb.isOpen()) return;
        File file=context.getDatabasePath("ecdict.db");
        if(!file.exists()) {
            file.getParentFile().mkdirs();
            File tmp=new File(file.getAbsolutePath()+".tmp");
            try(InputStream in=context.getAssets().open("ecdict.db");FileOutputStream out=new FileOutputStream(tmp)) {
                byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
                out.getFD().sync();
            }
            if(!tmp.renameTo(file))throw new IllegalStateException("Unable to install offline dictionary");
        }
        offlineDb=SQLiteDatabase.openDatabase(file.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);
    }
    private void fetchEnglish(Entry e) {
        if(!e.word.matches("[a-z][a-z' -]{0,70}"))return;
        HttpURLConnection conn=null;
        try {
            URL url=new URL("https://api.dictionaryapi.dev/api/v2/entries/en/"+Uri.encode(e.word));
            conn=(HttpURLConnection)url.openConnection();conn.setConnectTimeout(4500);conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept","application/json");
            if(conn.getResponseCode()!=200)return;
            byte[] bytes;
            try(InputStream in=conn.getInputStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()) {
                byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>300000)return;}bytes=out.toByteArray();
            }
            JSONArray entries=new JSONArray(new String(bytes,java.nio.charset.StandardCharsets.UTF_8));
            if(entries.length()==0)return;
            JSONObject item=entries.getJSONObject(0);
            if(e.phonetic.isEmpty())e.phonetic=item.optString("phonetic","");
            JSONArray phonetics=item.optJSONArray("phonetics");
            if(e.phonetic.isEmpty()&&phonetics!=null) for(int i=0;i<phonetics.length();i++) {
                String t=phonetics.optJSONObject(i).optString("text","");if(!t.isEmpty()){e.phonetic=t;break;}
            }
            List<String> meanings=new ArrayList<>(),syns=new ArrayList<>(),ants=new ArrayList<>();
            JSONArray groups=item.optJSONArray("meanings");
            if(groups!=null) for(int i=0;i<Math.min(groups.length(),6);i++){
                JSONObject group=groups.optJSONObject(i);if(group==null)continue;
                String pos=group.optString("partOfSpeech","");
                JSONArray defs=group.optJSONArray("definitions");
                if(defs!=null)for(int j=0;j<Math.min(defs.length(),2);j++){
                    JSONObject def=defs.optJSONObject(j);if(def==null)continue;
                    String text=def.optString("definition","");
                    if(!text.isEmpty()&&meanings.size()<5)meanings.add((pos.isEmpty()?"":pos+" · ")+text);
                    if(e.example.isEmpty())e.example=def.optString("example","");
                    addStrings(syns,def.optJSONArray("synonyms"));addStrings(ants,def.optJSONArray("antonyms"));
                }
                addStrings(syns,group.optJSONArray("synonyms"));addStrings(ants,group.optJSONArray("antonyms"));
            }
            if(!meanings.isEmpty())e.english=String.join("\n",meanings);
            e.synonyms=joinFew(syns);e.antonyms=joinFew(ants);e.online=true;
        } catch(Exception ignored) { /* free API is optional */ }
        finally {if(conn!=null)conn.disconnect();}
    }
    private void addStrings(List<String> into,JSONArray arr){if(arr==null)return;for(int i=0;i<arr.length()&&into.size()<20;i++){String s=arr.optString(i);if(!s.isEmpty()&&!into.contains(s))into.add(s);}}
    private String joinFew(List<String> arr){return String.join(" · ",arr.subList(0,Math.min(arr.size(),8)));}
    synchronized void close(){if(offlineDb!=null)offlineDb.close();}
}
