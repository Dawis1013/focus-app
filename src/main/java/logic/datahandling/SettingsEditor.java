package logic.datahandling;

import logic.PremiumUser;
import logic.RegisteredUser;
import logic.Settings;
import logic.enums.EnumVisualTheme;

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
    public Settings loadUserSettings(RegisteredUser user) {
        String filename = getFilenameForUser(user.getId());
        Settings settings;


        try {
            settings = DataManager.load(Settings.class, filename);
        } catch (RuntimeException e) {
            System.out.println("Failed to load settings from file, generating defaults");
            settings = new Settings();
        }

        if ((settings.getVisualTheme().isPremium() || settings.getSoundTheme().isPremium()) && !(user instanceof PremiumUser)) {
            settings.setVisualTheme(EnumVisualTheme.SYSTEM);

            settings.setUserId(user.getId());
            saveUserSettings(settings);
        }

        if (settings.getUserId() == null) {
            settings.setUserId(user.getId());
            saveUserSettings(settings);
        }

        return settings;
    }

    /**
     * Called whenever the user changes a setting. Async method
     */
    public void saveUserSettings(Settings settings) {
        if (settings == null || settings.getUserId() == null) return;

        String filename = getFilenameForUser(settings.getUserId());

        Thread.ofVirtual().start(() ->{
           try {
               DataManager.save(settings, filename);
               System.out.println("Async completed for user: " + settings.getUserId());
           } catch (Exception e) {
               e.printStackTrace();
           }
        });
    }
}
