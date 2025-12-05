package logic;

import main.runtime.AccountSession;
import main.runtime.DatabaseSession;
import main.runtime.UserRepository;

public class User {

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
            UserRepository userRepository = new UserRepository(DatabaseSession.getSessionFactory());
            RegisteredUser existingUser = userRepository.findByEmail(email);

            if (existingUser != null) {
                System.out.println("Uživatel s tímto e-mailem již existuje");
                return null;
            }
            String passwordHash = PasswordUtil.hashPassword(password);
            return userRepository.createUser(username, email, passwordHash, false);

        } catch (Exception e) {
            System.out.println("Chyba při registraci: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
      }

	public RegisteredUser login(String email, String password) {
		try {
			UserRepository userRepository = new UserRepository(DatabaseSession.getSessionFactory());
            RegisteredUser user = userRepository.findByEmail(email);

			if (user == null) {
				System.out.println("Uživatel s emailem '" + email + "' neexistuje");
				return null;
			}
            if (PasswordUtil.checkPassword(password, user.getPwdHash())) {
				System.out.println("Přihlášení bylo úspěšné: " + user.getUsername());
                AccountSession.setCurrentUser(user);
				return user;
			} else {
				System.out.println("Nesprávné heslo pro uživatele: " + user.getUsername());
				return null;
			}
		} catch (Exception e) {
			System.out.println("Chyba při přihlášení: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

    public Settings getSettings() {
        return settings;
    }
}
