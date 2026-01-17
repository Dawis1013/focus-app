package logic.datahandling;

import logic.PremiumUser;
import logic.RegisteredUser;
import logic.Settings;
import logic.enums.SoundTheme;
import logic.enums.VisualTheme;

import java.io.FileNotFoundException;
import java.util.concurrent.*;

public class SettingsEditor {
    private static final SettingsEditor INSTANCE = new SettingsEditor();
    private static final long DEBOUNCE_MS = 500; // 500ms debounce pro ukládání

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "settings-save-async");
        t.setDaemon(true);
        return t;
    });
    private final ConcurrentHashMap<Long, ScheduledFuture<?>> pendingSaves = new ConcurrentHashMap<>();

    private SettingsEditor(){}

    public static SettingsEditor getInstance() {
        return INSTANCE;
    }

    private String getFilenameForUser(Long userId) {
        return "user_" + userId + "_settings.json";
    }

    /**
     * Called immediately after a user successfully logs in or registers.
     */
    public Settings loadUserSettings(RegisteredUser user) {
        String filename = getFilenameForUser(user.getId());
        Settings settings;

        try {
            settings = DataManager.readFromJson(Settings.class, filename);
        } catch (FileNotFoundException e) {
            System.out.println("Failed to load settings from file, generating defaults");
            settings = new Settings();
        }

        settings.setUserId(user.getId());

        boolean unauthorizedPremium = false;
        if (!(user instanceof PremiumUser)) {
            if (settings.getVisualTheme().isPremium()) {
                settings.setVisualTheme(VisualTheme.SYSTEM);
                unauthorizedPremium = true;
            }
            if (settings.getSoundTheme().isPremium()) {
                settings.setSoundTheme(SoundTheme.FOREST);
                unauthorizedPremium = true;
            }
        }

        if (unauthorizedPremium) {
            saveUserSettingsSync(settings);
        }

        return settings;
    }

    /**
     * Asynchronní uložení s debounce (500ms) - pro UI prvky, aby neupadaly při rychlých změnách
     */
    public void saveUserSettings(Settings settings) {
        if (settings == null || settings.getUserId() == null) return;

        Long userId = settings.getUserId();

        // Zrušit předchozí pending save
        ScheduledFuture<?> prev = pendingSaves.get(userId);
        if (prev != null && !prev.isDone()) {
            prev.cancel(false);
        }

        // Naplánovat nový save s debounce
        Runnable saveTask = () -> {
            try {
                String filename = getFilenameForUser(userId);
                DataManager.writeToJson(settings, filename);
                System.out.println("[SettingsEditor] Asynchronně uložena nastavení pro userId=" + userId);
            } finally {
                pendingSaves.remove(userId);
            }
        };

        ScheduledFuture<?> sf = executor.schedule(saveTask, DEBOUNCE_MS, TimeUnit.MILLISECONDS);
        pendingSaves.put(userId, sf);
    }

    /**
     * Synchronní (blokující) uložení - pro situace, kde potřebujeme zajistit ihned uložení
     */
    public void saveUserSettingsSync(Settings settings) {
        if (settings == null || settings.getUserId() == null) return;

        Long userId = settings.getUserId();

        // Zrušit pending async save
        ScheduledFuture<?> prev = pendingSaves.get(userId);
        if (prev != null && !prev.isDone()) {
            prev.cancel(false);
        }

        String filename = getFilenameForUser(userId);
        DataManager.writeToJson(settings, filename);
        pendingSaves.remove(userId);
        System.out.println("[SettingsEditor] Synchronně uložena nastavení pro userId=" + userId);
    }
}
