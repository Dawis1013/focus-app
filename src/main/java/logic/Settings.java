package logic;

import com.fasterxml.jackson.annotation.JsonProperty;
import logic.datahandling.SettingsEditor;
import logic.enums.Language;
import logic.enums.SoundTheme;
import logic.enums.VisualTheme;

import java.io.Serializable;

/**
 * Settings - Uživatelská nastavení
 * Obsahuje preference pro téma, zvuk, jazyk, atd.
 */
public class Settings implements Serializable {

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("visual")
    private VisualTheme visualTheme;

    @JsonProperty("sound")
    private SoundTheme soundTheme;

    @JsonProperty("volume")
    private double volume;

    @JsonProperty("language")
    private Language language;

    /**
     * Creates a default settings for new user
     */
    public Settings() {
        this.visualTheme = VisualTheme.DARK;
        this.soundTheme = SoundTheme.FOREST;
        this.volume = 1d;
        this.language = Language.SYSTEM;

    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public VisualTheme getVisualTheme() {
        return visualTheme;
    }

    public void setVisualTheme(VisualTheme visualTheme) {
        if (!this.visualTheme.equals(visualTheme)) {
            this.visualTheme = visualTheme;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }

    public SoundTheme getSoundTheme() {
        return soundTheme;
    }

    public void setSoundTheme(SoundTheme soundTheme) {
        if (!this.soundTheme.equals(soundTheme)) {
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

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        if (!this.language.equals(language)) {
            this.language = language;
            SettingsEditor.getInstance().saveUserSettings(this);
        }
    }
}

