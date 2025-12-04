package logic;

import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import main.runtime.AccountSession;
import main.runtime.DatabaseSession;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

public class User {

    private final Settings settings;

    public User() {
        this.settings = new Settings();
    }

	public void useTimer() {

	}

	public void selectTimerMode() {

	}

	public void register(String username, String email, String pwd) {
        String pwdHash = PasswordUtil.hashPassword(pwd);

        RegisteredUser user = new RegisteredUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPwdHash(pwdHash);

        Transaction transaction = null;

        try (Session session = DatabaseSession.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            session.persist(user);
            transaction.commit();
            System.out.println("User registered successfully");
        } catch (PersistenceException e) {
            if (transaction != null) {
                transaction.rollback();
            }

            // Check if it's a "Duplicate Entry" error
            if (e.getCause() instanceof ConstraintViolationException) {
                System.err.println("Error: A user with this email or username already exists.");
                System.out.println("User already exist");
            } else {
                e.printStackTrace();
                throw new RuntimeException("Database error during registration");
            }
        }
	}

	public RegisteredUser login(String pwd, String email) {
        try (Session session = DatabaseSession.getSessionFactory().openSession()) {
            session.beginTransaction();

            RegisteredUser user;

            try {
                user = session.createQuery("SELECT u FROM User u WHERE u.email = :email", RegisteredUser.class)
                        .setParameter("email", email)
                        .getSingleResult();
            } catch (NoResultException e) {
                System.out.println("User does not exist yet");
                return null;
            }

            String storedHash = user.getPwdHash();

            if (PasswordUtil.checkPassword(pwd, storedHash)) {
                AccountSession.setCurrentUser(user);
                return user;
            } else {
                System.out.println("Incorrect password");
                return null;
            }
        }
	}

    public Settings getSettings() {
        return settings;
    }
}
