package com.c666249.lexi;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/** Independent, testable presentation model for compact English senses.
 * Splits each meaning BEFORE Compose rendering; never joins distinct meanings
 * into a soft-linebreak Markdown paragraph.
 */
public final class LexiEnglishSenses {
    private LexiEnglishSenses(){}
    public static final class Sense {
        public final String part,text;
        public Sense(String part,String text){this.part=part;this.text=text;}
    }
    public static List<Sense> parse(String raw,int max){
        List<Sense> out=new ArrayList<>();
        if(raw==null||raw.trim().isEmpty()||max<=0)return out;
        String input=LexiTextFormat.decode(raw);
        LinkedHashSet<String> seen=new LinkedHashSet<>();
        String lastPart="";
        for(String section:input.split("\\n+")){
            String line=section.trim().replaceAll("\\s{2,}"," ");
            if(line.isEmpty())continue;
            int delimiter=line.indexOf(" · ");
            String part=lastPart,meaning=line;
            if(delimiter>0&&delimiter<=32){
                part=partName(line.substring(0,delimiter).trim());
                meaning=line.substring(delimiter+3).trim();
            }else if(line.matches("(?i)^(noun|verb|adjective|adverb|preposition|pronoun|n\\.|v\\.|adj\\.|adv\\.)\\s*:\\s*.+")){
                int colon=line.indexOf(':');
                part=partName(line.substring(0,colon).trim());
                meaning=line.substring(colon+1).trim();
            }
            if(meaning.isEmpty())continue;
            lastPart=part;
            String normalized=meaning.toLowerCase(Locale.ROOT)
                    .replaceAll("[\\p{Punct}\\s]+"," ").trim();
            if(normalized.isEmpty()||!seen.add(normalized))continue;
            out.add(new Sense(part,meaning));
            if(out.size()>=max)break;
        }
        return out;
    }
    private static String partName(String original){
        switch(original.toLowerCase(Locale.ROOT)){
            case "noun":case "n":case "n.":return "n.";
            case "verb":case "v":case "v.":return "v.";
            case "adjective":case "adj":case "adj.":return "adj.";
            case "adverb":case "adv":case "adv.":return "adv.";
            case "preposition":case "prep":case "prep.":return "prep.";
            case "pronoun":case "pron":case "pron.":return "pron.";
            case "conjunction":case "conj":case "conj.":return "conj.";
            case "interjection":case "interj":case "interj.":return "interj.";
            default:return original.length()<=16?original:"";
        }
    }
    public static String mainSource(String wiktionary,String freeDictionary,String fallback){
        if(wiktionary!=null&&!wiktionary.trim().isEmpty())return wiktionary;
        if(freeDictionary!=null&&!freeDictionary.trim().isEmpty())return freeDictionary;
        return fallback==null?"":fallback;
    }
}