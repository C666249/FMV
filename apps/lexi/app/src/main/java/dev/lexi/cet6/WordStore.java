package dev.lexi.cet6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class WordStore extends SQLiteOpenHelper {
    public static final class Saved {
        public String word, meaning, phonetic;
        public boolean notebook, favorite;
    }
    public WordStore(Context c) { super(c, "lexi_user.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE saved(word TEXT PRIMARY KEY COLLATE NOCASE,meaning TEXT NOT NULL DEFAULT '',phonetic TEXT NOT NULL DEFAULT '',notebook INTEGER NOT NULL DEFAULT 0,favorite INTEGER NOT NULL DEFAULT 0,updated INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE history(word TEXT PRIMARY KEY COLLATE NOCASE,seen INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) { /* migrate, never drop user tables */ }
    public synchronized Saved get(String word) {
        try (Cursor c=getReadableDatabase().rawQuery("SELECT word,meaning,phonetic,notebook,favorite FROM saved WHERE word=?",new String[]{word.toLowerCase(Locale.ROOT)})) {
            if(c.moveToFirst()) return from(c);
        }
        return null;
    }
    private Saved from(Cursor c) { Saved s=new Saved();s.word=c.getString(0);s.meaning=c.getString(1);s.phonetic=c.getString(2);s.notebook=c.getInt(3)==1;s.favorite=c.getInt(4)==1;return s; }
    public synchronized void set(String word,String meaning,String phonetic,boolean notebook,boolean favorite) {
        SQLiteDatabase db=getWritableDatabase();
        if (!notebook && !favorite) {db.delete("saved","word=?",new String[]{word});return;}
        ContentValues v=new ContentValues();v.put("word",word.toLowerCase(Locale.ROOT));v.put("meaning",meaning==null?"":meaning);v.put("phonetic",phonetic==null?"":phonetic);v.put("notebook",notebook?1:0);v.put("favorite",favorite?1:0);v.put("updated",System.currentTimeMillis());
        db.insertWithOnConflict("saved",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }
    public synchronized List<Saved> list(boolean favorites) {
        List<Saved> list=new ArrayList<>(); String clause=favorites?"favorite=1":"notebook=1";
        try(Cursor c=getReadableDatabase().rawQuery("SELECT word,meaning,phonetic,notebook,favorite FROM saved WHERE "+clause+" ORDER BY updated DESC",null)) {while(c.moveToNext()) list.add(from(c));}
        return list;
    }
    public synchronized void history(String word) {
        ContentValues v=new ContentValues();v.put("word",word);v.put("seen",System.currentTimeMillis());getWritableDatabase().insertWithOnConflict("history",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }
}
