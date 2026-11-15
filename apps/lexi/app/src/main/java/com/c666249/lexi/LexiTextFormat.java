package com.c666249.lexi;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Independent, testable dictionary text decoding and sense grouping. */
public final class LexiTextFormat {
    private LexiTextFormat(){}
    public static final class Sense {
        public final String part, meaning;
        public Sense(String part,String meaning){this.part=part;this.meaning=meaning;}
    }
    private static final Pattern PART=Pattern.compile(
        "^(n|a|adj|adv|v|vt|vi|prep|conj|pron|num|int|interj|aux|art|abbr|phr|pl|modal)\\.(?=\\s|[\\p{IsHan}\\[\\(])\\s*",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern INTERIOR=Pattern.compile(
        "(?<=\\s)(?=(?:n|a|adj|adv|v|vt|vi|prep|conj|pron|num|int|interj|aux|art)\\.\\s)",
        Pattern.CASE_INSENSITIVE);

    /** The upstream ECDICT translation sometimes stores BACKSLASH + n literally. */
    public static String decode(String source) {
        if(source==null||source.isEmpty())return "";
        String s=source.replace("\\r\\n","\n").replace("\\n","\n")
             .replace("\\r","\n").replace("\\t"," ")
             .replace("\r\n","\n").replace('\r','\n').replace('\t',' ');
        s=s.replace('\u00a0',' ').replaceAll("[\\u200B-\\u200D\\uFEFF]","");
        s=s.replaceAll(" *\\n *","\n").replaceAll("\\n{3,}","\n\n");
        // Decode only an HTML-encoded handful that is common in dictionary data.
        s=s.replace("&amp;","&").replace("&lt;","<").replace("&gt;",">")
             .replace("&quot;","\"").replace("&#39;","'");
        return s.trim();
    }
    public static List<Sense> senses(String source) {
        String normalized=decode(source);
        List<Sense> out=new ArrayList<>();
        if(normalized.isEmpty())return out;
        for(String paragraph:normalized.split("\\n+")){
            String line=paragraph.trim();
            if(line.isEmpty())continue;
            // Some ECDICT rows separate distinct parts of speech with semicolons.
            line=line.replaceAll("[；;]\\s+(?=(?:n|a|adj|adv|v|vt|vi|prep|conj|pron|num)\\.\\s)","\n");
            String[] groups=INTERIOR.split(line);
            for(String group:groups){
                if(group.trim().isEmpty())continue;
                Matcher m=PART.matcher(group.trim());
                if(m.find()) {
                    String value=group.trim().substring(m.end()).trim();
                    if(!value.isEmpty())out.add(new Sense(m.group(1).toLowerCase()+".",value));
                } else {
                    String value=group.trim();
                    if(value.isEmpty())continue;
                    // Continuation lines belong to preceding POS, not a new fake POS.
                    if(!out.isEmpty()&&out.get(out.size()-1).part.length()>0){
                        Sense previous=out.remove(out.size()-1);
                        out.add(new Sense(previous.part,previous.meaning+"；"+value));
                    }else out.add(new Sense("",value));
                }
            }
        }
        return out;
    }
    public static String compact(String text) {
        String s=decode(text).replace("\n","；").replaceAll("\\s{2,}"," ").trim();
        return s.length()>145?s.substring(0,144)+"…":s;
    }
    public static String markdown(String text) {
        // Preserve Markdown syntax, only repair accidental literal escapes.
        return decode(text).replaceAll("(?m)^[ \\t]{0,3}([*+-]) {0,0}(?=\\S)","$1 ");
    }
}
