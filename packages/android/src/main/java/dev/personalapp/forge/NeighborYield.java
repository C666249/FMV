package dev.personalapp.forge;

import android.view.View;
import android.view.animation.Interpolator;
import java.util.WeakHashMap;

/** Presentation-only Lunaxy V133 continuous yield, without app/business dependencies. */
public final class NeighborYield {
    public static final class Result {
        public final float progress, shiftPx, scale;
        public Result(float progress, float shiftPx) {
            this.progress = progress;
            this.shiftPx = shiftPx;
            this.scale = Math.abs(shiftPx) < .5f ? 1f : 1f - .0026f * progress;
        }
    }
    private static final WeakHashMap<View, Float> TARGETS = new WeakHashMap<>();
    private static final Interpolator FOLLOW = t -> {
        float v = clamp(t); float rem = 1f-v; return 1f-rem*rem*rem;
    };
    private NeighborYield() { }
    private static float clamp(float t) { return Math.max(0f,Math.min(1f,t)); }
    public static float smoothstep(float t) { float v = clamp(t); return v*v*(3f-2f*v); }
    public static Result compute(int from, int target, int position, float dragCenter,
                                 float sourceCenter, float rowCenter, float rowHeight,
                                 float dividerHeight, float density) {
        if (position == from) return new Result(0f, 0f);
        int direction = target == from ? Float.compare(dragCenter,sourceCenter) : Integer.compare(target,from);
        float activation = Math.max(28f*density,rowHeight*.88f);
        float range = activation*1.56f;
        float stride = rowHeight+Math.max(0,dividerHeight);
        float progress=0,shift=0;
        if (direction>0 && position>from && position<=target+1) {
            progress=smoothstep((dragCenter-(rowCenter-activation))/range);
            shift=-stride*progress;
        } else if (direction<0 && position<from && position>=target-1) {
            progress=smoothstep(((rowCenter+activation)-dragCenter)/range);
            shift=stride*progress;
        }
        return new Result(progress,shift);
    }
    /** Retargets per frame without cancel/restart flash. Must be called on main UI thread. */
    public static void follow(View row, Result value, boolean reducedMotion) {
        if(row==null)return;
        Float prior=TARGETS.get(row);
        if(prior!=null && Math.abs(prior-value.shiftPx)<.75f)return;
        TARGETS.put(row,value.shiftPx);
        row.animate().translationY(value.shiftPx)
            .scaleX(reducedMotion?1f:value.scale).scaleY(reducedMotion?1f:value.scale)
            .setStartDelay(0L).setDuration(reducedMotion?80L:168L)
            .setInterpolator(FOLLOW).start();
    }
    public static void reset(View row, boolean immediate, boolean reducedMotion) {
        if(row==null)return;
        TARGETS.remove(row);
        row.animate().cancel();
        if(immediate){row.setTranslationY(0f);row.setScaleX(1f);row.setScaleY(1f);}
        else row.animate().translationY(0f).scaleX(1f).scaleY(1f)
                .setDuration(reducedMotion?80L:205L).setInterpolator(FOLLOW).start();
    }
}
