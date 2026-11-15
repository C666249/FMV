package com.c666249.lexi;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/**
 * One continuous radial paper-wave reveal for wordbook view modes.
 * Switches the content once the expanding circle actually covers the root;
 * then the same circle gently fades away revealing the new mode.
 */
public final class RippleTransitionView extends View {
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint halo=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float cx,cy,progress;
    private int theme;
    private RippleTransitionView(Context context,int color){super(context);theme=color;
        setClickable(true);setLayerType(View.LAYER_TYPE_HARDWARE,null);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float dx=Math.max(cx,getWidth()-cx),dy=Math.max(cy,getHeight()-cy);
        float far=(float)Math.hypot(dx,dy)+3f;
        float extent=Math.min(1f,progress/.54f);
        extent=1f-(1f-extent)*(1f-extent)*(1f-extent);
        float radius=far*extent;
        float alpha=progress<.55f?1f:Math.max(0f,1f-(progress-.55f)/.45f);
        fill.setColor(theme);fill.setAlpha(Math.round(255f*alpha));
        c.drawCircle(cx,cy,radius,fill);
        halo.setColor(0xffd9e7dc);halo.setStyle(Paint.Style.STROKE);
        halo.setStrokeWidth(2.5f*getResources().getDisplayMetrics().density);
        halo.setAlpha(Math.round(105f*alpha));
        c.drawCircle(cx,cy,Math.max(0,radius-3f),halo);
    }
    public static void run(FrameLayout root,View from,int paper,Runnable change){
        if(root==null||from==null){change.run();return;}
        if(!ValueAnimator.areAnimatorsEnabled()){change.run();return;}
        int[] start=new int[2],end=new int[2];
        from.getLocationOnScreen(start);root.getLocationOnScreen(end);
        RippleTransitionView view=new RippleTransitionView(root.getContext(),paper);
        view.cx=start[0]-end[0]+from.getWidth()*.5f;
        view.cy=start[1]-end[1]+from.getHeight()*.5f;
        root.addView(view,new FrameLayout.LayoutParams(-1,-1));
        final boolean[] switched={false};
        ValueAnimator animation=ValueAnimator.ofFloat(0,1);
        animation.setDuration(555);
        animation.setInterpolator(new LinearInterpolator());
        animation.addUpdateListener(a->{
            view.progress=(float)a.getAnimatedValue();
            if(view.progress>=.54f&&!switched[0]){
                switched[0]=true;
                change.run();
            }
            view.invalidate();
        });
        animation.addListener(new AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(Animator a){
                if(!switched[0])change.run();
                if(view.getParent()==root)root.removeView(view);
            }
        });
        animation.start();
    }
}
