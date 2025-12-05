package logic;

import jakarta.persistence.*;
import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;
import main.runtime.AccountSession;

/**
 * Settings - Uživatelská nastavení
 * Obsahuje preference pro téma, zvuk, jazyk, atd.
 */
@SuppressWarnings("unused")
@Entity
@Table(name = "settings")
public class Settings {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "settings_id")
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "visual_theme")
    private EnumVisualTheme visualTheme = EnumVisualTheme.SYSTEM;

    @Column(name = "sound_theme")
    private EnumSoundTheme soundTheme = EnumSoundTheme.FOREST;

    @Column(name = "volume")
    private double volume = 1d;

    @Column(name = "language")
    private EnumLanguage language = EnumLanguage.SYSTEM;

    @Column(name = "sync_enabled")
    private Boolean syncEnabled = true;

    // Konstruktory
    public Settings() {
    }

    public Settings(Long userId) {
        this.userId = userId;
    }

    // Gettery a Settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
        if (AccountSession.getCurrentUser() instanceof PremiumUser) {
            this.visualTheme = visualTheme;
        }
    }

    public EnumSoundTheme getSoundTheme() {
        return soundTheme;
    }

    public void setSoundTheme(EnumSoundTheme soundTheme) {
        if (AccountSession.getCurrentUser() instanceof PremiumUser) {
            this.soundTheme = soundTheme;
        }
    }

    public EnumLanguage getLanguage() {
        return language;
    }

    public void setLanguage(EnumLanguage language) {
        this.language = language;
    }

    public Boolean getSyncEnabled() {
        return syncEnabled;
    }

    public void setSyncEnabled(Boolean syncEnabled) {
        this.syncEnabled = syncEnabled;
    }
}

