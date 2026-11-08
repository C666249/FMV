package com.c666249.lexi;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
 WindowManager wm;View current;WindowManager.LayoutParams p;
 int d(int n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
 GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(23));return g;}
 @Override public void onCreate(){super.onCreate();
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("lexi","Lexi 悬浮查词",NotificationManager.IMPORTANCE_LOW));
  PendingIntent pi=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification n=new Notification.Builder(this,"lexi").setSmallIcon(android.R.drawable.ic_menu_search)
   .setContentTitle("Lexi 悬浮查词").setContentText("点击悬浮胶囊查词").setContentIntent(pi).setOngoing(true).build();
  if(Build.VERSION.SDK_INT>=34)startForeground(11,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(11,n);
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);if(android.provider.Settings.canDrawOverlays(this))compact(12,220);
 }
 @Override public int onStartCommand(Intent i,int flags,int id){if(current==null&&android.provider.Settings.canDrawOverlays(this))compact(12,220);return START_STICKY;}
 WindowManager.LayoutParams config(int width,int height,int x,int y,boolean focus){
  WindowManager.LayoutParams xpar=new WindowManager.LayoutParams(width,height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
   (focus?WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL:WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL),
   PixelFormat.TRANSLUCENT);
  xpar.gravity=Gravity.TOP|Gravity.RIGHT;xpar.x=x;xpar.y=y;return xpar;
 }
 void show(View v,WindowManager.LayoutParams q){if(current!=null)try{wm.removeView(current);}catch(Exception ignored){}current=v;p=q;wm.addView(v,p);}
 void compact(int x,int y){TextView pill=new TextView(this);pill.setText("lexi ✦");pill.setTextSize(15);
  pill.setTextColor(0xff655af6);pill.setGravity(Gravity.CENTER);pill.setBackground(bg(0xfaffffff));pill.setElevation(d(8));
  pill.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean drag;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;drag=false;return true;}
    if(e.getAction()==MotionEvent.ACTION_MOVE){float dx=e.getRawX()-sx,dy=e.getRawY()-sy;
     if(Math.abs(dx)+Math.abs(dy)>d(10))drag=true;
     if(drag){p.x=Math.max(0,ox-(int)dx);p.y=Math.max(0,oy+(int)dy);wm.updateViewLayout(current,p);}return true;}
    if(e.getAction()==MotionEvent.ACTION_UP){if(!drag)expand(p.x,p.y);return true;}return true;
   }});
  show(pill,config(d(92),d(44),x,y,false));
 }
 void expand(int x,int y){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(d(14),d(13),d(14),d(13));box.setBackground(bg(0xfaffffff));
  TextView title=new TextView(this);title.setText("lexi.     查词");title.setTextColor(0xff655af6);title.setTextSize(19);box.addView(title);
  EditText input=new EditText(this);input.setSingleLine(true);input.setTextSize(17);input.setHint("复制的单词…");box.addView(input);
  LinearLayout controls=new LinearLayout(this);box.addView(controls);
  TextView paste=new TextView(this);paste.setText("粘贴");paste.setTextSize(15);paste.setTextColor(0xff655af6);paste.setGravity(Gravity.CENTER);controls.addView(paste,new LinearLayout.LayoutParams(0,d(48),1));
  TextView search=new TextView(this);search.setText("查询 →");search.setTextSize(15);search.setTextColor(-1);search.setGravity(Gravity.CENTER);search.setBackground(bg(0xff655af6));controls.addView(search,new LinearLayout.LayoutParams(0,d(48),1));
  TextView close=new TextView(this);close.setText("收起 ×");close.setTextColor(0xff655af6);close.setGravity(Gravity.CENTER);box.addView(close);
  Runnable fill=()->{try{ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
    if(c.hasPrimaryClip()&&c.getPrimaryClip()!=null){CharSequence s=c.getPrimaryClip().getItemAt(0).coerceToText(this);
      if(s!=null&&s.length()<75)input.setText(s.toString().trim());}}catch(Exception ignored){}};
  paste.setOnClickListener(v->{input.requestFocus();fill.run();});
  search.setOnClickListener(v->{String q=input.getText().toString().trim();if(q.isEmpty()){fill.run();q=input.getText().toString().trim();}
    if(q.isEmpty())return;Intent i=new Intent(this,MainActivity.class);i.putExtra("word",q);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);compact(x,y);});
  close.setOnClickListener(v->compact(x,y));
  show(box,config(d(300),WindowManager.LayoutParams.WRAP_CONTENT,x,y,true));
  input.requestFocus();input.postDelayed(fill,160);
 }
 @Override public android.os.IBinder onBind(Intent i){return null;}
 @Override public void onDestroy(){if(current!=null)try{wm.removeView(current);}catch(Exception ignored){}super.onDestroy();}
}
