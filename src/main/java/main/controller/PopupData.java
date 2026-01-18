package main.controller;

/**
 * @deprecated use proper back-end logic
 */
@Deprecated(forRemoval = true)
public class PopupData {

    private static PopupData instance;

    private boolean workMode = true; // Práce/Doma
    private int completedTasks = 0;  // Počet úkolů
    private long totalFocusSeconds = 0; // Čas soustředění (v sekundách)

    private PopupData() {}

    public static PopupData getInstance() {
        if (instance == null) {
            instance = new PopupData();
        }
        return instance;
    }

    public boolean isWorkMode() { return workMode; }
    public void setWorkMode(boolean workMode) { this.workMode = workMode; }

    public int getCompletedTasks() { return completedTasks; }
    public void incrementCompletedTasks() { this.completedTasks++; }

    // --- METODY PRO ČAS ---
    public long getTotalFocusSeconds() { return totalFocusSeconds; }

    public void incrementFocusSeconds() {
        this.totalFocusSeconds++;
    }
}