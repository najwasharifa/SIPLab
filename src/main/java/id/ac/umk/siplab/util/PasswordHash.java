package id.ac.umk.siplab.util;

import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
    private PasswordHash() {}

    public static boolean cocok(char[] password, String tersimpan) {
        if (password == null || tersimpan == null) return false;
        PBEKeySpec spec = null;
        try {
            String[] bagian = tersimpan.split(":", -1);
            if (bagian.length != 3) return false;
            int iterasi = Integer.parseInt(bagian[0]);
            if (iterasi < 100000 || iterasi > 1000000) return false;
            byte[] salt = Base64.getDecoder().decode(bagian[1]);
            byte[] hash = Base64.getDecoder().decode(bagian[2]);
            if (salt.length < 16 || hash.length != 32) return false;
            spec = new PBEKeySpec(password, salt, iterasi, 256);
            byte[] aktual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(hash, aktual);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }
}
