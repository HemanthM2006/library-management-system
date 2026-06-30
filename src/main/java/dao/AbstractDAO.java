package dao;

import database.DatabaseConnection;
import database.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract base DAO providing shared JDBC connection access.
 * Concrete DAO classes inherit connection handling via polymorphism.
 */
public abstract class AbstractDAO {

    /**
     * Obtains a new JDBC connection. Caller must close via try-with-resources.
     */
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    /**
     * Wraps SQLException into a consistent unchecked data access exception.
     */
    protected DataAccessException wrapSqlException(String message, SQLException cause) {
        return new DataAccessException(message, cause);
    }
}
