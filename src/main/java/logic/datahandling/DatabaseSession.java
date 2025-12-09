package logic.datahandling;

import logic.PremiumUser;
import logic.RegisteredUser;
import logic.Statistics;
import main.Start;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Opens session for interacting with database
 */
public class DatabaseSession {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .applySettings(loadProperties())
                .build();

        try {
            // Create MetadataSource, which compiles the mappings
            return new MetadataSources(standardRegistry)
                    .addAnnotatedClass(RegisteredUser.class)
                    .addAnnotatedClass(PremiumUser.class)
                    .addAnnotatedClass(Statistics.class)
                    .buildMetadata()
                    .buildSessionFactory();

        } catch (Exception ex) {
            // Log the exception
            StandardServiceRegistryBuilder.destroy(standardRegistry);
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream is = Start.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (is != null) {
                properties.load(is);
            } else {
                System.err.println("app.properties not found in classpath. Check src/main/resources.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return properties;
    }
}
