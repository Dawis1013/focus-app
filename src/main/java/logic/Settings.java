package logic;

import com.fasterxml.jackson.annotation.JsonProperty;
import logic.datahandling.SettingsEditor;
import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;
import logic.datahandling.AccountSession;

import java.io.Serializable;

/**
 * Settings - Uživatelská nastavení
 * Obsahuje preference pro téma, zvuk, jazyk, atd.
 */
public class Settings implements Serializable {

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("visual")
    private EnumVisualTheme visualTheme = EnumVisualTheme.SYSTEM;

    @JsonProperty("sound")
    private EnumSoundTheme soundTheme = EnumSoundTheme.FOREST;

    @JsonProperty("volume")
    private double volume = 1d;

    @JsonProperty("language")
    private EnumLanguage language = EnumLanguage.SYSTEM;

    private Boolean syncEnabled = true;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public EnumVisualTheme getVisualTheme() {
        return visualTheme;
    }

    public void setVisualTheme(EnumVisualTheme visualTheme) {
        if (AccountSession.getCurrentUser() instanceof PremiumUser && !this.visualTheme.equals(visualTheme)) {
            this.visualTheme = visualTheme;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }

    public EnumSoundTheme getSoundTheme() {
        return soundTheme;
    }

    public void setSoundTheme(EnumSoundTheme soundTheme) {
        if (AccountSession.getCurrentUser() instanceof PremiumUser && !this.soundTheme.equals(soundTheme)) {
            this.soundTheme = soundTheme;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        if (this.volume != volume) {
            this.volume = volume;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }

    public EnumLanguage getLanguage() {
        return language;
    }

    public void setLanguage(EnumLanguage language) {
        if (!this.language.equals(language)) {
            this.language = language;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }

    public Boolean getSyncEnabled() {
        return syncEnabled;
    }

    public void setSyncEnabled(Boolean syncEnabled) {
        this.syncEnabled = syncEnabled;
    }
}

