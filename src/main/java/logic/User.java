package logic;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Transient;
import logic.datahandling.AccountSession;
import logic.datahandling.DataManager;
import logic.datahandling.PasswordUtil;
import logic.datahandling.SettingsEditor;

public class User {

    @JsonProperty("settings")
    protected Settings settings;

    public User() {
        this.settings = new Settings();
    }

	public RegisteredUser register(String username, String email, String password) {
        try {
            RegisteredUser existingUser = DataManager.findByEmail(email);

            if (existingUser != null) {
                System.out.println("[User] User with this e-mail already exist");
                return null;
            }
            String passwordHash = PasswordUtil.hashPassword(password);
            return DataManager.createUser(username, email, passwordHash, false);

        } catch (Exception e) {
            System.out.println("[User] Error registering user: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
      }

	public RegisteredUser login(String email, String password) {
		try {
            RegisteredUser user = DataManager.findByEmail(email);

			if (user == null) {
				System.out.println("[User] User with e-mail: " + email + " does not exist");
				return null;
			}
            if (!PasswordUtil.checkPassword(password, user.getPwdHash())) {
                System.out.println("[User] Incorrect password for user: " + user.getUsername());
                return null;
			}

            System.out.println("[User] User successfully logged on: " + user.getUsername());
            AccountSession.setCurrentUser(user);
            user.setSettings(SettingsEditor.getInstance().loadUserSettings(user));
            return user;
		} catch (Exception e) {
			System.out.println("[User] Error logging in user: " + e.getMessage());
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
