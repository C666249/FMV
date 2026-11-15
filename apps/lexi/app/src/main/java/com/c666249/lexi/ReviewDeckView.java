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
    private ValueAnimator landing;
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
        all.addView(header,new LinearLayout.LayoutParams(-1,dp(34)));
        progress=label("",13,FOREST,true);
        header.addView(progress,new LinearLayout.LayoutParams(0,-1,1));

        canvas=new FrameLayout(ctx);
        canvas.setClipChildren(false);canvas.setClipToPadding(false);
        LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(-1,0,1);
        slot.setMargins(dp(2),dp(11),dp(2),dp(18));
        all.addView(canvas,slot);
        hint=label("",12,0xff888c85,false);hint.setGravity(Gravity.CENTER);
        all.addView(hint,new LinearLayout.LayoutParams(-1,dp(24)));
        render();
    }
    private static int deltaFor(float x,float y){
        return DeckPhysics.direction(x,y);
    }
    /** Deterministic motion model used in source-side regression tests. */
    public static int navigate(int index,int size,float dx,float dy){
        return DeckPhysics.navigate(index,size,dx,dy);
    }
    /** Visible paper edges are decorative only, never fake duplicate words. */
    private void addPaperDepth(){
        for(int depth=2;depth<=4;depth++){
            View sheet=new View(getContext());
            sheet.setBackground(sheet(0xfffaf9f5,23,0xffd8d9d2));
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);
            p.setMargins(dp(4+depth*4),dp(4),dp(4+depth*4),dp(16));
            canvas.addView(sheet,0,p);
            sheet.setTranslationY(dp(depth*13));
            sheet.setScaleX(1-depth*.021f);
            sheet.setScaleY(1-depth*.020f);
            sheet.setRotation(depth%2==0?.65f:-.7f);
            sheet.setAlpha(.96f);
            sheet.setElevation(dp(1));
        }
    }
    private FrameLayout nextCard(int direction) {
        int nextIndex=index+direction;
        if(nextIndex<0||nextIndex>=items.size())return null;
        FrameLayout next=createCard(items.get(nextIndex),false);
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);
        p.setMargins(dp(12),dp(7),dp(12),dp(8));
        canvas.addView(next,p);
        next.setScaleX(.975f);next.setScaleY(.975f);
        next.setTranslationY(dp(22));next.setRotation(.5f*direction);
        next.setAlpha(1f);next.setElevation(dp(3));
        return next;
    }
    private void render(){
        if(canvas==null)return;
        if(launch!=null){ValueAnimator prior=launch;launch=null;prior.cancel();}
        if(landing!=null){ValueAnimator previous=landing;landing=null;previous.cancel();}
        canvas.removeAllViews();
        under=null;answer=null;dragDirection=0;
        if(items.isEmpty()){
            progress.setText("没有待复习的单词");hint.setText("");return;
        }
        progress.setText(String.format(java.util.Locale.ROOT,"%02d / %02d",index+1,items.size()));
        hint.setText("");
        addPaperDepth();
        int side=index+1<items.size()?1:-1;
        if(index+side>=0&&index+side<items.size()){
            under=nextCard(side);dragDirection=side;
        }
        FrameLayout main=createCard(items.get(index),true);
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);
        p.setMargins(dp(4),0,dp(4),dp(16));
        canvas.addView(main,p);
        front=main;
        front.setOnTouchListener(this::touchCard);
    }
    private FrameLayout front;
    private FrameLayout createCard(Word word,boolean active){
        FrameLayout card=new FrameLayout(getContext());
        card.setBackground(sheet(0xfffaf9f5,23,0xffd8d9d2));
        card.setElevation(dp(active?9:4));
        LinearLayout paper=new LinearLayout(getContext());paper.setOrientation(1);
        paper.setGravity(Gravity.TOP);
        paper.setPadding(dp(25),dp(28),dp(25),dp(20));
        card.addView(paper,new FrameLayout.LayoutParams(-1,-1));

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
        TextView cn=label("",16,INK,false);
        cn.setLineSpacing(dp(5),1.04f);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,0,1f);
        cp.topMargin=dp(16);
        paper.addView(cn,cp);
        card.setTag(cn);
        if(active)answer=cn;
        return card;
    }
    private float rubber(float x){return (float)(Math.signum(x)*dp(155)*(1-Math.exp(-Math.abs(x)/dp(170))));}
    private void updateBehind(int direction,float progress){
        if(items.isEmpty())return;
        int other=index+direction;
        if(other<0||other>=items.size())return;
        if(direction!=dragDirection||under==null){
            if(under!=null&&under.getParent()==canvas)canvas.removeView(under);
            // Put the newly chosen neighbor above the decorative paper, below front.
            under=createCard(items.get(other),false);
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);
            p.setMargins(dp(12),dp(7),dp(12),dp(8));
            canvas.addView(under,canvas.indexOfChild(front),p);
            dragDirection=direction;
            under.setScaleX(.975f);under.setScaleY(.975f);
            under.setTranslationY(dp(22));
            under.setRotation(direction*.5f);
        }
        float p=Math.max(0f,Math.min(1f,progress));
        float curve=(float)(1-Math.pow(1-p,2));
        under.setScaleX(.975f+.025f*curve);
        under.setScaleY(.975f+.025f*curve);
        under.setTranslationY(dp(22)*(1-curve));
        under.setRotation(direction*.5f*(1-curve));
        under.setAlpha(1f);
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
                hint.setText(edge?"已到边界":"");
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
        String text=showingMeaning?items.get(index).chinese:"";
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
                .withEndAction(()->{settling=false;hint.setText("");}).start();
        if(under!=null)under.animate().alpha(.70f).translationY(0).scaleX(.94f).scaleY(.94f)
                .setDuration(340).setInterpolator(new OvershootInterpolator(.4f)).start();
    }
    /**
     * Keep the rising card itself alive. Older builds called render() after flight,
     * discarding the already visible back card and rebuilding a hard-snapping front.
     * That was the precise source of the perceived flicker.
     */
    private void promoteExistingCard(View leaving,View rising,int newIndex){
        if(leaving.getParent()==canvas)canvas.removeView(leaving);
        // Stop the old rise at its exact presentation pose, then continue flowing
        // into the front slot without any zeroing / overshoot / reverse motion.
        if(rising!=null)rising.animate().cancel();
        if(!(rising instanceof FrameLayout)||rising.getParent()!=canvas){
            index=newIndex;settling=false;showingMeaning=false;
            render();if(listener!=null)listener.onIndex(index);return;
        }
        for(int i=canvas.getChildCount()-1;i>=0;i--){
            View child=canvas.getChildAt(i);
            if(child!=rising)canvas.removeViewAt(i);
        }
        index=newIndex;showingMeaning=false;dragDirection=0;
        front=(FrameLayout)rising;
        under=null;
        answer=(TextView)front.getTag();
        if(answer!=null){answer.setText("");answer.setAlpha(1f);answer.setTranslationY(0);}
        front.setElevation(dp(9));
        front.setOnTouchListener(this::touchCard);
        progress.setText(String.format(java.util.Locale.ROOT,"%02d / %02d",index+1,items.size()));
        hint.setText("");
        if(listener!=null)listener.onIndex(index);

        // Keep the promoted front alive; create new layered paper underneath.
        addPaperDepth();
        int side=index+1<items.size()?1:-1;
        if(index+side>=0&&index+side<items.size()){
            under=createCard(items.get(index+side),false);
            FrameLayout.LayoutParams backParams=new FrameLayout.LayoutParams(-1,-1);
            backParams.setMargins(dp(12),dp(7),dp(12),dp(8));
            canvas.addView(under,canvas.indexOfChild(front),backParams);
            dragDirection=side;
            under.setScaleX(.92f);under.setScaleY(.92f);
            under.setTranslationY(dp(39));under.setAlpha(0);
            under.setRotation(side*.9f);
            under.animate().alpha(1).translationY(dp(22))
                    .scaleX(.975f).scaleY(.975f).rotation(side*.5f)
                    .setDuration(560)
                    .setInterpolator(new PathInterpolator(.18f,.78f,.28f,1f)).start();
        }
        // Flow the same rising card through its current geometry to the front slot.
        // The velocity softens continuously; there is no spring, bounce or reversal.
        FrameLayout.LayoutParams current=(FrameLayout.LayoutParams)front.getLayoutParams();
        final int left=current.leftMargin,top=current.topMargin,right=current.rightMargin,bottom=current.bottomMargin;
        final float y0=front.getTranslationY(),scale0=front.getScaleX();
        final float rotation0=front.getRotation();
        if(!ValueAnimator.areAnimatorsEnabled()){
            current.setMargins(dp(4),0,dp(4),dp(16));front.setLayoutParams(current);
            front.setScaleX(1);front.setScaleY(1);
            front.setTranslationY(0);front.setRotation(0);settling=false;return;
        }
        ValueAnimator settle=ValueAnimator.ofFloat(0,1);
        landing=settle;settle.setDuration(560);
        settle.setInterpolator(new PathInterpolator(.18f,.76f,.30f,1f));
        settle.addUpdateListener(a->{
            if(landing!=settle||front!=rising)return;
            float ease=(float)a.getAnimatedValue();
            FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)front.getLayoutParams();
            p.leftMargin=Math.round(left+(dp(4)-left)*ease);
            p.topMargin=Math.round(top*(1-ease));
            p.rightMargin=Math.round(right+(dp(4)-right)*ease);
            p.bottomMargin=Math.round(bottom+(dp(16)-bottom)*ease);
            front.setLayoutParams(p);
            float base=scale0+(1-scale0)*ease;
            front.setScaleX(base);front.setScaleY(base);
            front.setTranslationY(y0*(1-ease));
            front.setRotation(rotation0*(1-ease));
        });
        settle.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(landing!=settle)return;
                landing=null;
                FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)front.getLayoutParams();
                p.setMargins(dp(4),0,dp(4),dp(16));front.setLayoutParams(p);
                front.setScaleX(1);front.setScaleY(1);front.setRotation(0);
                front.setTranslationY(0);front.setAlpha(1f);settling=false;
            }
        });
        settle.start();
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
            rising.animate().scaleX(1f).scaleY(1f).alpha(1f)
                    .translationY(Math.max(0f,rising.getTranslationY()-dp(6)))
                    .rotation(0f).setDuration(430)
                    .setInterpolator(new PathInterpolator(.20f,.72f,.30f,1f)).start();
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
                promoteExistingCard(leaving,rising,newIndex);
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
    public void dispose(){
        releaseTracker();
        if(launch!=null){ValueAnimator previous=launch;launch=null;previous.cancel();}
        if(landing!=null){ValueAnimator previous=landing;landing=null;previous.cancel();}
    }
    @Override protected void onDetachedFromWindow(){dispose();super.onDetachedFromWindow();}
}
