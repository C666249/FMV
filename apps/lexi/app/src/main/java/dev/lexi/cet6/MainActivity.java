package dev.lexi.cet6;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BG=0xffF5F6FA, INK=0xff182035, MUTED=0xff647188, PURPLE=0xff655AF6, SOFT=0xffEDEBFF, BORDER=0xffDDE3EE;
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private final Set<String> revealed=new HashSet<>();
    private final int[] scrollPositions=new int[3];
    private WordStore store;private DictionaryClient dictionary;private TextToSpeech tts;
    private LinearLayout root,content,tabLabels;private ScrollView scroller;private EditText search;
    private FrameLayout bottom;private View tabIndicator;private TextView floatToggle;
    private int selectedTab=0;private String requested="",lastClipboard="";private long suppressClipboardUntil=0;
    private DictionaryClient.Entry current;

    @Override protected void onCreate(Bundle state){super.onCreate(state);store=new WordStore(this);dictionary=new DictionaryClient(this);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS)tts.setLanguage(Locale.US);});
        makeUi();handleIncoming(getIntent());
    }
    private int d(float n){return Math.round(getResources().getDisplayMetrics().density*n);}
    private GradientDrawable bg(int color,float radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));return g;}
    private GradientDrawable bordered(int color,float radius,int stroke){GradientDrawable g=bg(color,radius);g.setStroke(d(1),stroke);return g;}
    private GradientDrawable gradient(float r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff827BFF,0xff655AF6,0xffA782FF});g.setCornerRadius(d(r));return g;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView text(String s,float sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:d(w),h<0?h:d(h));}
    private void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,lp(1,h));}
    private TextView action(String label,boolean solid){TextView b=text(label,14,solid?Color.WHITE:PURPLE,true);b.setGravity(Gravity.CENTER);b.setBackground(solid?gradient(17):bg(SOFT,17));b.setPadding(d(13),d(10),d(13),d(10));b.setMinimumHeight(d(46));return b;}
    private LinearLayout card(){LinearLayout l=vertical();l.setBackground(bordered(Color.WHITE,24,0xffEEF0F7));l.setPadding(d(19),d(18),d(19),d(18));l.setElevation(d(1));return l;}
    private void makeUi(){
        root=vertical();root.setBackgroundColor(BG);setContentView(root);
        root.setOnApplyWindowInsetsListener((v,insets)->{root.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
        LinearLayout header=vertical();header.setPadding(d(21),d(14),d(21),d(4));root.addView(header,lp(-1,-2));
        LinearLayout brand=horizontal();header.addView(brand,lp(-1,45));
        TextView logo=text("Lexi",29,INK,true);brand.addView(logo,new LinearLayout.LayoutParams(0,-1,1));
        TextView label=text("CET–6  /  我的词典",11,PURPLE,true);label.setGravity(Gravity.CENTER);label.setPadding(d(13),0,d(13),0);label.setBackground(bg(SOFT,50));brand.addView(label,lp(-2,30));
        gap(header,14);
        LinearLayout searchBox=horizontal();searchBox.setPadding(d(15),0,d(7),0);searchBox.setBackground(bordered(Color.WHITE,20,BORDER));header.addView(searchBox,lp(-1,56));
        TextView glass=text("⌕",27,PURPLE,false);searchBox.addView(glass,lp(29,52));
        search=new EditText(this);search.setSingleLine(true);search.setTextSize(16);search.setTextColor(INK);search.setHintTextColor(0xff9BA5BB);search.setHint("输入或粘贴英语单词");search.setBackgroundColor(Color.TRANSPARENT);
        search.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchBox.addView(search,new LinearLayout.LayoutParams(0,d(52),1));
        TextView submit=action("查词",true);searchBox.addView(submit,lp(64,42));submit.setOnClickListener(v->lookup(search.getText().toString()));
        search.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEARCH || event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER){lookup(search.getText().toString());return true;}return false;});
        gap(header,12);
        LinearLayout tools=horizontal();header.addView(tools,lp(-1,38));
        TextView hint=text("中文优先  ·  离线可查",12,MUTED,false);tools.addView(hint,new LinearLayout.LayoutParams(0,-1,1));
        floatToggle=text("◇  开启悬浮查词",12,PURPLE,true);floatToggle.setGravity(Gravity.CENTER);floatToggle.setBackground(bg(SOFT,12));floatToggle.setPadding(d(12),0,d(12),0);tools.addView(floatToggle,lp(-2,36));floatToggle.setOnClickListener(v->switchOverlay());
        scroller=new ScrollView(this);scroller.setFillViewport(true);scroller.setClipToPadding(false);scroller.setVerticalScrollBarEnabled(false);root.addView(scroller,new LinearLayout.LayoutParams(-1,0,1));
        content=vertical();content.setPadding(d(21),d(20),d(21),d(22));scroller.addView(content,new ScrollView.LayoutParams(-1,-2));
        buildTabBar();showPage(false);
    }
    private void buildTabBar(){
        bottom=new FrameLayout(this);LinearLayout.LayoutParams bp=lp(-1,75);bp.setMargins(d(18),d(8),d(18),d(15));root.addView(bottom,bp);
        bottom.setBackground(bordered(Color.WHITE,26,BORDER));bottom.setElevation(d(5));
        tabIndicator=new View(this);tabIndicator.setBackground(gradient(21));FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(0,d(55),Gravity.START|Gravity.CENTER_VERTICAL);ip.leftMargin=d(7);bottom.addView(tabIndicator,ip);
        tabLabels=horizontal();tabLabels.setPadding(d(7),0,d(7),0);bottom.addView(tabLabels,new FrameLayout.LayoutParams(-1,-1));
        String[] names={"查词","生词本","收藏"};String[] glyphs={"⌕","▤","☆"};
        for(int i=0;i<3;i++){final int tab=i;TextView b=text(glyphs[i]+"  "+names[i],14,i==0?Color.WHITE:MUTED,true);b.setGravity(Gravity.CENTER);b.setOnClickListener(v->switchTab(tab));tabLabels.addView(b,new LinearLayout.LayoutParams(0,-1,1));}
        bottom.post(()->{FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)tabIndicator.getLayoutParams();p.width=(bottom.getWidth()-d(14))/3;tabIndicator.setLayoutParams(p);moveIndicator(false);});
    }
    private void switchTab(int tab){if(tab==selectedTab)return;scrollPositions[selectedTab]=scroller.getScrollY();selectedTab=tab;
        moveIndicator(true);for(int i=0;i<3;i++){TextView v=(TextView)tabLabels.getChildAt(i);v.animate().alpha(i==tab?1:0.78f).setDuration(220).start();v.setTextColor(i==tab?Color.WHITE:MUTED);}
        showPage(true);
    }
    private void moveIndicator(boolean animate){if(tabIndicator==null)return;float x=(bottom.getWidth()-d(14))/3f*selectedTab;if(animate)tabIndicator.animate().translationX(x).setDuration(420).setInterpolator(new OvershootInterpolator(0.72f)).start();else tabIndicator.setTranslationX(x);}
    private void showPage(boolean animate){content.removeAllViews();if(selectedTab==0)showLookup();else showSaved(selectedTab==2);
        if(animate){content.setAlpha(0f);content.setTranslationY(d(13));content.animate().alpha(1).translationY(0).setDuration(330).setInterpolator(new DecelerateInterpolator()).start();}
        scroller.post(()->scroller.scrollTo(0,scrollPositions[selectedTab]));
    }
    private void section(LinearLayout parent,String title,String subtitle){TextView t=text(title,19,INK,true);parent.addView(t,lp(-1,-2));if(subtitle!=null&&!subtitle.isEmpty()){gap(parent,6);parent.addView(text(subtitle,12,MUTED,false),lp(-1,-2));}gap(parent,17);}
    private void showLookup(){
        if(current==null){
            section(content,"让生词，有处可去","专为模拟卷里的陌生单词准备");
            LinearLayout intro=card();intro.setBackground(gradient(27));content.addView(intro,lp(-1,-2));
            TextView a=text("一个单词，\n一次专注。",28,Color.WHITE,true);intro.addView(a,lp(-1,-2));gap(intro,14);
            intro.addView(text("查询 → 收藏 → 遮蔽复习",13,0xffF2EDFF,false));gap(content,24);
            section(content,"开始查词","复制模拟卷里的词，回到 Lexi 即可预填");
            TextView sample=action("试试：resilience",false);content.addView(sample,lp(-1,50));sample.setOnClickListener(v->{search.setText("resilience");lookup("resilience");});return;
        }
        DictionaryClient.Entry e=current;
        LinearLayout bar=horizontal();content.addView(bar,lp(-1,-2));TextView head=text(e.word,34,INK,true);bar.addView(head,new LinearLayout.LayoutParams(0,-2,1));
        TextView voice=action("▶ 发音",false);bar.addView(voice,lp(-2,43));voice.setOnClickListener(v->speak(e.word));
        gap(content,6);if(!e.phonetic.isEmpty()){TextView ph=text("/ "+e.phonetic.replace("/","")+" /",14,MUTED,false);content.addView(ph);gap(content,8);}
        if(e.tag.toLowerCase(Locale.ROOT).contains("cet6")){TextView badge=text("CET-6 核心",11,PURPLE,true);content.addView(badge);gap(content,8);}
        gap(content,16);LinearLayout chinese=card();content.addView(chinese,lp(-1,-2));chinese.addView(text("中文释义",13,PURPLE,true));gap(chinese,13);
        String meaning=e.chinese.isEmpty()?"暂无离线中文释义，试试其他词形或添加自定义笔记。":e.chinese;
        TextView cn=text(meaning,17,INK,true);cn.setLineSpacing(d(6),1f);chinese.addView(cn,lp(-1,-2));
        gap(content,15);LinearLayout controls=horizontal();content.addView(controls,lp(-1,50));WordStore.Saved s=store.get(e.word);
        boolean inBook=s!=null&&s.notebook,starred=s!=null&&s.favorite;
        TextView add=action(inBook?"✓ 已加入生词本":"＋ 加入生词本",true);controls.addView(add,new LinearLayout.LayoutParams(0,d(50),1));
        add.setOnClickListener(v->{WordStore.Saved old=store.get(e.word);boolean state=old!=null&&old.notebook;boolean fav=old!=null&&old.favorite;store.set(e.word,e.chinese,e.phonetic,!state,fav);v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);showPage(false);});
        View space=new View(this);controls.addView(space,lp(10,1));
        TextView fav=action(starred?"★ 已收藏":"☆ 收藏",false);controls.addView(fav,lp(118,50));
        fav.setOnClickListener(v->{WordStore.Saved old=store.get(e.word);boolean state=old!=null&&old.favorite;boolean book=old!=null&&old.notebook;store.set(e.word,e.chinese,e.phonetic,book,!state);v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);showPage(false);});
        if(!e.english.isEmpty()){gap(content,25);section(content,"英文释义",null);LinearLayout english=card();content.addView(english,lp(-1,-2));TextView en=text(e.english,14,INK,false);en.setLineSpacing(d(5),1.1f);english.addView(en);}
        if(!e.example.isEmpty()){gap(content,21);section(content,"例句",null);LinearLayout c=card();content.addView(c,lp(-1,-2));TextView ex=text(e.example,15,INK,false);ex.setLineSpacing(d(6),1.05f);c.addView(ex);}
        if(!e.synonyms.isEmpty()||!e.antonyms.isEmpty()){gap(content,22);section(content,"近义词 · 反义词",null);LinearLayout rel=card();content.addView(rel,lp(-1,-2));if(!e.synonyms.isEmpty()){rel.addView(text("近义词",12,PURPLE,true));gap(rel,8);rel.addView(text(e.synonyms,14,INK,false));}if(!e.antonyms.isEmpty()){gap(rel,15);rel.addView(text("反义词",12,PURPLE,true));gap(rel,8);rel.addView(text(e.antonyms,14,INK,false));}}
        gap(content,17);content.addView(text(e.offline?"中文词源：ECDICT · 本地词库":"中文释义暂不可用 · 可稍后重试",11,MUTED,false));
    }
    private void showSaved(boolean favorites){List<WordStore.Saved> data=store.list(favorites);
        section(content,favorites?"我的收藏":"我的生词本",favorites?"喜欢的词，随时回看":"遮蔽中文释义，轻触即可揭示");
        TextView count=text(data.size()+" 个单词",12,MUTED,false);content.addView(count);gap(content,14);
        if(data.isEmpty()){LinearLayout empty=card();content.addView(empty,lp(-1,-2));empty.addView(text("这里还没有单词",18,INK,true));gap(empty,8);empty.addView(text("去查词页面，加入一个就开始吧。",14,MUTED,false));return;}
        for(WordStore.Saved e:data){
            LinearLayout row=card();LinearLayout.LayoutParams rlp=lp(-1,-2);rlp.bottomMargin=d(12);content.addView(row,rlp);
            LinearLayout title=horizontal();row.addView(title,lp(-1,39));TextView word=text(e.word,21,INK,true);title.addView(word,new LinearLayout.LayoutParams(0,-1,1));word.setOnClickListener(v->{search.setText(e.word);lookup(e.word);});
            TextView star=text(e.favorite?"★":"☆",24,e.favorite?PURPLE:MUTED,false);star.setGravity(Gravity.CENTER);title.addView(star,lp(39,39));
            star.setOnClickListener(v->{store.set(e.word,e.meaning,e.phonetic,e.notebook,!e.favorite);showPage(false);});
            if(!e.phonetic.isEmpty()){row.addView(text(e.phonetic,12,MUTED,false));gap(row,12);}else gap(row,7);
            FrameLayout reveal=new FrameLayout(this);row.addView(reveal,lp(-1,-2));
            TextView meaning=text(e.meaning.isEmpty()?"暂无中文释义，点单词重新查词":e.meaning,15,INK,false);meaning.setPadding(d(12),d(13),d(12),d(13));meaning.setLineSpacing(d(4),1.05f);meaning.setBackground(bg(0xffF7F7FC,14));reveal.addView(meaning,new FrameLayout.LayoutParams(-1,-2));
            TextView mask=text("轻触揭晓中文释义    ◇",13,PURPLE,true);mask.setGravity(Gravity.CENTER);mask.setBackground(bg(SOFT,14));
            FrameLayout.LayoutParams m=new FrameLayout.LayoutParams(-1,-1);reveal.addView(mask,m);
            final boolean[] exposed={revealed.contains(e.word)};
            if(exposed[0])mask.setVisibility(View.GONE);
            Runnable toggle=()->{exposed[0]=!exposed[0];if(exposed[0]){
                revealed.add(e.word);mask.setPivotX(mask.getWidth());mask.animate().cancel();mask.animate().scaleX(0f).alpha(0f).setDuration(280).setInterpolator(new DecelerateInterpolator()).withEndAction(()->mask.setVisibility(View.GONE)).start();
            }else{revealed.remove(e.word);mask.animate().cancel();mask.setVisibility(View.VISIBLE);mask.setPivotX(mask.getWidth());mask.setScaleX(0f);mask.setAlpha(0f);mask.animate().scaleX(1f).alpha(1f).setDuration(280).setInterpolator(new DecelerateInterpolator()).start();}};
            mask.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);toggle.run();});
            meaning.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);toggle.run();});
        }
    }
    private void speak(String s){if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"lexi-word");}
    private void lookup(String raw){String word=raw.trim().toLowerCase(Locale.ROOT).replaceAll("^[^a-z]+|[^a-z]+$","");if(word.isEmpty()){search.setError("请输入英文单词");return;}
        search.setText(word);search.setSelection(search.length());requested=word;scrollPositions[0]=0;
        if(selectedTab!=0){selectedTab=0;moveIndicator(true);for(int i=0;i<3;i++)((TextView)tabLabels.getChildAt(i)).setTextColor(i==0?Color.WHITE:MUTED);}
        content.removeAllViews();section(content,"正在查找  "+word,"先查本地中文，再补充在线内容…");
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);search.clearFocus();
        executor.execute(()->{
            DictionaryClient.Entry entry=dictionary.lookup(word);
            store.history(word);
            runOnUiThread(()->{if(!word.equals(requested)||isFinishing())return;current=entry;showPage(true);});
            dictionary.enrichOnline(entry);
            runOnUiThread(()->{if(!word.equals(requested)||current!=entry||isFinishing()||selectedTab!=0)return;
                scrollPositions[0]=scroller.getScrollY();showPage(false);});
        });
    }
    private void handleIncoming(Intent intent){if(intent==null)return;String w=intent.getStringExtra("word");if(w==null&&Intent.ACTION_SEND.equals(intent.getAction()))w=intent.getStringExtra(Intent.EXTRA_TEXT);if(w!=null&&!w.isEmpty()){suppressClipboardUntil=android.os.SystemClock.elapsedRealtime()+1800;lookup(w);}}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);handleIncoming(intent);}
    @Override protected void onResume(){super.onResume();if(search!=null){search.postDelayed(()->{if(!isFinishing()&&!search.hasFocus()&&android.os.SystemClock.elapsedRealtime()>suppressClipboardUntil)prefillClipboard();},170);}}
    private void prefillClipboard(){String w=clipWord();if(w!=null&&!w.equals(lastClipboard)){lastClipboard=w;search.setText(w);search.setSelection(search.length());}}
    private String clipWord(){try{ClipboardManager cb=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb==null||!cb.hasPrimaryClip())return null;ClipData clip=cb.getPrimaryClip();if(clip==null||clip.getItemCount()==0)return null;CharSequence v=clip.getItemAt(0).coerceToText(this);String s=v==null?"":v.toString().trim();return s.matches("(?i)[a-z][a-z' -]{0,50}")?s:null;}catch(Exception ex){return null;}}
    private void switchOverlay(){if(!Settings.canDrawOverlays(this)){Intent intent=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()));startActivity(intent);return;}
        if(FloatingLookupService.running){stopService(new Intent(this,FloatingLookupService.class));floatToggle.setText("◇  开启悬浮查词");}
        else{Intent i=new Intent(this,FloatingLookupService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);floatToggle.setText("◆  关闭悬浮查词");}
    }
    @Override protected void onDestroy(){super.onDestroy();executor.shutdownNow();dictionary.close();if(tts!=null){tts.stop();tts.shutdown();}store.close();}
}
