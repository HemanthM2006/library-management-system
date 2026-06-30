package service;

import dao.BookDAO;
import dao.StudentDAO;
import dao.BorrowHistoryDAO;
import dao.LogDAO;
import database.DataAccessException;
import interfaces.BookRepository;
import interfaces.StudentRepository;
import interfaces.BorrowRepository;
import interfaces.LogRepository;
import interfaces.LibraryException;
import interfaces.LibraryService;
import model.Book;
import model.Student;
import model.BorrowRecord;
import model.ActivityLog;
import model.LoginLog;
import utility.AppConstants;
import utility.ValidationUtil;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for library operations.
 * Validates rules and delegates persistence to the repository layers.
 */
public class BookService extends BaseLibraryService implements LibraryService {

    private final StudentRepository studentRepository;
    private final BorrowRepository borrowRepository;
    private final LogRepository logRepository;

    /** Default constructor wires the JDBC DAO implementations. */
    public BookService() {
        this(new BookDAO(), new StudentDAO(), new BorrowHistoryDAO(), new LogDAO());
    }

    /** Constructor for dependency injection / testing. */
    public BookService(BookRepository bookRepository, StudentRepository studentRepository,
                       BorrowRepository borrowRepository, LogRepository logRepository) {
        super(bookRepository);
        this.studentRepository = studentRepository;
        this.borrowRepository = borrowRepository;
        this.logRepository = logRepository;
    }

    @Override
    public void addBook(Book book) throws LibraryException {
        Book validatedBook = validateAndNormalizeBook(book);

        if (bookRepository.existsById(validatedBook.getBookId())) {
            throw new LibraryException(
                    "Duplicate Book ID: '" + validatedBook.getBookId() + "' already exists.");
        }

        validatedBook.setAvailabilityStatus(Book.STATUS_AVAILABLE);

        try {
            if (!bookRepository.addBook(validatedBook)) {
                throw new LibraryException("Failed to add book. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while adding book.", ex);
        }
    }

    @Override
    public Optional<Book> searchBook(String bookId) throws LibraryException {
        String normalizedId = validateAndNormalizeBookId(bookId);

        try {
            return bookRepository.findById(normalizedId);
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while searching for book.", ex);
        }
    }

    @Override
    public void issueBook(String bookId) throws LibraryException {
        throw new LibraryException("Student ID is required to issue a book.");
    }

    @Override
    public void issueBook(String bookId, String studentId) throws LibraryException {
        String normalizedBookId = validateAndNormalizeBookId(bookId);
        if (ValidationUtil.isBlank(studentId)) {
            throw new LibraryException("Student ID is required to issue a book.");
        }
        String normalizedStudentId = studentId.trim();

        try {
            Book book = bookRepository.findById(normalizedBookId)
                    .orElseThrow(() -> new LibraryException(
                            "Book with ID '" + normalizedBookId + "' was not found."));

            if (!book.isAvailable()) {
                throw new LibraryException(
                        "Cannot issue: '" + book.getTitle() + "' is already issued.");
            }

            if (!studentRepository.existsById(normalizedStudentId)) {
                throw new LibraryException(
                        "Student with ID '" + normalizedStudentId + "' was not found.");
            }

            // Calculate due date (14 days from now)
            Timestamp dueDate = new Timestamp(System.currentTimeMillis() + 14L * 24 * 60 * 60 * 1000);

            // Update book availability in catalog
            if (!bookRepository.updateAvailabilityStatus(normalizedBookId, Book.STATUS_ISSUED)) {
                throw new LibraryException("Failed to update book status.");
            }

            // Perform issue transaction
            if (!borrowRepository.issueBook(normalizedBookId, normalizedStudentId, dueDate)) {
                // Rollback status
                bookRepository.updateAvailabilityStatus(normalizedBookId, Book.STATUS_AVAILABLE);
                throw new LibraryException("Failed to issue book. Please try again.");
            }

        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while issuing book.", ex);
        }
    }

    @Override
    public void returnBook(String bookId) throws LibraryException {
        String normalizedBookId = validateAndNormalizeBookId(bookId);

        try {
            Book book = bookRepository.findById(normalizedBookId)
                    .orElseThrow(() -> new LibraryException(
                            "Book with ID '" + normalizedBookId + "' was not found."));

            if (book.isAvailable()) {
                throw new LibraryException(
                        "Cannot return: '" + book.getTitle() + "' is already available.");
            }

            // Resolve the student who borrowed it to log correctly
            Optional<BorrowRecord> activeIssueOpt = borrowRepository.findActiveIssueByBookId(normalizedBookId);
            String studentId = activeIssueOpt.map(BorrowRecord::getStudentId).orElse("UNKNOWN");

            // Update book availability in catalog
            if (!bookRepository.updateAvailabilityStatus(normalizedBookId, Book.STATUS_AVAILABLE)) {
                throw new LibraryException("Failed to update book status.");
            }

            // Perform return transaction
            if (!borrowRepository.returnBook(normalizedBookId)) {
                // Rollback status
                bookRepository.updateAvailabilityStatus(normalizedBookId, Book.STATUS_ISSUED);
                throw new LibraryException("Failed to return book. Please try again.");
            }

        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while returning book.", ex);
        }
    }

    @Override
    public List<Book> getAvailableBooks() throws LibraryException {
        try {
            return bookRepository.findAllAvailable();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while fetching available books.", ex);
        }
    }

    @Override
    public List<Book> getAllBooks() throws LibraryException {
        try {
            return bookRepository.findAll();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while fetching books.", ex);
        }
    }

    // --- Book Operations ---

    @Override
    public void updateBook(Book book) throws LibraryException {
        Book validatedBook = validateAndNormalizeBook(book);

        if (!bookRepository.existsById(validatedBook.getBookId())) {
            throw new LibraryException(
                    "Book with ID: '" + validatedBook.getBookId() + "' does not exist.");
        }

        try {
            if (!bookRepository.updateBook(validatedBook)) {
                throw new LibraryException("Failed to update book. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while updating book.", ex);
        }
    }

    @Override
    public void deleteBook(String bookId) throws LibraryException {
        String normalizedId = validateAndNormalizeBookId(bookId);

        try {
            Book book = bookRepository.findById(normalizedId)
                    .orElseThrow(() -> new LibraryException(
                            "Book with ID '" + normalizedId + "' was not found."));

            if (!book.isAvailable()) {
                throw new LibraryException(
                        "Cannot delete: '" + book.getTitle() + "' is currently issued.");
            }

            if (!bookRepository.deleteBook(normalizedId)) {
                throw new LibraryException("Failed to delete book. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while deleting book.", ex);
        }
    }

    @Override
    public List<Book> searchBooks(String criteria, String term) throws LibraryException {
        if (ValidationUtil.isBlank(term)) {
            return getAllBooks();
        }
        try {
            return bookRepository.searchBooks(criteria, term.trim());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while searching books.", ex);
        }
    }

    // --- Student Operations ---

    @Override
    public void addStudent(Student student) throws LibraryException {
        Student validated = validateAndNormalizeStudent(student);

        if (studentRepository.existsById(validated.getStudentId())) {
            throw new LibraryException(
                    "Duplicate Student ID: '" + validated.getStudentId() + "' already exists.");
        }

        try {
            if (!studentRepository.addStudent(validated)) {
                throw new LibraryException("Failed to add student. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while adding student.", ex);
        }
    }

    @Override
    public void updateStudent(Student student) throws LibraryException {
        Student validated = validateAndNormalizeStudent(student);

        if (!studentRepository.existsById(validated.getStudentId())) {
            throw new LibraryException(
                    "Student with ID: '" + validated.getStudentId() + "' does not exist.");
        }

        try {
            if (!studentRepository.updateStudent(validated)) {
                throw new LibraryException("Failed to update student. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while updating student.", ex);
        }
    }

    @Override
    public void deleteStudent(String studentId) throws LibraryException {
        if (ValidationUtil.isBlank(studentId)) {
            throw new LibraryException("Student ID is required.");
        }
        String normalizedId = studentId.trim();

        try {
            if (!studentRepository.existsById(normalizedId)) {
                throw new LibraryException("Student with ID '" + normalizedId + "' was not found.");
            }

            // Check for active issues
            List<BorrowRecord> active = borrowRepository.getActiveIssuesByStudentId(normalizedId);
            if (!active.isEmpty()) {
                throw new LibraryException("Cannot delete student: Student has active borrowed books.");
            }

            if (!studentRepository.deleteStudent(normalizedId)) {
                throw new LibraryException("Failed to delete student. Please try again.");
            }
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while deleting student.", ex);
        }
    }

    @Override
    public Optional<Student> searchStudent(String studentId) throws LibraryException {
        if (ValidationUtil.isBlank(studentId)) {
            throw new LibraryException("Student ID is required.");
        }
        try {
            return studentRepository.findById(studentId.trim());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while searching for student.", ex);
        }
    }

    @Override
    public List<Student> searchStudents(String term) throws LibraryException {
        if (ValidationUtil.isBlank(term)) {
            return getAllStudents();
        }
        try {
            return studentRepository.searchStudents(term.trim());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while searching students.", ex);
        }
    }

    @Override
    public List<Student> getAllStudents() throws LibraryException {
        try {
            return studentRepository.findAll();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error while fetching students.", ex);
        }
    }

    // --- Authentication ---

    @Override
    public boolean authenticateStudent(String studentId, String password) throws LibraryException {
        if (ValidationUtil.isBlank(studentId) || ValidationUtil.isBlank(password)) {
            return false;
        }
        try {
            Optional<Student> studentOpt = studentRepository.findById(studentId.trim());
            return studentOpt.isPresent() && password.equals(studentOpt.get().getPassword());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error during student authentication.", ex);
        }
    }

    // --- Logging ---

    @Override
    public void logLogin(String username, String role, String status) throws LibraryException {
        try {
            logRepository.logLogin(username, role, status);
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error logging login.", ex);
        }
    }

    @Override
    public void logActivity(String username, String role, String action, String bookId, String studentId) throws LibraryException {
        try {
            logRepository.logActivity(username, role, action, bookId, studentId);
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error logging activity.", ex);
        }
    }

    @Override
    public List<ActivityLog> getActivityLogs() throws LibraryException {
        try {
            return logRepository.getActivityLogs();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error fetching activity logs.", ex);
        }
    }

    @Override
    public List<LoginLog> getLoginLogs() throws LibraryException {
        try {
            return logRepository.getLoginLogs();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error fetching login logs.", ex);
        }
    }

    // --- Borrow Operations ---

    @Override
    public List<BorrowRecord> getBorrowHistory(String studentId) throws LibraryException {
        if (ValidationUtil.isBlank(studentId)) {
            throw new LibraryException("Student ID is required.");
        }
        try {
            return borrowRepository.getHistoryByStudentId(studentId.trim());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error fetching borrow history.", ex);
        }
    }

    @Override
    public List<BorrowRecord> getAllBorrowHistory() throws LibraryException {
        try {
            return borrowRepository.getAllHistory();
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error fetching all borrow history.", ex);
        }
    }

    @Override
    public List<BorrowRecord> getActiveIssues(String studentId) throws LibraryException {
        if (ValidationUtil.isBlank(studentId)) {
            throw new LibraryException("Student ID is required.");
        }
        try {
            return borrowRepository.getActiveIssuesByStudentId(studentId.trim());
        } catch (DataAccessException ex) {
            throw handleDataAccessError("Database error fetching active issues.", ex);
        }
    }

    /**
     * Validates and returns a normalized copy of the book for persistence.
     */
    private Book validateAndNormalizeBook(Book book) throws LibraryException {
        if (book == null) {
            throw new LibraryException("Book details cannot be empty.");
        }

        String normalizedId = ValidationUtil.validateBookId(book.getBookId());
        String title = ValidationUtil.validateRequiredText(
                book.getTitle(), "Title", AppConstants.MAX_TITLE_LENGTH);
        String author = ValidationUtil.validateRequiredText(
                book.getAuthor(), "Author", AppConstants.MAX_AUTHOR_LENGTH);
        String category = ValidationUtil.validateRequiredText(
                book.getCategory(), "Category", AppConstants.MAX_CATEGORY_LENGTH);
        String publisher = ValidationUtil.validateRequiredText(
                book.getPublisher(), "Publisher", AppConstants.MAX_PUBLISHER_LENGTH);

        if (book.getPrice() == null) {
            throw new LibraryException("Price is required.");
        }
        ValidationUtil.parseAndValidatePrice(book.getPrice().toPlainString());

        return new Book(normalizedId, title, author, category, publisher, book.getPrice(), book.getAvailabilityStatus());
    }

    /**
     * Validates and returns a normalized copy of the student for persistence.
     */
    private Student validateAndNormalizeStudent(Student student) throws LibraryException {
        if (student == null) {
            throw new LibraryException("Student details cannot be empty.");
        }

        String studentId = ValidationUtil.validateRequiredText(
                student.getStudentId(), "Student ID", 20);
        
        // Student ID should contain letters, numbers, hyphen, underscore
        if (!studentId.matches("^[A-Za-z0-9_-]+$")) {
            throw new LibraryException("Student ID may only contain letters, numbers, hyphen (-), and underscore (_).");
        }

        String name = ValidationUtil.validateRequiredText(
                student.getName(), "Name", 100);
        String password = ValidationUtil.validateRequiredText(
                student.getPassword(), "Password", 100);
        
        String email = student.getEmail();
        if (email != null) {
            email = email.trim();
            if (!email.isEmpty() && !email.contains("@")) {
                throw new LibraryException("Email must be valid.");
            }
        }
        
        String dept = student.getDepartment();
        if (dept != null) {
            dept = dept.trim();
        }

        return new Student(studentId, name, password, email, dept, student.getMemberType());
    }
}
