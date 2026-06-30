package service;

import database.DataAccessException;
import interfaces.BookRepository;
import interfaces.LibraryException;
import utility.ValidationUtil;

/**
 * Abstract base service with shared repository access and error handling.
 */
public abstract class BaseLibraryService {

    protected final BookRepository bookRepository;

    protected BaseLibraryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Converts unchecked DAO failures into checked library exceptions for the UI.
     */
    protected LibraryException handleDataAccessError(String userMessage, DataAccessException cause) {
        return new LibraryException(userMessage, cause);
    }

    /**
     * Validates a Book ID using the shared validation utility.
     */
    protected String validateAndNormalizeBookId(String bookId) throws LibraryException {
        return ValidationUtil.validateBookId(bookId);
    }
}
