package com.c666249.lexi;
public final class DeckPhysicsTest {
    static void eq(String name,int actual,int expected){if(actual!=expected)throw new AssertionError(name+" -> "+actual+", expected "+expected);}
    static void yes(String name,boolean condition){if(!condition)throw new AssertionError(name);}
    public static void main(String[] args){
        float[][] next={{100,0},{100,-90},{20,-100},{-60,-100},{0,-100},{90,60},{40,-100},{15,-110}};
        for(float[] v:next)eq("next",DeckPhysics.navigate(2,5,v[0],v[1]),3);
        float[][] prev={{-100,0},{-100,90},{-20,100},{60,100},{0,100},{-90,-60},{-40,100},{-15,110}};
        for(float[] v:prev)eq("previous",DeckPhysics.navigate(2,5,v[0],v[1]),1);
        eq("start left",DeckPhysics.navigate(0,5,-140,0),0);
        eq("start down",DeckPhysics.navigate(0,5,0,140),0);
        eq("end right",DeckPhysics.navigate(4,5,140,0),4);
        eq("end up",DeckPhysics.navigate(4,5,0,-140),4);
        eq("single",DeckPhysics.navigate(0,1,160,0),0);
        eq("empty",DeckPhysics.navigate(0,0,160,0),0);
        yes("short canceled",!DeckPhysics.shouldCommit(2,5,15,8,0,0,1f));
        yes("long committed",DeckPhysics.shouldCommit(2,5,100,2,0,0,1f));
        yes("fast committed",DeckPhysics.shouldCommit(2,5,40,-10,1400,-500,1f));
        yes("boundary blocked",!DeckPhysics.shouldCommit(0,5,-200,0,-1500,0,1f));
        yes("density threshold",!DeckPhysics.shouldCommit(2,5,70,0,0,0,3f));
        eq("cycle last to first",DeckPhysics.circularNavigate(4,5,1),0);
        eq("cycle first to last",DeckPhysics.circularNavigate(0,5,-1),4);
        eq("cycle in middle",DeckPhysics.circularNavigate(2,5,1),3);
        eq("cycle single unchanged",DeckPhysics.circularNavigate(0,1,-1),0);
        eq("cycle empty unchanged",DeckPhysics.circularNavigate(0,0,1),0);
        yes("cycle forward last commit",DeckPhysics.shouldCommitCircular(4,5,160,0,0,0,1f));
        yes("cycle previous first commit",DeckPhysics.shouldCommitCircular(0,5,-160,0,0,0,1f));
        yes("cycle slight drag canceled",!DeckPhysics.shouldCommitCircular(0,5,8,4,0,0,1f));
        yes("cycle single cannot fling",!DeckPhysics.shouldCommitCircular(0,1,160,0,0,0,1f));
        System.out.println("Lexi DeckPhysics: direction, boundaries and circular review contracts passed");
    }
}
