package logic;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Transient;
import logic.datahandling.AccountSession;
import logic.datahandling.DataManager;
import logic.datahandling.SettingsEditor;

public class User {

    @JsonProperty("settings")
    protected Settings settings;

    public User() {
        this.settings = new Settings();
    }

	public void useTimer() {

	}

	public void selectTimerMode() {

	}

	public RegisteredUser register(String username, String email, String password) {
        try {
            RegisteredUser existingUser = DataManager.findByEmail(email);

            if (existingUser != null) {
                System.out.println("Uživatel s tímto e-mailem již existuje");
                return null;
            }
            String passwordHash = PasswordUtil.hashPassword(password);
            return DataManager.createUser(username, email, passwordHash, false);

        } catch (Exception e) {
            System.out.println("Chyba při registraci: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
      }

	public RegisteredUser login(String email, String password) {
		try {
            RegisteredUser user = DataManager.findByEmail(email);

			if (user == null) {
				System.out.println("Uživatel s emailem '" + email + "' neexistuje");
				return null;
			}
            if (!PasswordUtil.checkPassword(password, user.getPwdHash())) {
                System.out.println("Nesprávné heslo pro uživatele: " + user.getUsername());
                return null;
			}

            System.out.println("Přihlášení bylo úspěšné: " + user.getUsername());
            AccountSession.setCurrentUser(user);
            user.setSettings(SettingsEditor.getInstance().loadUserSettings(user.getId()));
            return user;
		} catch (Exception e) {
			System.out.println("Chyba při přihlášení: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

    @Transient
    public Settings getSettings() {
        return settings;
    }

    public void setSettings(Settings settings) {
        this.settings = settings;
    }
}
