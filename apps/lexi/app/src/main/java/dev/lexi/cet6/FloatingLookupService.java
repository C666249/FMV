package dev.lexi.cet6;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.animation.ValueAnimator;
import java.util.Locale;

/** Explicitly enabled user-facing foreground-service overlay; no background clipboard polling. */
public final class FloatingLookupService extends Service {
    static volatile boolean running=false;
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private LinearLayout bar;
    private TextView bubble,go;
    private EditText input;
    private boolean expanded=false,dragged=false,longHeld=false;
    private float startX,startY,offsetX,offsetY;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Runnable hold;
    private ValueAnimator widthAnim;
    private int d(float x){return Math.round(getResources().getDisplayMetrics().density*x);}
    private GradientDrawable pill(){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffA58DFF,0xff655AF6});g.setCornerRadius(d(40));g.setStroke(d(1),0xffE0D9FF);return g;}
    private GradientDrawable field(){GradientDrawable g=new GradientDrawable();g.setColor(Color.WHITE);g.setCornerRadius(d(15));return g;}
    @Override public void onCreate(){super.onCreate();}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        startOngoing();if(bar==null)createWindow();running=bar!=null;return START_STICKY;
    }
    private void startOngoing(){
        String channel="lexi_overlay";NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        NotificationChannel c=new NotificationChannel(channel,"Lexi 悬浮查词",NotificationManager.IMPORTANCE_LOW);
        c.setDescription("仅在用户开启悬浮查词时显示");nm.createNotificationChannel(c);
        Intent open=new Intent(this,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,channel).setSmallIcon(android.R.drawable.ic_menu_search)
            .setContentTitle("Lexi 悬浮查词已开启").setContentText("轻触悬浮胶囊展开；在 App 内可关闭")
            .setOngoing(true).setContentIntent(pi).build();
        if(Build.VERSION.SDK_INT>=34)startForeground(73,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        else startForeground(73,n);
    }
    private void createWindow(){
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setOrientation(LinearLayout.HORIZONTAL);bar.setBackground(pill());bar.setPadding(d(5),d(4),d(5),d(4));bar.setElevation(d(8));
        bubble=new TextView(this);bubble.setText("L");bubble.setTextColor(Color.WHITE);bubble.setTextSize(20);bubble.setTypeface(null,1);bubble.setGravity(Gravity.CENTER);
        bar.addView(bubble,new LinearLayout.LayoutParams(d(47),d(50)));
        input=new EditText(this);input.setSingleLine(true);input.setTextSize(14);input.setHint("粘贴或输入单词");input.setHintTextColor(0xffA1A9BD);input.setTextColor(0xff182035);input.setBackground(field());input.setPadding(d(11),0,d(9),0);input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setVisibility(View.GONE);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,d(42),1);bar.addView(input,ep);
        go=new TextView(this);go.setText("⌕");go.setTextSize(26);go.setTextColor(Color.WHITE);go.setGravity(Gravity.CENTER);go.setVisibility(View.GONE);
        bar.addView(go,new LinearLayout.LayoutParams(d(43),d(48)));
        go.setOnClickListener(v->performLookup());input.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEARCH){performLookup();return true;}return false;});
        bubble.setOnTouchListener((v,event)->handleGesture(event));
        params=new WindowManager.LayoutParams(d(58),d(58),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.START;params.x=getResources().getDisplayMetrics().widthPixels-d(75);
        params.y=getResources().getDisplayMetrics().heightPixels/3;
        try{wm.addView(bar,params);}catch(Exception e){bar=null;stopSelf();}
    }
    private boolean handleGesture(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                startX=e.getRawX();startY=e.getRawY();offsetX=params.x;offsetY=params.y;dragged=false;longHeld=false;
                hold=()->{if(!dragged){longHeld=true;bubble.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);if(expanded)collapse();}};
                handler.postDelayed(hold,520);return true;
            case MotionEvent.ACTION_MOVE:
                if(Math.hypot(e.getRawX()-startX,e.getRawY()-startY)>d(9)){
                    dragged=true;handler.removeCallbacks(hold);
                    params.x=Math.max(0,Math.min(getResources().getDisplayMetrics().widthPixels-params.width,(int)(offsetX+e.getRawX()-startX)));
                    params.y=Math.max(d(24),Math.min(getResources().getDisplayMetrics().heightPixels-d(110),(int)(offsetY+e.getRawY()-startY)));
                    try{wm.updateViewLayout(bar,params);}catch(Exception ignored){}
                }return true;
            case MotionEvent.ACTION_CANCEL:handler.removeCallbacks(hold);return true;
            case MotionEvent.ACTION_UP:
                handler.removeCallbacks(hold);if(!dragged&&!longHeld){if(expanded)collapse();else expand();}return true;
        }return false;
    }
    private void expand(){
        expanded=true;input.setVisibility(View.VISIBLE);go.setVisibility(View.VISIBLE);bubble.setText("L");
        params.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        int target=Math.min(d(328),getResources().getDisplayMetrics().widthPixels-d(24));
        params.x=Math.min(params.x,getResources().getDisplayMetrics().widthPixels-target-d(10));params.x=Math.max(d(8),params.x);
        try{wm.updateViewLayout(bar,params);}catch(Exception ignored){}
        animateWidth(params.width,target);
        handler.postDelayed(()->{if(!expanded)return;input.requestFocus();pasteIfAllowed();},220);
    }
    private void collapse(){expanded=false;input.clearFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
        animateWidth(params.width,d(58));handler.postDelayed(()->{
            if(expanded||bar==null)return;input.setVisibility(View.GONE);go.setVisibility(View.GONE);
            params.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            try{wm.updateViewLayout(bar,params);}catch(Exception ignored){}
        },290);
    }
    private void animateWidth(int from,int to){if(widthAnim!=null)widthAnim.cancel();widthAnim=ValueAnimator.ofInt(from,to);widthAnim.setDuration(285);
        widthAnim.setInterpolator(new android.view.animation.DecelerateInterpolator());widthAnim.addUpdateListener(a->{if(bar!=null){params.width=(int)a.getAnimatedValue();try{wm.updateViewLayout(bar,params);}catch(Exception ignored){}}});widthAnim.start();}
    private void pasteIfAllowed(){try{
        ClipboardManager cb=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);ClipData clip=cb.getPrimaryClip();
        if(clip==null||clip.getItemCount()==0)return;CharSequence cs=clip.getItemAt(0).coerceToText(this);
        if(cs==null)return;String s=cs.toString().trim();if(s.matches("(?i)[a-z][a-z' -]{0,50}")){input.setText(s);input.setSelection(input.length());}
    }catch(Exception ignored){/* system privacy limits: user can paste manually */}}
    private void performLookup(){String term=input.getText().toString().trim();if(term.isEmpty()){pasteIfAllowed();term=input.getText().toString().trim();}
        if(term.isEmpty()){input.setError("请输入单词");return;}Intent i=new Intent(this,MainActivity.class);i.putExtra("word",term);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);collapse();}
    @Override public void onDestroy(){running=false;if(widthAnim!=null)widthAnim.cancel();if(hold!=null)handler.removeCallbacks(hold);
        if(bar!=null&&wm!=null){try{wm.removeView(bar);}catch(Exception ignored){}bar=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent intent){return null;}
}
