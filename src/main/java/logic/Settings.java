package logic;

import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;
import main.runtime.AccountSession;

public class Settings {

	private EnumSoundTheme sound;
	private EnumVisualTheme visual;
	private boolean ads;
	private EnumLanguage language;
	private double volume;

    //Default settings
    public Settings() {
        this.sound = EnumSoundTheme.FOREST;
        this.visual = EnumVisualTheme.SYSTEM;
        this.language = EnumLanguage.SYSTEM;
        this.volume = 1d;
        this.setAds();
    }

    public void logOut() {
        //return to log in scene
        AccountSession.logout();
	}

	public void changeVolume(double v) {
        if (v < 0 || v > 1) {
            return;
        }

        this.volume = v;
	}

	public void changeLanguage(EnumLanguage language) {
        this.language = language;
	}

	public void changeVisualTheme(EnumVisualTheme visual) {
        this.visual = visual;
    }

	public void changeSoundTheme(EnumSoundTheme sound) {
        if (AccountSession.getCurrentUser() instanceof PremiumUser) {
            this.sound = sound;
        }
    }

    public EnumSoundTheme getSound() {
        return sound;
    }

    public EnumVisualTheme getVisual() {
        return visual;
    }

    public boolean isAds() {
        return ads;
    }

    public void setAds() {
        this.ads = !(AccountSession.getCurrentUser() instanceof PremiumUser);
    }

    public EnumLanguage getLanguage() {
        return language;
    }

    public double getVolume() {
        return volume;
    }
}
