package dev.personalapp.forge.glass;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;

/** Minimal native sample; register only in a sample/test application, never replace business activity. */
public final class NativeGlassDemoActivity extends Activity {
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        int bg=Color.rgb(9,13,24),ink=Color.rgb(239,244,255),muted=Color.rgb(168,181,204),accent=Color.rgb(137,207,245),panel=Color.rgb(25,35,52);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bg);
        FrameLayout stage=new FrameLayout(this);
        NativeBackdropFrame source=new NativeBackdropFrame(this);
        source.addView(new SampleScene(this),new FrameLayout.LayoutParams(-1,-1));
        stage.addView(source,new FrameLayout.LayoutParams(-1,-1));
        FrameLayout lens=new FrameLayout(this);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,dp(76),Gravity.CENTER);lp.leftMargin=dp(16);lp.rightMargin=dp(16);
        stage.addView(lens,lp);
        NativeLiquidGlassDrawable.Host host=new NativeLiquidGlassDrawable.Host(){
            public int backgroundColor(){return bg;}
            public boolean lightAppearance(){return false;}
            public boolean reduceTransparency(){return false;}
            public boolean reduceMotion(){return true;}
        };
        lens.setBackground(new NativeLiquidGlassDrawable(lens,36,source::drawCapturedInWindow,host));
        TextView fg=new TextView(this);fg.setText("Liquid Glass");fg.setTextSize(19);fg.setTextColor(ink);fg.setGravity(Gravity.CENTER);
        lens.addView(fg,new FrameLayout.LayoutParams(-1,-1));
        NativeGlassStudio studio=new NativeGlassStudio(this,stage,lens::invalidate,ink,muted,accent,panel);
        root.addView(studio,new LinearLayout.LayoutParams(-1,-1));setContentView(root);
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private static final class SampleScene extends View {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        SampleScene(Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();
            c.drawColor(Color.rgb(10,17,30));
            paint.setColor(Color.rgb(62,113,181));c.drawCircle(w*.20f,h*.25f,h*.50f,paint);
            paint.setColor(Color.rgb(122,77,142));c.drawCircle(w*.80f,h*.72f,h*.56f,paint);
            paint.setColor(Color.rgb(204,222,246));paint.setTextSize(h*.29f);c.drawText("Background",w*.05f,h*.56f,paint);
            paint.setColor(Color.WHITE);for(int i=0;i<45;i++)c.drawCircle((i*73+11)%Math.max(1,(int)w),(i*37+7)%Math.max(1,(int)h),i%7==0?3f:1f,paint);
        }
    }
}
