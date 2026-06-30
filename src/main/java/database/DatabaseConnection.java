package database;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import utility.AppConstants;

/**
 * Singleton-style utility for obtaining JDBC connections.
 * Loads credentials from database.properties, environment variables,
 * or a user-local override file.
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_FILE = "database.properties";
    private static final Path USER_CONFIG_PATH = Path.of(
            System.getProperty("user.home"), ".library-management", "database.properties");

    private static String url;
    private static String username;
    private static String password;

    static {
        loadConfiguration();
    }

    private DatabaseConnection() {
        // Utility class — prevent instantiation
    }

    private static void loadConfiguration() {
        Properties defaults = loadClasspathProperties();
        Properties userOverrides = loadUserProperties();

        url = firstNonBlank(
                System.getenv("DB_URL"),
                userOverrides.getProperty("db.url"),
                defaults.getProperty("db.url")
        );
        username = firstNonBlank(
                System.getenv("DB_USERNAME"),
                userOverrides.getProperty("db.username"),
                defaults.getProperty("db.username")
        );
        password = firstNonBlank(
                System.getenv("DB_PASSWORD"),
                userOverrides.getProperty("db.password"),
                defaults.getProperty("db.password", "")
        );
    }

    private static Properties loadClasspathProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Unable to find " + PROPERTIES_FILE + " on the classpath.");
            }
            props.load(input);
        } catch (IOException ex) {
            throw new ExceptionInInitializerError(
                    "Failed to load database configuration: " + ex.getMessage());
        }
        return props;
    }

    private static Properties loadUserProperties() {
        Properties props = new Properties();
        if (!Files.exists(USER_CONFIG_PATH)) {
            return props;
        }
        try (InputStream input = Files.newInputStream(USER_CONFIG_PATH)) {
            props.load(input);
        } catch (IOException ex) {
            System.err.println("Warning: Could not read user database config: " + ex.getMessage());
        }
        return props;
    }

    /**
     * Applies runtime credentials, typically from the connection dialog.
     */
    public static void configure(String jdbcUrl, String user, String pass) {
        url = jdbcUrl;
        username = user;
        password = pass == null ? "" : pass;
    }

    /**
     * Persists credentials to the user home directory for future launches.
     */
    public static void saveUserConfiguration(String jdbcUrl, String user, String pass)
            throws IOException {
        configure(jdbcUrl, user, pass);

        Files.createDirectories(USER_CONFIG_PATH.getParent());
        Properties props = new Properties();
        props.setProperty("db.url", jdbcUrl);
        props.setProperty("db.username", user);
        props.setProperty("db.password", pass == null ? "" : pass);

        try (OutputStream output = Files.newOutputStream(USER_CONFIG_PATH)) {
            props.store(output, "Library Management System database settings");
        }
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsername() {
        return username;
    }

    public static void ensureLibraryDatabaseInUrl() throws IOException {
        String dbName = AppConstants.DATABASE_NAME;
        if (url.contains("/" + dbName)) {
            return;
        }

        // Migrate legacy configs that still point at the old database name
        String normalizedUrl = url.replace("/library_db", "/" + dbName);

        String libraryUrl = normalizedUrl.replace("/?", "/" + dbName + "?")
                .replaceFirst("jdbc:mysql://([^/]+)$", "jdbc:mysql://$1/" + dbName);

        saveUserConfiguration(libraryUrl, username, password);
    }

    /**
     * Creates and returns a new JDBC connection.
     * Caller is responsible for closing the connection.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Verifies that the database is reachable with current settings.
     */
    public static boolean testConnection() {
        return testConnection(url, username, password);
    }

    /**
     * Verifies connectivity using explicit credentials before saving them.
     */
    public static boolean testConnection(String jdbcUrl, String user, String pass) {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, user, pass)) {
            return connection.isValid(3);
        } catch (SQLException ex) {
            return false;
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
