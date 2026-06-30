package dao;

import interfaces.BookRepository;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link BookRepository}.
 * Uses PreparedStatement for all queries to prevent SQL injection.
 */
public class BookDAO extends AbstractDAO implements BookRepository {

    private static final String INSERT_BOOK =
            "INSERT INTO books (book_id, title, author, category, publisher, price, availability_status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID =
            "SELECT book_id, title, author, category, publisher, price, availability_status "
                    + "FROM books WHERE book_id = ?";

    private static final String UPDATE_BOOK =
            "UPDATE books SET title = ?, author = ?, category = ?, publisher = ?, price = ?, "
                    + "availability_status = ? WHERE book_id = ?";

    private static final String DELETE_BOOK =
            "DELETE FROM books WHERE book_id = ?";

    private static final String SELECT_AVAILABLE =
            "SELECT book_id, title, author, category, publisher, price, availability_status "
                    + "FROM books WHERE availability_status = ? ORDER BY title";

    private static final String SELECT_ALL =
            "SELECT book_id, title, author, category, publisher, price, availability_status "
                    + "FROM books ORDER BY book_id";

    private static final String COUNT_BY_ID =
            "SELECT COUNT(*) FROM books WHERE book_id = ?";

    private static final String UPDATE_STATUS =
            "UPDATE books SET availability_status = ? WHERE book_id = ?";

    @Override
    public boolean addBook(Book book) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_BOOK)) {

            bindBookForInsert(statement, book);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to add book: " + book.getBookId(), ex);
        }
    }

    @Override
    public Optional<Book> findById(String bookId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {

            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRowToBook(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to find book: " + bookId, ex);
        }
    }

    @Override
    public boolean updateBook(Book book) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_BOOK)) {

            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getCategory());
            statement.setString(4, book.getPublisher());
            statement.setBigDecimal(5, book.getPrice());
            statement.setString(6, book.getAvailabilityStatus());
            statement.setString(7, book.getBookId());

            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to update book: " + book.getBookId(), ex);
        }
    }

    @Override
    public boolean deleteBook(String bookId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_BOOK)) {

            statement.setString(1, bookId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to delete book: " + bookId, ex);
        }
    }

    @Override
    public List<Book> findAllAvailable() {
        return findBooksByStatus(Book.STATUS_AVAILABLE);
    }

    @Override
    public List<Book> findAll() {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            return mapResultSetToList(resultSet);
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve all books", ex);
        }
    }

    @Override
    public boolean existsById(String bookId) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_ID)) {

            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to check book existence: " + bookId, ex);
        }
    }

    @Override
    public boolean updateAvailabilityStatus(String bookId, String status) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS)) {

            statement.setString(1, status);
            statement.setString(2, bookId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to update availability for book: " + bookId, ex);
        }
    }

    private List<Book> findBooksByStatus(String status) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_AVAILABLE)) {

            statement.setString(1, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapResultSetToList(resultSet);
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to retrieve books with status: " + status, ex);
        }
    }

    private void bindBookForInsert(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getBookId());
        statement.setString(2, book.getTitle());
        statement.setString(3, book.getAuthor());
        statement.setString(4, book.getCategory());
        statement.setString(5, book.getPublisher());
        statement.setBigDecimal(6, book.getPrice());
        statement.setString(7, book.getAvailabilityStatus());
    }

    private Book mapRowToBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getString("book_id"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getString("category"),
                resultSet.getString("publisher"),
                resultSet.getBigDecimal("price"),
                resultSet.getString("availability_status")
        );
    }

    private List<Book> mapResultSetToList(ResultSet resultSet) throws SQLException {
        List<Book> books = new ArrayList<>();
        while (resultSet.next()) {
            books.add(mapRowToBook(resultSet));
        }
        return books;
    }

    @Override
    public List<Book> searchBooks(String criteria, String term) {
        String baseSql = "SELECT book_id, title, author, category, publisher, price, availability_status FROM books WHERE ";
        String sql;
        boolean all = false;
        if ("Book ID".equalsIgnoreCase(criteria)) {
            sql = baseSql + "book_id LIKE ?";
        } else if ("Title".equalsIgnoreCase(criteria)) {
            sql = baseSql + "title LIKE ?";
        } else if ("Author".equalsIgnoreCase(criteria)) {
            sql = baseSql + "author LIKE ?";
        } else if ("Publisher".equalsIgnoreCase(criteria)) {
            sql = baseSql + "publisher LIKE ?";
        } else if ("Category".equalsIgnoreCase(criteria)) {
            sql = baseSql + "category LIKE ?";
        } else {
            // All Fields
            sql = baseSql + "(book_id LIKE ? OR title LIKE ? OR author LIKE ? OR publisher LIKE ? OR category LIKE ?)";
            all = true;
        }
        sql += " ORDER BY book_id";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String wildcard = "%" + term + "%";
            if (all) {
                for (int i = 1; i <= 5; i++) {
                    statement.setString(i, wildcard);
                }
            } else {
                statement.setString(1, wildcard);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapResultSetToList(resultSet);
            }
        } catch (SQLException ex) {
            throw wrapSqlException("Failed to search books by " + criteria + " for term " + term, ex);
        }
    }
}

