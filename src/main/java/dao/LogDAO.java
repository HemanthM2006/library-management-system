package dao;

import interfaces.LogRepository;
import model.ActivityLog;
import model.LoginLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link LogRepository}.
 * Log actions and logins to database.
 */
public class LogDAO extends AbstractDAO implements LogRepository {

    private static final String INSERT_ACTIVITY_LOG =
            "INSERT INTO activity_logs (username, role, action, book_id, student_id) VALUES (?, ?, ?, ?, ?)";

    private static final String INSERT_LOGIN_LOG =
            "INSERT INTO login_logs (username, role, status) VALUES (?, ?, ?)";

    private static final String SELECT_ACTIVITY_LOGS =
            "SELECT log_id, log_timestamp, username, role, action, book_id, student_id " +
                    "FROM activity_logs ORDER BY log_timestamp DESC";

    private static final String SELECT_LOGIN_LOGS =
            "SELECT login_log_id, username, role, login_timestamp, status " +
                    "FROM login_logs ORDER BY login_timestamp DESC";

    @Override
    public boolean logActivity(String username, String role, String action, String bookId, String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_ACTIVITY_LOG)) {

            statement.setString(1, username);
            statement.setString(2, role);
            statement.setString(3, action);
            statement.setString(4, bookId);
            statement.setString(5, studentId);

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            // Keep app running even if logging fails, but print error
            System.err.println("Failed to write activity log: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean logLogin(String username, String role, String status) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_LOGIN_LOG)) {

            statement.setString(1, username);
            statement.setString(2, role);
            statement.setString(3, status);

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            System.err.println("Failed to write login log: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public List<ActivityLog> getActivityLogs() {
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ACTIVITY_LOGS);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                logs.add(new ActivityLog(
                        resultSet.getInt("log_id"),
                        resultSet.getTimestamp("log_timestamp"),
                        resultSet.getString("username"),
                        resultSet.getString("role"),
                        resultSet.getString("action"),
                        resultSet.getString("book_id"),
                        resultSet.getString("student_id")
                ));
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve activity logs", ex);
        }
        return logs;
    }

    @Override
    public List<LoginLog> getLoginLogs() {
        List<LoginLog> logs = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_LOGIN_LOGS);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                logs.add(new LoginLog(
                        resultSet.getInt("login_log_id"),
                        resultSet.getString("username"),
                        resultSet.getString("role"),
                        resultSet.getTimestamp("login_timestamp"),
                        resultSet.getString("status")
                ));
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve login logs", ex);
        }
        return logs;
    }
}
