package id.ac.telkom.kostku.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hashPassword(String passwordAsli) {
        if (passwordAsli == null || passwordAsli.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasilByte = md.digest(passwordAsli.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < hasilByte.length; i++) {
                String bagian = Integer.toHexString(0xff & hasilByte[i]);
                if (bagian.length() == 1) {
                    hex.append('0');
                }
                hex.append(bagian);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", e);
        }
    }

    public static boolean cocok(String passwordAsli, String passwordHash) {
        if (passwordAsli == null || passwordHash == null) {
            return false;
        }
        return hashPassword(passwordAsli).equals(passwordHash);
    }
}
