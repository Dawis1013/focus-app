package logic.datahandling;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Password encrypter and decrypter
 */
public class PasswordUtil {

    // BCryptPasswordEncoder handles generating a unique salt and combining it
    // with the cost factor and the hash in the final output string.
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder(12);
    // The '12' is the strength/cost factor (higher is slower and more secure)

    public static String hashPassword(String rawPassword) {
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    public static boolean checkPassword(String rawPassword, String encodedPassword) {
        return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
    }
}
