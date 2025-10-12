package overbooked;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
    private static final String ALGO = "PBKDF2WithHmacSHA256";
    private static final int ITER = 65_536;   // iterations
    private static final int KEY_LEN = 256;   // bits
    private static final int SALT_LEN = 16;   // bytes
    private static final SecureRandom RNG = new SecureRandom();

    private PasswordUtil() {}

    /** Returns "saltBase64:hashBase64" */
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) throw new IllegalArgumentException("Password required");
        byte[] salt = new byte[SALT_LEN];
        RNG.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword, salt, ITER, KEY_LEN);
        return Base64.getEncoder().encodeToString(salt) + ":" +
               Base64.getEncoder().encodeToString(hash);
    }

    /** Verifies against "saltBase64:hashBase64" */
    public static boolean verifyPassword(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) return false;
        String[] parts = stored.split(":", -1);
        if (parts.length != 2) return false;

        byte[] salt;
        byte[] expected;
        try {
            salt = Base64.getDecoder().decode(parts[0]);
            expected = Base64.getDecoder().decode(parts[1]);
        } catch (IllegalArgumentException ex) {
            return false; // bad base64
        }

        byte[] actual = pbkdf2(rawPassword, salt, ITER, KEY_LEN);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(String raw, byte[] salt, int iters, int bits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(raw.toCharArray(), salt, iters, bits);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGO);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("PBKDF2 failure", e);
        }
    }
}
