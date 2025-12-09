package logic.datahandling;

import logic.Settings;

public class SettingsEditor {
    private static final SettingsEditor INSTANCE = new SettingsEditor();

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
    public Settings loadUserSettings(Long userId) {
        String filename = getFilenameForUser(userId);
        Settings settings;


        try {
            settings = DataManager.load(Settings.class, filename);
        } catch (RuntimeException e) {
            System.out.println("Failed to load settings from file, generating defaults");
            settings = new Settings();
        }

        if (settings.getUserId() == null) {
            settings.setUserId(userId);
            saveUserSettings(settings);
        }

        return settings;
    }

    /**
     * Called whenever the user changes a setting.
     */
    public void saveUserSettings(Settings settings) {
        if (settings == null || settings.getUserId() == null) return;

        String filename = getFilenameForUser(settings.getUserId());
        DataManager.save(settings, filename);
    }
}
