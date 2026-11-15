package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * FMV-NAV-LEDGER-TAB-001:
 * one shared thumb, sine stretch, directional recoil, live retarget.
 * Visual port from personal-app-stack motion spec; no business/data logic.
 */
public final class ElasticTabBar extends FrameLayout {
    public interface Listener { void onSelected(int index); }
    private final View thumb;
    private final TextView[] labels=new TextView[4];
    private final Listener listener;
    private ValueAnimator animator;
    private int selected=0;
    private boolean colored=true;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color, int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }
    public ElasticTabBar(Context ctx, Listener onSelect) {
        super(ctx);
        listener=onSelect;
        setLayerType(View.LAYER_TYPE_HARDWARE,null);
        setBackground(bg(0xfffbfaf6,24));
        setElevation(dp(4));
        setClipChildren(false);setClipToPadding(false);
        thumb=new View(ctx);
        thumb.setBackground(bg(0xffe1e8e1,18));
        addView(thumb,new FrameLayout.LayoutParams(dp(100),dp(52),Gravity.TOP|Gravity.LEFT));
        LinearLayout row=new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(-1,-1);
        rp.leftMargin=dp(8);rp.rightMargin=dp(8);rp.topMargin=dp(8);rp.bottomMargin=dp(8);
        addView(row,rp);
        String[] names={"查词","生词本","学习","收藏"};
        for(int i=0;i<4;i++){
            final int index=i;
            TextView tv=new TextView(ctx);
            tv.setText(names[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(13);
            tv.setTypeface(null,i==selected?1:0);
            tv.setTextColor(i==selected?0xff2c5d50:0xff81877e);
            tv.setClickable(true);
            tv.setContentDescription(names[i]+"标签");
            tv.setOnClickListener(v->{
                if(index==selected) return;
                change(index,true);
                if(listener!=null)listener.onSelected(index);
            });
            row.addView(tv,new LinearLayout.LayoutParams(0,-1,1));
            labels[i]=tv;
        }
        post(this::snap);
    }
    private float slot(){return (getWidth()-dp(16))/4f;}
    private float centerFor(int index){return dp(8)+slot()*(index+.5f);}
    private void updateLabels(int idx){
        for(int i=0;i<labels.length;i++){
            labels[i].setTextColor(i==idx?0xff2c5d50:0xff81877e);
            labels[i].setTypeface(null,i==idx?1:0);
        }
    }
    private void setThumb(float x,float width) {
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)thumb.getLayoutParams();
        lp.width=Math.round(Math.max(dp(34),width));
        lp.height=dp(52);
        lp.topMargin=dp(8);
        thumb.setLayoutParams(lp);
        thumb.setX(x);
    }
    private void snap(){
        if(getWidth()==0)return;
        float w=slot();
        setThumb(centerFor(selected)-w/2,w);
        thumb.setScaleY(1);
        updateLabels(selected);
    }
    public void select(int idx, boolean withMotion){change(idx,withMotion);}
    private void change(int idx, boolean withMotion) {
        if(idx<0||idx>=4)return;
        if(animator!=null){animator.cancel();animator=null;}
        if(getWidth()==0){selected=idx;post(this::snap);return;}
        float startX=thumb.getX(),startW=thumb.getWidth();
        if(startW<=0){startW=slot();startX=centerFor(selected)-startW/2;}
        float startCenter=startX+startW/2;
        float targetCenter=centerFor(idx);
        float targetWidth=slot();
        final float initialWidth=startW;
        float travel=targetCenter-startCenter;
        selected=idx;
        if(!withMotion||!ValueAnimator.areAnimatorsEnabled()){
            snap();return;
        }
        animator=ValueAnimator.ofFloat(0,1);
        animator.setDuration(420);
        animator.addUpdateListener(a->{
            float p=(float)a.getAnimatedValue();
            double ease=1-Math.pow(1-p,3);
            double bulge=Math.sin(Math.PI*p)*Math.min(dp(25),Math.abs(travel)*.24);
            double recoil=Math.sin(2*Math.PI*p)*(1-p)*travel*.045;
            float center=(float)(startCenter+travel*ease+recoil);
            float w=(float)(initialWidth+(targetWidth-initialWidth)*ease+bulge);
            setThumb(center-w/2,w);
            thumb.setScaleY((float)(1-.045*Math.sin(Math.PI*p)));
            if(p>=.60f)updateLabels(selected);
        });
        final ValueAnimator instance=animator;
        animator.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(animator==instance){animator=null;snap();}
            }
        });
        animator.start();
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
        super.onSizeChanged(w,h,oldw,oldh);
        if(oldw!=w){if(animator!=null)animator.cancel();post(this::snap);}
    }
}
