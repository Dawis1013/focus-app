package main.runtime;

import logic.RegisteredUser;
import logic.User;

/**
 * Singleton for getting the loggend on user during runtime
 */
public class AccountSession {
    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        AccountSession.currentUser = user;
    }

    public static User getCurrentUser() {
        if (currentUser == null) {
            System.out.println("User not logged in");
            return null;
        }

        return currentUser;
    }

    public static void logout() {
        AccountSession.currentUser = null;
    }
}
