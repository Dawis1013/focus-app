package logic;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordService {

    // BCryptPasswordEncoder handles generating a unique salt and combining
    // it with the cost factor and the hash in the final output string.
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder(12);
    // The '12' is the strength/cost factor (higher is slower and more secure)

    public static String hashPassword(String rawPassword) {
        // This method automatically salts and hashes the password.
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    public static boolean checkPassword(String rawPassword, String encodedPassword) {
        // This method retrieves the salt and cost from the stored hash
        // and uses it to check the raw password.
        return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
    }
}
