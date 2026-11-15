package com.c666249.lexi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/** Data-only owner of the default, saved and custom wordbooks.
 * Existing lexi_user.db words table remains untouched across upgrades.
 */
public final class WordbookRepository {
    public static final String ALL="all", CORE="core", SAVED="saved";
    public static final class Book {
        public final String key,name;
        public final int count;
        public final boolean builtIn;
        public Book(String key,String name,int count,boolean builtIn) {
            this.key=key;this.name=name;this.count=count;this.builtIn=builtIn;
        }
    }
    private final SQLiteDatabase user;
    private final SQLiteDatabase dictionary;
    private final List<String> core=new ArrayList<>();
    public WordbookRepository(Context ctx,SQLiteDatabase user,SQLiteDatabase dictionary) {
        this.user=user;this.dictionary=dictionary;
        user.execSQL("CREATE TABLE IF NOT EXISTS custom_books("+
                "id INTEGER PRIMARY KEY AUTOINCREMENT, "+
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, created INTEGER NOT NULL)");
        user.execSQL("CREATE TABLE IF NOT EXISTS custom_book_words("+
                "book_id INTEGER NOT NULL,word TEXT NOT NULL COLLATE NOCASE,"+
                "added INTEGER NOT NULL, PRIMARY KEY(book_id,word))");
        try(BufferedReader br=new BufferedReader(new InputStreamReader(
                ctx.getAssets().open("cet6_core_1400.txt"),StandardCharsets.UTF_8))){
            LinkedHashSet<String> unique=new LinkedHashSet<>();
            String word;
            while((word=br.readLine())!=null){
                word=word.trim().toLowerCase(Locale.ROOT);
                if(word.matches("[a-z][a-z'-]{0,54}"))unique.add(word);
            }
            core.addAll(unique);
        }catch(Exception ignored){}
    }
    public int coreCount(){return core.size();}
    private static String clean(String text){
        return text==null?"":text.trim().toLowerCase(Locale.ROOT);
    }
    private boolean custom(String key){return key!=null&&key.startsWith("custom:");}
    private String customId(String key){return key.substring("custom:".length());}
    public List<Book> books(){
        List<Book> out=new ArrayList<>();
        out.add(new Book(CORE,"六级核心精选",core.size(),true));
        out.add(new Book(SAVED,"我的生词本",countFlag("saved"),true));
        try(Cursor rows=user.rawQuery("SELECT b.id,b.name,COUNT(w.word) FROM custom_books b "+
                "LEFT JOIN custom_book_words w ON w.book_id=b.id "+
                "GROUP BY b.id,b.name ORDER BY b.created DESC,b.id DESC",null)){
            while(rows.moveToNext())out.add(new Book(
                    "custom:"+rows.getLong(0),rows.getString(1),rows.getInt(2),false));
        }
        return out;
    }
    public String displayName(String key){
        if(ALL.equals(key))return "全部";
        if(CORE.equals(key))return "六级核心精选";
        if(SAVED.equals(key))return "生词本";
        for(Book book:books())if(book.key.equals(key))return book.name;
        return "词书";
    }
    private int countFlag(String flag){
        try(Cursor c=user.rawQuery("SELECT COUNT(*) FROM words WHERE "+flag+"=1",null)){
            return c.moveToFirst()?c.getInt(0):0;
        }
    }
    public List<String> words(String key){
        LinkedHashSet<String> values=new LinkedHashSet<>();
        if(ALL.equals(key)||CORE.equals(key))values.addAll(core);
        if(ALL.equals(key)||SAVED.equals(key)){
            try(Cursor c=user.rawQuery("SELECT word FROM words WHERE saved=1 ORDER BY updated DESC",null)){
                while(c.moveToNext())values.add(clean(c.getString(0)));
            }
        }
        if(ALL.equals(key)){
            try(Cursor c=user.rawQuery("SELECT word FROM custom_book_words ORDER BY added DESC",null)){
                while(c.moveToNext())values.add(clean(c.getString(0)));
            }
        }else if(custom(key)){
            try(Cursor c=user.rawQuery("SELECT word FROM custom_book_words WHERE book_id=? ORDER BY added DESC",
                    new String[]{customId(key)})){
                while(c.moveToNext())values.add(clean(c.getString(0)));
            }
        }
        return new ArrayList<>(values);
    }
    public List<ReviewDeckView.Word> cards(String key){
        List<String> selected=words(key);
        HashMap<String,ReviewDeckView.Word> lookup=new HashMap<>();
        if(dictionary!=null){
            // Batch query prevents thousands of SQLite transactions on UI thread.
            for(int offset=0;offset<selected.size();offset+=180){
                List<String> part=selected.subList(offset,Math.min(offset+180,selected.size()));
                StringBuilder sql=new StringBuilder(
                        "SELECT word,translation,phonetic FROM dictionary WHERE word IN (");
                for(int i=0;i<part.size();i++){
                    if(i!=0)sql.append(',');
                    sql.append('?');
                }
                sql.append(')');
                try(Cursor c=dictionary.rawQuery(sql.toString(),part.toArray(new String[0]))){
                    while(c.moveToNext()){
                        String w=clean(c.getString(0));
                        lookup.put(w,new ReviewDeckView.Word(w,LexiTextFormat.decode(nullable(c.getString(1))),
                                nullable(c.getString(2))));
                    }
                }catch(Exception ignored){}
            }
        }
        if(!selected.isEmpty()){
            try(Cursor c=user.rawQuery("SELECT word,meaning,ipa FROM words WHERE saved=1",null)){
                while(c.moveToNext()){
                    String w=clean(c.getString(0));
                    if(!lookup.containsKey(w))lookup.put(w,new ReviewDeckView.Word(w,
                            LexiTextFormat.decode(nullable(c.getString(1))),nullable(c.getString(2))));
                }
            }
        }
        List<ReviewDeckView.Word> out=new ArrayList<>(selected.size());
        for(String value:selected){
            ReviewDeckView.Word w=lookup.get(value);
            out.add(w!=null?w:new ReviewDeckView.Word(value,"暂无中文释义",""));
        }
        return out;
    }
    private static String nullable(String s){return s==null?"":s;}
    public String createBook(String title){
        String name=title==null?"":title.trim();
        if(name.isEmpty()||name.length()>22)throw new IllegalArgumentException("词书名称需为1–22个字");
        ContentValues cv=new ContentValues();
        cv.put("name",name);cv.put("created",System.currentTimeMillis());
        long id=user.insertOrThrow("custom_books",null,cv);
        return "custom:"+id;
    }
    public int addWords(String key,String text){
        if(!custom(key))return 0;
        String id=customId(key);
        // Reject attempts to write into a nonexisting or deleted book.
        try(Cursor c=user.rawQuery("SELECT 1 FROM custom_books WHERE id=?",new String[]{id})){
            if(!c.moveToFirst())return 0;
        }
        int inserted=0;
        if(text==null)return 0;
        for(String raw:text.split("[,，;；\\n\\r\\t ]+")){
            String w=clean(raw);
            if(!w.matches("[a-z][a-z'-]{0,54}"))continue;
            ContentValues cv=new ContentValues();
            cv.put("book_id",Long.parseLong(id));cv.put("word",w);
            cv.put("added",System.currentTimeMillis()+inserted);
            if(user.insertWithOnConflict("custom_book_words",null,cv,
                    SQLiteDatabase.CONFLICT_IGNORE)!=-1)inserted++;
        }
        return inserted;
    }
    public boolean addWord(String key,String word){return addWords(key,word)>0;}
    public void removeWord(String key,String word){
        if(custom(key))user.delete("custom_book_words","book_id=? AND word=?",
                new String[]{customId(key),clean(word)});
    }
    public void deleteBook(String key){
        if(!custom(key))return;
        String id=customId(key);
        user.beginTransaction();
        try{
            user.delete("custom_book_words","book_id=?",new String[]{id});
            user.delete("custom_books","id=?",new String[]{id});
            user.setTransactionSuccessful();
        }finally{user.endTransaction();}
    }
    public boolean contains(String key,String word){
        String w=clean(word);
        if(CORE.equals(key))return core.contains(w);
        if(SAVED.equals(key)){
            try(Cursor c=user.rawQuery("SELECT 1 FROM words WHERE saved=1 AND word=?",
                    new String[]{w})){return c.moveToFirst();}
        }
        if(custom(key)){
            try(Cursor c=user.rawQuery(
                    "SELECT 1 FROM custom_book_words WHERE book_id=? AND word=?",
                    new String[]{customId(key),w})){return c.moveToFirst();}
        }
        return false;
    }
}
