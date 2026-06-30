package interfaces;

import model.ActivityLog;
import model.LoginLog;

import java.util.List;

/**
 * Abstraction for activity and login logs operations.
 */
public interface LogRepository {

    boolean logActivity(String username, String role, String action, String bookId, String studentId);

    boolean logLogin(String username, String role, String status);

    List<ActivityLog> getActivityLogs();

    List<LoginLog> getLoginLogs();
}
