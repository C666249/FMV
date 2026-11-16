package com.c666249.lexi;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Two original vector sound-brackets; animates only while TTS is speaking. */
public final class PronunciationWaveView extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arc=new Path();
    private ValueAnimator pulse;
    private float phase=0f;
    private int tint=0xff2b6656;
    private boolean speaking=false;
    public PronunciationWaveView(Context context){super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    public boolean isSpeaking(){return speaking;}
    public void setSpeaking(boolean active){
        if(speaking==active)return;
        speaking=active;
        if(pulse!=null){pulse.cancel();pulse=null;}
        phase=0;setAlpha(active?1f:.78f);
        if(active&&ValueAnimator.areAnimatorsEnabled()){
            pulse=ValueAnimator.ofFloat(0f,1f);
            pulse.setDuration(740);pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setInterpolator(new LinearInterpolator());
            pulse.addUpdateListener(a->{phase=(float)a.getAnimatedValue();invalidate();});
            pulse.start();
        }
        invalidate();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float scale=Math.min(getWidth()/24f,getHeight()/28f);
        c.save();c.translate(getWidth()*.5f,getHeight()*.5f);c.scale(scale,scale);
        p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2.1f);p.setColor(tint);
        // No speaker icon, no characters: just two short parenthesis-like arcs.
        for(int i=0;i<2;i++){
            float x=1+i*5.0f;
            arc.reset();
            arc.moveTo(x-2.0f,-(5.3f+i*2.1f));
            arc.cubicTo(x+3.5f,-3.4f-i*1.3f,x+3.5f,3.4f+i*1.3f,x-2.0f,5.3f+i*2.1f);
            float envelope=speaking?.40f+.60f*(.5f+.5f*(float)Math.sin(2*Math.PI*(phase-i*.19f))):.67f;
            p.setAlpha((int)(255*envelope));
            c.drawPath(arc,p);
        }
        c.restore();
    }
    @Override protected void onDetachedFromWindow(){
        setSpeaking(false);super.onDetachedFromWindow();
    }
}
