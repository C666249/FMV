package com.c666249.lexi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** All control glyphs are drawn geometry, never Unicode text. */
public final class InkIcon extends View {
    public static final int SEARCH=1,CHEVRON=2,STAR=3,SPEAKER=4,
            CLOSE=5,PLUS=6,BOOK=7,ARROW=8,CHECK=9,LAYERS=10,INFO=11;
    private int kind;
    private int tint;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape=new Path();
    public InkIcon(Context c,int type,int color) {
        super(c);kind=type;tint=color;setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }
    public void setTint(int color){tint=color;invalidate();}
    private void stroke(float width) {
        paint.setColor(tint);paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(width);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        float cx=getWidth()*.5f,cy=getHeight()*.5f;
        // Logical icon canvas is 24x24, scaled for density-independent geometry.
        float unit=Math.min(getWidth(),getHeight())/40f;
        canvas.translate(cx,cy);canvas.scale(unit,unit);
        stroke(2.25f);
        switch(kind) {
            case SEARCH:
                canvas.drawCircle(-2,-2,7,paint);
                canvas.drawLine(3.3f,3.3f,10,10,paint);break;
            case CHEVRON:
                // Nexa 8x8 px, 2 px two-sided border, same object rotates 180 degrees.
                stroke(2f);
                canvas.drawLine(-4,-2,0,2,paint);
                canvas.drawLine(0,2,4,-2,paint);break;
            case STAR:
                shape.reset();
                for(int i=0;i<10;i++) {
                    double a=-Math.PI/2+i*Math.PI/5;
                    float r=(i%2==0)?9f:4.5f;
                    float x=(float)(Math.cos(a)*r),y=(float)(Math.sin(a)*r);
                    if(i==0)shape.moveTo(x,y);else shape.lineTo(x,y);
                }
                shape.close();canvas.drawPath(shape,paint);break;
            case SPEAKER:
                canvas.drawLine(-10,-4,-6,-4,paint);
                canvas.drawLine(-10,4,-6,4,paint);
                canvas.drawLine(-10,-4,-10,4,paint);
                canvas.drawLine(-6,-4,1,-10,paint);
                canvas.drawLine(1,-10,1,10,paint);
                canvas.drawLine(1,10,-6,4,paint);
                shape.reset();shape.arcTo(0,-7,12,7,-65,130,false);canvas.drawPath(shape,paint);
                break;
            case CLOSE:
                canvas.drawLine(-7,-7,7,7,paint);canvas.drawLine(7,-7,-7,7,paint);break;
            case PLUS:
                canvas.drawLine(-7,0,7,0,paint);canvas.drawLine(0,-7,0,7,paint);break;
            case BOOK:
                canvas.drawRoundRect(-10,-9,-1,9,1,1,paint);
                canvas.drawRoundRect(1,-9,10,9,1,1,paint);
                canvas.drawLine(0,-8,0,10,paint);break;
            case ARROW:
                canvas.drawLine(-9,0,9,0,paint);
                canvas.drawLine(3,-6,9,0,paint);canvas.drawLine(9,0,3,6,paint);break;
            case CHECK:
                canvas.drawLine(-8,0,-2,6,paint);canvas.drawLine(-2,6,9,-7,paint);break;
            case LAYERS:
                canvas.drawRoundRect(-10,-8,10,4,2,2,paint);
                canvas.drawLine(-9,10,9,10,paint);canvas.drawLine(-9,7,9,7,paint);break;
            case INFO:
                canvas.drawCircle(0,0,9.0f,paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(0,-5.2f,1.35f,paint);
                canvas.drawRoundRect(-1.1f,-1.8f,1.1f,5.8f,1.0f,1.0f,paint);
                break;
        }
        canvas.restore();
    }
}
