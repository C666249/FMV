package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * FMV-STUDY-DECK-360-001: direct-manipulation circular-angle card launch.
 * Dominant-axis rule: right/up = next; left/down = previous.
 * Constrained to [0, length-1], no wrap, no phantom card / deletions.
 * On exit: front follows release vector, beneath rises from a layered slot.
 */
public final class ReviewDeckView extends FrameLayout {
    public static final class Word {
        public final String word,chinese,ipa;
        public Word(String word,String chinese,String ipa) {
            this.word=word;this.chinese=chinese;this.ipa=ipa;
        }
    }
    public interface Listener { void onIndex(int index); }
    private final List<Word> items=new ArrayList<>();
    private final Listener listener;
    private FrameLayout canvas;
    private View under;
    private TextView answer,progress,hint;
    private int index=0;
    private int dragDirection=0;
    private boolean showingMeaning=false;
    private boolean dragging=false;
    private boolean settling=false;
    private float downX,downY,dx,dy;
    private VelocityTracker tracker;
    private ValueAnimator launch;
    private static final int INK=0xff222824;
    private static final int FOREST=0xff275b4e;
    private static final int PALE=0xffe4e9e2;
    private int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
    private GradientDrawable sheet(int color,int radius,int outline){
        GradientDrawable g=new GradientDrawable();
        g.setColor(color);g.setCornerRadius(dp(radius));
        if(outline!=0)g.setStroke(dp(1),outline);
        return g;
    }
    private TextView label(String text,int size,int color,boolean bold) {
        TextView t=new TextView(getContext());
        t.setText(text);t.setTextColor(color);t.setTextSize(size);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if(bold)t.setTypeface(null,1);
        t.setIncludeFontPadding(false);
        return t;
    }
    public ReviewDeckView(Context ctx,List<Word> input,int start,Listener listener){
        super(ctx);this.listener=listener;
        items.addAll(input);
        index=Math.max(0,Math.min(start,Math.max(0,items.size()-1)));
        setClipChildren(false);setClipToPadding(false);
        LinearLayout all=new LinearLayout(ctx);all.setOrientation(1);
        addView(all,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout header=new LinearLayout(ctx);header.setGravity(Gravity.CENTER_VERTICAL);
        all.addView(header,new LinearLayout.LayoutParams(-1,dp(47)));
        progress=label("",13,FOREST,true);
        header.addView(progress,new LinearLayout.LayoutParams(0,-1,1));
        TextView legend=label("向右或向上：下一张",12,0xff868982,false);
        header.addView(legend);
        canvas=new FrameLayout(ctx);
        canvas.setClipChildren(false);canvas.setClipToPadding(false);
        LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(-1,0,1);
        slot.setMargins(dp(2),dp(11),dp(2),dp(18));
        all.addView(canvas,slot);
        hint=label("",12,0xff888c85,false);hint.setGravity(Gravity.CENTER);
        all.addView(hint,new LinearLayout.LayoutParams(-1,dp(44)));
        render();
    }
    private static int deltaFor(float x,float y){
        return DeckPhysics.direction(x,y);
    }
    /** Deterministic motion model used in source-side regression tests. */
    public static int navigate(int index,int size,float dx,float dy){
        return DeckPhysics.navigate(index,size,dx,dy);
    }
    private void render(){
        if(canvas==null)return;
        if(launch!=null){ValueAnimator prior=launch;launch=null;prior.cancel();}
        canvas.removeAllViews();
        under=null;answer=null;dragDirection=0;
        if(items.isEmpty()){
            progress.setText("没有待复习的单词");
            hint.setText("回到生词本添加单词后，再来抽卡复习");
            return;
        }
        progress.setText(String.format(java.util.Locale.ROOT,"%02d / %02d",index+1,items.size()));
        hint.setText("左滑或下滑返回 · 右滑或上滑前进");
        int next=index+1<items.size()?index+1:index-1;
        if(next>=0&&next<items.size()) {
            int far=(next>index)?index+2:index-2;
            if(far>=0&&far<items.size()){
                View deepest=createCard(items.get(far),false);
                FrameLayout.LayoutParams db=new FrameLayout.LayoutParams(-1,-1);
                db.setMargins(dp(22),dp(35),dp(22),dp(9));
                canvas.addView(deepest,db);
                deepest.setScaleX(.90f);deepest.setScaleY(.90f);
                deepest.setAlpha(.42f);
            }
            under=createCard(items.get(next),false);
            FrameLayout.LayoutParams ub=new FrameLayout.LayoutParams(-1,-1);
            ub.setMargins(dp(13),dp(26),dp(13),dp(9));
            canvas.addView(under,ub);
            under.setScaleX(.94f);under.setScaleY(.94f);under.setAlpha(.70f);
        }
        FrameLayout main=createCard(items.get(index),true);
        FrameLayout.LayoutParams mp=new FrameLayout.LayoutParams(-1,-1);
        mp.setMargins(dp(4),dp(0),dp(4),dp(16));
        canvas.addView(main,mp);
        // Current visible card is the single gesture owner.
        front=main;
        front.setOnTouchListener(this::touchCard);
    }
    private FrameLayout front;
    private FrameLayout createCard(Word word,boolean active){
        FrameLayout card=new FrameLayout(getContext());
        card.setBackground(sheet(active?0xfffaf9f5:0xffe6ebe5,23,active?0xffd8d9d2:0xffd5ded6));
        card.setElevation(dp(active?9:4));
        LinearLayout paper=new LinearLayout(getContext());paper.setOrientation(1);
        paper.setGravity(Gravity.TOP);
        paper.setPadding(dp(25),dp(28),dp(25),dp(20));
        card.addView(paper,new FrameLayout.LayoutParams(-1,-1));
        TextView over=label("LEXI  /  WORD CARD",11,0xff878b83,true);
        over.setLetterSpacing(.13f);paper.addView(over);
        View rule=new View(getContext());rule.setBackgroundColor(0xffd7dbd3);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(1));rp.topMargin=dp(18);
        paper.addView(rule,rp);
        TextView name=label(word.word,Math.max(24,word.word.length()>18?26:34),INK,true);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(92));
        paper.addView(name,np);
        if(word.ipa!=null&&!word.ipa.isEmpty())
            paper.addView(label(word.ipa,14,0xff6b7770,false));
        View bottomRule=new View(getContext());bottomRule.setBackgroundColor(0xffd7dbd3);
        LinearLayout.LayoutParams br=new LinearLayout.LayoutParams(-1,dp(1));br.topMargin=dp(20);
        paper.addView(bottomRule,br);
        TextView cn=label(active?"轻点卡片揭示中文释义":"待复习",14,active?FOREST:0xff929a8f,!active);
        cn.setLineSpacing(dp(5),1.04f);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,0,1f);
        cp.topMargin=dp(16);
        paper.addView(cn,cp);
        if(active)answer=cn;
        TextView foot=label(active?"单词释义 · 点击揭示":"已收录",11,0xff8e9188,false);
        paper.addView(foot,new LinearLayout.LayoutParams(-1,dp(20)));
        return card;
    }
    private float rubber(float x){return (float)(Math.signum(x)*dp(155)*(1-Math.exp(-Math.abs(x)/dp(170))));}
    private void updateBehind(int direction,float progress){
        if(items.isEmpty())return;
        int other=index+direction;
        if(other<0||other>=items.size()){
            if(under!=null)under.setAlpha(.27f);
            return;
        }
        if(direction!=dragDirection||under==null){
            dragDirection=direction;
            if(under!=null&&under.getParent()==canvas)canvas.removeView(under);
            under=createCard(items.get(other),false);
            FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-1,-1);
            bp.setMargins(dp(13),dp(26),dp(13),dp(9));
            canvas.addView(under,Math.max(0,canvas.getChildCount()-1),bp);
        }
        float p=Math.min(1f,progress);
        under.setScaleX(.94f+.06f*p);
        under.setScaleY(.94f+.06f*p);
        under.setTranslationY(-dp(22)*p);
        under.setAlpha(.70f+.30f*p);
    }
    private boolean touchCard(View view,MotionEvent ev){
        if(settling)return true;
        switch(ev.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                downX=ev.getRawX();downY=ev.getRawY();dx=dy=0;
                dragging=false;
                if(tracker!=null){tracker.recycle();tracker=null;}
                tracker=VelocityTracker.obtain();tracker.addMovement(ev);
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if(tracker!=null)tracker.addMovement(ev);
                dx=ev.getRawX()-downX;
                dy=ev.getRawY()-downY;
                if(Math.hypot(dx,dy)>dp(7))dragging=true;
                if(!dragging)return true;
                int direction=deltaFor(dx,dy);
                boolean edge=index+direction<0||index+direction>=items.size();
                float x=edge?rubber(dx)*.26f:dx;
                float y=edge?rubber(dy)*.26f:dy;
                front.setTranslationX(x);front.setTranslationY(y);
                front.setRotation(Math.max(-14,Math.min(14,(x/dp(280))*11+(y/dp(440))*4)));
                front.setScaleX(.985f);front.setScaleY(.985f);
                updateBehind(direction,(float)(Math.hypot(dx,dy)/dp(185)));
                hint.setText(edge?"已经到这一端了，松手回弹":"松手后沿当前方向飞出");
                return true;
            case MotionEvent.ACTION_CANCEL:
                releaseTracker();springBack();return true;
            case MotionEvent.ACTION_UP:
                if(tracker!=null)tracker.addMovement(ev);
                float vx=0,vy=0;
                if(tracker!=null){tracker.computeCurrentVelocity(1000);vx=tracker.getXVelocity();vy=tracker.getYVelocity();}
                releaseTracker();
                if(!dragging){
                    showMeaning();return true;
                }
                float distance=(float)Math.hypot(dx,dy);
                float speed=(float)Math.hypot(vx,vy);
                int chosenDirection=deltaFor(Math.abs(dx)+Math.abs(dy)>=dp(20)?dx:vx,
                        Math.abs(dx)+Math.abs(dy)>=dp(20)?dy:vy);
                boolean valid=index+chosenDirection>=0&&index+chosenDirection<items.size();
                if(valid&&DeckPhysics.shouldCommit(index,items.size(),dx,dy,vx,vy,getResources().getDisplayMetrics().density)){
                    launchCard(chosenDirection,dx,dy,vx,vy);
                }else springBack();
                return true;
        }
        return true;
    }
    private void releaseTracker(){if(tracker!=null){tracker.recycle();tracker=null;}}
    private void showMeaning(){
        if(answer==null||items.isEmpty())return;
        showingMeaning=!showingMeaning;
        String text=showingMeaning?items.get(index).chinese:"轻点卡片  揭示中文释义";
        answer.animate().cancel();
        answer.animate().alpha(.10f).translationY(-dp(3)).setDuration(100)
                .withEndAction(()->{
                    if(answer==null)return;
                    answer.setText(text);
                    answer.setTextColor(showingMeaning?INK:FOREST);
                    answer.animate().alpha(1f).translationY(0f).setDuration(250).start();
                }).start();
    }
    private void springBack(){
        if(front==null)return;
        if(!ValueAnimator.areAnimatorsEnabled()){
            front.setTranslationX(0);front.setTranslationY(0);front.setRotation(0);
            front.setScaleX(1);front.setScaleY(1);
            if(under!=null){under.setTranslationY(0);under.setScaleX(.94f);under.setScaleY(.94f);under.setAlpha(.70f);}
            settling=false;return;
        }
        settling=true;
        front.animate().cancel();
        front.animate().translationX(0).translationY(0).rotation(0).scaleX(1).scaleY(1)
                .setDuration(340).setInterpolator(new OvershootInterpolator(.68f))
                .withEndAction(()->{settling=false;hint.setText("左滑或下滑返回 · 右滑或上滑前进");}).start();
        if(under!=null)under.animate().alpha(.70f).translationY(0).scaleX(.94f).scaleY(.94f)
                .setDuration(340).setInterpolator(new OvershootInterpolator(.4f)).start();
    }
    private void launchCard(int direction,float x,float y,float vx,float vy){
        if(front==null||settling)return;
        settling=true;
        // Use the actual release vector. A high-velocity flick is allowed only if
        // the resulting direction obeys the same dominant-axis navigation rule.
        float length=(float)Math.hypot(x,y);
        if(length<dp(1)){x=direction*dp(1);y=0;length=dp(1);}
        final float ux=x/length,uy=y/length;
        final float targetX=ux*Math.max(getWidth()*1.65f,dp(570));
        final float targetY=uy*Math.max(getHeight()*1.65f,dp(690));
        View leaving=front;
        View rising=under;
        int newIndex=index+direction;
        if(!ValueAnimator.areAnimatorsEnabled()){
            index=newIndex;settling=false;showingMeaning=false;render();
            if(listener!=null)listener.onIndex(index);
            return;
        }
        leaving.animate().cancel();
        if(rising!=null){
            rising.animate().cancel();
            rising.animate().scaleX(1f).scaleY(1f).alpha(1f).translationY(-dp(22))
                    .rotation(0f).setDuration(425)
                    .setInterpolator(new OvershootInterpolator(.7f)).start();
        }
        ValueAnimator flight=ValueAnimator.ofFloat(0,1);
        launch=flight;
        final float sx=leaving.getTranslationX(),sy=leaving.getTranslationY(),sr=leaving.getRotation();
        final float wobble=(float)(6*Math.sin(Math.atan2(y,x)));
        flight.setDuration(430);
        flight.setInterpolator(new PathInterpolator(.24f,.0f,.34f,1f));
        flight.addUpdateListener(a->{
            float p=(float)a.getAnimatedValue();
            leaving.setTranslationX(sx+(targetX-sx)*p);
            leaving.setTranslationY(sy+(targetY-sy)*p-(float)(Math.sin(Math.PI*p)*dp(15)));
            leaving.setRotation(sr+(direction*10+wobble-sr)*p+(float)(Math.sin(2*Math.PI*p)*2*(1-p)));
            leaving.setAlpha(p<.65f?1f:Math.max(0f,1f-(p-.65f)/.35f));
            leaving.setScaleX(.985f-.11f*p);leaving.setScaleY(.985f-.11f*p);
        });
        flight.addListener(new AnimatorListenerAdapter(){
            private boolean ended=false;
            @Override public void onAnimationEnd(Animator a){
                if(ended||launch!=flight)return;
                ended=true;launch=null;
                index=newIndex;settling=false;showingMeaning=false;
                render();
                if(listener!=null)listener.onIndex(index);
            }
        });
        flight.start();
    }
    public void step(int direction){
        if(settling||items.isEmpty())return;
        if(index+direction<0||index+direction>=items.size()){
            springBack();return;
        }
        updateBehind(direction,0);
        launchCard(direction,direction*dp(125),0,0,0);
    }
    public int index(){return index;}
    public void dispose(){releaseTracker();if(launch!=null){launch.cancel();launch=null;}}
    @Override protected void onDetachedFromWindow(){dispose();super.onDetachedFromWindow();}
}
