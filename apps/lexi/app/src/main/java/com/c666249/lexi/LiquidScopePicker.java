package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

/**
 * FMV-WK8 inspired, self-contained geometric glass scope expander.
 * Distinct liquid surface, actual width/height growth and staggered items.
 * Pure Android Views, no third-party UI code or text character icons.
 */
public final class LiquidScopePicker {
    public static final class Option {
        public final String key,label;
        public final int count;
        public Option(String key,String label,int count){
            this.key=key;this.label=label;this.count=count;
        }
    }
    public interface Listener {void choose(String key);}
    private final Activity activity;
    private final FrameLayout stage,layer,panel;
    private final LinearLayout contents;
    private final List<Option> options;
    private final String active;
    private final Listener listener;
    private final View veil;
    private final int fullW,fullH;
    private final int atX,atY;
    private boolean closing=false;
    private ValueAnimator heightAnimator;
    private final int ink=0xff27362e,forest=0xff2b6656;
    private int dp(float n){return (int)(activity.getResources().getDisplayMetrics().density*n+.5f);}
    private GradientDrawable glass(int radius) {
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xf9ffffff,0xf2e8f0ea,0xf9fafbf8});
        g.setCornerRadius(dp(radius));
        g.setStroke(dp(1),0xbbe7f0e9);
        return g;
    }
    public static void open(Activity activity,FrameLayout stage,View anchor,
                            List<Option> options,String active,Listener listener){
        if(anchor==null||options==null||options.isEmpty())return;
        new LiquidScopePicker(activity,stage,anchor,options,active,listener);
    }
    private LiquidScopePicker(Activity activity,FrameLayout stage,View anchor,
                              List<Option> options,String active,Listener listener){
        this.activity=activity;this.stage=stage;this.options=options;
        this.active=active;this.listener=listener;
        int[] anchorScreen=new int[2],stageScreen=new int[2];
        anchor.getLocationOnScreen(anchorScreen);stage.getLocationOnScreen(stageScreen);
        atY=Math.max(dp(7),anchorScreen[1]-stageScreen[1]);
        fullW=dp(238);
        fullH=Math.min(dp(350),dp(19+options.size()*48+11));
        atX=Math.max(dp(10),Math.min(stage.getWidth()-fullW-dp(11),
                anchorScreen[0]-stageScreen[0]+anchor.getWidth()-fullW));
        layer=new FrameLayout(activity);layer.setClipChildren(false);
        stage.addView(layer,new FrameLayout.LayoutParams(-1,-1));
        veil=new View(activity);veil.setBackgroundColor(0x270f271f);
        veil.setAlpha(0f);layer.addView(veil,new FrameLayout.LayoutParams(-1,-1));
        veil.setOnClickListener(v->close(null));
        panel=new FrameLayout(activity);
        panel.setBackground(glass(24));panel.setElevation(dp(15));
        panel.setClipToOutline(true);
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(dp(48),dp(48),Gravity.TOP|Gravity.LEFT);
        layer.addView(panel,pp);
        panel.setX(atX+fullW-dp(48));panel.setY(atY);
        ScrollView scroller=new ScrollView(activity);
        scroller.setFillViewport(false);scroller.setVerticalScrollBarEnabled(false);
        panel.addView(scroller,new FrameLayout.LayoutParams(-1,-1));
        contents=new LinearLayout(activity);contents.setOrientation(LinearLayout.VERTICAL);
        contents.setPadding(dp(9),dp(9),dp(9),dp(9));
        scroller.addView(contents,new ScrollView.LayoutParams(-1,-2));
        int i=0;
        for(Option option:options){
            final int position=i++;
            LinearLayout row=new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(13),0,dp(10),0);
            if(option.key.equals(active)){
                GradientDrawable selected=new GradientDrawable();
                selected.setColor(0xffe1eae2);selected.setCornerRadius(dp(14));
                row.setBackground(selected);
            }
            TextView title=new TextView(activity);
            title.setText(option.label);title.setTextColor(option.key.equals(active)?forest:ink);
            title.setTextSize(14);
            title.setTypeface(null,option.key.equals(active)?1:0);
            row.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            TextView number=new TextView(activity);
            number.setText(String.valueOf(option.count));
            number.setTextSize(12);number.setTextColor(0xff818e84);
            row.addView(number);
            contents.addView(row,new LinearLayout.LayoutParams(-1,dp(48)));
            row.setClickable(true);row.setContentDescription("学习范围 "+option.label);
            row.setOnClickListener(v->close(option.key));
            row.setAlpha(0f);row.setTranslationY(-dp(9+position*2));
        }
        animateOpen();
    }
    private void animateOpen(){
        if(!ValueAnimator.areAnimatorsEnabled()){
            FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)panel.getLayoutParams();
            p.width=fullW;p.height=fullH;panel.setLayoutParams(p);
            panel.setX(atX);veil.setAlpha(1f);
            for(int i=0;i<contents.getChildCount();i++){
                View row=contents.getChildAt(i);row.setAlpha(1f);row.setTranslationY(0f);
            }
            return;
        }
        veil.animate().alpha(1f).setDuration(240).start();
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f);heightAnimator=a;
        a.setDuration(395);a.setInterpolator(new PathInterpolator(.2f,.76f,.23f,1f));
        a.addUpdateListener(v->{
            float t=(float)v.getAnimatedValue();
            FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)panel.getLayoutParams();
            p.width=Math.round(dp(48)+(fullW-dp(48))*t);
            p.height=Math.round(dp(48)+(fullH-dp(48))*t);
            panel.setLayoutParams(p);panel.setX(atX+fullW-p.width);
            panel.setAlpha(.90f+.10f*t);
        });
        a.start();
        for(int i=0;i<contents.getChildCount();i++){
            View row=contents.getChildAt(i);
            row.animate().alpha(1).translationY(0)
                    .setStartDelay(105L+i*42L).setDuration(260)
                    .setInterpolator(new PathInterpolator(.18f,.75f,.25f,1f)).start();
        }
    }
    private void close(String chosen){
        if(closing)return;closing=true;
        if(heightAnimator!=null){ValueAnimator a=heightAnimator;heightAnimator=null;a.cancel();}
        Runnable finish=()->{
            if(layer.getParent()==stage)stage.removeView(layer);
            if(chosen!=null&&listener!=null)listener.choose(chosen);
        };
        if(!ValueAnimator.areAnimatorsEnabled()){finish.run();return;}
        int count=contents.getChildCount();
        for(int i=count-1;i>=0;i--){
            View row=contents.getChildAt(i);
            row.animate().cancel();
            row.animate().alpha(0).translationY(-dp(8))
                    .setStartDelay((count-1-i)*23L).setDuration(135).start();
        }
        veil.animate().alpha(0).setDuration(255).start();
        final int width=panel.getWidth(),height=panel.getHeight();
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f);
        a.setDuration(310);a.setInterpolator(new PathInterpolator(.3f,.55f,.35f,1f));
        a.addUpdateListener(v->{
            float t=(float)v.getAnimatedValue();
            FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)panel.getLayoutParams();
            p.width=Math.max(dp(48),Math.round(width+(dp(48)-width)*t));
            p.height=Math.max(dp(48),Math.round(height+(dp(48)-height)*t));
            panel.setLayoutParams(p);panel.setX(atX+fullW-p.width);
        });
        a.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator ignored){finish.run();}
        });
        a.start();
    }
}
