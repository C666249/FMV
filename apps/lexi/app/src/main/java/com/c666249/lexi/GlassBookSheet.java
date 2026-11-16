package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Glass wordbook creation sheet (FMV-WK8-inspired geometry, original implementation).
 * True behind-the-sheet blur on Android 12+, translucent gradient/highlight on 8+.
 * The view grows from its invoking control to a usable input card; children reveal
 * in sequence, and dismissal reverses geometry without any AlertDialog jump.
 */
public final class GlassBookSheet {
    public interface Submit {boolean save(String value);}
    private final Activity activity;
    private final FrameLayout root,layer,panel;
    private final View underlay;
    private final View veil;
    private final EditText input;
    private final TextView error;
    private final Submit submit;
    private final float originX,originY;
    private boolean closing=false;
    private boolean blurred=false;
    private final int green=0xff286252,ink=0xff262f29;
    private int dp(float v){return Math.round(v*activity.getResources().getDisplayMetrics().density);}
    private GradientDrawable plate(int[] colors,int radius,int outline){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(dp(radius));
        if(outline!=0)d.setStroke(dp(1),outline);
        return d;
    }
    private TextView title(String text,int size,boolean bold,int color){
        TextView v=new TextView(activity);
        v.setText(text);v.setTextSize(size);v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);v.setIncludeFontPadding(false);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }
    public static void show(Activity activity,FrameLayout root,View anchor,View underlay,
                            String heading,String helper,String placeholder,boolean multiline,
                            String confirm,Submit submit){
        new GlassBookSheet(activity,root,anchor,underlay,heading,helper,placeholder,
                multiline,confirm,submit);
    }
    private GlassBookSheet(Activity activity,FrameLayout root,View anchor,View underlay,
                          String heading,String helper,String placeholder,
                          boolean multiline,String confirm,Submit submit){
        this.activity=activity;this.root=root;this.underlay=underlay;this.submit=submit;
        int[] anchorPos=new int[2],rootPos=new int[2];
        anchor.getLocationOnScreen(anchorPos);root.getLocationOnScreen(rootPos);
        originX=anchorPos[0]-rootPos[0]+anchor.getWidth()*.5f;
        originY=anchorPos[1]-rootPos[1]+anchor.getHeight()*.5f;
        layer=new FrameLayout(activity);
        layer.setClipChildren(false);layer.setClipToPadding(false);
        root.addView(layer,new FrameLayout.LayoutParams(-1,-1));
        veil=new View(activity);
        veil.setBackgroundColor(0xc13a463e);
        veil.setAlpha(0f);veil.setOnClickListener(v->close());
        layer.addView(veil,new FrameLayout.LayoutParams(-1,-1));
        // Blurring the underlying shell is a true live backdrop effect, rather
        // than drawing opaque white material and merely calling it glass.
        if(Build.VERSION.SDK_INT>=31&&underlay!=null){
            underlay.setRenderEffect(RenderEffect.createBlurEffect(dp(11),dp(11),Shader.TileMode.CLAMP));
            blurred=true;
        }
        panel=new FrameLayout(activity);
        panel.setBackground(plate(new int[]{0xeefcfff9,0xe9f1f9f1,0xf3ffffff},27,0xbaffffff));
        panel.setElevation(dp(23));panel.setClipToOutline(true);
        FrameLayout.LayoutParams panelParams=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);
        panelParams.leftMargin=dp(20);panelParams.rightMargin=dp(20);
        layer.addView(panel,panelParams);
        LinearLayout column=new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(23),dp(15),dp(23),dp(22));
        panel.addView(column,new FrameLayout.LayoutParams(-1,-2));
        // High-light line creates an optical glass edge without blocking input.
        View lightLine=new View(activity);
        lightLine.setBackground(plate(new int[]{0xaaffffff,0x25ffffff},4,0));
        column.addView(lightLine,new LinearLayout.LayoutParams(-1,dp(2)));
        TextView overline=title("LEXI   /   LIBRARY",10,true,0xff6f937e);
        overline.setLetterSpacing(.15f);
        LinearLayout.LayoutParams o=new LinearLayout.LayoutParams(-1,dp(32));
        o.topMargin=dp(9);column.addView(overline,o);
        TextView headingView=title(heading,23,true,ink);
        column.addView(headingView,new LinearLayout.LayoutParams(-1,dp(45)));
        TextView description=title(helper,12,false,0xff809087);
        LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(-1,dp(37));
        column.addView(description,d);
        FrameLayout inputWell=new FrameLayout(activity);
        inputWell.setBackground(plate(new int[]{0xfaffffff,0xecf7faf4},16,0xffd6e5d9));
        LinearLayout.LayoutParams well=new LinearLayout.LayoutParams(-1,dp(multiline?137:56));
        well.topMargin=dp(12);column.addView(inputWell,well);
        input=new EditText(activity);
        input.setTextSize(16);input.setTextColor(ink);
        input.setHintTextColor(0xff96a49b);input.setHint(placeholder);
        input.setSingleLine(!multiline);input.setGravity(multiline?Gravity.TOP:Gravity.CENTER_VERTICAL);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(dp(16),dp(10),dp(16),dp(10));
        input.setInputType(multiline?android.text.InputType.TYPE_CLASS_TEXT|
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE:
                android.text.InputType.TYPE_CLASS_TEXT|
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        inputWell.addView(input,new FrameLayout.LayoutParams(-1,-1));
        error=title("",12,false,0xffbb6356);
        error.setAlpha(0f);column.addView(error,new LinearLayout.LayoutParams(-1,dp(31)));
        LinearLayout buttons=new LinearLayout(activity);buttons.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(buttons,new LinearLayout.LayoutParams(-1,dp(49)));
        TextView cancel=title("取消",13,true,green);
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(plate(new int[]{0xffedf3eb,0xffdfeae0},13,0));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1f);cp.rightMargin=dp(8);
        buttons.addView(cancel,cp);
        TextView create=title(confirm,13,true,Color.WHITE);
        create.setGravity(Gravity.CENTER);
        create.setBackground(plate(new int[]{0xff347867,0xff286250},13,0));
        LinearLayout.LayoutParams ok=new LinearLayout.LayoutParams(0,-1,1.5f);buttons.addView(create,ok);
        cancel.setOnClickListener(v->close());
        create.setOnClickListener(v->{
            if(closing)return;
            String value=input.getText().toString().trim();
            if(value.isEmpty()){showError("请输入词书名称或单词");return;}
            if(submit.save(value)){close();}
            else showError("名称重复、过长或输入内容无效");
        });
        column.setAlpha(0f);
        // Back dismisses the overlay after keyboard has a chance to close.
        layer.setFocusableInTouchMode(true);
        layer.setOnKeyListener((view,key,event)->{
            if(key==KeyEvent.KEYCODE_BACK&&event.getAction()==KeyEvent.ACTION_UP){
                close();return true;
            }
            return false;
        });
        panel.post(()->{
            panel.setPivotX(panel.getWidth()*.5f);panel.setPivotY(panel.getHeight()*.5f);
            int[] loc=new int[2];panel.getLocationOnScreen(loc);
            float finalX=loc[0]-rootPos[0]+panel.getWidth()*.5f;
            float finalY=loc[1]-rootPos[1]+panel.getHeight()*.5f;
            panel.setTranslationX(originX-finalX);
            panel.setTranslationY(originY-finalY);
            panel.setScaleX(.13f);panel.setScaleY(.13f);
            panel.setAlpha(.78f);
            if(!ValueAnimator.areAnimatorsEnabled()){
                panel.setTranslationX(0);panel.setTranslationY(0);
                panel.setScaleX(1);panel.setScaleY(1);panel.setAlpha(1);
                column.setAlpha(1);
            }else{
                panel.animate().translationX(0).translationY(0)
                    .scaleX(1).scaleY(1).alpha(1)
                    .setDuration(490)
                    .setInterpolator(new PathInterpolator(.17f,.80f,.25f,1f)).start();
                veil.animate().alpha(.79f).setDuration(310).start();
                column.animate().alpha(1).translationY(0).setStartDelay(170)
                    .setDuration(350).start();
                for(int i=1;i<column.getChildCount();i++){
                    View section=column.getChildAt(i);
                    section.setAlpha(0f);section.setTranslationY(dp(11));
                    section.animate().alpha(1).translationY(0)
                        .setStartDelay(130+i*40L).setDuration(300)
                        .setInterpolator(new PathInterpolator(.19f,.82f,.26f,1f)).start();
                }
            }
            input.postDelayed(()->{
                if(!closing&&input.getParent()!=null){
                    input.requestFocus();
                    InputMethodManager imm=(InputMethodManager)
                        activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if(imm!=null)imm.showSoftInput(input,InputMethodManager.SHOW_IMPLICIT);
                }
            },510);
        });
    }
    private void showError(String message){
        error.setText(message);error.animate().cancel();error.animate().alpha(1)
            .setDuration(190).start();
        input.animate().cancel();
        input.animate().translationX(dp(4)).setDuration(65).withEndAction(
            ()->input.animate().translationX(0).setDuration(140).start()).start();
    }
    private void close(){
        if(closing)return;closing=true;
        InputMethodManager imm=(InputMethodManager)
            activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if(imm!=null)imm.hideSoftInputFromWindow(input.getWindowToken(),0);
        if(blurred&&underlay!=null&&Build.VERSION.SDK_INT>=31)underlay.setRenderEffect(null);
        Runnable done=()->{
            if(layer.getParent()==root)root.removeView(layer);
        };
        if(!ValueAnimator.areAnimatorsEnabled()){done.run();return;}
        veil.animate().alpha(0).setDuration(250).start();
        panel.animate().translationX(originX-(root.getWidth()*.5f))
            .translationY(originY-(root.getHeight()*.5f))
            .scaleX(.15f).scaleY(.15f).alpha(.6f)
            .setDuration(330).setInterpolator(new PathInterpolator(.28f,.6f,.40f,1f))
            .withEndAction(done).start();
    }
}
