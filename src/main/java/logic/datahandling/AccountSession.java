package logic.datahandling;

import logic.User;

import java.util.Optional;

/**
 * Singleton for getting the loggend on user during runtime
 */
public class AccountSession {
    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        AccountSession.currentUser = user;
    }

    /**
     * Gets the current user during runtime
     * @param userType of User, RegisteredUser or PremiumUser
     * @return user depending on type of user
     */
    public static <T extends User> Optional<T> getCurrentUser(Class<T> userType) {
        if (userType.isInstance(currentUser)) {
            return Optional.of(userType.cast(currentUser));
        }

        return Optional.empty();
    }

    public static void logout() {
        AccountSession.currentUser = null;
    }
}
