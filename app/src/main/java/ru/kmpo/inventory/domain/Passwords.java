package ru.kmpo.inventory.domain;
import java.security.SecureRandom;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {
    private static final SecureRandom RANDOM = new SecureRandom();
    private Passwords() {}
    public static String token(int bytes) { byte[] b=new byte[bytes]; RANDOM.nextBytes(b); return hex(b); }
    public static String hash(String secret, String salt) {
        PBEKeySpec spec=new PBEKeySpec(secret.toCharArray(), salt.getBytes(java.nio.charset.StandardCharsets.UTF_8), 120000, 256);
        try { return hex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded()); }
        catch (Exception e) { throw new IllegalStateException(e); }
        finally { spec.clearPassword(); }
    }
    public static boolean verify(String secret,String salt,String expected) {
        return MessageDigest.isEqual(hash(secret,salt).getBytes(java.nio.charset.StandardCharsets.UTF_8), expected.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private static String hex(byte[] b) { StringBuilder out=new StringBuilder(); for(byte v:b) out.append(String.format(java.util.Locale.ROOT,"%02x",v&255)); return out.toString(); }
}
