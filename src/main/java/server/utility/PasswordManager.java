package server.utility;

import java.io.FileInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

public class PasswordManager {
    private static final String PEPER = peper();

    private static String peper() {
        try {
            InputStream input = PasswordManager.class.getResourceAsStream("/peper");

            Properties properties = new Properties();

            properties.load(input);

            return properties.getProperty("peper", "1234567890");
        } catch (Exception e) {
            return "1234567890";
        }
    }

    public static String hash(String password, String SALT) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((password + SALT + PEPER).getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хэширования", e);
        }
    }

    public static String salt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
}
