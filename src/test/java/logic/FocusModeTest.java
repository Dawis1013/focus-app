package logic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FocusModeTest {

    @Test
    public void testFocusModeCreation() {
        FocusMode mode = new FocusMode("Work");
        assertEquals("Work", mode.getName());
        assertEquals(0, mode.getTasks().size());
        assertEquals(0, mode.getTimeSpent());
    }

    @Test
    public void testAddTask() {
        FocusMode mode = new FocusMode("Work");
        Task task = new Task("Task 1", "Desc 1");
        mode.addTask(task);
        
        assertEquals(1, mode.getTasks().size());
        assertTrue(mode.getTasks().contains(task));
    }

    @Test
    public void testRemoveTask() {
        FocusMode mode = new FocusMode("Work");
        Task task = new Task("Task 1", "Desc 1");
        mode.addTask(task);
        mode.removeTask(task);
        
        assertEquals(0, mode.getTasks().size());
        assertFalse(mode.getTasks().contains(task));
    }

    @Test
    public void testSetTimeSpent() {
        FocusMode mode = new FocusMode("Work");
        mode.setTimeSpent(100);
        assertEquals(100, mode.getTimeSpent());
        
        mode.setTimeSpent(50);
        assertEquals(150, mode.getTimeSpent());
    }

    @Test
    public void testRename() {
        FocusMode mode = new FocusMode("Work");
        mode.rename("Deep Work");
        assertEquals("Deep Work", mode.getName());
    }
}
