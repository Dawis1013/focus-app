package logic.datahandling;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import logic.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * UserRepository - DAO (Data Access Object) pro práci s uživateli v databázi
 * Poskytuje metody pro CRUD operace na uživatelích
 */
public class DataManager {

    private static final SessionFactory sessionFactory = DatabaseSession.getSessionFactory();

    private static final ObjectMapper mapper = new ObjectMapper();

    //Automatic JSON code formatting
    static {
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Vytvoří nového uživatele a uloží jej do databáze
     */
    public static RegisteredUser createUser(String username, String email, String passwordHash, boolean isPremium) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();

            Statistics stats = new Statistics();
            session.persist(stats);

            RegisteredUser user;
            if (isPremium) {
                user = new PremiumUser();
            } else {
                user = new RegisteredUser();
            }
            user.setUsername(username);
            user.setEmail(email);
            user.setPwdHash(passwordHash);

            session.persist(user);
            session.getTransaction().commit();

            return user;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Loads an object of a specified type from a JSON file.
     * If the file is missing, it attempts to create a default instance and save it.
     *
     * @param <T> The class type to be loaded
     * @param clazz The Class object representing the type T.
     * @param fileName The name of the local JSON file.
     * @return An instance of the loaded or default object.
     */
    public static <T> T readFromJson(Class<T> clazz, String fileName) throws FileNotFoundException {
        File file = new File(fileName);

        if (!file.exists()) {
            throw new FileNotFoundException("File not found, trigger default creation.");
        }

        try {
            return mapper.readValue(file, clazz);
        } catch (IOException e) {
            // Propagate IO errors for the Service layer to handle
            throw new RuntimeException("Error reading JSON file: " + fileName, e);
        }
    }

    /**
     * Saves an object to a specified JSON file.
     * @param <T> The type of the object being saved.
     * @param object The object instance to save.
     * @param fileName The name of the local JSON file.
     */
    public static <T> void writeToJson(T object, String fileName) {
        try {
            mapper.writeValue(new File(fileName), object);
            System.out.println("Object saved to " + fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Najde uživatele podle emailu
     */
    public static RegisteredUser findByEmail(String email) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();

            Query<RegisteredUser> query = session.createQuery(
                "FROM RegisteredUser WHERE email = :email",
                RegisteredUser.class
            );
            query.setParameter("email", email);

            RegisteredUser user = query.uniqueResult();
            session.getTransaction().commit();

            return user;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Najde uživatele podle ID
     */
    @SuppressWarnings("unused")
    public static RegisteredUser findById(Long id) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();
            RegisteredUser user = session.find(RegisteredUser.class, id);
            session.getTransaction().commit();
            return user;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Vrátí všechny uživatele
     */
    @SuppressWarnings("unused")
    public static List<RegisteredUser> findAll() {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();

            Query<RegisteredUser> query = session.createQuery(
                "FROM RegisteredUser",
                RegisteredUser.class
            );
            List<RegisteredUser> users = query.list();
            session.getTransaction().commit();

            return users;
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Aktualizuje uživatele
     */
    @SuppressWarnings("unused")
    public static void update(RegisteredUser user) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();
            session.merge(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }

    /**
     * Smaže uživatele
     */
    @SuppressWarnings("unused")
    public static void delete(RegisteredUser user) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();
            session.remove(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            session.getTransaction().rollback();
            throw e;
        }
    }
}

