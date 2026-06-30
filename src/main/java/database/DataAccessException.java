package database;

/**
 * Unchecked exception for JDBC failures within the data access layer.
 * Wrapped into {@link interfaces.LibraryException} by the service layer.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
