package interfaces;

import model.BorrowRecord;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Abstraction for borrow history and active issues persistence operations.
 */
public interface BorrowRepository {

    boolean issueBook(String bookId, String studentId, Timestamp dueDate);

    boolean returnBook(String bookId);

    Optional<BorrowRecord> findActiveIssueByBookId(String bookId);

    List<BorrowRecord> getHistoryByStudentId(String studentId);

    List<BorrowRecord> getAllHistory();

    List<BorrowRecord> getActiveIssuesByStudentId(String studentId);
}
