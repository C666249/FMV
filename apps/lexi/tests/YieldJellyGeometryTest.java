package com.c666249.lexi;
public final class YieldJellyGeometryTest {
    private static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
    public static void main(String[] args){
        float span=400f;
        float[] first=YieldJellyGeometry.centers(0,span,4f);
        float[] last=YieldJellyGeometry.centers(3,span,4f);
        check(first.length==4,"four content tabs");
        check(first[0]>4f && last[3]<404f,"positions remain inside bar");
        check(first[1]!=last[1],"neighbours physically make room");
        for(int i=1;i<4;i++){
            check(first[i]>first[i-1]&&last[i]>last[i-1],"ordered labels");
            float previous=YieldJellyGeometry.mix(first[i],last[i],0);
            for(int step=1;step<=100;step++){
                float next=YieldJellyGeometry.mix(first[i],last[i],step/100f);
                check(next>=Math.min(first[i],last[i])-.0001f &&
                    next<=Math.max(first[i],last[i])+.0001f,"must never overshoot");
                check(Math.abs(next-previous)<4f,"no hard position jumps");
                previous=next;
            }
        }
        check(YieldJellyGeometry.pillWidth(span,7)>100f,"selected capsule truly expands");
        check(YieldJellyGeometry.mix(0,100,2)==100,"progress clamps");
        System.out.println("FMV yield jelly tab: actual neighbour yield, bounds, monotone continuity passed");
    }
}