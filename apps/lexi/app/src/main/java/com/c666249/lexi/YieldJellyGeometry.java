package com.c666249.lexi;

/** Pure Java geometry contract behind FMV-TAG-YIELD-JELLY-001. */
public final class YieldJellyGeometry {
    private YieldJellyGeometry(){}
    public static final int COUNT=4;
    public static float[] centers(int selected,float span,float inset){
        if(selected<0||selected>=COUNT)throw new IllegalArgumentException("tab");
        float[] result=new float[COUNT];
        float base=Math.max(0f,span)/COUNT;
        float x=inset;
        for(int i=0;i<COUNT;i++){
            float width=base*(i==selected?1.30f:.90f);
            result[i]=x+width/2f;x+=width;
        }
        return result;
    }
    public static float pillWidth(float span,float margin){
        return Math.max(0,span)*1.30f/COUNT-Math.max(0,margin);
    }
    public static float mix(float from,float to,float fraction){
        float t=Math.max(0f,Math.min(1f,fraction));
        return from+(to-from)*t;
    }
}