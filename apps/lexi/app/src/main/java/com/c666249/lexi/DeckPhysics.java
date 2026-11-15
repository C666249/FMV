package com.c666249.lexi;

/** Pure direction and boundary rules for FMV-STUDY-DECK-360-001. */
public final class DeckPhysics {
    private DeckPhysics(){}
    public static int direction(float x,float y){
        if(Math.abs(x)>=Math.abs(y))return x>=0?1:-1;
        return y<0?1:-1;
    }
    public static int navigate(int index,int size,float x,float y){
        if(size<=0||index<0||index>=size)return index;
        int next=index+direction(x,y);
        return Math.max(0,Math.min(size-1,next));
    }
    /** Circular review: last -> first and first -> last, with no data duplication. */
    public static int circularNavigate(int index,int size,int direction){
        if(size<=0||index<0||index>=size)return index;
        if(size==1)return 0;
        int dir=direction>=0?1:-1;
        return (index+dir+size)%size;
    }
    public static boolean canMove(int index,int count,int dir){
        return dir!=0&&index+dir>=0&&index+dir<count;
    }
    /** Circular deck keeps the physical thresholds but never rejects end cards. */
    public static boolean shouldCommitCircular(int index,int size,
                                              float dx,float dy,float vx,float vy,float density){
        if(size<=1||index<0||index>=size)return false;
        float d=(float)Math.hypot(dx,dy),v=(float)Math.hypot(vx,vy);
        return d>92*density||(d>24*density&&v>850*density);
    }
    public static boolean shouldCommit(int index,int size,float x,float y,float vx,float vy,float density){
        int dir=direction(x,y);
        if(!canMove(index,size,dir))return false;
        float distance=(float)Math.hypot(x,y);
        float speed=(float)Math.hypot(vx,vy);
        return distance>92*density||(distance>24*density&&speed>850*density);
    }
}
