package interfaces;

import model.Book;
import model.Student;
import model.BorrowRecord;
import model.ActivityLog;
import model.LoginLog;

import java.util.List;
import java.util.Optional;

/**
 * Business contract for library operations exposed to the presentation layer.
 */
public interface LibraryService {

    void addBook(Book book) throws LibraryException;

    Optional<Book> searchBook(String bookId) throws LibraryException;

    void issueBook(String bookId) throws LibraryException;

    void returnBook(String bookId) throws LibraryException;

    List<Book> getAvailableBooks() throws LibraryException;

    List<Book> getAllBooks() throws LibraryException;

    // --- Book Operations ---
    void updateBook(Book book) throws LibraryException;

    void deleteBook(String bookId) throws LibraryException;

    List<Book> searchBooks(String criteria, String term) throws LibraryException;

    // --- Student Operations ---
    void addStudent(Student student) throws LibraryException;

    void updateStudent(Student student) throws LibraryException;

    void deleteStudent(String studentId) throws LibraryException;

    Optional<Student> searchStudent(String studentId) throws LibraryException;

    List<Student> searchStudents(String term) throws LibraryException;

    List<Student> getAllStudents() throws LibraryException;

    // --- Authentication ---
    boolean authenticateStudent(String studentId, String password) throws LibraryException;

    // --- Logging ---
    void logLogin(String username, String role, String status) throws LibraryException;

    void logActivity(String username, String role, String action, String bookId, String studentId) throws LibraryException;

    List<ActivityLog> getActivityLogs() throws LibraryException;

    List<LoginLog> getLoginLogs() throws LibraryException;

    // --- Borrow Operations ---
    void issueBook(String bookId, String studentId) throws LibraryException;

    List<BorrowRecord> getBorrowHistory(String studentId) throws LibraryException;

    List<BorrowRecord> getAllBorrowHistory() throws LibraryException;

    List<BorrowRecord> getActiveIssues(String studentId) throws LibraryException;
}

