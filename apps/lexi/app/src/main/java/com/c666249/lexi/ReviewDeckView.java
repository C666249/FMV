package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * FMV-STUDY-DECK-360-001 v1.5:
 * - Top card straight, at least four visible clockwise-fanned paper layers;
 * - Next: release top along actual 360-degree vector, same behind-card glides
 *   upward while gradually straightening, with NO overshoot;
 * - Previous: top returns down into stack while the real previous card moves
 *   to the foreground. Never eject the front for a backward operation;
 * - One subtle OS-respecting haptic tick per committed navigation.
 * Decorative paper edges never claim to be additional vocabulary entries.
 */
public final class ReviewDeckView extends FrameLayout {
    public static final class Word {
        public final String word,chinese,ipa;
        public Word(String word,String chinese,String ipa){
            this.word=word;this.chinese=chinese;this.ipa=ipa;
        }
    }
    public interface Listener {void onIndex(int index);}
    private static final int INK=0xff222824,FOREST=0xff275b4e;
    private static final int PAPER=0xfffaf9f5,OUTLINE=0xffd8d9d2;
    private static final int FAN_COUNT=4;
    private static final float BACK_SCALE=.975f;
    private static final float BACK_ANGLE=3.4f;
    private final List<Word> items=new ArrayList<>();
    private final List<View> fan=new ArrayList<>();
    private final Listener listener;
    private FrameLayout canvas,front,under;
    private TextView progress,hint,answer;
    private int index,underDirection;
    private boolean showingMeaning,dragging,settling;
    private float startRawX,startRawY,dx,dy;
    private VelocityTracker velocity;
    private ValueAnimator transition;
    private int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
    private GradientDrawable paper(){
        GradientDrawable d=new GradientDrawable();
        d.setColor(PAPER);d.setCornerRadius(dp(23));d.setStroke(dp(1),OUTLINE);
        return d;
    }
    private TextView text(String value,int sp,int color,boolean bold){
        TextView tv=new TextView(getContext());
        tv.setText(value);tv.setTextSize(sp);tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER_VERTICAL);tv.setIncludeFontPadding(false);
        if(bold)tv.setTypeface(null,1);
        return tv;
    }
    private FrameLayout.LayoutParams cardLayout(){
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-1);
        // Larger margins leave room for the clockwise-fanned page corners.
        p.setMargins(dp(19),dp(8),dp(42),dp(43));
        return p;
    }
    public ReviewDeckView(Context context,List<Word> input,int initial,Listener onIndex){
        super(context);listener=onIndex;
        items.addAll(input);
        index=Math.max(0,Math.min(initial,Math.max(0,items.size()-1)));
        setClipChildren(false);setClipToPadding(false);
        LinearLayout column=new LinearLayout(context);column.setOrientation(LinearLayout.VERTICAL);
        addView(column,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout line=new LinearLayout(context);line.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(line,new LinearLayout.LayoutParams(-1,dp(35)));
        progress=text("",13,FOREST,true);
        line.addView(progress,new LinearLayout.LayoutParams(0,-1,1));
        canvas=new FrameLayout(context);
        canvas.setClipChildren(false);canvas.setClipToPadding(false);
        LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(-1,0,1f);
        slot.setMargins(dp(2),dp(12),dp(2),dp(51));
        column.addView(canvas,slot);
        hint=text("",12,0xff848a80,false);hint.setGravity(Gravity.CENTER);
        column.addView(hint,new LinearLayout.LayoutParams(-1,dp(23)));
        render();
    }
    public static int navigate(int i,int count,float x,float y){
        return DeckPhysics.navigate(i,count,x,y);
    }
    private void setProgress(){
        if(items.isEmpty()){progress.setText("00 / 00");return;}
        progress.setText(String.format(Locale.ROOT,"%02d / %02d",index+1,items.size()));
    }
    private void addFan(){
        fan.clear();
        // Farthest paper first: 14°, 11°, 8°, 5°. Real next/previous card
        // sits at 3.4°. Front stays at 0°. All share one fixed fill color.
        for(int depth=FAN_COUNT;depth>=1;depth--){
            View leaf=new View(getContext());
            leaf.setBackground(paper());
            canvas.addView(leaf,0,cardLayout());
            leaf.setPivotX(0); // pivot is reset to the CENTER once measured
            final int distance=depth;
            leaf.post(()->{
                leaf.setPivotX(leaf.getWidth()*.5f);
                leaf.setPivotY(leaf.getHeight()*.5f);
            });
            applyFanPose(leaf,depth);
            leaf.setElevation(dp(1));
            leaf.setContentDescription("卡片堆叠装饰");
            fan.add(leaf);
        }
    }
    private void applyFanPose(View sheet,int depth){
        sheet.setRotation(2.8f+depth*2.65f);
        sheet.setScaleX(1f-depth*.017f);
        sheet.setScaleY(1f-depth*.014f);
        sheet.setTranslationX(dp(2+depth*3.0f));
        sheet.setTranslationY(dp(3+depth*6.0f));
        sheet.setAlpha(1f);
    }
    private void fanFlow(float fraction,int direction){
        // Rotation of the rest of the stack is a tiny, smooth page-flow wave.
        // The exposed front card itself never rebounds or overshoots.
        float pulse=(float)Math.sin(Math.PI*fraction);
        for(int i=0;i<fan.size();i++){
            View leaf=fan.get(i);
            int depth=FAN_COUNT-i;
            leaf.setRotation(2.8f+depth*2.65f-(direction>0?1f:1.8f)*pulse);
            leaf.setTranslationY(dp(3+depth*6.0f)-dp(2.2f)*pulse);
        }
    }
    private void applyBackPose(View v){
        if(v==null)return;
        v.setTranslationX(dp(6));v.setTranslationY(dp(12));
        v.setScaleX(BACK_SCALE);v.setScaleY(BACK_SCALE);
        v.setRotation(BACK_ANGLE);v.setAlpha(1f);v.setElevation(dp(4));
    }
    private FrameLayout createCard(Word item){
        FrameLayout card=new FrameLayout(getContext());
        card.setBackground(paper());
        card.setClipToPadding(false);
        LinearLayout content=new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(25),dp(26),dp(25),dp(22));
        card.addView(content,new FrameLayout.LayoutParams(-1,-1));
        View rule=new View(getContext());rule.setBackgroundColor(0xffd7dbd3);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(1));
        rp.topMargin=dp(18);content.addView(rule,rp);
        TextView title=text(item.word,item.word.length()>18?25:34,INK,true);
        content.addView(title,new LinearLayout.LayoutParams(-1,dp(93)));
        if(item.ipa!=null&&!item.ipa.isEmpty())
            content.addView(text(item.ipa,14,0xff6b7770,false));
        View divider=new View(getContext());divider.setBackgroundColor(0xffd7dbd3);
        LinearLayout.LayoutParams dpLine=new LinearLayout.LayoutParams(-1,dp(1));
        dpLine.topMargin=dp(20);content.addView(divider,dpLine);
        TextView meaning=text("",16,INK,false);
        meaning.setLineSpacing(dp(5),1.04f);
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,0,1f);
        mp.topMargin=dp(16);content.addView(meaning,mp);
        card.setTag(meaning);
        card.setContentDescription("单词 "+item.word+"，点击显示或隐藏中文释义");
        return card;
    }
    private FrameLayout createBehind(int direction){
        int candidate=index+direction;
        if(candidate<0||candidate>=items.size())return null;
        FrameLayout view=createCard(items.get(candidate));
        canvas.addView(view,canvas.indexOfChild(front)>=0?canvas.indexOfChild(front):canvas.getChildCount(),cardLayout());
        applyBackPose(view);
        underDirection=direction;
        return view;
    }
    private void ensureUnder(int direction){
        if(direction==underDirection&&under!=null&&under.getParent()==canvas)return;
        if(under!=null){
            under.animate().cancel();
            if(under.getParent()==canvas)canvas.removeView(under);
        }
        under=null;underDirection=0;
        if(index+direction>=0&&index+direction<items.size())
            under=createBehind(direction);
    }
    private void render(){
        stopTransition();
        if(front!=null)front.animate().cancel();
        if(under!=null)under.animate().cancel();
        canvas.removeAllViews();fan.clear();front=null;under=null;answer=null;
        showingMeaning=false;dragging=false;underDirection=0;settling=false;
        setProgress();hint.setText("");
        if(items.isEmpty())return;
        addFan();
        front=createCard(items.get(index));
        canvas.addView(front,cardLayout());
        front.setElevation(dp(9));
        answer=(TextView)front.getTag();
        front.setOnTouchListener(this::touch);
        int defaultDirection=(index+1<items.size())?1:-1;
        ensureUnder(defaultDirection);
    }
    private float elastic(float n){
        return (float)(Math.signum(n)*dp(154)*(1-Math.exp(-Math.abs(n)/dp(170))));
    }
    private void moveBehind(int direction,float progressFraction){
        if(index+direction<0||index+direction>=items.size())return;
        ensureUnder(direction);
        if(under==null)return;
        float p=Math.max(0f,Math.min(1f,progressFraction));
        float e=1f-(1f-p)*(1f-p);
        under.setTranslationX(dp(6)*(1-e));
        under.setTranslationY(dp(12)*(1-e));
        under.setRotation(BACK_ANGLE*(1-e));
        under.setScaleX(BACK_SCALE+(1-BACK_SCALE)*e);
        under.setScaleY(BACK_SCALE+(1-BACK_SCALE)*e);
    }
    private boolean touch(View view,MotionEvent event){
        if(settling)return true;
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                startRawX=event.getRawX();startRawY=event.getRawY();
                dx=dy=0;dragging=false;
                if(velocity!=null)velocity.recycle();
                velocity=VelocityTracker.obtain();velocity.addMovement(event);
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if(velocity!=null)velocity.addMovement(event);
                dx=event.getRawX()-startRawX;dy=event.getRawY()-startRawY;
                if(Math.hypot(dx,dy)>dp(7))dragging=true;
                if(!dragging)return true;
                int direction=DeckPhysics.direction(dx,dy);
                boolean allowed=DeckPhysics.canMove(index,items.size(),direction);
                float x=allowed?dx:elastic(dx)*.23f;
                float y=allowed?dy:elastic(dy)*.23f;
                front.setTranslationX(x);front.setTranslationY(y);
                front.setRotation(Math.max(-13f,Math.min(13f,(x/dp(290))*10f+(y/dp(450))*4f)));
                front.setScaleX(.988f);front.setScaleY(.988f);
                if(allowed)moveBehind(direction,(float)Math.hypot(dx,dy)/dp(250));
                hint.setText(allowed?"":"已到边界");
                return true;
            case MotionEvent.ACTION_CANCEL:
                recycleVelocity();restoreCurrent();return true;
            case MotionEvent.ACTION_UP:
                if(velocity!=null)velocity.addMovement(event);
                float vx=0,vy=0;
                if(velocity!=null){
                    velocity.computeCurrentVelocity(1000);
                    vx=velocity.getXVelocity();vy=velocity.getYVelocity();
                }
                recycleVelocity();
                if(!dragging){reveal();return true;}
                int chosen=DeckPhysics.direction(dx,dy);
                boolean commit=DeckPhysics.shouldCommit(index,items.size(),dx,dy,vx,vy,
                        getResources().getDisplayMetrics().density);
                if(commit)navigateCard(chosen,dx,dy);
                else restoreCurrent();
                return true;
        }
        return true;
    }
    private void recycleVelocity(){if(velocity!=null){velocity.recycle();velocity=null;}}
    private void reveal(){
        if(answer==null||items.isEmpty())return;
        showingMeaning=!showingMeaning;
        final String next=showingMeaning?items.get(index).chinese:"";
        final TextView content=answer;
        content.animate().cancel();
        content.animate().alpha(.14f).setDuration(95).withEndAction(()->{
            if(answer!=content)return;
            content.setText(next);
            content.animate().alpha(1f).setDuration(215).start();
        }).start();
    }
    private void restoreCurrent(){
        if(front==null)return;
        if(!ValueAnimator.areAnimatorsEnabled()){
            front.setTranslationX(0);front.setTranslationY(0);front.setRotation(0);
            front.setScaleX(1);front.setScaleY(1);
            if(under!=null)applyBackPose(under);
            hint.setText("");settling=false;return;
        }
        settling=true;
        front.animate().cancel();
        front.animate().translationX(0).translationY(0).rotation(0)
                .scaleX(1).scaleY(1).setDuration(315)
                .setInterpolator(new OvershootInterpolator(.35f))
                .withEndAction(()->{settling=false;hint.setText("");}).start();
        if(under!=null){
            under.animate().cancel();
            under.animate().translationX(dp(6)).translationY(dp(12))
                    .scaleX(BACK_SCALE).scaleY(BACK_SCALE).rotation(BACK_ANGLE)
                    .setDuration(315).setInterpolator(new PathInterpolator(.2f,.8f,.3f,1f)).start();
        }
    }
    private void hapticTick(){
        // Respect system haptic settings; no raw buzz, no feedback during drag.
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }
    private void stopTransition(){
        if(transition!=null){
            ValueAnimator prior=transition;transition=null;prior.cancel();
        }
    }
    private void navigateCard(int direction,float x,float y){
        if(settling||!DeckPhysics.canMove(index,items.size(),direction))return;
        ensureUnder(direction);
        if(under==null)return;
        hapticTick();
        if(!ValueAnimator.areAnimatorsEnabled()){
            index+=direction;render();if(listener!=null)listener.onIndex(index);return;
        }
        settling=true;
        front.animate().cancel();under.animate().cancel();
        if(direction>0)flyForward(x,y);
        else flowBackward();
    }
    private static float monotone(float t){
        float clamped=Math.max(0,Math.min(1,t));
        return 1f-(float)Math.pow(1f-clamped,2.35);
    }
    private void flyForward(float x,float y){
        final FrameLayout leaving=front,rising=under;
        float distance=(float)Math.hypot(x,y);
        if(distance<1){x=dp(130);y=-dp(35);distance=(float)Math.hypot(x,y);}
        final float ux=x/distance,uy=y/distance;
        final float sx=leaving.getTranslationX(),sy=leaving.getTranslationY();
        final float sr=leaving.getRotation(),ss=leaving.getScaleX();
        final float ix=rising.getTranslationX(),iy=rising.getTranslationY();
        final float ir=rising.getRotation(),is=rising.getScaleX();
        final float far=Math.max(dp(650),Math.max(getWidth(),getHeight())*1.8f);
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f);
        transition=a;a.setDuration(615);
        a.addUpdateListener(v->{
            if(transition!=a)return;
            float t=(float)v.getAnimatedValue();
            float e=monotone(t),flight=t*t*(2f-t);
            leaving.setTranslationX(sx+(ux*far-sx)*flight);
            leaving.setTranslationY(sy+(uy*far-sy)*flight);
            leaving.setRotation(sr+(sr>=0?8f:-8f)*t);
            leaving.setScaleX(ss-.055f*t);leaving.setScaleY(ss-.055f*t);
            leaving.setAlpha(t<.69f?1f:Math.max(0f,(1f-t)/.31f));
            rising.setTranslationX(ix*(1f-e));
            rising.setTranslationY(iy*(1f-e));
            rising.setScaleX(is+(1f-is)*e);
            rising.setScaleY(is+(1f-is)*e);
            rising.setRotation(ir*(1f-e));
            fanFlow(t,1);
        });
        a.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator v){
                if(transition!=a)return;
                transition=null;
                if(leaving.getParent()==canvas)canvas.removeView(leaving);
                index+=1;
                promote(rising,null);
            }
        });
        a.start();
    }
    private void flowBackward(){
        // Reinsert CURRENT top into the stack, then lift PREVIOUS card upward
        // through it. Neither card flies out on a backward action.
        final FrameLayout lowering=front,lifting=under;
        final float sx=lowering.getTranslationX(),sy=lowering.getTranslationY();
        final float sr=lowering.getRotation(),ss=lowering.getScaleX();
        final float ix=lifting.getTranslationX(),iy=lifting.getTranslationY();
        final float ir=lifting.getRotation(),is=lifting.getScaleX();
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f);
        transition=a;a.setDuration(620);
        final boolean[] swapped={false};
        a.addUpdateListener(v->{
            if(transition!=a)return;
            float t=(float)v.getAnimatedValue();
            float e=monotone(t);
            lowering.setTranslationX(sx+(dp(6)-sx)*e);
            lowering.setTranslationY(sy+(dp(12)-sy)*e);
            lowering.setRotation(sr+(BACK_ANGLE-sr)*e);
            lowering.setScaleX(ss+(BACK_SCALE-ss)*e);
            lowering.setScaleY(ss+(BACK_SCALE-ss)*e);
            lifting.setTranslationX(ix*(1-e));
            lifting.setTranslationY(iy*(1-e));
            lifting.setRotation(ir*(1-e));
            lifting.setScaleX(is+(1-is)*e);
            lifting.setScaleY(is+(1-is)*e);
            fanFlow(t,-1);
            if(t>.27f&&!swapped[0]){
                swapped[0]=true;
                lowering.setElevation(dp(3));
                lifting.setElevation(dp(9));
            }
        });
        a.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator v){
                if(transition!=a)return;
                transition=null;
                index-=1;
                // Keep old front as the actual immediate next word in the stack.
                promote(lifting,lowering);
            }
        });
        a.start();
    }
    private void promote(FrameLayout promoted,FrameLayout retainedBehind){
        if(promoted==null||promoted.getParent()!=canvas){
            render();
            if(listener!=null)listener.onIndex(index);
            return;
        }
        front=promoted;
        front.animate().cancel();
        front.setTranslationX(0f);front.setTranslationY(0f);
        front.setRotation(0f);front.setScaleX(1f);front.setScaleY(1f);
        front.setAlpha(1f);front.setElevation(dp(9));
        front.setOnTouchListener(this::touch);
        answer=(TextView)front.getTag();
        if(answer!=null){answer.animate().cancel();answer.setText("");answer.setAlpha(1f);}
        showingMeaning=false;
        under=null;underDirection=0;
        if(retainedBehind!=null&&retainedBehind.getParent()==canvas){
            retainedBehind.animate().cancel();
            retainedBehind.setOnTouchListener(null);
            applyBackPose(retainedBehind);
            under=retainedBehind;underDirection=1;
            under.setElevation(dp(4));
        }else{
            int neighbor=(index+1<items.size())?1:-1;
            ensureUnder(neighbor);
        }
        for(View leaf:fan){
            int depth=FAN_COUNT-fan.indexOf(leaf);
            applyFanPose(leaf,depth);
        }
        setProgress();hint.setText("");
        settling=false;
        if(listener!=null)listener.onIndex(index);
    }
    public void step(int direction){
        if(settling||items.isEmpty())return;
        if(!DeckPhysics.canMove(index,items.size(),direction)){
            restoreCurrent();return;
        }
        float x=direction>0?dp(130):-dp(130);
        float y=direction>0?-dp(40):dp(40);
        navigateCard(direction,x,y);
    }
    public int index(){return index;}
    public void dispose(){
        recycleVelocity();
        stopTransition();
        if(front!=null)front.animate().cancel();
        if(under!=null)under.animate().cancel();
    }
    @Override protected void onDetachedFromWindow(){
        dispose();super.onDetachedFromWindow();
    }
}
