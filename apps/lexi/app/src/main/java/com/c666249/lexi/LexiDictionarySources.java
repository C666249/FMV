package com.c666249.lexi;

import android.content.Context;
import android.text.Html;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Optional public dictionaries. ECDICT remains the authoritative offline
 * fallback. Each provider is attributed and NEVER silently represented as
 * a translation from another publisher.
 *
 * Wiktionary is CC BY-SA/GFDL: do not merge into proprietary Collins storage.
 * Tatoeba text is attributed per sentence. Collins licensed text is in-memory
 * only and is never persisted to any application SQLite cache.
 */
public final class LexiDictionarySources {
    public static final class Example {
        public final String en,zh,attribution,url;
        public Example(String en,String zh,String attribution,String url){
            this.en=en;this.zh=zh;this.attribution=attribution;this.url=url;
        }
    }
    public static final class Result {
        public String wiktionaryDefinitions="";
        public final List<Example> tatoeba=new ArrayList<>();
        public String collinsDefinition="";
        public String collinsStatus="";
        public String wiktionaryStatus="";
        public String tatoebaStatus="";
    }
    private LexiDictionarySources(){}
    private static final String UA="LexiCET6/1.10 personal English study (https://github.com/C666249/personal-app-stack)";
    private static String fetch(String url,String accessKey,int maxBytes) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(3200);c.setReadTimeout(3800);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent",UA);
        c.setRequestProperty("Accept","application/json");
        if(accessKey!=null&&!accessKey.isEmpty()){
            // Collins' API accepts the developer's approved accessKey header.
            c.setRequestProperty("accessKey",accessKey);
        }
        try {
            int status=c.getResponseCode();
            if(status!=200)throw new java.io.IOException("HTTP "+status);
            ByteArrayOutputStream output=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()){
                byte[] buf=new byte[4096];int n;
                while((n=in.read(buf))!=-1){
                    if(output.size()+n>maxBytes)throw new java.io.IOException("Oversize response");
                    output.write(buf,0,n);
                }
            }
            return output.toString("UTF-8");
        } finally {c.disconnect();}
    }
    private static String normalized(String raw){
        if(raw==null)return "";
        String value=Html.fromHtml(raw,Html.FROM_HTML_MODE_COMPACT).toString();
        return value.replaceAll("[\\u00A0\\u200B]"," ").replaceAll("\\s+"," ").trim();
    }
    public static String cleanWord(String term){
        if(term==null)return "";
        String value=term.trim().toLowerCase(Locale.ROOT);
        return value.matches("[a-z][a-z '-]{0,45}")?value:"";
    }

    /**
     * Wiktionary's experimental structured REST definitions.
     * Returns English senses grouped by explicit part-of-speech and
     * never guesses Chinese translations.
     */
    public static void wiktionary(String word,Result result){
        String w=cleanWord(word);if(w.isEmpty())return;
        try{
            String endpoint="https://en.wiktionary.org/api/rest_v1/page/definition/"+
                    URLEncoder.encode(w,"UTF-8").replace("+","%20");
            JSONObject data=new JSONObject(fetch(endpoint,null,150000));
            JSONArray language=data.optJSONArray("en");
            if(language==null)return;
            StringBuilder out=new StringBuilder();
            for(int i=0;i<Math.min(9,language.length());i++){
                JSONObject group=language.optJSONObject(i);
                if(group==null)continue;
                String pos=normalized(group.optString("partOfSpeech",""));
                JSONArray senses=group.optJSONArray("definitions");
                if(senses==null)continue;
                int added=0;
                for(int k=0;k<Math.min(5,senses.length());k++){
                    Object val=senses.opt(k);
                    String meaning=val instanceof JSONObject?
                            ((JSONObject)val).optString("definition",""):String.valueOf(val);
                    meaning=normalized(meaning);
                    if(meaning.isEmpty()||meaning.equals("null"))continue;
                    if(out.length()>0)out.append("\n");
                    out.append(pos.isEmpty()?"definition":pos).append(" · ").append(meaning);
                    added++;
                }
                if(added>0&&out.length()>4000)break;
            }
            result.wiktionaryDefinitions=out.toString();
            result.wiktionaryStatus=out.length()>0?"Wiktionary · CC BY-SA":"";
        }catch(Exception ex){result.wiktionaryStatus="";} // Always fall back silently.
    }

    /** Tatoeba v1 bilingual search, direct linked Mandarin sentences only. */
    public static void tatoeba(String word,Result result) {
        String w=cleanWord(word);
        if(w.isEmpty()||w.indexOf(' ')>=0)return;
        try{
            String u="https://api.tatoeba.org/v1/sentences?q="+
                    URLEncoder.encode(w,"UTF-8")+
                    "&lang=eng&trans%3Alang=cmn&trans%3Ais_direct=yes&word_count=4-19";
            JSONObject body=new JSONObject(fetch(u,null,170000));
            JSONArray entries=body.optJSONArray("data");
            if(entries==null)entries=body.optJSONArray("results");
            if(entries==null)return;
            LinkedHashSet<String> unique=new LinkedHashSet<>();
            for(int i=0;i<entries.length()&&result.tatoeba.size()<5;i++){
                JSONObject entry=entries.optJSONObject(i);if(entry==null)continue;
                String sentence=normalized(entry.optString("text",""));
                if(sentence.length()<12||sentence.length()>220||
                    !sentence.matches("(?is).*\\b"+java.util.regex.Pattern.quote(w)+"\\b.*")||
                    !unique.add(sentence.toLowerCase(Locale.ROOT)))continue;
                String zh=findChinese(entry.opt("translations"));
                if(zh.isEmpty())continue;
                long id=entry.optLong("id",0);
                String source=id>0?"https://tatoeba.org/en/sentences/show/"+id:
                        "https://tatoeba.org/";
                result.tatoeba.add(new Example(sentence,zh,"Tatoeba · CC BY 2.0 FR",source));
            }
            if(!result.tatoeba.isEmpty())result.tatoebaStatus="Tatoeba · 人工中英句对";
        }catch(Exception ignored){result.tatoebaStatus="";}
    }
    private static String findChinese(Object array){
        if(!(array instanceof JSONArray))return "";
        JSONArray list=(JSONArray)array;
        for(int i=0;i<list.length();i++){
            Object item=list.opt(i);
            if(item instanceof JSONArray){
                String zh=findChinese(item);
                if(!zh.isEmpty())return zh;
            }else if(item instanceof JSONObject){
                JSONObject row=(JSONObject)item;
                String code=row.optString("lang",row.optString("language","")).toLowerCase(Locale.ROOT);
                if(code.equals("cmn")||code.equals("zho")||code.equals("zh")){
                    String translation=normalized(row.optString("text",""));
                    if(!translation.isEmpty())return translation;
                }
            }
        }
        return "";
    }

    /**
     * Query Collins only when the user has received a licensed API key and
     * the provider-specific dictionary code. No caching of Collins material.
     * Empty or missing key means the provider is OFF, never a fake success.
     */
    public static void collins(String word,String key,String dictionaryCode,Result result){
        String w=cleanWord(word);
        if(w.isEmpty()||key==null||key.trim().isEmpty()||
                dictionaryCode==null||!dictionaryCode.matches("[a-zA-Z0-9_-]{2,40}"))
            return;
        try{
            String url="https://api.collinsdictionary.com/api/v1/dictionaries/"+
                    dictionaryCode+"/search/first?q="+URLEncoder.encode(w,"UTF-8")+
                    "&format=html";
            JSONObject data=new JSONObject(fetch(url,key.trim(),110000));
            JSONObject entry=data.optJSONObject("entry");
            String raw=data.optString("entryContent","");
            if(raw.isEmpty()&&entry!=null)raw=entry.optString("entryContent","");
            if(raw.isEmpty())raw=data.optString("content","");
            String definition=normalized(raw);
            if(!definition.isEmpty()){
                result.collinsDefinition=definition.length()>5000?
                        definition.substring(0,5000):definition;
                result.collinsStatus="Collins · Online licensed content";
            }else result.collinsStatus="Collins 已响应，当前词条未返回可展示的释义";
        }catch(Exception e){
            // Hide access keys from logs, and do not pretend Collins is connected.
            result.collinsStatus="Collins 暂时不可用，请检查密钥授权和词典代码";
        }
    }
}
