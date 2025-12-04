package main.runtime;

import logic.RegisteredUser;

/**
 * Singleton for getting the loggend on user during runtime
 */
public class AccountSession {
    private static RegisteredUser currentUser = null;

    public static void setCurrentUser(RegisteredUser user) {
        AccountSession.currentUser = user;
    }

    public static RegisteredUser getCurrentUser() {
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
