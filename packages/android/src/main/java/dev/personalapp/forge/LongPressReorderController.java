package dev.personalapp.forge;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.view.animation.DecelerateInterpolator;

/**
 * Reusable Android View/ListView V133-inspired long-press lifted reorder controller.
 *
 * Host contract:
 *  1) construct with Activity + ListView + stable item callbacks;
 *  2) call attachHandle(handle, row, adapterPosition) for every onBind;
 *  3) in Activity.dispatchTouchEvent: if (controller.consumeTouch(event)) return true;
 *  4) on Activity/sheet exit, call cancel(); on rotation recreate controller.
 *
 * No storage/player references. The host alone commits the persistent reorder.
 * This extracted implementation is not yet a device-verified 1:1 replacement for Lunaxy.
 */
public final class LongPressReorderController {
    public interface Callbacks {
        int itemCount();
        void commit(int fromPosition, int toPosition);
        default void onDragState(boolean dragging) { }
        default void onCommitError(Throwable error) { }
    }
    private final Activity activity;
    private final ListView list;
    private final Callbacks callback;
    private final float density;
    private final int hysteresisPx;
    private boolean reducedMotion,active,reorderFrameScheduled,edgeScheduled;
    private int from=-1,target=-1,edgeDirection;
    private float pointerY,touchOffset,sourceCenter,proxyLeft,edgePenetration;
    private long edgeEnteredAt;
    private View handle,source;
    private float originalSourceAlpha=1f;
    private FrameLayout overlay,proxy;
    private Bitmap bitmap;
    private final Runnable updateFrame = () -> {
        reorderFrameScheduled=false;
        if(active)try{refreshModel();}catch(RuntimeException e){cancel();}
    };
    private final Runnable edgeTick = new Runnable() {
        @Override public void run() {
            edgeScheduled=false;
            if(!active||edgeDirection==0)return;
            float elapsed=SystemClock.uptimeMillis()-edgeEnteredAt;
            float speed=3f+Math.min(10f,edgePenetration*10f);
            if(elapsed>400L)speed*=1.3f;
            list.scrollListBy(Math.round(edgeDirection*speed*density));
            requestFrame();scheduleEdge();
        }
    };
    public LongPressReorderController(Activity activity,ListView list,Callbacks callback){
        this.activity=activity;this.list=list;this.callback=callback;
        this.density=activity.getResources().getDisplayMetrics().density;
        this.hysteresisPx=Math.round(8f*density);
    }
    public boolean isDragging(){return active;}
    public void setReducedMotion(boolean reduced){reducedMotion=reduced;}
    public void attachHandle(View dragHandle,View row,int adapterPosition){
        dragHandle.setLongClickable(true);
        dragHandle.setOnTouchListener((v,event)->{
            pointerY=event.getRawY();
            if(!active||handle!=v)return false;
            switch(event.getActionMasked()){
                case MotionEvent.ACTION_MOVE:update(pointerY);return true;
                case MotionEvent.ACTION_UP:finish(true);return true;
                case MotionEvent.ACTION_CANCEL:cancel();return true;
                default:return true;
            }
        });
        dragHandle.setOnLongClickListener(v->{begin(v,row,adapterPosition,pointerY);return true;});
    }
    /** Forward events before super.dispatchTouchEvent in the host Activity. */
    public boolean consumeTouch(MotionEvent event){
        if(!active||event==null)return false;
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_MOVE:update(event.getRawY());return true;
            case MotionEvent.ACTION_UP:finish(true);return true;
            case MotionEvent.ACTION_CANCEL:cancel();return true;
            default:return true;
        }
    }
    private void begin(View dragHandle,View row,int position,float rawY){
        if(active||position<0||position>=callback.itemCount()||callback.itemCount()<2
                ||row==null||row.getWidth()<=0||row.getHeight()<=0)return;
        FrameLayout root=activity.findViewById(android.R.id.content);
        if(root==null)return;
        overlay=root;handle=dragHandle;source=row;
        from=target=position;
        int[] rowLoc=new int[2],rootLoc=new int[2];
        source.getLocationOnScreen(rowLoc);root.getLocationOnScreen(rootLoc);
        if(rawY<=0)rawY=rowLoc[1]+row.getHeight()*.5f;
        pointerY=rawY;touchOffset=Math.max(0f,Math.min(row.getHeight(),rawY-rowLoc[1]));
        sourceCenter=rowLoc[1]+row.getHeight()*.5f;
        proxyLeft=rowLoc[0]-rootLoc[0];
        try{
            bitmap=Bitmap.createBitmap(row.getWidth(),row.getHeight(),Bitmap.Config.ARGB_8888);
            row.draw(new Canvas(bitmap));
            proxy=new FrameLayout(activity);
            proxy.setClipChildren(false);
            proxy.setElevation(24*density);
            ImageView image=new ImageView(activity);
            image.setImageBitmap(bitmap);image.setScaleType(ImageView.ScaleType.FIT_XY);
            proxy.addView(image,new FrameLayout.LayoutParams(-1,-1));
            root.addView(proxy,new FrameLayout.LayoutParams(row.getWidth(),row.getHeight()));
            proxy.setX(proxyLeft);proxy.setY(rowLoc[1]-rootLoc[1]);
            proxy.setScaleX(.988f);proxy.setScaleY(.988f);
        }catch(RuntimeException error){cancel();return;}
        active=true;
        originalSourceAlpha=row.getAlpha();
        row.setHasTransientState(true);row.setAlpha(.12f);
        callback.onDragState(true);
        proxy.animate().scaleX(reducedMotion?1f:1.025f).scaleY(reducedMotion?1f:1.025f)
                .setDuration(reducedMotion?0L:120L).setInterpolator(new DecelerateInterpolator()).start();
        dragHandle.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        list.requestDisallowInterceptTouchEvent(true);
        if(list.getParent()!=null)list.getParent().requestDisallowInterceptTouchEvent(true);
        update(rawY);
    }
    private void update(float rawY){
        if(!active||proxy==null)return;
        pointerY=rawY;
        int[] rootLoc=new int[2],listLoc=new int[2];
        overlay.getLocationOnScreen(rootLoc);list.getLocationOnScreen(listLoc);
        proxy.setX(proxyLeft);proxy.setY(rawY-touchOffset-rootLoc[1]);
        float local=rawY-listLoc[1],zone=58*density;
        int next=local<zone?-1:(local>list.getHeight()-zone?1:0);
        edgePenetration=next<0?(zone-local)/zone:next>0?(local-list.getHeight()+zone)/zone:0f;
        if(next!=edgeDirection){edgeDirection=next;edgeEnteredAt=SystemClock.uptimeMillis();}
        if(edgeDirection==0)stopEdge();else scheduleEdge();
        requestFrame();
    }
    private void requestFrame(){
        if(!active||reorderFrameScheduled)return;
        reorderFrameScheduled=true;list.postOnAnimation(updateFrame);
    }
    private void scheduleEdge(){
        if(!active||edgeDirection==0||edgeScheduled)return;
        edgeScheduled=true;list.postDelayed(edgeTick,42L);
    }
    private void stopEdge(){
        edgeDirection=0;if(edgeScheduled)list.removeCallbacks(edgeTick);edgeScheduled=false;
    }
    private View visibleChild(int adapterPosition){
        int relative=adapterPosition-list.getFirstVisiblePosition();
        return relative>=0&&relative<list.getChildCount()?list.getChildAt(relative):null;
    }
    private float childCenter(int pos){
        View v=visibleChild(pos);if(v==null)return Float.NaN;
        int[] listLoc=new int[2];list.getLocationOnScreen(listLoc);
        // Layout coordinate, not translationY, prevents target threshold feedback loops.
        return listLoc[1]+v.getTop()+v.getHeight()*.5f;
    }
    private int resolveTarget(float proxyCenter){
        int next=Math.max(0,Math.min(target,callback.itemCount()-1));
        boolean advanced;int guard=callback.itemCount()+1;
        do{
            advanced=false;
            if(next<callback.itemCount()-1){
                int q=next;int original=q<from?q:q+1;
                float center=childCenter(original);
                if(!Float.isNaN(center)&&proxyCenter>center+hysteresisPx){next++;advanced=true;continue;}
            }
            if(next>0){
                int q=next-1;int original=q<from?q:q+1;
                float center=childCenter(original);
                if(!Float.isNaN(center)&&proxyCenter<center-hysteresisPx){next--;advanced=true;}
            }
        }while(advanced&&--guard>0);
        return Math.max(0,Math.min(callback.itemCount()-1,next));
    }
    private void refreshModel(){
        if(!active||proxy==null)return;
        int[] rootLoc=new int[2],listLoc=new int[2];
        overlay.getLocationOnScreen(rootLoc);list.getLocationOnScreen(listLoc);
        float proxyCenter=rootLoc[1]+proxy.getY()+proxy.getHeight()*.5f;
        int next=resolveTarget(proxyCenter);
        if(next!=target){target=next;handle.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);}
        int first=list.getFirstVisiblePosition();
        for(int i=0;i<list.getChildCount();i++){
            View row=list.getChildAt(i);int position=first+i;
            float center=listLoc[1]+row.getTop()+row.getHeight()*.5f;
            NeighborYield.Result result=NeighborYield.compute(from,target,position,proxyCenter,
                sourceCenter,center,row.getHeight(),list.getDividerHeight(),density);
            NeighborYield.follow(row,result,reducedMotion);
        }
    }
    private void finish(boolean commit){
        if(!active)return;
        active=false;stopEdge();list.removeCallbacks(updateFrame);reorderFrameScheduled=false;
        list.requestDisallowInterceptTouchEvent(false);
        if(list.getParent()!=null)list.getParent().requestDisallowInterceptTouchEvent(false);
        if(!commit||proxy==null){restoreVisuals(false);cleanup();return;}
        final int initial=from,destination=target;
        int[] rootLoc=new int[2],listLoc=new int[2];
        overlay.getLocationOnScreen(rootLoc);list.getLocationOnScreen(listLoc);
        View destinationRow=visibleChild(destination);
        float destinationY=destinationRow==null?proxy.getY():listLoc[1]+destinationRow.getTop()-rootLoc[1];
        proxy.animate().y(destinationY).scaleX(1f).scaleY(1f)
            .setDuration(reducedMotion?0L:165L).setInterpolator(new DecelerateInterpolator())
            .withEndAction(()->{
                restoreVisuals(true);
                try{callback.commit(initial,destination);}
                catch(Throwable error){callback.onCommitError(error);}
                finally{
                    // Make adapter update synchronous or explicitly wait for its own new layout.
                    list.postOnAnimation(()->{restoreVisuals(true);cleanup();});
                }
            }).start();
    }
    private void restoreVisuals(boolean immediate){
        if(source!=null){source.setAlpha(originalSourceAlpha);source.setHasTransientState(false);}
        for(int i=0;i<list.getChildCount();i++)NeighborYield.reset(list.getChildAt(i),immediate,reducedMotion);
    }
    public void cancel(){
        stopEdge();list.removeCallbacks(updateFrame);reorderFrameScheduled=false;
        active=false;restoreVisuals(true);cleanup();
    }
    private void cleanup(){
        if(proxy!=null){proxy.animate().cancel();
            if(proxy.getParent() instanceof ViewGroup)((ViewGroup)proxy.getParent()).removeView(proxy);}
        proxy=null;bitmap=null;source=null;handle=null;overlay=null;from=target=-1;originalSourceAlpha=1f;
        callback.onDragState(false);
    }
}
