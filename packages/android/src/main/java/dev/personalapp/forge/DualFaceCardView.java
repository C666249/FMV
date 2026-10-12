package dev.personalapp.forge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;

/** Lunaxy V133 artwork ↔ lyrics flip extracted into a reusable independent two-face card. */
public final class DualFaceCardView extends FrameLayout {
    public interface ProgressListener { void onProgress(float value); }
    private View front,back;
    private ValueAnimator animator;
    private float progress;
    private boolean showBack, reducedMotion;
    private ProgressListener listener;
    public DualFaceCardView(Context context) {
        super(context);setClipChildren(false);setClipToPadding(false);
    }
    public void setReducedMotion(boolean value) { reducedMotion=value; }
    public void setProgressListener(ProgressListener value) { listener=value; }
    public boolean isBackVisible() { return showBack; }
    public boolean isFlipping() { return animator!=null && animator.isRunning(); }
    public float getFlipProgress() { return progress; }
    /** Setting faces resets to front; to update lyrics/cover content, update existing face Views. */
    public void setFaces(View newFront, View newBack) {
        if(newFront==null||newBack==null||newFront==newBack)
            throw new IllegalArgumentException("Two distinct non-null views required");
        if(newFront.getParent()!=null||newBack.getParent()!=null)
            throw new IllegalArgumentException("Faces must not already have a parent");
        if(animator!=null)animator.cancel();
        removeAllViews();front=newFront;back=newBack;
        addView(front,new LayoutParams(-1,-1));addView(back,new LayoutParams(-1,-1));
        float distance=8000f*getResources().getDisplayMetrics().density;
        front.setCameraDistance(distance);back.setCameraDistance(distance);
        showBack=false;progress=0f;apply();
    }
    public void flipToBack(boolean value) {
        showBack=value;
        if(animator!=null)animator.cancel();
        float target=value?1f:0f;
        if(Math.abs(target-progress)<.001f){progress=target;apply();return;}
        animator=ValueAnimator.ofFloat(progress,target);
        animator.setDuration(reducedMotion?100L:Math.max(100L,Math.round(420f*Math.abs(target-progress))));
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a->{progress=(float)a.getAnimatedValue();apply();});
        animator.start();
    }
    private void apply() {
        if(front==null||back==null)return;
        boolean rear=progress>=.5f;
        front.setVisibility(rear?INVISIBLE:VISIBLE);
        back.setVisibility(rear?VISIBLE:INVISIBLE);
        front.setRotationY(-180f*progress);
        back.setRotationY(180f*(1f-progress));
        front.setImportantForAccessibility(rear?IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS:IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        back.setImportantForAccessibility(rear?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        if(listener!=null)listener.onProgress(progress);
    }
    public void reset() {
        if(animator!=null)animator.cancel();
        showBack=false;progress=0f;apply();
    }
    @Override protected void onDetachedFromWindow(){reset();super.onDetachedFromWindow();}
}
