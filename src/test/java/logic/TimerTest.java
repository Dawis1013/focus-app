package logic;

import logic.datahandling.AccountSession;
import logic.enums.TimerMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TimerTest {

    private Timer timer;

    @BeforeEach
    public void setUp() {
        timer = Timer.getInstance();
        timer.stop();
        timer.setMode(TimerMode.POMODORO);
    }

    @Test
    public void testSingleton() {
        Timer anotherTimer = Timer.getInstance();
        assertSame(timer, anotherTimer);
    }

    @Test
    public void testInitialState() {
        assertEquals(TimerMode.POMODORO.getSeconds(), timer.getSecondsRemainingProperty().get());
        assertFalse(timer.isRunning());
        assertEquals(TimerMode.POMODORO, timer.getCurrentModeProperty().get());
    }

    @Test
    public void testSetMode() {
        timer.setMode(TimerMode.SHORT_BREAK);
        assertEquals(TimerMode.SHORT_BREAK.getSeconds(), timer.getSecondsRemainingProperty().get());
        assertEquals(TimerMode.SHORT_BREAK, timer.getCurrentModeProperty().get());
        
        timer.setMode(TimerMode.LONG_BREAK);
        assertEquals(TimerMode.LONG_BREAK.getSeconds(), timer.getSecondsRemainingProperty().get());
        assertEquals(TimerMode.LONG_BREAK, timer.getCurrentModeProperty().get());
    }

    @Test
    public void testSetCustomTime() {
        timer.setCustomTime(10, 30);
        assertEquals(630, timer.getSecondsRemainingProperty().get());
    }

    @Test
    public void testStartPauseStop() {
        timer.setCustomTime(1, 0);
        // Nelze snadno testovat kvůli JavaFX toolkitu
        // timer.start();
        // assertTrue(timer.isRunning());
        
        timer.pause();
        assertFalse(timer.isRunning());
        assertEquals(60, timer.getSecondsRemainingProperty().get());
        
        // timer.start();
        timer.stop();
        assertFalse(timer.isRunning());
        assertEquals(TimerMode.POMODORO.getSeconds(), timer.getSecondsRemainingProperty().get());
    }

    @Test
    public void testReset() {
        timer.setMode(TimerMode.SHORT_BREAK);
        timer.setCustomTime(0, 30);
        timer.reset();
        assertEquals(TimerMode.SHORT_BREAK.getSeconds(), timer.getSecondsRemainingProperty().get());
        assertFalse(timer.isRunning());
    }

    @Test
    public void testSaveTimeSpent() {
        RegisteredUser user = new RegisteredUser();
        AccountSession.setCurrentUser(user);
        
        timer.setMode(TimerMode.POMODORO);
        timer.setCustomTime(0, 10);
    }
}
