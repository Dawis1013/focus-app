package logic;

import logic.enums.EnumLanguage;
import logic.enums.EnumSoundTheme;
import logic.enums.EnumVisualTheme;

public class Settings {

	private EnumSoundTheme sound;
	private EnumVisualTheme visual;
	private boolean adsEnabled = true;
	private EnumLanguage language;
	private double volume;

    public Settings() {
        this.sound = EnumSoundTheme.FOREST;
        this.visual = EnumVisualTheme.SYSTEM;
        this.language = EnumLanguage.SYSTEM;
        this.volume = 1d;
    }

    public void logOut() {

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
        this.sound = sound;
	}

    public EnumSoundTheme getSound() {
        return sound;
    }

    public EnumVisualTheme getVisual() {
        return visual;
    }

    public boolean isAdsEnabled() {
        return adsEnabled;
    }

    public void setAdsEnabled(boolean adsEnabled) {
        this.adsEnabled = adsEnabled;
    }

    public EnumLanguage getLanguage() {
        return language;
    }

    public double getVolume() {
        return volume;
    }
}
