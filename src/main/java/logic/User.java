package logic;

import jakarta.persistence.Entity;

@Entity
public class User {

    private Settings settings;

    public User() {
        this.settings = new Settings();
    }

	public void useTimer() {

	}

	public void selectTimerMode() {

	}

	public void register() {

	}

	public void login() {

	}

    public Settings getSettings() {
        return settings;
    }
}
