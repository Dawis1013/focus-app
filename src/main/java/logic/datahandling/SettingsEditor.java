package logic.datahandling;

import logic.PremiumUser;
import logic.RegisteredUser;
import logic.Settings;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;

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
            settings = DataManager.load(Settings.class, filename);
        } catch (RuntimeException e) {
            System.out.println("Failed to load settings from file, generating defaults");
            settings = new Settings();
        }

        if ((settings.getVisualTheme().isPremium() || (settings.getSoundTheme().isPremium())) && !(user instanceof PremiumUser)) {
            if (settings.getVisualTheme().isPremium()) {
                settings.setVisualTheme(EnumVisualTheme.SYSTEM);
            }

            if (settings.getSoundTheme().isPremium()) {
                settings.setSoundTheme(EnumSoundTheme.FOREST);
            }

            settings.setUserId(user.getId());
            saveUserSettings(settings);
        }

        if (settings.getUserId() == null) {
            settings.setUserId(user.getId());
            saveUserSettingsNow(settings);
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
                DataManager.save(settings, filename);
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
    public void saveUserSettingsNow(Settings settings) {
        if (settings == null || settings.getUserId() == null) return;

        Long userId = settings.getUserId();

        // Zrušit pending async save
        ScheduledFuture<?> prev = pendingSaves.get(userId);
        if (prev != null && !prev.isDone()) {
            prev.cancel(false);
        }

        String filename = getFilenameForUser(userId);
        DataManager.save(settings, filename);
        pendingSaves.remove(userId);
        System.out.println("[SettingsEditor] Synchronně uložena nastavení pro userId=" + userId);
    }
}
