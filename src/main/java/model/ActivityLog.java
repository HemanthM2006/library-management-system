package model;

import java.sql.Timestamp;

/**
 * Domain entity representing an activity log entry.
 */
public class ActivityLog {

    private int logId;
    private Timestamp logTimestamp;
    private String username;
    private String role;
    private String action;
    private String bookId;
    private String studentId;

    public ActivityLog() {
    }

    public ActivityLog(int logId, Timestamp logTimestamp, String username, String role,
                       String action, String bookId, String studentId) {
        this.logId = logId;
        this.logTimestamp = logTimestamp;
        this.username = username;
        this.role = role;
        this.action = action;
        this.bookId = bookId;
        this.studentId = studentId;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public Timestamp getLogTimestamp() {
        return logTimestamp;
    }

    public void setLogTimestamp(Timestamp logTimestamp) {
        this.logTimestamp = logTimestamp;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
}
