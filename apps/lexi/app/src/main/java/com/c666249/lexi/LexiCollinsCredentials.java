package com.c666249.lexi;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** The Collins key is entered ON DEVICE, never in GitHub Secrets or APK bytes.
 * It is encrypted using Android Keystore with a non-exportable AES-GCM key.
 */
public final class LexiCollinsCredentials {
    private static final String ALIAS="lexi_collins_personal_key_v1";
    private static final String PREF="lexi_collins_local";
    private static final String VALUE="encrypted_key";
    private static final String CODE="dictionary_code";
    private LexiCollinsCredentials(){}
    private static SecretKey secret() throws Exception {
        KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
        java.security.Key item=store.getKey(ALIAS,null);
        if(item instanceof SecretKey)return (SecretKey)item;
        KeyGenerator generator=KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build());
        return generator.generateKey();
    }
    public static void save(Context context,String key,String code) throws Exception {
        if(key==null||key.trim().isEmpty())throw new IllegalArgumentException("Key must not be empty");
        if(code==null||!code.matches("[a-zA-Z0-9_-]{2,40}"))
            throw new IllegalArgumentException("Invalid dictionary code");
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE,secret());
        byte[] encrypted=cipher.doFinal(key.trim().getBytes(StandardCharsets.UTF_8));
        String store=Base64.encodeToString(cipher.getIV(),Base64.NO_WRAP)+"."+
                Base64.encodeToString(encrypted,Base64.NO_WRAP);
        context.getSharedPreferences(PREF,Context.MODE_PRIVATE).edit()
                .putString(VALUE,store).putString(CODE,code).apply();
    }
    public static String readKey(Context context){
        try{
            String raw=context.getSharedPreferences(PREF,Context.MODE_PRIVATE)
                    .getString(VALUE,"");
            String[] parts=raw.split("\\.",2);
            if(parts.length!=2)return "";
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv=Base64.decode(parts[0],Base64.DEFAULT);
            byte[] content=Base64.decode(parts[1],Base64.DEFAULT);
            cipher.init(Cipher.DECRYPT_MODE,secret(),new GCMParameterSpec(128,iv));
            return new String(cipher.doFinal(content),StandardCharsets.UTF_8);
        }catch(Exception ignored){return "";}
    }
    public static String code(Context context){
        return context.getSharedPreferences(PREF,Context.MODE_PRIVATE)
                .getString(CODE,"");
    }
    public static boolean configured(Context context){
        return !readKey(context).isEmpty()&&!code(context).isEmpty();
    }
    public static void clear(Context context){
        context.getSharedPreferences(PREF,Context.MODE_PRIVATE).edit().clear().apply();
    }
}
