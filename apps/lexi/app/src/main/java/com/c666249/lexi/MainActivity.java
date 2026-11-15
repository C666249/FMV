package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Intent;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/** Lexi v1.1 native screen architecture.
 * FMV-NAV-LEDGER-TAB-001, FMV-DISCLOSURE-CASCADE-001,
 * Wenku8-inspired directional search sheet and card-flight motion.
 * Existing user SQLite tables and package identity are unchanged.
 */
public class MainActivity extends Activity {
    private static final int INK=0xff252824;
    private static final int MUTED=0xff7e827b;
    private static final int PURPLE=0xff2b6656;
    private static final int SOFT=0xffe2ebe4;
    private static final int PAPER=0xfffdfcf8;
    private static final int CANVAS=0xfff4f3ee;
    private FrameLayout stage;
    private LinearLayout shell, body;
    private ScrollView scroll;
    private ElasticTabBar nav;
    private TextView saveButton, favoriteButton;
    private View searchScrim;
    private LinearLayout searchSheet;
    private EditText searchEdit;
    private ValueAnimator drawerAnimator;
    private FrameLayout drawer;
    private LinearLayout drawerContent;
    private InkIcon drawerArrow;
    private final List<View> drawerRows=new ArrayList<>();
    private final HashMap<String,Boolean> revealed=new HashMap<>();
    private final int[] scrollMemory={0,0,0,0};
    private ReviewDeckView reviewDeck;
    private String lookupStatus="";
    private String baseWord="";
    private SQLiteDatabase userDb,lexDb;
    private TextToSpeech tts;
    private int tab=0;
    private int pageToken=0;
    private boolean drawerExpanded=false;
    private String word="", chinese="", ipa="", english="", examples="", synonyms="", antonyms="";
    private String backupEnglish="";
    private boolean searchOpen=false;
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private GradientDrawable rounded(int color,float radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private GradientDrawable bordered(int color,int outline,float radius){
        GradientDrawable d=rounded(color,radius);d.setStroke(dp(1),outline);return d;
    }
    private GradientDrawable gradient(int[] colors,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(dp(radius));return d;
    }
    private TextView label(String value,int size,int color,boolean bold){
        TextView v=new TextView(this);
        v.setText(value);v.setTextSize(size);v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setIncludeFontPadding(false);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int left,int top,int right,int bottom){
        v.setPadding(dp(left),dp(top),dp(right),dp(bottom));
    }
    private void gap(LinearLayout l,int height){
        View space=new View(this);l.addView(space,new LinearLayout.LayoutParams(1,dp(height)));
    }
    private TextView action(String text,boolean filled){
        TextView t=label(text,14,filled?Color.WHITE:PURPLE,true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(rounded(filled?PURPLE:SOFT,13));
        pad(t,13,10,13,10);t.setMinimumHeight(dp(45));t.setClickable(true);
        attachPress(t);return t;
    }

    private FrameLayout iconButton(int type,int tint){
        FrameLayout touch=new FrameLayout(this);
        touch.setBackground(rounded(SOFT,14));
        touch.setMinimumHeight(dp(46));touch.setMinimumWidth(dp(46));
        InkIcon shape=new InkIcon(this,type,tint);
        FrameLayout.LayoutParams centered=new FrameLayout.LayoutParams(dp(39),dp(39),Gravity.CENTER);
        touch.addView(shape,centered);
        attachPress(touch);
        return touch;
    }

    private void attachPress(View v){
        v.setOnTouchListener((view,e)->{
            switch(e.getActionMasked()){
                case android.view.MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(.972f).scaleY(.972f).setDuration(110).start();break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(240)
                            .setInterpolator(new OvershootInterpolator(.8f)).start();break;
            }
            return false;
        });
    }
    private void arrive(View v,int order){
        if(!ValueAnimator.areAnimatorsEnabled())return;
        v.setAlpha(0f);v.setTranslationY(dp(13));
        v.animate().alpha(1).translationY(0).setStartDelay(Math.min(180,order*38))
                .setDuration(360).setInterpolator(new PathInterpolator(.18f,.82f,.22f,1f)).start();
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(CANVAS);
        getWindow().setNavigationBarColor(CANVAS);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        userDb=openOrCreateDatabase("lexi_user.db",MODE_PRIVATE,null);
        userDb.execSQL("CREATE TABLE IF NOT EXISTS words(word TEXT PRIMARY KEY,meaning TEXT,ipa TEXT,saved INTEGER DEFAULT 0,favorite INTEGER DEFAULT 0,updated INTEGER)");
        try{
            File dbfile=new File(getFilesDir(),"offline_v2.db");
            if(!dbfile.exists()){
                try(InputStream in=getAssets().open("lexicon.db");
                    FileOutputStream out=new FileOutputStream(dbfile)){
                    byte[] block=new byte[32768];int n;
                    while((n=in.read(block))!=-1)out.write(block,0,n);
                }
            }
            lexDb=SQLiteDatabase.openDatabase(dbfile.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);
        }catch(Exception ignored){lexDb=null;}
        tts=new TextToSpeech(this,status->{
            if(status==TextToSpeech.SUCCESS&&tts!=null)tts.setLanguage(Locale.US);
        });
        createShell();
        String incoming=getIntent().getStringExtra("word");
        if(incoming!=null&&!incoming.trim().isEmpty())lookup(incoming);
    }
    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);setIntent(intent);
        String incoming=intent.getStringExtra("word");
        if(incoming!=null&&!incoming.trim().isEmpty())lookup(incoming);
    }
    private void createShell(){
        stage=new FrameLayout(this);stage.setBackgroundColor(CANVAS);
        stage.setFitsSystemWindows(true);setContentView(stage);
        shell=col();stage.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout header=row();pad(header,22,9,22,7);
        shell.addView(header,new LinearLayout.LayoutParams(-1,dp(64)));
        LinearLayout brand=col();
        brand.addView(label("lexi",26,INK,true));
        TextView sub=label("六级随身词典",11,MUTED,false);brand.addView(sub);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1f));
        FrameLayout overlay=iconButton(InkIcon.LAYERS,PURPLE);
        overlay.setContentDescription("开启悬浮查词");
        header.addView(overlay,new LinearLayout.LayoutParams(dp(46),dp(46)));
        overlay.setOnClickListener(v->enableOverlay());
        scroll=new ScrollView(this);
        scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        body=col();pad(body,20,0,20,19);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        nav=new ElasticTabBar(this,this::changeTab);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(70));
        np.setMargins(dp(18),dp(3),dp(18),dp(11));
        shell.addView(nav,np);
        renderPage();
    }
    private int count(boolean fav){
        try(Cursor c=userDb.rawQuery("SELECT COUNT(*) FROM words WHERE "+
                (fav?"favorite":"saved")+"=1",null)){
            return c.moveToFirst()?c.getInt(0):0;
        }catch(Exception ex){return 0;}
    }
    private void changeTab(int next){
        if(next==tab)return;
        scrollMemory[tab]=scroll.getScrollY();
        int old=tab;
        int token=++pageToken;
        body.animate().cancel();
        int dir=next>old?-1:1;
        if(!ValueAnimator.areAnimatorsEnabled()){
            tab=next;renderPage();scroll.post(()->scroll.scrollTo(0,scrollMemory[tab]));return;
        }
        body.animate().alpha(.18f).translationX(dp(19)*dir).setDuration(145)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(()->{
                    if(token!=pageToken)return;
                    tab=next;
                    body.setTranslationX(-dp(24)*dir);
                    renderPage();
                    body.setAlpha(.18f);
                    scroll.scrollTo(0,scrollMemory[tab]);
                    body.animate().alpha(1f).translationX(0f).setDuration(330)
                            .setInterpolator(new PathInterpolator(.16f,.86f,.24f,1f)).start();
                }).start();
    }
    private void renderPage(){
        if(reviewDeck!=null){reviewDeck.dispose();reviewDeck=null;}
        body.removeAllViews();
        saveButton=null;favoriteButton=null;drawer=null;drawerRows.clear();
        if(tab==0)home();
        else if(tab==2)reviewScreen();
        else collection(tab==3);
    }
    private void heading(String kicker,String title,String subtitle){
        gap(body,11);
        TextView code=label(kicker,10,PURPLE,true);code.setLetterSpacing(.10f);
        body.addView(code);gap(body,8);
        body.addView(label(title,25,INK,true));gap(body,5);
        body.addView(label(subtitle,13,MUTED,false));gap(body,20);
    }
    private void home(){
        heading("DICTIONARY  /  CET 6","查一个词，记住它。","中文释义优先，可离线查询");
        LinearLayout searchTile=row();
        searchTile.setBackground(bordered(Color.WHITE,0xffdedfd9,16));
        pad(searchTile,14,8,14,8);
        searchTile.addView(new InkIcon(this,InkIcon.SEARCH,PURPLE),
                new LinearLayout.LayoutParams(dp(38),dp(44)));
        TextView placeholder=label("搜索英文单词",16,MUTED,false);
        LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(0,dp(43),1f);
        pl.leftMargin=dp(8);searchTile.addView(placeholder,pl);
        body.addView(searchTile,new LinearLayout.LayoutParams(-1,dp(65)));
        attachPress(searchTile);searchTile.setOnClickListener(v->openSearch());
        gap(body,18);
        LinearLayout stats=row();body.addView(stats,new LinearLayout.LayoutParams(-1,dp(56)));
        stats.addView(statCell("生词",count(false),"词"),new LinearLayout.LayoutParams(0,-1,1));
        View divider=new View(this);divider.setBackgroundColor(0xffdcded7);
        stats.addView(divider,new LinearLayout.LayoutParams(dp(1),dp(38)));
        stats.addView(statCell("收藏",count(true),"词"),new LinearLayout.LayoutParams(0,-1,1));
        gap(body,18);
        View rule=new View(this);rule.setBackgroundColor(0xffdeded5);
        body.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
        gap(body,15);
        if(word==null||word.isEmpty()){
            body.addView(label("快速开始",17,INK,true));gap(body,10);
            LinearLayout chips=row();body.addView(chips);
            quickChip(chips,"resilient");quickChip(chips,"substantial");
            gap(body,20);
            TextView recent=label("已收录的生词",15,INK,true);body.addView(recent);
            gap(body,10);
            int shown=0;
            try(Cursor cursor=userDb.rawQuery("SELECT word,meaning,ipa FROM words WHERE saved=1 ORDER BY updated DESC LIMIT 4",null)){
                while(cursor.moveToNext()){
                    String saved=cursor.getString(0);
                    LinearLayout item=row();
                    pad(item,13,11,13,11);item.setBackground(rounded(0xfffdfcf8,12));
                    LinearLayout.LayoutParams li=new LinearLayout.LayoutParams(-1,dp(53));li.bottomMargin=dp(7);
                    body.addView(item,li);
                    item.addView(label(saved,16,INK,true),new LinearLayout.LayoutParams(0,-1,1));
                    item.addView(new InkIcon(this,InkIcon.SEARCH,PURPLE),
                            new LinearLayout.LayoutParams(dp(31),dp(31)));
                    item.setOnClickListener(v->lookup(saved));shown++;
                }
            }
            if(shown==0){
                TextView note=label("还没有收录的单词。查词后可直接加入生词本，再进入学习页抽卡复习。",14,MUTED,false);
                note.setLineSpacing(dp(5),1f);body.addView(note);
            }
        }else drawWordCard();
    }
    private LinearLayout statCell(String name,int n,String suffix){
        LinearLayout cell=col();
        TextView main=label(String.format(Locale.ROOT,"%d",n),26,INK,true);
        LinearLayout line=row();line.addView(main);gapHorizontal(line,9);
        line.addView(label(suffix,12,MUTED,false));cell.addView(line);
        cell.addView(label(name,12,MUTED,false));return cell;
    }
    private void gapHorizontal(LinearLayout line,int width){
        View v=new View(this);line.addView(v,new LinearLayout.LayoutParams(dp(width),1));
    }
    private void quickChip(LinearLayout row,String value){
        TextView chip=label(value,13,PURPLE,true);
        chip.setGravity(Gravity.CENTER);chip.setBackground(rounded(0xffebe7fc,16));
        pad(chip,12,8,12,8);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(40),1f);
        p.rightMargin=dp(8);
        row.addView(chip,p);
        attachPress(chip);chip.setOnClickListener(v->lookup(value));
    }
    private void drawWordCard(){
        TextView section=label("词条详情  /  ENTRY",11,PURPLE,true);
        section.setLetterSpacing(.08f);body.addView(section);gap(body,12);
        LinearLayout card=col();
        card.setBackground(bordered(PAPER,0xffdcddd5,18));
        pad(card,19,21,19,19);
        body.addView(card,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout title=row();card.addView(title);
        TextView name=label(word,30,INK,true);
        title.addView(name,new LinearLayout.LayoutParams(0,-2,1f));
        FrameLayout speaker=iconButton(InkIcon.SPEAKER,PURPLE);
        speaker.setContentDescription("朗读单词");
        title.addView(speaker,new LinearLayout.LayoutParams(dp(46),dp(46)));
        speaker.setOnClickListener(v->{
            if(tts!=null)tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,"lexi-tts");
        });
        gap(card,6);
        card.addView(label(ipa==null||ipa.isEmpty()?"发音请点击扬声器":ipa,14,MUTED,false));
        gap(card,15);
        View rule=new View(this);rule.setBackgroundColor(0xffd8d9d3);
        card.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
        gap(card,16);
        TextView cn=label(chinese,18,INK,false);
        cn.setLineSpacing(dp(5),1.05f);
        card.addView(cn);
        if(!lookupStatus.isEmpty()){
            gap(card,10);
            TextView status=label(lookupStatus,12,MUTED,false);card.addView(status);
        }
        gap(card,20);
        LinearLayout controls=row();card.addView(controls);
        saveButton=action(has(word,false)?"已加入生词本":"加入生词本",true);
        controls.addView(saveButton,new LinearLayout.LayoutParams(0,dp(47),1.45f));
        favoriteButton=action(has(word,true)?"已收藏":"收藏",false);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(0,dp(47),1);
        fp.leftMargin=dp(9);controls.addView(favoriteButton,fp);
        saveButton.setOnClickListener(v->toggle(false));
        favoriteButton.setOnClickListener(v->toggle(true));
        gap(card,17);
        View line=new View(this);line.setBackgroundColor(0xffe3e3de);
        card.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        LinearLayout disclosure=row();pad(disclosure,0,7,0,5);
        card.addView(disclosure,new LinearLayout.LayoutParams(-1,dp(55)));
        TextView dname=label("词义详解与例句",14,INK,true);
        disclosure.addView(dname,new LinearLayout.LayoutParams(0,-1,1));
        drawerArrow=new InkIcon(this,InkIcon.CHEVRON,PURPLE);
        disclosure.addView(drawerArrow,new LinearLayout.LayoutParams(dp(42),dp(42)));
        disclosure.setClickable(true);disclosure.setContentDescription("展开或收起词条详解");
        attachPress(disclosure);
        disclosure.setOnClickListener(v->setExpanded(!drawerExpanded,true));
        drawer=new FrameLayout(this);
        drawer.setClipChildren(true);drawer.setClipToPadding(true);
        card.addView(drawer,new LinearLayout.LayoutParams(-1,0));
        drawerContent=col();
        drawer.addView(drawerContent,new FrameLayout.LayoutParams(-1,-2));
        buildExtraRows();
        if(drawerExpanded){
            card.post(()->{
                if(drawer!=null){drawer.getLayoutParams().height=-2;drawer.requestLayout();drawerArrow.setRotation(180);}
            });
        }else drawerArrow.setRotation(0);
        arrive(card,1);
    }
    private void buildExtraRows(){
        if(drawerContent==null)return;
        drawerContent.removeAllViews();drawerRows.clear();
        String en=(english!=null&&!english.trim().isEmpty())?english:backupEnglish;
        extraRow("英文解释",en==null||en.isEmpty()?"暂无补充英文释义":en);
        if(examples!=null&&!examples.trim().isEmpty())extraRow("例句",examples);
        if(synonyms!=null&&!synonyms.trim().isEmpty())extraRow("近义词",synonyms);
        if(antonyms!=null&&!antonyms.trim().isEmpty())extraRow("反义词",antonyms);
    }
    private void extraRow(String title,String value){
        if(drawerContent==null)return;
        LinearLayout item=col();
        pad(item,6,11,6,9);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(3);drawerContent.addView(item,p);
        item.addView(label(title,12,PURPLE,true));gap(item,7);
        TextView valueView=label(value,14,INK,false);
        valueView.setLineSpacing(dp(4),1.03f);
        item.addView(valueView);
        View rule=new View(this);rule.setBackgroundColor(0xffe3e5dd);
        LinearLayout.LayoutParams ruleParams=new LinearLayout.LayoutParams(-1,dp(1));
        ruleParams.topMargin=dp(12);item.addView(rule,ruleParams);
        drawerRows.add(item);
    }
    /**
     * Measured drawer: animate actual height from the presentation height.
     * Reverse mid-flight cancels and retargets; rows stagger forward/backward.
     */
    private void setExpanded(boolean expand,boolean animate){
        if(drawer==null||drawerContent==null)return;
        if(drawerAnimator!=null){ValueAnimator previous=drawerAnimator;drawerAnimator=null;previous.cancel();}
        drawerExpanded=expand;
        int actual=drawer.getHeight();
        int available=drawer.getWidth();
        if(available<=0)available=getResources().getDisplayMetrics().widthPixels-dp(95);
        drawerContent.measure(View.MeasureSpec.makeMeasureSpec(available,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int target=expand?drawerContent.getMeasuredHeight():0;
        if(!animate||!ValueAnimator.areAnimatorsEnabled()){
            ViewGroup.LayoutParams lp=drawer.getLayoutParams();
            lp.height=expand?-2:0;drawer.setLayoutParams(lp);
            drawerArrow.setRotation(expand?180:0);
            for(View v:drawerRows){v.setAlpha(expand?1:0);v.setTranslationY(0);v.setScaleY(1);}
            return;
        }
        drawerArrow.animate().cancel();
        drawerArrow.animate().rotation(expand?180:0)
                .setDuration(420).setInterpolator(new OvershootInterpolator(.45f)).start();
        int count=drawerRows.size();
        long duration=expand?Math.min(535,350+24*Math.min(count,7)):
                Math.min(420,270+18*Math.min(count,7));
        ViewGroup.LayoutParams startParams=drawer.getLayoutParams();
        startParams.height=actual;drawer.setLayoutParams(startParams);
        ValueAnimator height=ValueAnimator.ofInt(actual,target);
        height.setDuration(duration);
        height.setInterpolator(expand?new PathInterpolator(.18f,.82f,.22f,1f):
                new PathInterpolator(.28f,.62f,.30f,1f));
        height.addUpdateListener(a->{
            if(drawer==null)return;
            ViewGroup.LayoutParams p=drawer.getLayoutParams();
            p.height=(int)a.getAnimatedValue();drawer.setLayoutParams(p);
        });
        drawerAnimator=height;
        height.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(drawerAnimator==height&&drawer!=null){
                    ViewGroup.LayoutParams p=drawer.getLayoutParams();
                    p.height=drawerExpanded?-2:0;
                    drawer.setLayoutParams(p);drawerAnimator=null;
                }
            }
        });
        height.start();
        int step=count<=1?0:(int)Math.min(expand?42f:32f,(expand?180f:120f)/(count-1f));
        for(int i=0;i<count;i++){
            View row=drawerRows.get(i);
            row.animate().cancel();
            int visualIndex=expand?i:count-1-i;
            if(expand&&row.getAlpha()==1f&&actual==0){row.setAlpha(0);row.setTranslationY(-dp(9));row.setScaleY(.82f);}
            row.animate().alpha(expand?1:0).translationY(expand?0:-dp(9))
                    .scaleY(expand?1:.84f)
                    .setStartDelay((expand?58:0)+visualIndex*step)
                    .setDuration(expand?245:175)
                    .setInterpolator(expand?new PathInterpolator(.18f,.86f,.25f,1f):
                            new PathInterpolator(.36f,0,.70f,.34f)).start();
        }
    }
    private void reviewScreen(){
        heading("STUDY  /  CARD DECK","卡片学习","把生词留在脑子里，而不是只留在列表里");
        List<ReviewDeckView.Word> cards=new ArrayList<>();
        try(Cursor rows=userDb.rawQuery(
                "SELECT word,meaning,ipa FROM words WHERE saved=1 ORDER BY updated DESC",null)){
            while(rows.moveToNext()){
                cards.add(new ReviewDeckView.Word(rows.getString(0),
                        rows.getString(1)==null?"":rows.getString(1),
                        rows.getString(2)==null?"":rows.getString(2)));
            }
        }
        if(cards.isEmpty()){
            LinearLayout empty=col();pad(empty,18,23,18,23);
            empty.setBackground(bordered(PAPER,0xffd6dbd5,18));
            body.addView(empty);
            empty.addView(label("卡组还是空的",19,INK,true));gap(empty,10);
            empty.addView(label("去生词本收录单词，卡组便会自动生成。",14,MUTED,false));
            gap(empty,17);
            TextView go=action("去查词",true);empty.addView(go);
            go.setOnClickListener(v->{nav.select(0,true);changeTab(0);});
            return;
        }
        int savedIndex=getPreferences(MODE_PRIVATE).getInt("lexi_review_index",0);
        reviewDeck=new ReviewDeckView(this,cards,savedIndex,idx->
                getPreferences(MODE_PRIVATE).edit().putInt("lexi_review_index",idx).apply());
        body.addView(reviewDeck,new LinearLayout.LayoutParams(-1,dp(445)));
        gap(body,8);
        LinearLayout buttons=row();body.addView(buttons);
        TextView prev=action("上一张",false);
        TextView next=action("下一张",true);
        LinearLayout.LayoutParams half1=new LinearLayout.LayoutParams(0,dp(49),1f);
        half1.rightMargin=dp(7);buttons.addView(prev,half1);
        LinearLayout.LayoutParams half2=new LinearLayout.LayoutParams(0,dp(49),1f);
        half2.leftMargin=dp(7);buttons.addView(next,half2);
        prev.setOnClickListener(v->{if(reviewDeck!=null)reviewDeck.step(-1);});
        next.setOnClickListener(v->{if(reviewDeck!=null)reviewDeck.step(1);});
        gap(body,15);
        TextView guide=label("任意方向都能拖动。向右、向上前进，向左、向下返回；斜向根据主要位移判断。边界不会循环跳转。",12,MUTED,false);
        guide.setLineSpacing(dp(4),1f);
        body.addView(guide);
    }

    private void collection(boolean favorite){
        heading("LIBRARY  /  "+(favorite?"FAVORITES":"WORDS"),
                favorite?"我的收藏":"生词本",
                favorite?"把最重要的词留在这里":"轻触遮蔽条，试着在揭开前想出释义");
        LinearLayout info=row();body.addView(info,new LinearLayout.LayoutParams(-1,dp(47)));
        TextView total=label(String.valueOf(count(favorite))+" 个词条",13,PURPLE,true);
        info.addView(total,new LinearLayout.LayoutParams(0,-1,1));
        if(!favorite){
            TextView reset=action("全部遮蔽",false);
            info.addView(reset,new LinearLayout.LayoutParams(-2,dp(43)));
            reset.setOnClickListener(v->{revealed.clear();renderPage();});
        }
        gap(body,9);
        int n=0;
        try(Cursor rows=userDb.rawQuery("SELECT word,meaning,ipa FROM words WHERE "+
                (favorite?"favorite":"saved")+"=1 ORDER BY updated DESC",null)){
            while(rows.moveToNext()){
                String item=rows.getString(0);
                cardRow(item,rows.getString(1)==null?"":rows.getString(1),
                        rows.getString(2)==null?"":rows.getString(2),n++);
            }
        }
        if(n==0){
            LinearLayout blank=col();
            blank.setBackground(bordered(PAPER,0xffd9ded7,15));
            pad(blank,20,21,20,21);body.addView(blank);
            blank.addView(label(favorite?"还没有收藏":"还没有生词",18,INK,true));
            gap(blank,9);
            blank.addView(label("查词后即可加入，全部保存在手机本地。",14,MUTED,false));
            gap(blank,17);
            TextView go=action("去查词",true);
            blank.addView(go);go.setOnClickListener(v->{nav.select(0,true);changeTab(0);});
        }
    }
    private void cardRow(String w,String meaning,String ph,int order){
        LinearLayout tile=col();
        tile.setBackground(bordered(PAPER,0xffe0e1db,15));
        pad(tile,16,13,16,14);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin=dp(9);body.addView(tile,lp);
        LinearLayout top=row();tile.addView(top);
        LinearLayout names=col();
        names.addView(label(w,19,INK,true));
        if(!ph.isEmpty()){gap(names,3);names.addView(label(ph,12,MUTED,false));}
        top.addView(names,new LinearLayout.LayoutParams(0,-2,1));
        TextView detail=action("详情",false);
        top.addView(detail,new LinearLayout.LayoutParams(dp(67),dp(43)));
        detail.setOnClickListener(v->flyToLookup(w,tile));
        gap(tile,8);
        FrameLayout panel=new FrameLayout(this);
        panel.setBackground(rounded(0xfff2f4ed,10));
        panel.setClipChildren(true);
        tile.addView(panel,new LinearLayout.LayoutParams(-1,-2));
        TextView answer=label(meaning,15,INK,false);
        answer.setLineSpacing(dp(4),1.05f);pad(answer,12,13,12,13);
        answer.setMinimumHeight(dp(50));
        panel.addView(answer,new FrameLayout.LayoutParams(-1,-2));
        TextView mask=label("轻触揭示释义",13,PURPLE,true);
        mask.setBackground(rounded(0xffdce8dd,10));
        pad(mask,12,13,12,13);
        panel.addView(mask,new FrameLayout.LayoutParams(-1,-1));
        boolean show=Boolean.TRUE.equals(revealed.get(w));
        if(show)mask.post(()->mask.setTranslationX(-panel.getWidth()-dp(8)));
        panel.setOnClickListener(v->{
            boolean next=!Boolean.TRUE.equals(revealed.get(w));
            revealed.put(w,next);
            mask.animate().cancel();
            if(!ValueAnimator.areAnimatorsEnabled())
                mask.setTranslationX(next?-panel.getWidth()-dp(8):0);
            else mask.animate().translationX(next?-panel.getWidth()-dp(8):0)
                    .setDuration(next?420:350)
                    .setInterpolator(new OvershootInterpolator(next?.50f:.2f)).start();
        });
        arrive(tile,Math.min(order,4));
    }

    /** A ghost word card physically glides toward the detail area, with bounded recoil. */
    private void flyToLookup(String w,View source){
        if(searchOpen){lookup(w);return;}
        int[] a=new int[2], b=new int[2];
        source.getLocationOnScreen(a);stage.getLocationOnScreen(b);
        float sx=a[0]-b[0],sy=a[1]-b[1];
        TextView ghost=label(w,21,INK,true);
        ghost.setGravity(Gravity.CENTER_VERTICAL);
        ghost.setBackground(bordered(Color.WHITE,0xffded8fa,22));
        ghost.setElevation(dp(16));pad(ghost,18,11,18,11);
        int width=Math.max(dp(190),source.getWidth());
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(width,dp(66));
        stage.addView(ghost,p);
        ghost.setX(sx);ghost.setY(sy);
        float targetX=dp(22),targetY=dp(190);
        final boolean[] committed={false};
        if(!ValueAnimator.areAnimatorsEnabled()){
            stage.removeView(ghost);lookup(w);return;
        }
        ValueAnimator flight=ValueAnimator.ofFloat(0,1);
        flight.setDuration(570);
        flight.addUpdateListener(animation->{
            float progress=(float)animation.getAnimatedValue();
            float ease=(float)(1-Math.pow(1-progress,3));
            ghost.setX(sx+(targetX-sx)*ease);
            ghost.setY(sy+(targetY-sy)*ease-(float)Math.sin(progress*Math.PI)*dp(24));
            ghost.setRotation((float)(-3.2*Math.sin(progress*Math.PI*2)*(1-progress)));
            ghost.setScaleX(1-.12f*ease);
            ghost.setScaleY(1-.10f*ease);
            ghost.setAlpha(progress<.68f?1f:Math.max(0,1-(progress-.68f)/.32f));
            if(progress>.57f&&!committed[0]){committed[0]=true;lookup(w);}
        });
        flight.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator animator){stage.removeView(ghost);if(!committed[0])lookup(w);}
        });
        flight.start();
    }
    private boolean has(String w,boolean fav){
        try(Cursor c=userDb.rawQuery("SELECT "+(fav?"favorite":"saved")+
                " FROM words WHERE word=?",new String[]{w})){
            return c.moveToFirst()&&c.getInt(0)==1;
        }catch(Exception e){return false;}
    }
    private void toggle(boolean fav){
        if(word.isEmpty())return;
        boolean saved=has(word,false),favorite=has(word,true);
        if(fav)favorite=!favorite;else saved=!saved;
        ContentValues cv=new ContentValues();
        cv.put("word",word);cv.put("meaning",chinese);cv.put("ipa",ipa==null?"":ipa);
        cv.put("saved",saved?1:0);cv.put("favorite",favorite?1:0);
        cv.put("updated",System.currentTimeMillis());
        userDb.insertWithOnConflict("words",null,cv,SQLiteDatabase.CONFLICT_REPLACE);
        if(saveButton!=null)saveButton.setText(saved?"已加入生词本":"加入生词本");
        if(favoriteButton!=null)favoriteButton.setText(favorite?"已收藏":"收藏");
        View v=fav?favoriteButton:saveButton;
        if(v!=null){v.setScaleX(.93f);v.setScaleY(.93f);
            v.animate().scaleX(1).scaleY(1).setDuration(310)
                    .setInterpolator(new OvershootInterpolator(2f)).start();}
    }
    private boolean offlineExact(String query){
        if(lexDb==null)return false;
        try(Cursor result=lexDb.rawQuery(
                "SELECT translation,phonetic,definition FROM dictionary WHERE word=? LIMIT 1",
                new String[]{query})){
            if(!result.moveToFirst())return false;
            chinese=result.getString(0);
            ipa=result.getString(1);
            backupEnglish=result.getString(2);
            return chinese!=null&&!chinese.trim().isEmpty();
        }catch(Exception ignored){return false;}
    }
    private void lookup(String raw){
        String q=raw.trim().toLowerCase(Locale.ROOT)
                .replace('’','\'').replaceAll("^[^a-z]+|[^a-z]+$","");
        if(!q.matches("[a-z][a-z '\\-]{0,65}")){
            android.widget.Toast.makeText(this,"请输入有效的英文单词",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        closeSearch();
        if(drawerAnimator!=null){ValueAnimator previous=drawerAnimator;drawerAnimator=null;previous.cancel();}
        word=q;chinese="";ipa="";backupEnglish="";english="";
        examples="";synonyms="";antonyms="";lookupStatus="";
        baseWord="";drawerExpanded=false;
        boolean matched=offlineExact(q);
        if(!matched&&lexDb!=null){
            String base="";
            try(Cursor cursor=lexDb.rawQuery("SELECT base FROM forms WHERE form=? LIMIT 1",
                    new String[]{q})){
                if(cursor.moveToFirst())base=cursor.getString(0);
            }catch(Exception ignored){}
            if(base.isEmpty()){
                List<String> probes=new ArrayList<>();
                if(q.endsWith("ies")&&q.length()>4)probes.add(q.substring(0,q.length()-3)+"y");
                if(q.endsWith("ing")&&q.length()>5){
                    probes.add(q.substring(0,q.length()-3));
                    probes.add(q.substring(0,q.length()-3)+"e");
                }
                if(q.endsWith("ed")&&q.length()>4){
                    probes.add(q.substring(0,q.length()-2));probes.add(q.substring(0,q.length()-1));
                }
                if(q.endsWith("es")&&q.length()>4)probes.add(q.substring(0,q.length()-2));
                if(q.endsWith("s")&&q.length()>3)probes.add(q.substring(0,q.length()-1));
                for(String probe:probes){
                    if(offlineExact(probe)){base=probe;matched=true;break;}
                }
            }
            if(!base.isEmpty()&&(!matched||!baseWord.equals(base))){
                matched=offlineExact(base);
                if(matched)baseWord=base;
            }
        }
        if(matched){
            lookupStatus=baseWord.isEmpty()?"中文词义来自离线词库":"已按原形 "+baseWord+" 找到离线释义";
        }else{
            chinese="这条词汇尚未收录在离线中文词库中。";
            lookupStatus="联网尝试补充英文释义；也可以检查拼写。";
        }
        tab=0;nav.select(0,true);scrollMemory[0]=0;
        renderPage();scroll.post(()->scroll.scrollTo(0,0));
        final String searched=q;
        new Thread(()->{
            String en="",ex="",syn="",ant="",ph="",networkError="";
            try{
                HttpURLConnection connection=(HttpURLConnection)new URL(
                        "https://api.dictionaryapi.dev/api/v2/entries/en/"+URLEncoder.encode(searched,"UTF-8")
                ).openConnection();
                connection.setConnectTimeout(5500);connection.setReadTimeout(6500);
                connection.setRequestProperty("Accept","application/json");
                connection.setRequestProperty("User-Agent","Lexi-CET6/1.2");
                int http=connection.getResponseCode();
                if(http==200){
                    ByteArrayOutputStream output=new ByteArrayOutputStream();
                    try(InputStream in=connection.getInputStream()){
                        byte[] block=new byte[4096];int n;
                        while((n=in.read(block))!=-1&&output.size()<180000)
                            output.write(block,0,n);
                    }
                    JSONArray entries=new JSONArray(output.toString("UTF-8"));
                    JSONObject item=entries.getJSONObject(0);
                    ph=item.optString("phonetic","");
                    if(ph.isEmpty()){
                        JSONArray ipaItems=item.optJSONArray("phonetics");
                        if(ipaItems!=null)for(int k=0;k<ipaItems.length();k++){
                            String candidate=ipaItems.getJSONObject(k).optString("text","");
                            if(!candidate.isEmpty()){ph=candidate;break;}
                        }
                    }
                    JSONArray meanings=item.optJSONArray("meanings");
                    StringBuilder desc=new StringBuilder(),examplesSb=new StringBuilder(),
                            synSb=new StringBuilder(),antSb=new StringBuilder();
                    if(meanings!=null){
                        for(int i=0;i<Math.min(meanings.length(),4);i++){
                            JSONObject part=meanings.getJSONObject(i);
                            String kind=part.optString("partOfSpeech","");
                            JSONArray definitions=part.optJSONArray("definitions");
                            if(definitions!=null){
                                for(int j=0;j<Math.min(definitions.length(),2);j++){
                                    JSONObject d=definitions.getJSONObject(j);
                                    String definition=d.optString("definition","");
                                    if(!definition.isEmpty()){
                                        if(desc.length()>0)desc.append("\n");
                                        desc.append(kind).append(" · ").append(definition);
                                    }
                                    String sentence=d.optString("example","");
                                    if(!sentence.isEmpty()&&examplesSb.length()<700){
                                        if(examplesSb.length()>0)examplesSb.append("\n\n");
                                        examplesSb.append(sentence);
                                    }
                                    appendUnique(synSb,d.optJSONArray("synonyms"));
                                    appendUnique(antSb,d.optJSONArray("antonyms"));
                                }
                            }
                            appendUnique(synSb,part.optJSONArray("synonyms"));
                            appendUnique(antSb,part.optJSONArray("antonyms"));
                        }
                    }
                    en=desc.toString();ex=examplesSb.toString();
                    syn=synSb.toString();ant=antSb.toString();
                }else networkError=http==404?"在线词典暂无该词":"在线补充暂不可用（HTTP "+http+"）";
                connection.disconnect();
            }catch(Exception exception){
                networkError="在线补充连接失败，离线中文词义仍可正常使用";
            }
            String resultEn=en,resultEx=ex,resultSyn=syn,resultAnt=ant,resultPh=ph;
            String error=networkError;
            runOnUiThread(()->{
                if(isFinishing()||!searched.equals(word))return;
                if(!resultEn.isEmpty())english=resultEn;
                if(!resultEx.isEmpty())examples=resultEx;
                if(!resultSyn.isEmpty())synonyms=resultSyn;
                if(!resultAnt.isEmpty())antonyms=resultAnt;
                if(!resultPh.isEmpty())ipa=resultPh;
                if(!error.isEmpty())lookupStatus=error;
                if(!error.isEmpty()&&chinese.startsWith("这条词汇"))lookupStatus=error+"，请核对拼写";
                if(tab==0){
                    int y=scroll.getScrollY();renderPage();
                    scroll.post(()->scroll.scrollTo(0,y));
                }
            });
        },"LexiFreeDictionary").start();
    }
    private static void appendUnique(StringBuilder sb,JSONArray arr){
        if(arr==null)return;
        for(int i=0;i<Math.min(arr.length(),4)&&sb.length()<125;i++){
            String value=arr.optString(i,"");
            if(!value.isEmpty()&&sb.indexOf(value)<0){
                if(sb.length()>0)sb.append(" · ");
                sb.append(value);
            }
        }
    }
    private void openSearch(){
        if(searchOpen)return;
        searchOpen=true;
        searchScrim=new View(this);
        searchScrim.setBackgroundColor(0x88282c27);
        searchScrim.setAlpha(0);
        stage.addView(searchScrim,new FrameLayout.LayoutParams(-1,-1));
        searchScrim.setOnClickListener(v->closeSearch());
        searchSheet=col();
        searchSheet.setBackground(gradient(new int[]{0xfffbfaf5,0xffeeefe9},17));
        searchSheet.setElevation(dp(16));
        pad(searchSheet,21,22,21,21);
        FrameLayout.LayoutParams panelParams=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP);
        stage.addView(searchSheet,panelParams);
        LinearLayout top=row();searchSheet.addView(top);
        TextView title=label("查找一个单词",20,INK,true);
        top.addView(title,new LinearLayout.LayoutParams(0,dp(45),1f));
        TextView cancel=action("取消",false);top.addView(cancel);
        cancel.setOnClickListener(v->closeSearch());
        gap(searchSheet,12);
        LinearLayout bar=row();
        bar.setBackground(bordered(Color.WHITE,0xffdedfd8,13));
        pad(bar,13,5,9,5);
        searchSheet.addView(bar);
        bar.addView(new InkIcon(this,InkIcon.SEARCH,PURPLE),new LinearLayout.LayoutParams(dp(38),dp(43)));
        searchEdit=new EditText(this);searchEdit.setSingleLine(true);
        searchEdit.setTextSize(18);searchEdit.setTextColor(INK);
        searchEdit.setHintTextColor(0xff9a99b2);searchEdit.setHint("单词 / 短语");
        searchEdit.setBackgroundColor(Color.TRANSPARENT);
        searchEdit.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,dp(55),1f);ip.leftMargin=dp(9);
        bar.addView(searchEdit,ip);
        TextView submit=action("查询",true);bar.addView(submit);
        submit.setOnClickListener(v->lookup(searchEdit.getText().toString()));
        searchEdit.setOnEditorActionListener((v,id,event)->{
            lookup(searchEdit.getText().toString());return true;
        });
        gap(searchSheet,12);
        searchSheet.addView(label("中文释义优先 · 支持离线查询",12,MUTED,false));
        if(word!=null&&!word.isEmpty())searchEdit.setText(word);
        if(ValueAnimator.areAnimatorsEnabled()){
            float distance=stage.getWidth()>0?stage.getWidth():getResources().getDisplayMetrics().widthPixels;
            searchSheet.setTranslationX(distance);
            searchScrim.animate().alpha(1).setDuration(290).start();
            searchSheet.animate().translationX(0).setDuration(440)
                    .setInterpolator(new OvershootInterpolator(.45f)).start();
        }
        searchEdit.requestFocus();
        searchEdit.postDelayed(()->{
            if(!searchOpen||searchEdit==null)return;
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.showSoftInput(searchEdit,InputMethodManager.SHOW_IMPLICIT);
        },310);
    }
    private void closeSearch(){
        if(!searchOpen||searchSheet==null)return;
        searchOpen=false;
        if(searchEdit!=null){
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.hideSoftInputFromWindow(searchEdit.getWindowToken(),0);
        }
        LinearLayout sheet=searchSheet;View scrim=searchScrim;
        searchSheet=null;searchScrim=null;searchEdit=null;
        if(!ValueAnimator.areAnimatorsEnabled()){
            stage.removeView(sheet);stage.removeView(scrim);return;
        }
        scrim.animate().alpha(0).setDuration(240).start();
        sheet.animate().translationX(Math.max(stage.getWidth(),dp(390)))
                .setDuration(330).setInterpolator(new DecelerateInterpolator())
                .withEndAction(()->{
                    if(sheet.getParent()==stage)stage.removeView(sheet);
                    if(scrim.getParent()==stage)stage.removeView(scrim);
                }).start();
    }
    private void enableOverlay(){
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:"+getPackageName())));
            return;
        }
        Intent service=new Intent(this,OverlayService.class);
        if(Build.VERSION.SDK_INT>=26)startForegroundService(service);
        else startService(service);
        android.widget.Toast.makeText(this,"悬浮查词已开启",android.widget.Toast.LENGTH_SHORT).show();
    }
    @Override public void onBackPressed(){
        if(searchOpen){closeSearch();return;}
        if(tab!=0){nav.select(0,true);changeTab(0);return;}
        super.onBackPressed();
    }
    @Override protected void onDestroy(){
        if(tts!=null){tts.stop();tts.shutdown();}
        if(lexDb!=null)lexDb.close();
        if(userDb!=null)userDb.close();
        super.onDestroy();
    }
}
