package com.c666249.lexi;
import java.util.List;
public final class LexiTextFormatTest {
    static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
    public static void main(String[] args){
        String a="n. 承租人,房客\\nvt. 租借\\n[计] 占据者";
        List<LexiTextFormat.Sense> senses=LexiTextFormat.senses(a);
        check(senses.size()==2,"split two POS");
        check(senses.get(0).part.equals("n."),"noun label");
        check(senses.get(1).part.equals("vt."),"verb label");
        check(senses.get(1).meaning.contains("占据者"),"continuation retained");
        check(!LexiTextFormat.compact(a).contains("\\n"),"escape decoded");
        check(LexiTextFormat.decode("abc\\tdef").equals("abc def"),"tabs decoded");
        check(LexiTextFormat.decode("a\\r\\nb").equals("a\nb"),"CRLF decoded");
        check(LexiTextFormat.markdown("**bold**\\n- list").contains("\n- list"),"Markdown structure");
        check(LexiTextFormat.senses("adj. 适当的\\nvt. 拨出").size()==2,"adjective and verb");
        System.out.println("LexiTextFormat: dictionary escapes, POS and Markdown checks passed");
    }
}
