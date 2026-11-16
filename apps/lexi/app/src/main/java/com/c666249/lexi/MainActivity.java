package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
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
import android.speech.tts.UtteranceProgressListener;
import android.view.HapticFeedbackConstants;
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
import android.widget.ImageView;
import android.text.InputType;
import android.text.TextUtils;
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
public class MainActivity extends androidx.activity.ComponentActivity {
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
    private FrameLayout saveButton, favoriteButton, bookActionButton;
    private View searchScrim;
    private LinearLayout searchSheet;
    private EditText searchEdit;
    private ValueAnimator drawerAnimator;
    private FrameLayout drawer;
    private YieldJellyTagBar dictionaryTabs;
    private FrameLayout tabContentViewport;
    private LinearLayout shownTabContent;
    private ValueAnimator tagContentAnimator;
    private int dictionaryTabIndex=0;
    private LinearLayout drawerContent;
    private InkIcon drawerArrow;
    private final List<View> drawerRows=new ArrayList<>();
    private final HashMap<String,Boolean> revealed=new HashMap<>();
    private final int[] scrollMemory={0,0,0,0};
    private ReviewDeckView reviewDeck;
    private WordbookRepository bookRepository;
    private String openedBook=null;
    private String learningScope=WordbookRepository.CORE;
    private int bookPageSize=40;
    private String lookupStatus="";
    private String baseWord="";
    private SQLiteDatabase userDb,lexDb;
    private TextToSpeech tts;
    private PronunciationWaveView pronunciationWave;
    private int pronunciationSerial=0;
    private int tab=0;
    private int pageToken=0;
    private boolean drawerExpanded=false;
    private String word="", chinese="", ipa="", english="", examples="", examplesZh="", synonyms="", antonyms="";
    private String wiktionaryDefinitions="",collinsDefinition="",collinsStatus="",exampleSource="";
    private final List<LexiDictionarySources.Example> tatoebaEntries=new ArrayList<>();
    private String backupEnglish="";
    private boolean searchOpen=false;
    private FrameLayout historyShell;
    private LinearLayout historyContent;
    private final List<View> historyRows=new ArrayList<>();
    private boolean historyExpanded=false;
    private ValueAnimator historyAnimator;
    private int historyTransitionId=0;
    private TextView entryWordView;
    private boolean wordMorphActive=false;
    private ValueAnimator wordMorphAnimator;
    private View wordMorphGhost;
    private View wordMorphSource;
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

    /** Real Android VectorDrawables (SVG-like path data), never icon characters. */
    private FrameLayout semanticIcon(int drawable,String description,boolean selected){
        FrameLayout tile=new FrameLayout(this);
        tile.setBackground(bordered(selected?0xffe0ece1:0xfff5f6f1,
                selected?0xffb8d4c2:0xffe1e7dd,15));
        tile.setMinimumHeight(dp(50));tile.setMinimumWidth(dp(50));
        ImageView icon=new ImageView(this);
        icon.setImageResource(drawable);
        icon.setColorFilter(PURPLE);
        FrameLayout.LayoutParams center=new FrameLayout.LayoutParams(dp(28),dp(28),Gravity.CENTER);
        tile.addView(icon,center);
        tile.setClickable(true);
        tile.setContentDescription(description);
        tile.setTooltipText(description);
        tile.setFocusable(true);
        attachPress(tile);
        return tile;
    }
    private void semanticState(FrameLayout tile,boolean selected,String description){
        if(tile==null)return;
        tile.setBackground(bordered(selected?0xffdae9db:0xfff5f6f1,
                selected?0xffa4c9af:0xffe1e7dd,15));
        tile.setContentDescription(description);
        tile.setTooltipText(description);
        tile.setActivated(selected);
    }

    private FrameLayout miniSemanticIcon(int iconRes,String description,boolean active){
        FrameLayout tile=new FrameLayout(this);
        tile.setBackground(bordered(active?0xffdcebe0:0xffeff3ed,
                active?0xffadcbb3:0xffe0e7dc,12));
        ImageView icon=new ImageView(this);
        icon.setImageResource(iconRes);icon.setColorFilter(PURPLE);
        tile.addView(icon,new FrameLayout.LayoutParams(dp(23),dp(23),Gravity.CENTER));
        tile.setContentDescription(description);
        tile.setTooltipText(description);
        tile.setFocusable(true);tile.setClickable(true);
        attachPress(tile);
        return tile;
    }
    private void iconFeedback(View view){
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        view.animate().cancel();
        view.animate().scaleX(.85f).scaleY(.90f).setDuration(105)
                .setInterpolator(new PathInterpolator(.22f,.54f,.35f,1f))
                .withEndAction(()->view.animate().scaleX(1.0f).scaleY(1.0f)
                    .setDuration(260)
                    .setInterpolator(new OvershootInterpolator(.45f)).start()).start();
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
        userDb.execSQL("CREATE TABLE IF NOT EXISTS search_history(term TEXT PRIMARY KEY COLLATE NOCASE, visited INTEGER NOT NULL)");
        userDb.execSQL("CREATE TABLE IF NOT EXISTS lexi_sentence_zh(sentence TEXT PRIMARY KEY, translation TEXT NOT NULL)");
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
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
            @Override public void onStart(String id){
                runOnUiThread(()->{
                    if(id.equals("lexi_voice_"+pronunciationSerial)&&pronunciationWave!=null)
                        pronunciationWave.setSpeaking(true);
                });
            }
            @Override public void onDone(String id){
                runOnUiThread(()->{
                    if(id.equals("lexi_voice_"+pronunciationSerial)&&pronunciationWave!=null)
                        pronunciationWave.setSpeaking(false);
                });
            }
            @Override public void onError(String id){onDone(id);}
        });
        bookRepository=new WordbookRepository(this,userDb,lexDb);
        learningScope=getPreferences(MODE_PRIVATE).getString("lexi_learning_scope",WordbookRepository.CORE);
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
        brand.addView(label("lexi",25,INK,true));
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1f));
        // Floating lookup launcher intentionally hidden. It remains available
        // in future settings without occupying valuable header space.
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
        if(tagContentAnimator!=null){
            ValueAnimator stopped=tagContentAnimator;tagContentAnimator=null;stopped.cancel();
        }
        dictionaryTabs=null;tabContentViewport=null;shownTabContent=null;
        body.removeAllViews();
        saveButton=null;favoriteButton=null;bookActionButton=null;drawer=null;drawerRows.clear();
        entryWordView=null;
        if(pronunciationWave!=null){pronunciationWave.setSpeaking(false);pronunciationWave=null;}
        if(tab==0)home();
        else if(tab==1)wordbooksScreen();
        else if(tab==2)reviewScreen();
        else collection(true);
    }
    private void heading(String kicker,String title,String subtitle){
        gap(body,7);
        body.addView(label(title,23,INK,true));
        gap(body,15);
    }
    private void home(){
        // App name in the persistent header is the only home heading.
        gap(body,7);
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
            body.addView(label("最近查询",15,INK,true));gap(body,10);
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
                TextView note=label("暂无生词",13,MUTED,false);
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
        gap(body,9);
        // One editorial surface: a well-defined hierarchy, not an endless stack
        // of identical framed text boxes.
        LinearLayout card=col();
        card.setBackground(bordered(0xfffefdfa,0xffd9ded7,22));
        pad(card,19,18,19,18);
        card.setElevation(dp(2));
        body.addView(card,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout identity=col();
        card.addView(identity,new LinearLayout.LayoutParams(-1,-2));
        TextView name=label(word,word.length()>16?24:word.length()>12?28:34,INK,true);
        entryWordView=name;
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setAutoSizeTextTypeUniformWithConfiguration(18,34,1,
                android.util.TypedValue.COMPLEX_UNIT_SP);
        if(wordMorphActive)name.setAlpha(0f);
        LinearLayout titleRow=row();
        identity.addView(titleRow,new LinearLayout.LayoutParams(-1,dp(51)));
        titleRow.addView(name,new LinearLayout.LayoutParams(0,-1,1f));
        if(bookRepository!=null&&bookRepository.contains(WordbookRepository.CORE,word)){
            TextView marker=label("CET 6",10,PURPLE,true);
            marker.setGravity(Gravity.CENTER);
            marker.setBackground(rounded(0xffe6eee7,8));
            titleRow.addView(marker,new LinearLayout.LayoutParams(dp(48),dp(25)));
        }
        FrameLayout sourceAction=new FrameLayout(this);
        sourceAction.setContentDescription("词典授权与设置");
        sourceAction.setTooltipText("词典设置");
        sourceAction.setClickable(true);
        sourceAction.setFocusable(true);
        InkIcon info=new InkIcon(this,InkIcon.INFO,PURPLE);
        sourceAction.addView(info,new FrameLayout.LayoutParams(dp(29),dp(29),Gravity.CENTER));
        LinearLayout.LayoutParams infoParams=new LinearLayout.LayoutParams(dp(36),dp(36));
        infoParams.leftMargin=dp(6);
        titleRow.addView(sourceAction,infoParams);
        sourceAction.setOnClickListener(v->showCollinsConfig());
        gap(identity,2);
        LinearLayout controlRow=row();
        identity.addView(controlRow,new LinearLayout.LayoutParams(-1,dp(44)));
        LinearLayout phoneticHit=row();
        phoneticHit.setGravity(Gravity.CENTER_VERTICAL);
        phoneticHit.setClickable(true);
        phoneticHit.setFocusable(true);
        phoneticHit.setContentDescription("点击音标朗读 "+word);
        phoneticHit.setTooltipText("点击发音");
        TextView pronunciation=label(ipa==null?"":ipa,14,MUTED,false);
        pronunciation.setSingleLine(true);
        pronunciation.setEllipsize(TextUtils.TruncateAt.END);
        phoneticHit.addView(pronunciation,new LinearLayout.LayoutParams(-2,-1));
        pronunciationWave=new PronunciationWaveView(this);
        LinearLayout.LayoutParams waveParams=new LinearLayout.LayoutParams(dp(25),dp(29));
        waveParams.leftMargin=dp(2);
        phoneticHit.addView(pronunciationWave,waveParams);
        controlRow.addView(phoneticHit,new LinearLayout.LayoutParams(0,dp(44),1f));
        phoneticHit.setOnClickListener(v->{
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if(tts==null)return;
            pronunciationWave.setSpeaking(true);
            String utterance="lexi_voice_"+(++pronunciationSerial);
            int result=tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,utterance);
            if(result==TextToSpeech.ERROR)pronunciationWave.setSpeaking(false);
        });
        // The 3 small original SVG paths now live in the former speaker area.
        saveButton=miniSemanticIcon(R.drawable.lexi_ic_bookmark,
                has(word,false)?"已加入生词本，点击移除":"加入生词本",has(word,false));
        bookActionButton=miniSemanticIcon(R.drawable.lexi_ic_books,
                "收录到自建词书",false);
        favoriteButton=miniSemanticIcon(R.drawable.lexi_ic_star,
                has(word,true)?"已收藏，点击取消":"收藏单词",has(word,true));
        FrameLayout[] controls={saveButton,bookActionButton,favoriteButton};
        for(int i=0;i<controls.length;i++){
            LinearLayout.LayoutParams item=new LinearLayout.LayoutParams(dp(39),dp(39));
            if(i>0)item.leftMargin=dp(5);
            controlRow.addView(controls[i],item);
        }
        saveButton.setOnClickListener(v->{iconFeedback(v);toggle(false);});
        bookActionButton.setOnClickListener(v->{iconFeedback(v);showSaveToBook(word);});
        favoriteButton.setOnClickListener(v->{iconFeedback(v);toggle(true);});

        gap(card,14);
        View separator=new View(this);separator.setBackgroundColor(0xffe4e9e2);
        card.addView(separator,new LinearLayout.LayoutParams(-1,dp(1)));
        gap(card,11);
        dictionaryTabs=new YieldJellyTagBar(this,dictionaryTabIndex,this::switchDictionaryTab);
        dictionaryTabs.setBackground(rounded(0xfff1f4ef,17));
        card.addView(dictionaryTabs,new LinearLayout.LayoutParams(-1,dp(49)));
        gap(card,12);
        tabContentViewport=new FrameLayout(this);
        tabContentViewport.setClipChildren(true);tabContentViewport.setClipToPadding(false);
        card.addView(tabContentViewport,new LinearLayout.LayoutParams(-1,-2));
        shownTabContent=createDictionaryTabContent(dictionaryTabIndex);
        tabContentViewport.addView(shownTabContent,new FrameLayout.LayoutParams(-1,-2));
        gap(card,5);
        arrive(card,1);
    }
    /** FMV-TAG-YIELD-JELLY-001: each tab has its own real content, never
     * a recoloured header above the same unchanging list. */
    private LinearLayout createDictionaryTabContent(int index){
        LinearLayout content=col();
        content.setBackground(rounded(0xfff7f9f5,14));
        content.setPadding(dp(13),dp(14),dp(13),dp(16));
        drawerContent=content;
        drawerRows.clear();
        if(index==0){
            insertMeaningRows(content);
            // Only show actionable lookup failures; never clutter with
            // "comes from offline dictionary" implementation commentary.
            if(chinese.trim().isEmpty()&&!lookupStatus.isEmpty()){
                gap(content,10);
                content.addView(label(lookupStatus,12,MUTED,false));
            }
        }else if(index==1){
            String free=(english!=null&&!english.trim().isEmpty())?english:backupEnglish;
            String definitions=!collinsDefinition.isEmpty()?collinsDefinition:
                    LexiEnglishSenses.mainSource(wiktionaryDefinitions,free,backupEnglish);
            if(definitions!=null&&!definitions.trim().isEmpty()){
                addDefinitionSection(definitions);
                if(!collinsDefinition.isEmpty())
                    sourceLink("Collins","https://www.collinsdictionary.com/",
                            "© Collins · licensed online dictionary");
                else if(!wiktionaryDefinitions.isEmpty())
                    sourceLink("Wiktionary","https://en.wiktionary.org/wiki/"+
                            android.net.Uri.encode(word),
                            "Wiktionary · CC BY-SA / GFDL");
            }else content.addView(label("暂无英文释义",14,MUTED,false));
        }else if(index==2){
            if(examples!=null&&!examples.trim().isEmpty())addExamplesSection();
            else content.addView(label("暂无双语例句",14,MUTED,false));
        }else{
            boolean any=false;
            if(synonyms!=null&&!synonyms.trim().isEmpty()){
                extraRow("近义词",synonyms);any=true;
            }
            if(antonyms!=null&&!antonyms.trim().isEmpty()){
                extraRow("反义词",antonyms);any=true;
            }
            if(!any)content.addView(label("暂无相关词汇",14,MUTED,false));
        }
        return content;
    }
    /** Switch content 75ms behind the yielding tabs. The old page floats
     * upward and fades while the next grows into the same physical viewport.
     * Height follows actual measured content; no abrupt wrap-content jump. */
    private void switchDictionaryTab(int selected){
        dictionaryTabIndex=selected;
        if(tabContentViewport==null||shownTabContent==null)return;
        if(tagContentAnimator!=null){
            ValueAnimator old=tagContentAnimator;tagContentAnimator=null;old.cancel();
            // Settle previous active view before constructing a new one.
            tabContentViewport.removeAllViews();
            shownTabContent.setAlpha(1f);shownTabContent.setTranslationY(0f);
            tabContentViewport.addView(shownTabContent,new FrameLayout.LayoutParams(-1,-2));
        }
        LinearLayout outgoing=shownTabContent;
        LinearLayout incoming=createDictionaryTabContent(selected);
        shownTabContent=incoming;
        FrameLayout stage=tabContentViewport;
        stage.addView(incoming,new FrameLayout.LayoutParams(-1,-2));
        if(!ValueAnimator.areAnimatorsEnabled()||stage.getWidth()<=0){
            stage.removeView(outgoing);
            incoming.setAlpha(1f);incoming.setTranslationY(0);
            ViewGroup.LayoutParams lp=stage.getLayoutParams();lp.height=-2;
            stage.setLayoutParams(lp);
            return;
        }
        int width=stage.getWidth();
        incoming.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int oldHeight=Math.max(dp(48),stage.getHeight());
        int newHeight=Math.max(dp(48),incoming.getMeasuredHeight());
        incoming.setAlpha(0f);
        incoming.setTranslationY(dp(11));
        ViewGroup.LayoutParams begin=stage.getLayoutParams();
        begin.height=oldHeight;stage.setLayoutParams(begin);
        ValueAnimator height=ValueAnimator.ofInt(oldHeight,newHeight);
        tagContentAnimator=height;
        height.setStartDelay(70);
        height.setDuration(310);
        height.setInterpolator(new PathInterpolator(.19f,.78f,.24f,1f));
        height.addUpdateListener(a->{
            if(tagContentAnimator!=height)return;
            ViewGroup.LayoutParams p=stage.getLayoutParams();
            p.height=(int)a.getAnimatedValue();stage.setLayoutParams(p);
        });
        outgoing.animate().cancel();incoming.animate().cancel();
        outgoing.animate().alpha(0).translationY(-dp(9))
                .setStartDelay(75).setDuration(195)
                .setInterpolator(new PathInterpolator(.2f,.7f,.3f,1f)).start();
        incoming.animate().alpha(1).translationY(0)
                .setStartDelay(130).setDuration(250)
                .setInterpolator(new PathInterpolator(.18f,.78f,.26f,1f)).start();
        height.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(tagContentAnimator!=height)return;
                tagContentAnimator=null;
                stage.removeView(outgoing);
                ViewGroup.LayoutParams p=stage.getLayoutParams();
                p.height=-2;stage.setLayoutParams(p);
                incoming.setAlpha(1);incoming.setTranslationY(0);
            }
        });
        height.start();
    }

    private void insertMeaningRows(LinearLayout target){
        List<LexiTextFormat.Sense> senses=LexiTextFormat.senses(chinese);
        if(senses.isEmpty())senses.add(new LexiTextFormat.Sense("","暂无中文释义"));
        int drawn=0;
        for(LexiTextFormat.Sense sense:senses){
            if(drawn>=14)break;
            LinearLayout line=row();
            line.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams lineParams=new LinearLayout.LayoutParams(-1,-2);
            if(drawn>0)lineParams.topMargin=dp(12);
            target.addView(line,lineParams);
            if(!sense.part.isEmpty()){
                TextView part=label(sense.part,12,PURPLE,true);
                part.setGravity(Gravity.CENTER);
                part.setBackground(rounded(0xffe7f0e8,9));
                line.addView(part,new LinearLayout.LayoutParams(dp(47),dp(30)));
            }else{
                View stripe=new View(this);
                stripe.setBackground(rounded(0xffa5c9b1,3));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(3),dp(26));
                lp.topMargin=dp(3);line.addView(stripe,lp);
            }
            TextView meaning=label(sense.meaning,16,INK,false);
            meaning.setGravity(Gravity.TOP);
            meaning.setLineSpacing(dp(5),1.04f);
            LinearLayout.LayoutParams bodyParams=new LinearLayout.LayoutParams(0,-2,1);
            bodyParams.leftMargin=dp(11);
            line.addView(meaning,bodyParams);
            drawn++;
        }
    }
    private void buildExtraRows(){
        if(drawerContent==null)return;
        drawerContent.removeAllViews();drawerRows.clear();
        // Show ONE primary English dictionary at a time. Previous versions
        // appended Wiktionary after Free Dictionary, doubling identical senses.
        String free=(english!=null&&!english.trim().isEmpty())?english:backupEnglish;
        String definitions=!collinsDefinition.isEmpty()?collinsDefinition:
                LexiEnglishSenses.mainSource(wiktionaryDefinitions,free,backupEnglish);
        if(definitions!=null&&!definitions.trim().isEmpty()){
            addDefinitionSection(definitions);
            if(!collinsDefinition.isEmpty())
                sourceLink("Collins","https://www.collinsdictionary.com/",
                        "© Collins · licensed online dictionary");
            else if(!wiktionaryDefinitions.isEmpty())
                sourceLink("Wiktionary","https://en.wiktionary.org/wiki/"+
                        android.net.Uri.encode(word),
                        "Wiktionary · CC BY-SA / GFDL");
        }else extraRow("英文释义","暂无相关义项");
        if(examples!=null&&!examples.trim().isEmpty())addExamplesSection();
        if(synonyms!=null&&!synonyms.trim().isEmpty())extraRow("近义词",synonyms);
        if(antonyms!=null&&!antonyms.trim().isEmpty())extraRow("反义词",antonyms);
        // API status and credentials belong to the small source settings
        // icon, not inside the word's learning content.
    }
    private LinearLayout drawerSection(String heading){
        LinearLayout section=col();
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(14);drawerContent.addView(section,lp);
        if(!heading.isEmpty()){
            TextView headingView=label(heading,12,PURPLE,true);
            headingView.setLetterSpacing(.08f);
            section.addView(headingView);
            gap(section,10);
        }
        drawerRows.add(section);
        return section;
    }
    private void addDefinitionSection(String content){
        List<LexiEnglishSenses.Sense> meanings=LexiEnglishSenses.parse(content,12);
        if(meanings.isEmpty())return;
        LinearLayout section=drawerSection("");
        // One continuous editorial column: POS appears once per group;
        // meanings get distinct numbered lines instead of raw Markdown blobs.
        int visible=Math.min(3,meanings.size());
        String lastPart=renderEnglishSenseRows(section,meanings,0,visible,"");
        if(meanings.size()>visible){
            LinearLayout extra=col();
            extra.setClipChildren(true);extra.setClipToPadding(true);
            section.addView(extra,new LinearLayout.LayoutParams(-1,0));
            renderEnglishSenseRows(extra,meanings,visible,meanings.size(),lastPart);
            int remaining=meanings.size()-visible;
            LinearLayout reveal=row();
            reveal.setGravity(Gravity.CENTER_VERTICAL|Gravity.RIGHT);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(43));
            rp.topMargin=dp(7);section.addView(reveal,rp);
            TextView toggle=label("更多义项  "+remaining,12,PURPLE,true);
            toggle.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            reveal.addView(toggle);
            InkIcon arrow=new InkIcon(this,InkIcon.CHEVRON,PURPLE);
            reveal.addView(arrow,new LinearLayout.LayoutParams(dp(30),dp(30)));
            reveal.setClickable(true);reveal.setFocusable(true);
            reveal.setContentDescription("展开剩余"+remaining+"个英文义项");
            attachPress(reveal);
            final boolean[] showing={false};
            final ValueAnimator[] active={null};
            reveal.setOnClickListener(v->{
                if(active[0]!=null)active[0].cancel();
                int begin=extra.getHeight();
                int width=extra.getWidth()>0?extra.getWidth():
                        Math.max(100,section.getWidth());
                extra.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
                int all=extra.getMeasuredHeight();
                boolean open=!showing[0];showing[0]=open;
                toggle.setText(open?"收起义项":"更多义项  "+remaining);
                reveal.setContentDescription(open?"收起其余英文义项":"展开剩余"+remaining+"个英文义项");
                arrow.animate().rotation(open?180:0).setDuration(310)
                        .setInterpolator(new PathInterpolator(.23f,.8f,.25f,1f)).start();
                if(!ValueAnimator.areAnimatorsEnabled()){
                    extra.getLayoutParams().height=open?-2:0;
                    extra.requestLayout();return;
                }
                ValueAnimator animator=ValueAnimator.ofInt(begin,open?all:0);
                active[0]=animator;animator.setDuration(open?400:310);
                animator.setInterpolator(new PathInterpolator(.2f,.75f,.25f,1f));
                animator.addUpdateListener(vv->{
                    ViewGroup.LayoutParams params=extra.getLayoutParams();
                    params.height=(int)vv.getAnimatedValue();extra.setLayoutParams(params);
                });
                animator.addListener(new AnimatorListenerAdapter(){
                    @Override public void onAnimationEnd(Animator ignored){
                        if(active[0]!=animator)return;
                        ViewGroup.LayoutParams p=extra.getLayoutParams();
                        p.height=showing[0]?-2:0;extra.setLayoutParams(p);
                        active[0]=null;
                    }
                });
                animator.start();
            });
        }
    }
    private String renderEnglishSenseRows(LinearLayout parent,
            List<LexiEnglishSenses.Sense> meanings,int first,int end,String previousPart){
        String part=previousPart;
        for(int i=first;i<end;i++){
            LexiEnglishSenses.Sense sense=meanings.get(i);
            if(!sense.part.isEmpty()&&!sense.part.equalsIgnoreCase(part)){
                LinearLayout partRow=row();
                LinearLayout.LayoutParams partP=new LinearLayout.LayoutParams(-1,dp(30));
                if(i!=0)partP.topMargin=dp(9);
                parent.addView(partRow,partP);
                TextView tag=label(sense.part,11,PURPLE,true);
                tag.setGravity(Gravity.CENTER);
                tag.setBackground(rounded(0xffe5eee5,8));
                partRow.addView(tag,new LinearLayout.LayoutParams(dp(48),dp(27)));
                part= sense.part;
            }
            LinearLayout senseRow=row();
            senseRow.setGravity(Gravity.TOP|Gravity.LEFT);
            LinearLayout.LayoutParams rowP=new LinearLayout.LayoutParams(-1,-2);
            rowP.topMargin=dp(7);parent.addView(senseRow,rowP);
            TextView number=label(String.format(Locale.ROOT,"%02d",i+1),11,0xff8ca899,true);
            number.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
            senseRow.addView(number,new LinearLayout.LayoutParams(dp(34),dp(27)));
            LinearLayout definition=col();
            LinearLayout.LayoutParams definitionP=new LinearLayout.LayoutParams(0,-2,1);
            definitionP.leftMargin=dp(4);senseRow.addView(definition,definitionP);
            definition.addView(LexiMarkdown.create(this,
                    LexiTextFormat.markdown(sense.text),INK),
                    new LinearLayout.LayoutParams(-1,-2));
            if(i<end-1){
                View divider=new View(this);
                divider.setBackgroundColor(0xffe5e9e2);
                LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(-1,dp(1));
                line.topMargin=dp(9);
                parent.addView(divider,line);
            }
        }
        return part;
    }
    private void addExamplesSection(){
        LinearLayout section=drawerSection("");
        String[] originals=examples.split("\\n\\n",-1);
        String[] translations=examplesZh==null?new String[0]:examplesZh.split("\\n\\n",-1);
        int shown=0;
        for(int i=0;i<originals.length&&shown<5;i++){
            String englishSentence=LexiTextFormat.decode(originals[i]).trim();
            if(englishSentence.isEmpty())continue;
            LinearLayout entry=row();
            entry.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
            if(shown>0)params.topMargin=dp(13);
            section.addView(entry,params);
            TextView number=label(String.format(Locale.ROOT,"%02d",shown+1),11,PURPLE,true);
            LinearLayout.LayoutParams num=new LinearLayout.LayoutParams(dp(31),dp(29));
            entry.addView(number,num);
            LinearLayout stack=col();
            entry.addView(stack,new LinearLayout.LayoutParams(0,-2,1));
            TextView original=label(englishSentence,14,INK,true);
            original.setGravity(Gravity.TOP);original.setLineSpacing(dp(4),1f);
            stack.addView(original);
            gap(stack,7);
            String zh=i<translations.length?LexiTextFormat.decode(translations[i]).trim():"";
            if(zh.isEmpty())zh="中文翻译暂不可用";
            TextView chineseText=label(zh,13,zh.equals("中文翻译暂不可用")?MUTED:0xff536d5b,false);
            chineseText.setGravity(Gravity.TOP);chineseText.setLineSpacing(dp(3),1f);
            stack.addView(chineseText);
            shown++;
        }
        if(shown>0){
            gap(section,6);
            if(!tatoebaEntries.isEmpty()){
                TextView credit=label("Tatoeba",11,MUTED,false);
                credit.setContentDescription("Tatoeba · CC BY 2.0 FR，查看句子来源");
                credit.setClickable(true);section.addView(credit);
                credit.setOnClickListener(v->{
                    try{startActivity(new Intent(Intent.ACTION_VIEW,
                        android.net.Uri.parse(tatoebaEntries.get(0).url)));}
                    catch(Exception ignored){}
                });
            }
        }
    }
    private void sourceLink(String text,String url,String accessibility){
        LinearLayout block=col();
        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);
        blp.topMargin=dp(5);drawerContent.addView(block,blp);
        drawerRows.add(block);
        TextView link=label(text,11,MUTED,false);
        link.setClickable(true);
        link.setContentDescription(accessibility+"，查看原始词条");
        block.addView(link);
        link.setOnClickListener(v->{
            try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}
            catch(Exception ignored){}
        });
    }
    private void addDictionarySourcesSettings(){
        LinearLayout block=drawerSection("词典来源");
        String info="ECDICT 离线 · Wiktionary 在线 · Tatoeba 双语例句";
        if(LexiCollinsCredentials.configured(this))info+=" · Collins 已配置";
        else info+=" · Collins 待授权";
        block.addView(label(info,11,MUTED,false));
        gap(block,8);
        LinearLayout row=row();row.setGravity(Gravity.CENTER_VERTICAL);
        block.addView(row,new LinearLayout.LayoutParams(-1,dp(44)));
        InkIcon settingsIcon=new InkIcon(this,InkIcon.BOOK,PURPLE);
        row.addView(settingsIcon,new LinearLayout.LayoutParams(dp(31),dp(31)));
        TextView manage=label("配置 Collins API",13,PURPLE,true);
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,-1,1f);
        mp.leftMargin=dp(8);row.addView(manage,mp);
        InkIcon arrow=new InkIcon(this,InkIcon.CHEVRON,PURPLE);
        row.addView(arrow,new LinearLayout.LayoutParams(dp(30),dp(30)));
        attachPress(row);row.setClickable(true);
        row.setOnClickListener(v->showCollinsConfig());
    }
    private void showCollinsConfig(){
        LinearLayout form=col();
        pad(form,18,13,18,9);
        form.setBackground(gradient(new int[]{0xfff8fcf7,0xffebf3eb},18));
        TextView hint=label("先在 Collins 官网申请非商业 API 密钥。两项信息都必须由官方批准后提供。",12,MUTED,false);
        hint.setLineSpacing(dp(3),1f);form.addView(hint);
        gap(form,12);
        EditText key=dialogInput("Collins API Key（仅存储在手机）",false);
        key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(key,new LinearLayout.LayoutParams(-1,dp(51)));
        gap(form,9);
        EditText code=dialogInput("授权词典代码（由 Collins 提供）",false);
        code.setText(LexiCollinsCredentials.code(this));
        form.addView(code,new LinearLayout.LayoutParams(-1,dp(51)));
        gap(form,9);
        TextView attribution=label("密钥使用 Android Keystore 加密；柯林斯释义只在线展示，不进入离线缓存。",11,MUTED,false);
        attribution.setLineSpacing(dp(3),1f);form.addView(attribution);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("柯林斯词典授权")
            .setView(form)
            .setNegativeButton("取消",null)
            .setNeutralButton("清除授权",(d,w)->{
                LexiCollinsCredentials.clear(this);
                renderPage();
            })
            .setPositiveButton("启用",null).create();
        dialog.setOnShowListener(unused->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                try{
                    LexiCollinsCredentials.save(this,key.getText().toString(),
                            code.getText().toString().trim());
                    dialog.dismiss();
                    android.widget.Toast.makeText(this,"已保存本地授权，重新查词后尝试 Collins",
                            android.widget.Toast.LENGTH_LONG).show();
                    renderPage();
                }catch(Exception e){
                    android.widget.Toast.makeText(this,"请填写合法的密钥与词典代码",
                            android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        });
        dialog.show();
    }

    private void extraRow(String title,String value){
        if(drawerContent==null)return;
        LinearLayout section=drawerSection(title);
        section.addView(LexiMarkdown.create(this,LexiTextFormat.markdown(value),INK),
                new LinearLayout.LayoutParams(-1,-2));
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
    private void wordbooksScreen(){
        if(openedBook!=null){bookDetailScreen();return;}
        LinearLayout head=row();body.addView(head,new LinearLayout.LayoutParams(-1,dp(65)));
        head.addView(label("词书",25,INK,true),new LinearLayout.LayoutParams(0,-1,1f));
        TextView add=action("新建",false);
        head.addView(add,new LinearLayout.LayoutParams(dp(80),dp(43)));
        add.setOnClickListener(v->showCreateBook(add));
        gap(body,12);
        int n=0;
        for(WordbookRepository.Book book:bookRepository.books()){
            final String key=book.key;
            LinearLayout tile=row();
            tile.setBackground(bordered(n==0?0xffedf3ed:PAPER,0xffdfe3dd,20));
            pad(tile,14,16,13,16);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(107));
            p.bottomMargin=dp(12);body.addView(tile,p);
            FrameLayout art=new FrameLayout(this);
            art.setBackground(gradient(n==0?new int[]{0xffc9dfcf,0xffe4eee4}:
                    new int[]{0xffe9ebe5,0xfff6f5ee},16));
            tile.addView(art,new LinearLayout.LayoutParams(dp(66),dp(67)));
            art.addView(new InkIcon(this,InkIcon.BOOK,PURPLE),
                    new FrameLayout.LayoutParams(dp(49),dp(49),Gravity.CENTER));
            LinearLayout metadata=col();
            LinearLayout.LayoutParams meta=new LinearLayout.LayoutParams(0,-2,1f);
            meta.leftMargin=dp(15);tile.addView(metadata,meta);
            metadata.addView(label(book.name,18,INK,true));gap(metadata,5);
            String detail=(book.key.equals(WordbookRepository.CORE)?"CET 6  ·  ":
                    book.key.equals(WordbookRepository.SAVED)?"PRIVATE  ·  ":"CUSTOM  ·  ")
                    +book.count+" 词";
            metadata.addView(label(detail,12,MUTED,false));
            InkIcon forwardIcon=new InkIcon(this,InkIcon.CHEVRON,PURPLE);
            forwardIcon.setRotation(-90f);
            tile.addView(forwardIcon,new LinearLayout.LayoutParams(dp(31),dp(31)));
            tile.setClickable(true);attachPress(tile);
            tile.setOnClickListener(v->{
                openedBook=key;bookPageSize=45;
                renderPage();scroll.post(()->scroll.scrollTo(0,0));
            });
            arrive(tile,Math.min(n,5));
            n++;
        }
        gap(body,7);
        TextView helper=label("词书独立整理，不会删除生词本里的记录。",12,MUTED,false);
        body.addView(helper);
    }
    private void bookDetailScreen(){
        final String key=openedBook;
        LinearLayout header=row();body.addView(header,new LinearLayout.LayoutParams(-1,dp(61)));
        View back=iconButton(InkIcon.ARROW,PURPLE);
        back.setRotation(180f);
        back.setContentDescription("返回词书列表");
        header.addView(back,new LinearLayout.LayoutParams(dp(42),dp(42)));
        back.setOnClickListener(v->{openedBook=null;renderPage();});
        TextView title=label(bookRepository.displayName(key),21,INK,true);
        LinearLayout.LayoutParams nameParams=new LinearLayout.LayoutParams(0,-1,1f);
        nameParams.leftMargin=dp(10);header.addView(title,nameParams);
        boolean isCustom=key.startsWith("custom:");
        final boolean maskMode=isBookMask(key);
        FrameLayout maskToggle=semanticIcon(maskMode?R.drawable.lexi_ic_eye_off:R.drawable.lexi_ic_eye,
                maskMode?"切换到释义显示模式":"切换到遮蔽复习模式",maskMode);
        LinearLayout.LayoutParams maskToggleParams=new LinearLayout.LayoutParams(dp(45),dp(45));
        maskToggleParams.rightMargin=dp(8);
        header.addView(maskToggle,maskToggleParams);
        maskToggle.setOnClickListener(v->{
            int restoreY=scroll.getScrollY();
            RippleTransitionView.run(stage,maskToggle,CANVAS,()->{
                getPreferences(MODE_PRIVATE).edit()
                        .putBoolean("lexi_book_mask_"+key,!maskMode).apply();
                renderPage();
                scroll.post(()->scroll.scrollTo(0,restoreY));
            });
        });
        if(isCustom){
            TextView manage=action("管理",false);
            header.addView(manage,new LinearLayout.LayoutParams(dp(74),dp(42)));
            manage.setOnClickListener(v->showDeleteBook(key));
        }
        List<String> words=bookRepository.words(key);
        LinearLayout info=row();body.addView(info);
        TextView count=label(words.size()+" 个词",13,MUTED,false);
        info.addView(count,new LinearLayout.LayoutParams(0,-1,1f));
        TextView study=action("学习这本",true);
        info.addView(study,new LinearLayout.LayoutParams(dp(105),dp(42)));
        study.setOnClickListener(v->{
            learningScope=key;
            getPreferences(MODE_PRIVATE).edit().putString("lexi_learning_scope",key).apply();
            nav.select(2,true);changeTab(2);
        });
        gap(body,14);
        if(isCustom){
            TextView add=action("添加单词",false);
            body.addView(add,new LinearLayout.LayoutParams(-1,dp(44)));
            add.setOnClickListener(v->showAddWords(key));
            gap(body,12);
        }
        if(words.isEmpty()){
            LinearLayout empty=col();pad(empty,20,24,20,24);
            empty.setBackground(bordered(PAPER,0xffe0e3da,19));
            body.addView(empty);
            empty.addView(label("还没有单词",18,INK,true));
            gap(empty,7);
            empty.addView(label(isCustom?"可以批量添加，也能在查词详情中收录。":
                    "从查词页面把单词加入生词本。",13,MUTED,false));
        }
        List<ReviewDeckView.Word> cards=bookRepository.cards(key);
        int limit=Math.min(bookPageSize,cards.size());
        for(int i=0;i<limit;i++){
            ReviewDeckView.Word item=cards.get(i);
            LinearLayout row=row();pad(row,14,10,13,10);
            row.setBackground(bordered(PAPER,0xffe6e7df,13));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(maskMode?82:72));
            rp.bottomMargin=dp(7);body.addView(row,rp);
            LinearLayout entry=col();
            row.addView(entry,new LinearLayout.LayoutParams(0,-2,1f));
            entry.addView(label(item.word,17,INK,true));
            String cn=LexiTextFormat.compact(item.chinese);
            gap(entry,5);
            if(maskMode){
                entry.addView(bookMaskStrip(key,item.word,cn),
                        new LinearLayout.LayoutParams(-1,dp(34)));
            }else{
                TextView translation=label(cn,12,MUTED,false);
                translation.setSingleLine(true);
                translation.setEllipsize(TextUtils.TruncateAt.END);
                entry.addView(translation);
            }
            InkIcon arrow=new InkIcon(this,InkIcon.ARROW,PURPLE);
            row.addView(arrow,new LinearLayout.LayoutParams(dp(31),dp(31)));
            row.setClickable(true);attachPress(row);
            row.setOnClickListener(v->{
                lookup(item.word);nav.select(0,true);
                openedBook=key;
            });
            if(isCustom){
                row.setOnLongClickListener(v->{
                    new AlertDialog.Builder(this).setTitle(item.word)
                            .setMessage("从当前词书移除这个单词？")
                            .setNegativeButton("取消",null)
                            .setPositiveButton("移除",(d,w)->{
                                bookRepository.removeWord(key,item.word);renderPage();
                            }).show();
                    return true;
                });
            }
        }
        if(limit<cards.size()){
            gap(body,8);
            TextView more=action("继续加载  ·  "+(cards.size()-limit)+" 词",false);
            body.addView(more,new LinearLayout.LayoutParams(-1,dp(46)));
            more.setOnClickListener(v->{
                bookPageSize+=45;
                int oldY=scroll.getScrollY();renderPage();
                scroll.post(()->scroll.scrollTo(0,oldY));
            });
        }
    }
    private boolean isBookMask(String key){
        return getPreferences(MODE_PRIVATE).getBoolean("lexi_book_mask_"+key,false);
    }
    /** Same real cover-layer identity and FMV-MASK-SLIDE-001 motion as the original notebook. */
    private FrameLayout bookMaskStrip(String book,String word,String meaning){
        FrameLayout strip=new FrameLayout(this);
        strip.setBackground(rounded(0xfff2f5ef,10));
        strip.setClipChildren(true);strip.setClipToPadding(true);
        TextView text=label(meaning,12,INK,false);
        text.setSingleLine(true);text.setEllipsize(TextUtils.TruncateAt.END);
        pad(text,9,0,9,0);
        strip.addView(text,new FrameLayout.LayoutParams(-1,-1));
        View cover=new View(this);
        cover.setBackground(rounded(0xffdce8dd,10));
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        strip.addView(cover,new FrameLayout.LayoutParams(-1,-1));
        String id="book:"+book+":"+word;
        boolean isShowing=Boolean.TRUE.equals(revealed.get(id));
        if(isShowing)cover.post(()->cover.setTranslationX(-strip.getWidth()-dp(8)));
        strip.setClickable(true);
        strip.setFocusable(true);
        strip.setContentDescription(isShowing?"释义已显示，点击遮蔽":"释义已遮蔽，点击揭示");
        strip.setOnClickListener(v->{
            boolean nowShowing=!Boolean.TRUE.equals(revealed.get(id));
            revealed.put(id,nowShowing);
            strip.setContentDescription(nowShowing?"释义已显示，点击遮蔽":"释义已遮蔽，点击揭示");
            cover.animate().cancel();
            float target=nowShowing?-strip.getWidth()-dp(8):0f;
            if(!ValueAnimator.areAnimatorsEnabled())cover.setTranslationX(target);
            else cover.animate().translationX(target)
                    .setDuration(nowShowing?420:350)
                    .setInterpolator(new OvershootInterpolator(nowShowing?.45f:.2f))
                    .start();
        });
        return strip;
    }

    private EditText dialogInput(String hint,boolean multiline){
        EditText input=new EditText(this);
        input.setTextSize(16);input.setTextColor(INK);input.setHint(hint);
        input.setSingleLine(!multiline);
        input.setPadding(dp(14),dp(10),dp(14),dp(10));
        if(multiline){input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setMinLines(3);input.setMaxLines(7);}
        return input;
    }
    private void showCreateBook(){showCreateBook(null);}
    private void showCreateBook(View origin){
        View anchor=origin!=null?origin:nav;
        GlassBookSheet.show(this,stage,anchor,shell,
                "新建词书","为这本词书起个名字","例如  模拟卷高频词",
                false,"创建词书",value->{
                    try{
                        String key=bookRepository.createBook(value);
                        openedBook=key;bookPageSize=45;
                        renderPage();
                        scroll.post(()->scroll.scrollTo(0,0));
                        return true;
                    }catch(Exception error){return false;}
                });
    }
    private void showAddWords(String key){
        GlassBookSheet.show(this,stage,nav,shell,
                "批量收录","支持换行、逗号分隔","输入英文单词",
                true,"加入词书",value->{
                    int count=bookRepository.addWords(key,value);
                    if(count<1)return false;
                    bookPageSize=45;renderPage();
                    android.widget.Toast.makeText(this,"已添加 "+count+" 个单词",
                            android.widget.Toast.LENGTH_SHORT).show();
                    return true;
                });
    }
    private void showDeleteBook(String key){
        new AlertDialog.Builder(this).setTitle("删除词书")
                .setMessage("仅删除自建词书及其中的关联记录，不会删除生词本。")
                .setNegativeButton("取消",null)
                .setPositiveButton("删除",(dialog,which)->{
                    bookRepository.deleteBook(key);openedBook=null;renderPage();
                    if(key.equals(learningScope)){
                        learningScope=WordbookRepository.CORE;
                        getPreferences(MODE_PRIVATE).edit().putString("lexi_learning_scope",
                                learningScope).apply();
                    }
                }).show();
    }
    private void showSaveToBook(String targetWord){
        List<WordbookRepository.Book> all=bookRepository.books();
        List<WordbookRepository.Book> custom=new ArrayList<>();
        for(WordbookRepository.Book b:all)if(!b.builtIn)custom.add(b);
        if(custom.isEmpty()){
            new AlertDialog.Builder(this).setTitle("还没有自建词书")
                    .setMessage("先在词书页面创建一本，就能把查询结果加入其中。")
                    .setNegativeButton("取消",null)
                    .setPositiveButton("去创建",(d,w)->{
                        nav.select(1,true);changeTab(1);openedBook=null;
                        showCreateBook();
                    }).show();
            return;
        }
        String[] labels=new String[custom.size()];
        for(int i=0;i<custom.size();i++)labels[i]=custom.get(i).name+
                (bookRepository.contains(custom.get(i).key,targetWord)?"  ·  已收录":"");
        new AlertDialog.Builder(this).setTitle("收进词书")
                .setItems(labels,(d,position)->{
                    String key=custom.get(position).key;
                    boolean added=bookRepository.addWord(key,targetWord);
                    android.widget.Toast.makeText(this,
                            added?"已加入 "+custom.get(position).name:"这本词书已经收录",
                            android.widget.Toast.LENGTH_SHORT).show();
                }).setNegativeButton("取消",null).show();
    }

    private void reviewScreen(){
        // Full-page deck: remove the redundant 学习 / 六级核心精选 heading.
        // The context is conveyed by the right-hand glass scope selector.
        List<ReviewDeckView.Word> cards=bookRepository.cards(learningScope);
        if(cards.isEmpty()){
            LinearLayout empty=col();empty.setBackground(bordered(PAPER,0xffd8dfd8,20));
            pad(empty,22,27,22,24);body.addView(empty);
            empty.addView(label("这本词书还是空的",18,INK,true));gap(empty,10);
            empty.addView(label("从查词结果加入生词本，或在词书页添加单词。",13,MUTED,false));
            gap(empty,17);
            TextView go=action("查看词书",true);empty.addView(go);
            go.setOnClickListener(view->{nav.select(1,true);changeTab(1);});
            return;
        }
        String key="lexi_review_index_"+learningScope.replace(":","_");
        int savedIndex=getPreferences(MODE_PRIVATE).getInt(key,0);
        float density=getResources().getDisplayMetrics().density;
        int screenDp=Math.round(getResources().getDisplayMetrics().heightPixels/density);
        int deckHeight=Math.min(660,Math.max(500,screenDp-252));
        FrameLayout deckHost=new FrameLayout(this);
        deckHost.setClipChildren(false);deckHost.setClipToPadding(false);
        body.addView(deckHost,new LinearLayout.LayoutParams(-1,dp(deckHeight)));
        reviewDeck=new ReviewDeckView(this,cards,savedIndex,idx->
                getPreferences(MODE_PRIVATE).edit().putInt(key,idx).apply());
        deckHost.addView(reviewDeck,new FrameLayout.LayoutParams(-1,-1));
        FrameLayout selector=iconButton(InkIcon.LAYERS,PURPLE);
        selector.setBackground(gradient(new int[]{0xeeffffff,0xdce6eee6,0xf3fafffa},16));
        selector.setElevation(dp(4));
        selector.setContentDescription("选择学习范围，当前为 "+bookRepository.displayName(learningScope));
        selector.setTooltipText("选择词书");
        FrameLayout.LayoutParams selectorP=new FrameLayout.LayoutParams(dp(44),dp(44),
                Gravity.RIGHT|Gravity.TOP);
        selectorP.topMargin=dp(3);
        selectorP.rightMargin=dp(4);
        deckHost.addView(selector,selectorP);
        selector.setOnClickListener(v->openScopePicker(selector));
        gap(body,7);
        LinearLayout navButtons=row();body.addView(navButtons);
        TextView previous=action("上一张",false),next=action("下一张",true);
        LinearLayout.LayoutParams first=new LinearLayout.LayoutParams(0,dp(44),1f);
        first.rightMargin=dp(7);navButtons.addView(previous,first);
        LinearLayout.LayoutParams second=new LinearLayout.LayoutParams(0,dp(44),1f);
        second.leftMargin=dp(7);navButtons.addView(next,second);
        previous.setOnClickListener(v->{if(reviewDeck!=null)reviewDeck.step(-1);});
        next.setOnClickListener(v->{if(reviewDeck!=null)reviewDeck.step(1);});
    }
    private void openScopePicker(View anchor){
        List<LiquidScopePicker.Option> opts=new ArrayList<>();
        opts.add(new LiquidScopePicker.Option(WordbookRepository.ALL,"全部",
                bookRepository.words(WordbookRepository.ALL).size()));
        for(WordbookRepository.Book b:bookRepository.books()){
            opts.add(new LiquidScopePicker.Option(b.key,b.name,b.count));
        }
        LiquidScopePicker.open(this,stage,anchor,opts,learningScope,selected->{
            if(selected.equals(learningScope))return;
            learningScope=selected;
            getPreferences(MODE_PRIVATE).edit().putString("lexi_learning_scope",selected).apply();
            scrollMemory[2]=0;
            renderPage();scroll.post(()->scroll.scrollTo(0,0));
        });
    }

    private void collection(boolean favorite){
        heading("",favorite?"收藏":"生词本","");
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
        // Fixed compact masking strip. In a WRAP_CONTENT FrameLayout a MATCH_PARENT
        // overlay can be measured against the unbounded ScrollView height.
        tile.addView(panel,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView answer=label(LexiTextFormat.compact(meaning),15,INK,false);
        answer.setSingleLine(true);
        answer.setEllipsize(android.text.TextUtils.TruncateAt.END);
        pad(answer,12,0,12,0);
        panel.addView(answer,new FrameLayout.LayoutParams(-1,-1));
        View mask=new View(this);
        mask.setBackground(rounded(0xffdce8dd,10));
        panel.addView(mask,new FrameLayout.LayoutParams(-1,-1));
        boolean show=Boolean.TRUE.equals(revealed.get(w));
        if(show)mask.post(()->mask.setTranslationX(-panel.getWidth()-dp(8)));
        panel.setContentDescription("释义遮蔽条，点击揭开或遮住中文释义");
        panel.setClickable(true);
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
        semanticState(saveButton,saved,saved?"已加入生词本，点击移除":"加入生词本");
        semanticState(favoriteButton,favorite,favorite?"已收藏，点击取消":"收藏单词");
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
            chinese=LexiTextFormat.decode(result.getString(0));
            ipa=result.getString(1);
            backupEnglish=LexiTextFormat.decode(result.getString(2));
            return chinese!=null&&!chinese.trim().isEmpty();
        }catch(Exception ignored){return false;}
    }
    private void lookup(String raw){lookupInternal(raw,true);}
    private void lookupInternal(String raw,boolean shouldDismissSearch){
        String q=raw.trim().toLowerCase(Locale.ROOT)
                .replace('’','\'').replaceAll("^[^a-z]+|[^a-z]+$","");
        if(!q.matches("[a-z][a-z '\\-]{0,65}")){
            android.widget.Toast.makeText(this,"请输入有效的英文单词",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if(shouldDismissSearch)closeSearch();
        if(drawerAnimator!=null){ValueAnimator previous=drawerAnimator;drawerAnimator=null;previous.cancel();}
        rememberSearch(q);
        word=q;chinese="";ipa="";backupEnglish="";english="";
        examples="";examplesZh="";synonyms="";antonyms="";lookupStatus="";
        wiktionaryDefinitions="";collinsDefinition="";collinsStatus="";exampleSource="";
        tatoebaEntries.clear();
        baseWord="";drawerExpanded=false;dictionaryTabIndex=0;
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
            LexiDictionarySources.Result sources=new LexiDictionarySources.Result();
            // Independent online providers do not gate the offline Chinese result.
            LexiDictionarySources.wiktionary(searched,sources);
            LexiDictionarySources.tatoeba(searched,sources);
            if(LexiCollinsCredentials.configured(this))
                LexiDictionarySources.collins(searched,
                        LexiCollinsCredentials.readKey(this),
                        LexiCollinsCredentials.code(this),sources);
            if(!sources.tatoeba.isEmpty()){
                // Use only existing human-linked bilingual pairs; no guessed
                // translations and no machine translation charge in this path.
                StringBuilder pairedEn=new StringBuilder(),pairedZh=new StringBuilder();
                for(LexiDictionarySources.Example pair:sources.tatoeba){
                    if(pairedEn.length()>0){pairedEn.append("\n\n");pairedZh.append("\n\n");}
                    pairedEn.append(pair.en);pairedZh.append(pair.zh);
                }
                ex=pairedEn.toString();
            }
            // Only translate examples actually shown to the learner; cache
            // successful public dictionary examples to avoid repeated quota use.
            StringBuilder translatedExamples=new StringBuilder();
            if(!sources.tatoeba.isEmpty()){
                for(LexiDictionarySources.Example pair:sources.tatoeba){
                    if(translatedExamples.length()>0)translatedExamples.append("\n\n");
                    translatedExamples.append(pair.zh);
                }
            }else{
                String[] sentences=ex.split("\\n\\n",-1);
                for(int k=0;k<sentences.length&&k<4;k++){
                    if(k>0)translatedExamples.append("\n\n");
                    translatedExamples.append(translateExample(sentences[k]));
                }
            }
            String resultZh=translatedExamples.toString();
            String resultExampleSource=!sources.tatoeba.isEmpty()?
                    "Tatoeba · 人工配对的中英例句":"Free Dictionary API · 机器译文";
            String resultWiktionary=sources.wiktionaryDefinitions;
            String resultCollins=sources.collinsDefinition;
            String resultCollinsStatus=sources.collinsStatus;
            List<LexiDictionarySources.Example> resultsTatoeba=
                    new ArrayList<>(sources.tatoeba);
            String resultEn=en,resultEx=ex,resultSyn=syn,resultAnt=ant,resultPh=ph;
            String error=networkError;
            if(!resultWiktionary.isEmpty()||!resultCollins.isEmpty()||
                    !sources.tatoeba.isEmpty())error="";
            String resolvedError=error;
            runOnUiThread(()->{
                if(isFinishing()||!searched.equals(word))return;
                if(!resultEn.isEmpty())english=resultEn;
                if(!resultEx.isEmpty()){examples=resultEx;examplesZh=resultZh;}
                if(!resultSyn.isEmpty())synonyms=resultSyn;
                if(!resultAnt.isEmpty())antonyms=resultAnt;
                if(!resultPh.isEmpty())ipa=resultPh;
                wiktionaryDefinitions=resultWiktionary;
                collinsDefinition=resultCollins;
                collinsStatus=resultCollinsStatus;
                tatoebaEntries.clear();tatoebaEntries.addAll(resultsTatoeba);
                if(!resultEx.isEmpty())exampleSource=resultExampleSource;
                if(!resolvedError.isEmpty())lookupStatus=resolvedError;
                if(!resolvedError.isEmpty()&&chinese.startsWith("这条词汇"))
                    lookupStatus=resolvedError+"，请核对拼写";
                if(tab==0){
                    int y=scroll.getScrollY();renderPage();
                    scroll.post(()->scroll.scrollTo(0,y));
                }
            });
        },"LexiFreeDictionary").start();
    }
    private String translateExample(String sentence){
        String clean=sentence==null?"":sentence.trim();
        if(clean.isEmpty()||clean.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>440)
            return "";
        try(Cursor c=userDb.rawQuery(
                "SELECT translation FROM lexi_sentence_zh WHERE sentence=?",
                new String[]{clean})){
            if(c.moveToFirst())return c.getString(0);
        }catch(Exception ignored){}
        HttpURLConnection connection=null;
        try{
            String request="https://api.mymemory.translated.net/get?q="+
                    URLEncoder.encode(clean,"UTF-8")+"&langpair=en%7Czh-CN";
            connection=(HttpURLConnection)new URL(request).openConnection();
            connection.setConnectTimeout(2800);connection.setReadTimeout(3400);
            connection.setRequestProperty("Accept","application/json");
            connection.setRequestProperty("User-Agent","Lexi-CET6/1.9");
            if(connection.getResponseCode()!=200)return "";
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream in=connection.getInputStream()){
                byte[] chunk=new byte[2048];int n;
                while((n=in.read(chunk))!=-1&&bytes.size()<12000)bytes.write(chunk,0,n);
            }
            JSONObject result=new JSONObject(bytes.toString("UTF-8"));
            if(result.optInt("responseStatus",0)!=200)return "";
            JSONObject data=result.optJSONObject("responseData");
            String zh=data==null?"":LexiTextFormat.decode(data.optString("translatedText",""));
            // Filter error messages and English fallbacks, never pretend they are Chinese.
            if(!zh.matches("(?s).*[\\u3400-\\u9fff].*"))return "";
            ContentValues values=new ContentValues();
            values.put("sentence",clean);values.put("translation",zh);
            userDb.insertWithOnConflict("lexi_sentence_zh",null,values,
                    SQLiteDatabase.CONFLICT_REPLACE);
            return zh;
        }catch(Exception ignored){return "";}
        finally{if(connection!=null)connection.disconnect();}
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
    /** Search history is separate from saved words and is never prefilled by default. */
    private void rememberSearch(String term){
        try{
            ContentValues value=new ContentValues();
            value.put("term",term);value.put("visited",System.currentTimeMillis());
            userDb.insertWithOnConflict("search_history",null,value,SQLiteDatabase.CONFLICT_REPLACE);
            userDb.execSQL("DELETE FROM search_history WHERE term NOT IN "+
                    "(SELECT term FROM search_history ORDER BY visited DESC LIMIT 30)");
        }catch(Exception ignored){}
    }
    private void submitSearch(String typed){
        submitSearch(typed,searchEdit);
    }
    private void submitSearch(String typed,View source){
        if(wordMorphActive)return; // One transition owns the shared object.
        final String query=typed==null?"":typed.trim();
        if(query.isEmpty()){
            android.widget.Toast.makeText(this,"请输入单词",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if(!query.matches("[A-Za-z][A-Za-z '\\-]{0,65}")){
            android.widget.Toast.makeText(this,"请输入有效英文单词",android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        lookupWithSharedWord(query,source);
    }
    /** Return the exact text drawing anchor in the root overlay coordinate system. */
    private float[] textAnchor(View source){
        if(source==null)return new float[]{dp(50),dp(210),sp(16)};
        int[] sourceScreen=new int[2],rootScreen=new int[2];
        source.getLocationOnScreen(sourceScreen);
        stage.getLocationOnScreen(rootScreen);
        float x=sourceScreen[0]-rootScreen[0]+source.getPaddingLeft();
        float baseline=sourceScreen[1]-rootScreen[1]+dp(21);
        float textSize=sp(16);
        if(source instanceof TextView){
            TextView tv=(TextView)source;
            baseline=sourceScreen[1]-rootScreen[1]+tv.getBaseline();
            textSize=tv.getTextSize();
        }
        return new float[]{x,baseline,textSize};
    }
    private float sp(float value){
        return value*getResources().getDisplayMetrics().scaledDensity;
    }
    private void cancelWordMorph(){
        if(wordMorphAnimator!=null){
            ValueAnimator active=wordMorphAnimator;wordMorphAnimator=null;active.cancel();
        }
        if(wordMorphSource!=null)wordMorphSource.setAlpha(1f);
        wordMorphSource=null;
        if(entryWordView!=null)entryWordView.setAlpha(1f);
        if(wordMorphGhost!=null&&wordMorphGhost.getParent()==stage)
            stage.removeView(wordMorphGhost);
        wordMorphGhost=null;
        wordMorphActive=false;
    }
    /**
     * Stable shared-element flight:
     * 1) capture the actual source glyph baseline BEFORE closing the history;
     * 2) render the destination under the search curtain while proxy stays above;
     * 3) use a single proxy from touch until title hand-off, even while the IME
     *    and history resize. Destination anchor is remeasured every animation frame.
     * 4) no artificial arc, bounce, duplicate visible word or target jump.
     */
    private void lookupWithSharedWord(String typed,View source){
        cancelWordMorph();
        final float[] origin=textAnchor(source);
        if(!ValueAnimator.areAnimatorsEnabled()){
            lookupInternal(typed,false);
            if(searchOpen&&historyExpanded)collapseHistory(this::closeSearch);
            else closeSearch();
            return;
        }
        wordMorphActive=true;
        wordMorphSource=source;
        TextView ghost=label(typed.toLowerCase(Locale.ROOT),16,INK,true);
        ghost.setSingleLine(true);
        ghost.setGravity(Gravity.TOP|Gravity.LEFT);
        ghost.setIncludeFontPadding(false);
        ghost.setPadding(0,0,0,0);
        ghost.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,origin[2]);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(
                Math.max(dp(150),stage.getWidth()-dp(30)),dp(82));
        ghost.measure(View.MeasureSpec.makeMeasureSpec(lp.width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(lp.height,View.MeasureSpec.EXACTLY));
        stage.addView(ghost,lp);
        wordMorphGhost=ghost;
        // Scale relative to the glyph baseline, not the view's top-left.
        // A fixed TextView layout avoids rebuilding text every animation frame.
        final float ghostBaseline=ghost.getBaseline();
        ghost.setPivotX(0f);
        ghost.setPivotY(ghostBaseline);
        ghost.setX(origin[0]);
        ghost.setY(origin[1]-ghostBaseline);
        if(source!=null)source.setAlpha(0f);
        lookupInternal(typed,false);
        if(entryWordView==null){
            cancelWordMorph();
            if(searchOpen&&historyExpanded)collapseHistory(this::closeSearch);
            else closeSearch();
            return;
        }
        // History continues the FMV-CASCADE reverse sequence, but its text
        // representation is now the hero on top rather than a disappearing row.
        if(searchOpen&&historyExpanded)collapseHistory(this::closeSearch);
        else closeSearch();
        final String matched=word;
        final float startX=origin[0],startBaseline=origin[1],startPx=origin[2];
        ValueAnimator movement=ValueAnimator.ofFloat(0f,1f);
        wordMorphAnimator=movement;
        movement.setDuration(850);
        movement.setInterpolator(new PathInterpolator(.16f,.76f,.27f,1f));
        movement.addUpdateListener(animation->{
            if(wordMorphGhost!=ghost||!matched.equals(word))return;
            float fraction=(float)animation.getAnimatedValue();
            TextView title=entryWordView;
            if(title==null)return;
            final float[] destination=textAnchor(title);
            final float scale=(startPx+(title.getTextSize()-startPx)*fraction)/startPx;
            ghost.setScaleX(scale);
            ghost.setScaleY(scale);
            ghost.setX(startX+(destination[0]-startX)*fraction);
            float baseline=startBaseline+(destination[1]-startBaseline)*fraction;
            ghost.setY(baseline-ghostBaseline);
        });
        movement.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator animation){
                if(wordMorphAnimator!=movement)return;
                wordMorphAnimator=null;
                // Hand off to whichever title instance is currently live.
                if(entryWordView!=null)entryWordView.setAlpha(1f);
                if(ghost.getParent()==stage)stage.removeView(ghost);
                if(wordMorphSource!=null)wordMorphSource.setAlpha(1f);
                wordMorphSource=null;wordMorphGhost=null;wordMorphActive=false;
            }
        });
        movement.start();
    }
    private void buildHistory(){
        historyRows.clear();historyExpanded=false;
        historyShell=new FrameLayout(this);
        historyShell.setClipChildren(true);historyShell.setClipToPadding(true);
        searchSheet.addView(historyShell,new LinearLayout.LayoutParams(-1,0));
        historyContent=col();pad(historyContent,0,7,0,3);
        historyShell.addView(historyContent,new FrameLayout.LayoutParams(-1,-2));
        List<String> terms=new ArrayList<>();
        try(Cursor rows=userDb.rawQuery(
                "SELECT term FROM search_history ORDER BY visited DESC LIMIT 5",null)){
            while(rows.moveToNext())terms.add(rows.getString(0));
        }catch(Exception ignored){}
        if(terms.isEmpty())return;
        TextView title=label("历史",12,MUTED,true);pad(title,3,7,3,10);
        historyContent.addView(title);
        int i=0;
        for(String term:terms){
            LinearLayout line=row();
            pad(line,9,5,9,5);
            line.setBackground(rounded(i%2==0?0xfff8f9f4:0xfff4f6f0,9));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(42));
            lp.bottomMargin=dp(5);
            historyContent.addView(line,lp);
            TextView item=label(term,14,INK,false);
            line.addView(item,new LinearLayout.LayoutParams(0,-1,1f));
            line.addView(new InkIcon(this,InkIcon.SEARCH,MUTED),
                    new LinearLayout.LayoutParams(dp(30),dp(30)));
            line.setContentDescription("历史查询 "+term);
            attachPress(line);
            line.setOnClickListener(v->submitSearch(term,item));
            historyRows.add(line);i++;
        }
    }
    private void openSearch(){
        if(searchOpen)return;
        searchOpen=true;
        searchScrim=new View(this);
        searchScrim.setBackgroundColor(0x88282c27);
        searchScrim.setAlpha(0f);
        stage.addView(searchScrim,new FrameLayout.LayoutParams(-1,-1));
        searchScrim.setOnClickListener(v->dismissSearch());

        searchSheet=col();
        searchSheet.setBackground(bordered(PAPER,0xffe3e2d9,16));
        searchSheet.setElevation(dp(11));
        pad(searchSheet,14,11,14,11);
        FrameLayout.LayoutParams panelParams=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP);
        panelParams.leftMargin=dp(10);panelParams.rightMargin=dp(10);
        panelParams.topMargin=dp(8);
        stage.addView(searchSheet,panelParams);

        // The input field is the entire search header. The system Back gesture
        // and outside scrim provide dismiss, without redundant title/cancel text.

        LinearLayout bar=row();
        bar.setBackground(bordered(Color.WHITE,0xffdcded6,12));
        pad(bar,7,2,5,2);
        searchSheet.addView(bar,new LinearLayout.LayoutParams(-1,dp(48)));
        bar.addView(new InkIcon(this,InkIcon.SEARCH,PURPLE),
                new LinearLayout.LayoutParams(dp(33),dp(36)));
        searchEdit=new EditText(this);
        searchEdit.setSingleLine(true);
        searchEdit.setTextSize(15);searchEdit.setTextColor(INK);
        searchEdit.setHintTextColor(MUTED);searchEdit.setHint("英文单词");
        searchEdit.setBackgroundColor(Color.TRANSPARENT);
        searchEdit.setPadding(dp(6),0,0,0);
        searchEdit.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,dp(40),1f);
        bar.addView(searchEdit,ip);
        TextView submit=action("查询",true);
        submit.setTextSize(12);submit.setMinimumHeight(0);
        pad(submit,10,5,10,5);
        bar.addView(submit,new LinearLayout.LayoutParams(dp(58),dp(36)));
        submit.setOnClickListener(v->submitSearch(searchEdit.getText().toString()));
        searchEdit.setOnEditorActionListener((view,actionId,event)->{
            submitSearch(searchEdit.getText().toString());return true;
        });
        // Always start with an empty input. History recall is only on explicit tap.
        searchEdit.setText("");
        gap(searchSheet,6);
        buildHistory();
        if(ValueAnimator.areAnimatorsEnabled()){
            float distance=stage.getWidth()>0?stage.getWidth():getResources().getDisplayMetrics().widthPixels;
            searchSheet.setTranslationX(distance);
            searchScrim.animate().alpha(1).setDuration(240).start();
            searchSheet.animate().translationX(0).setDuration(420)
                    .setInterpolator(new OvershootInterpolator(.34f)).start();
        }
        searchEdit.requestFocus();
        searchEdit.postDelayed(()->{
            if(!searchOpen||searchEdit==null)return;
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.showSoftInput(searchEdit,InputMethodManager.SHOW_IMPLICIT);
        },330);
        if(!historyRows.isEmpty())historyShell.postDelayed(()->{
            if(searchOpen&&historyShell!=null&&!historyExpanded)expandHistory();
        },265);
    }
    /** Measured-height drawer with slightly slower capped history-item cascade. */
    private void expandHistory(){
        if(historyShell==null||historyContent==null||historyRows.isEmpty()||!searchOpen)return;
        final int token=++historyTransitionId;
        if(historyAnimator!=null){ValueAnimator previous=historyAnimator;historyAnimator=null;previous.cancel();}
        historyExpanded=true;
        int width=historyShell.getWidth()>0?historyShell.getWidth():
                getResources().getDisplayMetrics().widthPixels-dp(57);
        historyContent.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int target=historyContent.getMeasuredHeight();
        if(target<=0)return;
        int initial=historyShell.getHeight();
        if(!ValueAnimator.areAnimatorsEnabled()){
            ViewGroup.LayoutParams p=historyShell.getLayoutParams();p.height=-2;
            historyShell.setLayoutParams(p);
            for(View r:historyRows){r.setAlpha(1);r.setTranslationY(0);}
            return;
        }
        for(View r:historyRows){
            r.animate().cancel();r.setAlpha(0);r.setTranslationY(-dp(10));
        }
        ValueAnimator height=ValueAnimator.ofInt(initial,target);
        historyAnimator=height;
        height.setDuration(525+Math.min(140,historyRows.size()*18));
        height.setInterpolator(new PathInterpolator(.18f,.81f,.21f,1f));
        height.addUpdateListener(v->{
            if(historyShell==null||token!=historyTransitionId)return;
            ViewGroup.LayoutParams p=historyShell.getLayoutParams();
            p.height=(int)v.getAnimatedValue();historyShell.setLayoutParams(p);
        });
        height.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(historyAnimator!=height||token!=historyTransitionId||historyShell==null)return;
                historyAnimator=null;
                ViewGroup.LayoutParams p=historyShell.getLayoutParams();
                p.height=-2;historyShell.setLayoutParams(p);
            }
        });height.start();
        int n=historyRows.size();
        int step=n<=1?0:Math.min(73,Math.round(300f/(n-1)));
        for(int i=0;i<n;i++){
            historyRows.get(i).animate().alpha(1).translationY(0)
                    .setStartDelay(80L+i*step).setDuration(290)
                    .setInterpolator(new PathInterpolator(.18f,.83f,.22f,1f)).start();
        }
    }
    private void collapseHistory(Runnable after){
        if(historyShell==null||historyContent==null||!historyExpanded){
            if(after!=null)after.run();return;
        }
        historyExpanded=false;
        final int token=++historyTransitionId;
        if(historyAnimator!=null){ValueAnimator previous=historyAnimator;historyAnimator=null;previous.cancel();}
        if(!ValueAnimator.areAnimatorsEnabled()){
            ViewGroup.LayoutParams p=historyShell.getLayoutParams();p.height=0;
            historyShell.setLayoutParams(p);
            for(View r:historyRows){r.setAlpha(0);r.setTranslationY(-dp(8));}
            if(after!=null)after.run();
            return;
        }
        int initial=historyShell.getHeight();
        ValueAnimator height=ValueAnimator.ofInt(initial,0);
        historyAnimator=height;
        height.setDuration(415);
        height.setInterpolator(new PathInterpolator(.28f,.63f,.29f,1f));
        height.addUpdateListener(v->{
            if(historyShell==null||token!=historyTransitionId)return;
            ViewGroup.LayoutParams p=historyShell.getLayoutParams();
            p.height=(int)v.getAnimatedValue();historyShell.setLayoutParams(p);
        });
        height.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(historyAnimator!=height||token!=historyTransitionId)return;
                historyAnimator=null;
                if(historyShell!=null){
                    ViewGroup.LayoutParams p=historyShell.getLayoutParams();
                    p.height=0;historyShell.setLayoutParams(p);
                }
                if(after!=null)after.run();
            }
        });height.start();
        for(int i=historyRows.size()-1;i>=0;i--){
            View item=historyRows.get(i);
            item.animate().cancel();
            item.animate().alpha(0).translationY(-dp(8))
                    .setStartDelay((historyRows.size()-1-i)*37L)
                    .setDuration(190).start();
        }
    }
    /** Back is hierarchical: first close the history curtain, then the search plane. */
    private void dismissSearch(){
        if(historyExpanded){collapseHistory(this::closeSearch);}
        else closeSearch();
    }
    private void closeSearch(){
        if(!searchOpen||searchSheet==null)return;
        searchOpen=false;
        historyExpanded=false;historyTransitionId++;
        if(historyAnimator!=null){ValueAnimator prev=historyAnimator;historyAnimator=null;prev.cancel();}
        if(searchEdit!=null){
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.hideSoftInputFromWindow(searchEdit.getWindowToken(),0);
        }
        LinearLayout sheet=searchSheet;View scrim=searchScrim;
        searchSheet=null;searchScrim=null;searchEdit=null;
        historyShell=null;historyContent=null;historyRows.clear();
        if(!ValueAnimator.areAnimatorsEnabled()){
            stage.removeView(sheet);stage.removeView(scrim);return;
        }
        scrim.animate().alpha(0).setDuration(235).start();
        sheet.animate().translationX(Math.max(stage.getWidth(),dp(390)))
                .setDuration(320).setInterpolator(new DecelerateInterpolator())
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
        if(searchOpen){if(historyExpanded)collapseHistory(null);else closeSearch();return;}
        if(tab==1&&openedBook!=null){
            openedBook=null;bookPageSize=45;renderPage();
            scroll.post(()->scroll.scrollTo(0,0));
            return;
        }
        if(tab!=0){nav.select(0,true);changeTab(0);return;}
        super.onBackPressed();
    }
    @Override protected void onDestroy(){
        cancelWordMorph();
        if(tts!=null){tts.stop();tts.shutdown();}
        if(lexDb!=null)lexDb.close();
        if(userDb!=null)userDb.close();
        super.onDestroy();
    }
}
