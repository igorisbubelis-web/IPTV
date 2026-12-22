package lt.smartiptv.player;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import android.util.Base64;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;

final class SecureStore {
    private final Context context;
    SecureStore(Context c){context=c;}
    private SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        String alias="smartiptv_data_v1";
        if(!ks.containsAlias(alias)){
            KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
            kg.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());kg.generateKey();
        }
        return (SecretKey)ks.getKey(alias,null);
    }
    synchronized void write(String name,byte[] data)throws Exception{
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());byte[] iv=c.getIV(),enc=c.doFinal(data);
        AtomicFile f=new AtomicFile(new File(context.getFilesDir(),name));FileOutputStream stream=f.startWrite();try{stream.write(iv.length);stream.write(iv);stream.write(enc);f.finishWrite(stream);}catch(Exception e){f.failWrite(stream);throw e;}
    }
    synchronized byte[] read(String name)throws Exception{
        AtomicFile f=new AtomicFile(new File(context.getFilesDir(),name));byte[] raw=f.readFully();int n=raw[0]&255;if(n!=12||raw.length<29)throw new IOException("Invalid encrypted data");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,raw,1,n));return c.doFinal(raw,1+n,raw.length-1-n);
    }
    static String newPin(String pin)throws Exception{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);return Base64.encodeToString(salt,Base64.NO_WRAP)+":"+Base64.encodeToString(hash(pin,salt),Base64.NO_WRAP);}
    static boolean checkPin(String pin,String saved)throws Exception{String[] a=saved.split(":");return MessageDigest.isEqual(Base64.decode(a[1],Base64.NO_WRAP),hash(pin,Base64.decode(a[0],Base64.NO_WRAP)));}
    private static byte[] hash(String pin,byte[] salt)throws Exception{PBEKeySpec spec=new PBEKeySpec(pin.toCharArray(),salt,120000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();}finally{spec.clearPassword();}}
}
