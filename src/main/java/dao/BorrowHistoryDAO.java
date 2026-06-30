package dao;

import interfaces.BorrowRepository;
import model.BorrowRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link BorrowRepository}.
 * Manages active book issues and historical borrowing transactions in transactions.
 */
public class BorrowHistoryDAO extends AbstractDAO implements BorrowRepository {

    private static final String INSERT_ACTIVE_ISSUE =
            "INSERT INTO issued_books (book_id, student_id, due_date) VALUES (?, ?, ?)";

    private static final String INSERT_HISTORY =
            "INSERT INTO borrow_history (book_id, student_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'ISSUED')";

    private static final String DELETE_ACTIVE_ISSUE =
            "DELETE FROM issued_books WHERE book_id = ?";

    private static final String UPDATE_HISTORY_RETURN =
            "UPDATE borrow_history SET return_date = ?, status = 'RETURNED' WHERE book_id = ? AND status = 'ISSUED'";

    private static final String SELECT_ACTIVE_ISSUE =
            "SELECT ib.issue_id, ib.book_id, b.title AS book_title, ib.student_id, s.name AS student_name, " +
                    "ib.issue_date, ib.due_date " +
                    "FROM issued_books ib " +
                    "JOIN books b ON ib.book_id = b.book_id " +
                    "JOIN students s ON ib.student_id = s.student_id " +
                    "WHERE ib.book_id = ?";

    private static final String SELECT_HISTORY_BY_STUDENT =
            "SELECT bh.history_id, bh.book_id, b.title AS book_title, bh.student_id, s.name AS student_name, " +
                    "bh.issue_date, bh.due_date, bh.return_date, bh.status " +
                    "FROM borrow_history bh " +
                    "JOIN books b ON bh.book_id = b.book_id " +
                    "JOIN students s ON bh.student_id = s.student_id " +
                    "WHERE bh.student_id = ? " +
                    "ORDER BY bh.issue_date DESC";

    private static final String SELECT_ALL_HISTORY =
            "SELECT bh.history_id, bh.book_id, b.title AS book_title, bh.student_id, s.name AS student_name, " +
                    "bh.issue_date, bh.due_date, bh.return_date, bh.status " +
                    "FROM borrow_history bh " +
                    "JOIN books b ON bh.book_id = b.book_id " +
                    "JOIN students s ON bh.student_id = s.student_id " +
                    "ORDER BY bh.issue_date DESC";

    private static final String SELECT_ACTIVE_ISSUES_BY_STUDENT =
            "SELECT ib.issue_id, ib.book_id, b.title AS book_title, ib.student_id, s.name AS student_name, " +
                    "ib.issue_date, ib.due_date " +
                    "FROM issued_books ib " +
                    "JOIN books b ON ib.book_id = b.book_id " +
                    "JOIN students s ON ib.student_id = s.student_id " +
                    "WHERE ib.student_id = ? " +
                    "ORDER BY ib.issue_date DESC";

    @Override
    public boolean issueBook(String bookId, String studentId, Timestamp dueDate) {
        Connection connection = null;
        try {
            connection = getConnection();
            connection.setAutoCommit(false);

            // 1. Insert into issued_books
            try (PreparedStatement stmt1 = connection.prepareStatement(INSERT_ACTIVE_ISSUE)) {
                stmt1.setString(1, bookId);
                stmt1.setString(2, studentId);
                stmt1.setTimestamp(3, dueDate);
                stmt1.executeUpdate();
            }

            // Get the current insert timestamp to sync history
            Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());

            // 2. Insert into borrow_history
            try (PreparedStatement stmt2 = connection.prepareStatement(INSERT_HISTORY)) {
                stmt2.setString(1, bookId);
                stmt2.setString(2, studentId);
                stmt2.setTimestamp(3, currentTimestamp); // Use exact issue time
                stmt2.setTimestamp(4, dueDate);
                stmt2.executeUpdate();
            }

            connection.commit();
            return true;
        } catch (SQLException ex) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw wrapSqlException("Failed to issue book: " + bookId + " to student " + studentId, ex);
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public boolean returnBook(String bookId) {
        Connection connection = null;
        try {
            connection = getConnection();
            connection.setAutoCommit(false);

            // 1. Delete from issued_books
            int deleted;
            try (PreparedStatement stmt1 = connection.prepareStatement(DELETE_ACTIVE_ISSUE)) {
                stmt1.setString(1, bookId);
                deleted = stmt1.executeUpdate();
            }

            if (deleted == 0) {
                connection.rollback();
                return false;
            }

            // 2. Update borrow_history
            Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
            try (PreparedStatement stmt2 = connection.prepareStatement(UPDATE_HISTORY_RETURN)) {
                stmt2.setTimestamp(1, currentTimestamp);
                stmt2.setString(2, bookId);
                stmt2.executeUpdate();
            }

            connection.commit();
            return true;
        } catch (SQLException ex) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw wrapSqlException("Failed to return book: " + bookId, ex);
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public Optional<BorrowRecord> findActiveIssueByBookId(String bookId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ACTIVE_ISSUE)) {

            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    BorrowRecord record = new BorrowRecord(
                            resultSet.getInt("issue_id"),
                            resultSet.getString("book_id"),
                            resultSet.getString("book_title"),
                            resultSet.getString("student_id"),
                            resultSet.getString("student_name"),
                            resultSet.getTimestamp("issue_date"),
                            resultSet.getTimestamp("due_date"),
                            null,
                            "ISSUED"
                    );
                    return Optional.of(record);
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to find active issue for book: " + bookId, ex);
        }
    }

    @Override
    public List<BorrowRecord> getHistoryByStudentId(String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_HISTORY_BY_STUDENT)) {

            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapHistoryResultSet(resultSet);
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve borrow history for student: " + studentId, ex);
        }
    }

    @Override
    public List<BorrowRecord> getAllHistory() {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_HISTORY);
             ResultSet resultSet = statement.executeQuery()) {

            return mapHistoryResultSet(resultSet);
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve all borrow history", ex);
        }
    }

    @Override
    public List<BorrowRecord> getActiveIssuesByStudentId(String studentId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ACTIVE_ISSUES_BY_STUDENT)) {

            statement.setString(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<BorrowRecord> records = new ArrayList<>();
                while (resultSet.next()) {
                    records.add(new BorrowRecord(
                            resultSet.getInt("issue_id"),
                            resultSet.getString("book_id"),
                            resultSet.getString("book_title"),
                            resultSet.getString("student_id"),
                            resultSet.getString("student_name"),
                            resultSet.getTimestamp("issue_date"),
                            resultSet.getTimestamp("due_date"),
                            null,
                            "ISSUED"
                    ));
                }
                return records;
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve active issues for student: " + studentId, ex);
        }
    }

    private List<BorrowRecord> mapHistoryResultSet(ResultSet resultSet) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        while (resultSet.next()) {
            records.add(new BorrowRecord(
                    resultSet.getInt("history_id"),
                    resultSet.getString("book_id"),
                    resultSet.getString("book_title"),
                    resultSet.getString("student_id"),
                    resultSet.getString("student_name"),
                    resultSet.getTimestamp("issue_date"),
                    resultSet.getTimestamp("due_date"),
                    resultSet.getTimestamp("return_date"),
                    resultSet.getString("status")
            ));
        }
        return records;
    }
}
