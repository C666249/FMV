package com.c666249.lexi;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.animation.*;
import android.view.inputmethod.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
 int purple=0xff655af6, ink=0xff20263a, muted=0xff758099;
 LinearLayout root,body,bottom;
 EditText search;
 SQLiteDatabase userDb,lexDb;
 String current="",chinese="",phonetic="",extra="";
 int tab=0;
 TextToSpeech tts;
 int d(int x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
 GradientDrawable shape(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));return g;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
 void pad(View v,int a,int b){v.setPadding(d(a),d(b),d(a),d(b));}
 LinearLayout col(){LinearLayout x=new LinearLayout(this);x.setOrientation(1);return x;}
 void space(LinearLayout x,int height){x.addView(new View(this),new LinearLayout.LayoutParams(1,d(height)));}
 TextView btn(String s,boolean solid){TextView t=text(s,14,solid?-1:purple);t.setGravity(Gravity.CENTER);t.setBackground(shape(solid?purple:0xffeeecff,17));pad(t,13,10);return t;}
 void animate(View v){v.setAlpha(0);v.setTranslationY(d(12));v.animate().alpha(1).translationY(0).setInterpolator(new OvershootInterpolator(0.7f)).setDuration(350).start();}
 @Override public void onCreate(Bundle b){super.onCreate(b);
  getWindow().setStatusBarColor(0xfff6f7fc);getWindow().setNavigationBarColor(0xfff6f7fc);
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  userDb=openOrCreateDatabase("lexi_user.db",MODE_PRIVATE,null);
  userDb.execSQL("CREATE TABLE IF NOT EXISTS words(word TEXT PRIMARY KEY,meaning TEXT,ipa TEXT,saved INTEGER DEFAULT 0,favorite INTEGER DEFAULT 0,updated INTEGER)");
  try {File f=new File(getFilesDir(),"offline_v1.db");if(!f.exists()){InputStream in=getAssets().open("lexicon.db");FileOutputStream o=new FileOutputStream(f);byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)o.write(buf,0,n);o.close();in.close();}lexDb=SQLiteDatabase.openDatabase(f.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);}catch(Exception ignored){}
  tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS&&tts!=null)tts.setLanguage(Locale.US);});
  shell();String from=getIntent().getStringExtra("word");if(from!=null)lookup(from);
 }
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);String q=i.getStringExtra("word");if(q!=null)lookup(q);}
 void shell(){root=col();root.setBackgroundColor(0xfff6f7fc);root.setFitsSystemWindows(true);setContentView(root);
  LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);pad(heading,22,16);root.addView(heading);
  TextView logo=text("lexi.",30,ink);logo.setTypeface(null,1);heading.addView(logo,new LinearLayout.LayoutParams(0,d(58),1));
  TextView overlay=btn("悬浮查词 ↗",false);heading.addView(overlay);overlay.setOnClickListener(v->startOverlay());
  ScrollView sc=new ScrollView(this);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  body=col();pad(body,18,10);sc.addView(body);
  bottom=new LinearLayout(this);bottom.setBackground(shape(-1,23));pad(bottom,8,9);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,d(75));bp.setMargins(d(13),d(4),d(13),d(12));root.addView(bottom,bp);
  render();
 }
 void render(){body.removeAllViews();bottom.removeAllViews();
  String[] tabs={"查词","生词本","收藏"};
  for(int i=0;i<3;i++){final int page=i;TextView t=btn(tabs[i],false);t.setTextColor(i==tab?purple:muted);t.setBackground(shape(i==tab?0xffeeecff:-1,18));bottom.addView(t,new LinearLayout.LayoutParams(0,-1,1));
   t.setOnClickListener(v->{tab=page;render();});}
  if(tab!=0){list(tab==2);return;}
  TextView title=text("你的六级随身词典",24,ink);title.setTypeface(null,1);body.addView(title);space(body,6);
  body.addView(text("中文释义优先 · 本地保存 · 没有广告",13,muted));space(body,20);
  LinearLayout box=new LinearLayout(this);box.setGravity(Gravity.CENTER_VERTICAL);box.setBackground(shape(-1,20));pad(box,8,6);body.addView(box);
  search=new EditText(this);search.setSingleLine(true);search.setTextSize(18);search.setTextColor(ink);search.setHint("输入英文单词…");search.setBackgroundColor(0);
  box.addView(search,new LinearLayout.LayoutParams(0,d(54),1));
  TextView go=btn("查词",true);box.addView(go);go.setOnClickListener(v->lookup(search.getText().toString()));
  search.setOnEditorActionListener((v,action,event)->{lookup(search.getText().toString());return true;});space(body,22);
  if(current.isEmpty()){card("遇到生词，就把它留下。","查词后加入生词本，复习时点击紫色遮蔽条就能自测。");TextView tryit=btn("试试 resilient →",false);body.addView(tryit);tryit.setOnClickListener(v->lookup("resilient"));}
  else{search.setText(current);search.setSelection(search.length());drawResult();}
 }
 void card(String title,String content){LinearLayout c=col();c.setBackground(shape(-1,22));pad(c,18,16);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=d(12);body.addView(c,lp);
  TextView t=text(title,17,ink);t.setTypeface(null,1);c.addView(t);space(c,8);c.addView(text(content,15,muted));animate(c);}
 void lookup(String raw){String w=raw.toLowerCase(Locale.ROOT).trim();if(!w.matches("[a-z][a-z '\\-]{0,65}")){Toast.makeText(this,"请输入英文单词",Toast.LENGTH_SHORT).show();return;}
  current=w;chinese="";phonetic="";extra="";
  if(lexDb!=null)try(Cursor c=lexDb.rawQuery("SELECT translation,phonetic,definition FROM dictionary WHERE word=? LIMIT 1",new String[]{w})){
    if(c.moveToFirst()){chinese=c.getString(0);phonetic=c.getString(1);extra=c.getString(2);}
  }catch(Exception ignored){}
  if(chinese==null||chinese.isEmpty())chinese="暂无本地中文释义，可在线补充英文解释";
  tab=0;render();final String captured=w;
  new Thread(()->{String en="",ipa="";try{
    HttpURLConnection conn=(HttpURLConnection)new URL("https://api.dictionaryapi.dev/api/v2/entries/en/"+URLEncoder.encode(w,"UTF-8")).openConnection();
    conn.setConnectTimeout(7000);conn.setReadTimeout(7000);
    if(conn.getResponseCode()==200){ByteArrayOutputStream out=new ByteArrayOutputStream();InputStream in=conn.getInputStream();byte[] buf=new byte[4096];int n;
      while((n=in.read(buf))!=-1&&out.size()<100000)out.write(buf,0,n);in.close();
      JSONArray arr=new JSONArray(out.toString("UTF-8"));JSONObject obj=arr.getJSONObject(0);ipa=obj.optString("phonetic","");
      StringBuilder sb=new StringBuilder();JSONArray meanings=obj.optJSONArray("meanings");
      if(meanings!=null)for(int i=0;i<Math.min(3,meanings.length());i++){
        JSONObject m=meanings.getJSONObject(i);JSONArray defs=m.optJSONArray("definitions");if(defs!=null&&defs.length()>0){
          JSONObject definition=defs.getJSONObject(0);sb.append(m.optString("partOfSpeech","")).append(" · ").append(definition.optString("definition","")).append("\n");
          String example=definition.optString("example","");if(!example.isEmpty())sb.append("例句：").append(example).append("\n");
        }
      }en=sb.toString().trim();
    }conn.disconnect();
  }catch(Exception ignored){}
  final String f=en,p=ipa;runOnUiThread(()->{if(!captured.equals(current)||isFinishing())return;if(!f.isEmpty())extra=f;if(!p.isEmpty())phonetic=p;render();});
  },"LexiLookup").start();
 }
 void drawResult(){LinearLayout c=col();c.setBackground(shape(-1,26));pad(c,20,22);body.addView(c);
  TextView word=text(current,30,ink);word.setTypeface(null,1);c.addView(word);
  TextView ipa=text(phonetic==null?"":phonetic,15,purple);c.addView(ipa);space(c,16);
  TextView zh=text(chinese,19,ink);c.addView(zh);space(c,16);
  TextView speak=btn("▶  发音",false);c.addView(speak);
  speak.setOnClickListener(v->{if(tts!=null)tts.speak(current,TextToSpeech.QUEUE_FLUSH,null,"lexi");});
  space(c,12);
  LinearLayout actions=new LinearLayout(this);c.addView(actions);
  TextView save=btn(has(current,false)?"✓ 已加入":"+ 生词本",true);actions.addView(save,new LinearLayout.LayoutParams(0,d(48),1));save.setOnClickListener(v->toggle(false));
  TextView fav=btn(has(current,true)?"★ 已收藏":"☆ 收藏",false);actions.addView(fav,new LinearLayout.LayoutParams(0,d(48),1));fav.setOnClickListener(v->toggle(true));
  animate(c);if(extra!=null&&!extra.trim().isEmpty())card("英文释义 / 例句",extra);
 }
 boolean has(String w,boolean favorite){try(Cursor c=userDb.rawQuery("SELECT "+(favorite?"favorite":"saved")+" FROM words WHERE word=?",new String[]{w})){return c.moveToFirst()&&c.getInt(0)==1;}}
 void toggle(boolean fav){boolean value=!has(current,fav);boolean saved=has(current,false),favorite=has(current,true);
  if(fav)favorite=value;else saved=value;
  android.content.ContentValues cv=new android.content.ContentValues();cv.put("word",current);cv.put("meaning",chinese);cv.put("ipa",phonetic==null?"":phonetic);cv.put("saved",saved?1:0);cv.put("favorite",favorite?1:0);cv.put("updated",System.currentTimeMillis());
  userDb.insertWithOnConflict("words",null,cv,SQLiteDatabase.CONFLICT_REPLACE);render();}
 void list(boolean fav){body.addView(text(fav?"我的收藏":"生词复习",24,ink));space(body,8);
  body.addView(text(fav?"珍藏的词语":"点击遮蔽条揭示，再点一次隐藏",13,muted));space(body,18);
  int count=0;
  try(Cursor rows=userDb.rawQuery("SELECT word,meaning,ipa FROM words WHERE "+(fav?"favorite":"saved")+"=1 ORDER BY updated DESC",null)){
   while(rows.moveToNext()){count++;String w=rows.getString(0),meaning=rows.getString(1);
    LinearLayout tile=col();tile.setBackground(shape(-1,20));pad(tile,17,15);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=d(10);body.addView(tile,lp);
    TextView name=text(w+"     ›",21,ink);name.setTypeface(null,1);tile.addView(name);name.setOnClickListener(v->lookup(w));space(tile,11);
    TextView mask=text("点击揭示中文释义    ✦",14,purple);pad(mask,13,13);mask.setBackground(shape(0xffeeecff,15));tile.addView(mask);
    final boolean[] revealed={false};mask.setOnClickListener(v->{revealed[0]=!revealed[0];
      mask.animate().alpha(0.2f).setDuration(120).withEndAction(()->{
        mask.setText(revealed[0]?meaning:"点击揭示中文释义    ✦");mask.setTextColor(revealed[0]?ink:purple);
        mask.setBackground(shape(revealed[0]?0xfff8f8ff:0xffeeecff,15));mask.animate().alpha(1).setDuration(230).start();
      }).start();});animate(tile);
   }
  }
  if(count==0)card("还没有单词","回到查词页面查询一个单词，然后保存到这里。");
 }
 void startOverlay(){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){
    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}
    Intent service=new Intent(this,OverlayService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(service);else startService(service);
    Toast.makeText(this,"悬浮查词已开启",Toast.LENGTH_SHORT).show();
 }
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}if(lexDb!=null)lexDb.close();if(userDb!=null)userDb.close();super.onDestroy();}
}
