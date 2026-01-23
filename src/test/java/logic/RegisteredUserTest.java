package logic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegisteredUserTest {

    @Test
    public void testRegisteredUserCreation() {
        RegisteredUser user = new RegisteredUser();
        assertNotNull(user.getFocusModes());
        assertEquals(1, user.getFocusModes().size());
        assertEquals("Domov", user.getFocusModes().get(0).getName());
        assertEquals(user.getFocusModes().get(0), user.getCurrentFocusMode());
    }

    @Test
    public void testSetAndGetUsername() {
        RegisteredUser user = new RegisteredUser();
        user.setUsername("testuser");
        assertEquals("testuser", user.getUsername());
    }

    @Test
    public void testSetAndGetEmail() {
        RegisteredUser user = new RegisteredUser();
        user.setEmail("test@example.com");
        assertEquals("test@example.com", user.getEmail());
    }

    @Test
    public void testSetAndGetPwdHash() {
        RegisteredUser user = new RegisteredUser();
        user.setPwdHash("hashed_password");
        assertEquals("hashed_password", user.getPwdHash());
    }

    @Test
    public void testSetCurrentFocusMode() {
        RegisteredUser user = new RegisteredUser();
        FocusMode newMode = new FocusMode("Study");
        

        user.setCurrentFocusMode(newMode);
        assertNotEquals(newMode, user.getCurrentFocusMode());
        
        user.getFocusModes().add(newMode);
        user.setCurrentFocusMode(newMode);
        assertEquals(newMode, user.getCurrentFocusMode());
    }
}
