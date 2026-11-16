package com.c666249.lexi;
import java.util.List;
public final class LexiEnglishSensesTest {
    private static void verify(boolean pass,String why){
        if(!pass)throw new AssertionError(why);
    }
    public static void main(String[] args){
        String wiktionary="Noun · The act of diffusing or dispersing something; dispersion.\n"+
                "Noun · The scattering of light by reflection from a rough surface.\n"+
                "Noun · The act of diffusing or dispersing something; dispersion.\n"+
                "Verb · To spread or disperse.";
        List<LexiEnglishSenses.Sense> list=LexiEnglishSenses.parse(wiktionary,10);
        verify(list.size()==3,"duplicate meanings must disappear");
        verify(list.get(0).part.equals("n."),"noun label");
        verify(list.get(1).text.contains("light"),"distinct numbered sense");
        verify(list.get(2).part.equals("v."),"verb label");
        verify(LexiEnglishSenses.parse(wiktionary,2).size()==2,"display cap");
        verify(LexiEnglishSenses.mainSource(wiktionary,"Noun · other","").equals(wiktionary),
                "Wiktionary single source primary; don't repeat two identical sections");
        verify(LexiEnglishSenses.mainSource("", "Verb · move","").contains("move"),
                "free dictionary fallback");
        verify(LexiEnglishSenses.parse("adj. : Suitable\nadjective · Fitting",6).size()==2,
                "free-form and structured senses");
        System.out.println("LexiEnglishSenses: deduplication, POS grouping, primary-source fallback passed");
    }
}