package interfaces;

import model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction for all book persistence operations.
 * GUI and service layers depend on this contract, not on JDBC details.
 */
public interface BookRepository {

    boolean addBook(Book book);

    Optional<Book> findById(String bookId);

    boolean updateBook(Book book);

    boolean deleteBook(String bookId);

    List<Book> findAllAvailable();

    List<Book> findAll();

    boolean existsById(String bookId);

    boolean updateAvailabilityStatus(String bookId, String status);

    List<Book> searchBooks(String criteria, String term);
}

