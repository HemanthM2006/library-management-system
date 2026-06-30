package model;

import java.sql.Timestamp;

/**
 * Domain entity representing a book borrowing record (issued or returned).
 */
public class BorrowRecord {

    private int historyId;
    private String bookId;
    private String bookTitle; // Convenience field for JTables
    private String studentId;
    private String studentName; // Convenience field for JTables
    private Timestamp issueDate;
    private Timestamp dueDate;
    private Timestamp returnDate; // Null if not returned
    private String status; // 'ISSUED' or 'RETURNED'

    public BorrowRecord() {
    }

    public BorrowRecord(int historyId, String bookId, String bookTitle, String studentId,
                        String studentName, Timestamp issueDate, Timestamp dueDate,
                        Timestamp returnDate, String status) {
        this.historyId = historyId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.studentId = studentId;
        this.studentName = studentName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Timestamp getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Timestamp issueDate) {
        this.issueDate = issueDate;
    }

    public Timestamp getDueDate() {
        return dueDate;
    }

    public void setDueDate(Timestamp dueDate) {
        this.dueDate = dueDate;
    }

    public Timestamp getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Timestamp returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
