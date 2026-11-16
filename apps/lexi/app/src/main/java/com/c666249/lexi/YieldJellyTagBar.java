package com.c666249.lexi;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * FMV-TAG-YIELD-JELLY-001
 * A real shared selection capsule with animated width, position and restrained
 * stretch. Neighbour labels move to make room (not just a color swap).
 * Motion is monotonic; no overshoot or overshooting spring.
 */
public final class YieldJellyTagBar extends FrameLayout {
    public interface Listener {void onSelect(int tab);}
    private final String[] names={"释义","英文","例句","拓展"};
    private final TextView[] labels=new TextView[4];
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds=new RectF();
    private final ArgbEvaluator colorBlend=new ArgbEvaluator();
    private final int ink=0xff2d6958;
    private final int secondary=0xff88938a;
    private final int activeFill=0xffe0ece2;
    private final Listener listener;
    private int selected;
    private int fromIndex;
    private int toIndex;
    private float progress=1f;
    private ValueAnimator moving;
    private float[] frozenCenters;
    private float frozenPillCenter;
    private float frozenPillWidth;
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    public YieldJellyTagBar(Context context,int initial,Listener callback){
        super(context);
        listener=callback;selected=Math.max(0,Math.min(3,initial));
        fromIndex=toIndex=selected;
        setWillNotDraw(false);
        setClipChildren(false);
        setClipToPadding(false);
        for(int i=0;i<4;i++){
            final int pos=i;
            TextView item=new TextView(context);
            labels[i]=item;
            item.setGravity(Gravity.CENTER);
            item.setText(names[i]);
            item.setTextSize(13);
            item.setIncludeFontPadding(false);
            item.setTextColor(i==selected?ink:secondary);
            item.setTypeface(null,i==selected?1:0);
            item.setContentDescription("查看"+names[i]);
            item.setFocusable(true);
            item.setClickable(true);
            item.setOnClickListener(v->select(pos,true));
            addView(item,new FrameLayout.LayoutParams(dp(71),dp(42)));
        }
        setBackgroundColor(0x00000000);
    }
    private float[] centersFor(int active){
        return YieldJellyGeometry.centers(active,
                Math.max(0,getWidth()-dp(8)),dp(4));
    }
    private float pillWidth(int active){
        return YieldJellyGeometry.pillWidth(Math.max(0,getWidth()-dp(8)),dp(7));
    }
    private float lerp(float a,float b,float t){return a+(b-a)*t;}
    public int current(){return selected;}
    public void select(int index,boolean animate){
        if(index<0||index>=4||index==selected)return;
        if(moving!=null){moving.cancel();moving=null;}
        // Capture the displayed positions, even when the user taps again
        // before the previous movement has finished.
        frozenCenters=new float[4];
        for(int i=0;i<4;i++)frozenCenters[i]=labels[i].getX()+labels[i].getWidth()/2f;
        if(getWidth()==0)frozenCenters=centersFor(selected);
        frozenPillCenter=displayPillCenter;
        frozenPillWidth=displayPillWidth;
        fromIndex=selected;
        toIndex=index;
        selected=index;
        if(listener!=null)listener.onSelect(index);
        labels[index].performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if(!animate||!ValueAnimator.areAnimatorsEnabled()||getWidth()<=0){
            progress=1f;fromIndex=toIndex=index;
            frozenCenters=null;
            updateGeometry();invalidate();return;
        }
        progress=0f;
        for(TextView text:labels)text.animate().cancel();
        labels[index].animate().scaleX(.94f).scaleY(.95f).setDuration(90)
                .withEndAction(()->labels[index].animate()
                        .scaleX(1f).scaleY(1f).setDuration(225)
                        .setInterpolator(new PathInterpolator(.2f,.75f,.25f,1f)).start()).start();
        ValueAnimator a=ValueAnimator.ofFloat(0,1);
        moving=a;
        a.setDuration(365);
        a.setInterpolator(new PathInterpolator(.16f,.77f,.23f,1f));
        a.addUpdateListener(v->{
            progress=(float)v.getAnimatedValue();
            updateGeometry();
            invalidate();
        });
        a.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator ignored){
                if(moving!=a)return;
                moving=null;frozenCenters=null;progress=1f;
                updateGeometry();invalidate();
            }
        });
        a.start();
    }
    private float displayPillCenter,displayPillWidth;
    private void updateGeometry(){
        if(getWidth()<=0)return;
        float[] finish=centersFor(selected);
        float[] start=frozenCenters!=null?frozenCenters:finish;
        float t=progress;
        for(int i=0;i<labels.length;i++){
            TextView item=labels[i];
            float center=lerp(start[i],finish[i],t);
            // A slight, decaying lateral 'make room' ripple on neighbouring
            // tabs. It does not move beyond a new stable position.
            if(frozenCenters!=null&&i!=selected&&i!=fromIndex){
                center+=(i<selected?-1:1)*dp(2)*Math.sin(Math.PI*t);
            }
            item.setX(center-item.getWidth()/2f);
            item.setY((getHeight()-item.getHeight())/2f);
            float emphasis=i==selected?t:(i==fromIndex?1-t:0);
            item.setTextColor((int)colorBlend.evaluate(emphasis,secondary,ink));
            item.setSelected(i==selected);
            item.setContentDescription((i==selected?"已选中 ":"查看 ")+names[i]);
            if(t>=.99f)item.setTypeface(null,i==selected?1:0);
        }
        float targetCenter=finish[selected];
        float targetWidth=pillWidth(selected);
        displayPillCenter=lerp(frozenCenters==null?targetCenter:frozenPillCenter,targetCenter,t);
        displayPillWidth=lerp(frozenCenters==null?targetWidth:frozenPillWidth,targetWidth,t);
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
        super.onSizeChanged(w,h,oldw,oldh);
        if(moving!=null){moving.cancel();moving=null;}
        progress=1f;frozenCenters=null;
        updateGeometry();
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){
        super.onLayout(changed,left,top,right,bottom);
        // Child widths are unavailable in onSizeChanged on some MagicOS builds.
        if(moving==null)updateGeometry();
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        if(getWidth()<=0)return;
        float center=displayPillCenter;
        float stretch=moving==null?0f:.095f*(float)Math.sin(Math.PI*progress);
        float width=displayPillWidth*(1+stretch);
        float top=dp(3),bottom=getHeight()-dp(3);
        bounds.set(center-width/2f,top,center+width/2f,bottom);
        fill.setShader(new LinearGradient(bounds.left,bounds.top,bounds.right,bounds.bottom,
                new int[]{0xffdfece2,0xffe9f2e8,0xffdfeae0},
                null,Shader.TileMode.CLAMP));
        canvas.drawRoundRect(bounds,dp(15),dp(15),fill);
        fill.setShader(null);
        outline.setColor(0xffc5d9ca);
        outline.setStrokeWidth(dp(1));
        outline.setStyle(Paint.Style.STROKE);
        canvas.drawRoundRect(bounds,dp(15),dp(15),outline);
        outline.setStyle(Paint.Style.FILL);
    }
    @Override protected void onDetachedFromWindow(){
        if(moving!=null){moving.cancel();moving=null;}
        for(TextView t:labels)t.animate().cancel();
        super.onDetachedFromWindow();
    }
}
