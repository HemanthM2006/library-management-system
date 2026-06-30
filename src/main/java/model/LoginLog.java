package model;

import java.sql.Timestamp;

/**
 * Domain entity representing a login log entry.
 */
public class LoginLog {

    private int loginLogId;
    private String username;
    private String role;
    private Timestamp loginTimestamp;
    private String status;

    public LoginLog() {
    }

    public LoginLog(int loginLogId, String username, String role, Timestamp loginTimestamp, String status) {
        this.loginLogId = loginLogId;
        this.username = username;
        this.role = role;
        this.loginTimestamp = loginTimestamp;
        this.status = status;
    }

    public int getLoginLogId() {
        return loginLogId;
    }

    public void setLoginLogId(int loginLogId) {
        this.loginLogId = loginLogId;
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

    public Timestamp getLoginTimestamp() {
        return loginTimestamp;
    }

    public void setLoginTimestamp(Timestamp loginTimestamp) {
        this.loginTimestamp = loginTimestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
