package logic.datahandling;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

    @Test
    public void testHashAndCheckPassword() {
        String password = "Brikule1234";
        String hashedPassword = PasswordUtil.hashPassword(password);
        
        assertNotNull(hashedPassword);
        assertNotEquals(password, hashedPassword);
        assertTrue(PasswordUtil.checkPassword(password, hashedPassword));
    }

    @Test
    public void testWrongPassword() {
        String password = "Brikule1234";
        String wrongPassword = "wrongPassword";
        String hashedPassword = PasswordUtil.hashPassword(password);
        
        assertFalse(PasswordUtil.checkPassword(wrongPassword, hashedPassword));
    }

    @Test
    public void testDifferentHashesForSamePassword() {
        String password = "Brikule1234";
        String hash1 = PasswordUtil.hashPassword(password);
        String hash2 = PasswordUtil.hashPassword(password);
        
        assertNotEquals(hash1, hash2); // BCrypt uses random salt
        assertTrue(PasswordUtil.checkPassword(password, hash1));
        assertTrue(PasswordUtil.checkPassword(password, hash2));
    }
}
