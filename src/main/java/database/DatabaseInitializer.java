package database;

import utility.AppConstants;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Utility to initialize the database schema from the bundled SQL script.
 */
public final class DatabaseInitializer {

    private static final String SCHEMA_RESOURCE = "library_management.sql";

    private DatabaseInitializer() {
    }

    /**
     * Creates the {@value utility.AppConstants#DATABASE_NAME} database and books table if needed.
     *
     * @return true when initialization completes without SQL errors
     */
    public static boolean initializeIfNeeded() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            runMigrations(connection);

            try (Statement statement = connection.createStatement()) {
                for (String sql : loadSqlStatements()) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
            return true;
        } catch (SQLException | IOException ex) {
            System.err.println("Database initialization failed for "
                    + AppConstants.DATABASE_NAME + ": " + ex.getMessage());
            return false;
        }
    }

    private static void runMigrations(Connection connection) throws SQLException {
        // Drop legacy issued_books if it contains column 'issued_by'
        boolean hasIssuedBooks = false;
        try (var rs = connection.getMetaData().getTables(null, null, "issued_books", null)) {
            if (rs.next()) {
                hasIssuedBooks = true;
            }
        }
        if (hasIssuedBooks) {
            boolean hasIssuedBy = false;
            try (var rs = connection.getMetaData().getColumns(null, null, "issued_books", null)) {
                while (rs.next()) {
                    if ("issued_by".equalsIgnoreCase(rs.getString("COLUMN_NAME"))) {
                        hasIssuedBy = true;
                    }
                }
            }
            if (hasIssuedBy) {
                try (Statement stmt = connection.createStatement()) {
                    System.out.println("Dropping legacy 'issued_books' table...");
                    stmt.execute("DROP TABLE IF EXISTS issued_books");
                }
            }
        }

        // Drop legacy borrow_history if it contains column 'issued_by'
        boolean hasBorrowHistory = false;
        try (var rs = connection.getMetaData().getTables(null, null, "borrow_history", null)) {
            if (rs.next()) {
                hasBorrowHistory = true;
            }
        }
        if (hasBorrowHistory) {
            boolean hasIssuedBy = false;
            try (var rs = connection.getMetaData().getColumns(null, null, "borrow_history", null)) {
                while (rs.next()) {
                    if ("issued_by".equalsIgnoreCase(rs.getString("COLUMN_NAME"))) {
                        hasIssuedBy = true;
                    }
                }
            }
            if (hasIssuedBy) {
                try (Statement stmt = connection.createStatement()) {
                    System.out.println("Dropping legacy 'borrow_history' table...");
                    stmt.execute("DROP TABLE IF EXISTS borrow_history");
                }
            }
        }

        boolean hasStudentsTable = false;
        try (var rs = connection.getMetaData().getTables(null, null, "students", null)) {
            if (rs.next()) {
                hasStudentsTable = true;
            }
        }

        if (hasStudentsTable) {
            boolean hasName = false;
            boolean hasFullName = false;
            boolean hasPassword = false;
            boolean hasPasswordHash = false;
            boolean hasDepartment = false;
            boolean hasMemberType = false;
            boolean hasPhone = false;
            boolean hasStatus = false;

            try (var rs = connection.getMetaData().getColumns(null, null, "students", null)) {
                while (rs.next()) {
                    String col = rs.getString("COLUMN_NAME");
                    if ("name".equalsIgnoreCase(col)) hasName = true;
                    if ("full_name".equalsIgnoreCase(col)) hasFullName = true;
                    if ("password".equalsIgnoreCase(col)) hasPassword = true;
                    if ("password_hash".equalsIgnoreCase(col)) hasPasswordHash = true;
                    if ("department".equalsIgnoreCase(col)) hasDepartment = true;
                    if ("member_type".equalsIgnoreCase(col)) hasMemberType = true;
                    if ("phone".equalsIgnoreCase(col)) hasPhone = true;
                    if ("status".equalsIgnoreCase(col)) hasStatus = true;
                }
            }

            try (Statement stmt = connection.createStatement()) {
                if (!hasName && hasFullName) {
                    System.out.println("Migrating column 'full_name' to 'name' in 'students' table...");
                    stmt.execute("ALTER TABLE students CHANGE COLUMN full_name name VARCHAR(100) NOT NULL");
                }
                if (!hasPassword && hasPasswordHash) {
                    System.out.println("Migrating column 'password_hash' to 'password' in 'students' table...");
                    stmt.execute("ALTER TABLE students CHANGE COLUMN password_hash password VARCHAR(100) NOT NULL");
                }
                if (!hasDepartment) {
                    System.out.println("Adding column 'department' to 'students' table...");
                    stmt.execute("ALTER TABLE students ADD COLUMN department VARCHAR(100)");
                }
                if (!hasMemberType) {
                    System.out.println("Adding column 'member_type' to 'students' table...");
                    stmt.execute("ALTER TABLE students ADD COLUMN member_type VARCHAR(20) NOT NULL DEFAULT 'STUDENT'");
                }
                if (hasPhone) {
                    System.out.println("Dropping legacy 'phone' column from 'students' table...");
                    stmt.execute("ALTER TABLE students DROP COLUMN phone");
                }
                if (hasStatus) {
                    System.out.println("Dropping legacy 'status' column from 'students' table...");
                    stmt.execute("ALTER TABLE students DROP COLUMN status");
                }
            }
        }

        // Migrate login_logs table if needed
        boolean hasLoginLogsTable = false;
        try (var rs = connection.getMetaData().getTables(null, null, "login_logs", null)) {
            if (rs.next()) {
                hasLoginLogsTable = true;
            }
        }
        if (hasLoginLogsTable) {
            boolean hasRole = false;
            boolean hasStatus = false;
            boolean hasTimestamp = false;
            try (var rs = connection.getMetaData().getColumns(null, null, "login_logs", null)) {
                while (rs.next()) {
                    String col = rs.getString("COLUMN_NAME");
                    if ("role".equalsIgnoreCase(col)) {
                        hasRole = true;
                    }
                    if ("status".equalsIgnoreCase(col)) {
                        hasStatus = true;
                    }
                    if ("login_timestamp".equalsIgnoreCase(col)) {
                        hasTimestamp = true;
                    }
                }
            }
            if (!hasStatus || !hasTimestamp) {
                try (Statement stmt = connection.createStatement()) {
                    System.out.println("Dropping legacy 'login_logs' table...");
                    stmt.execute("DROP TABLE IF EXISTS login_logs");
                    hasLoginLogsTable = false; // Recreated by SQL script
                }
            } else if (!hasRole) {
                try (Statement stmt = connection.createStatement()) {
                    System.out.println("Adding column 'role' to 'login_logs' table...");
                    stmt.execute("ALTER TABLE login_logs ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STUDENT'");
                }
            }
        }

        // Migrate activity_logs table if needed
        boolean hasActivityLogsTable = false;
        try (var rs = connection.getMetaData().getTables(null, null, "activity_logs", null)) {
            if (rs.next()) {
                hasActivityLogsTable = true;
            }
        }
        if (hasActivityLogsTable) {
            boolean hasRole = false;
            boolean hasBookId = false;
            boolean hasStudentId = false;
            boolean hasAction = false;
            boolean hasTimestamp = false;
            try (var rs = connection.getMetaData().getColumns(null, null, "activity_logs", null)) {
                while (rs.next()) {
                    String col = rs.getString("COLUMN_NAME");
                    if ("role".equalsIgnoreCase(col)) hasRole = true;
                    if ("book_id".equalsIgnoreCase(col)) hasBookId = true;
                    if ("student_id".equalsIgnoreCase(col)) hasStudentId = true;
                    if ("action".equalsIgnoreCase(col)) hasAction = true;
                    if ("log_timestamp".equalsIgnoreCase(col)) hasTimestamp = true;
                }
            }
            if (!hasAction || !hasTimestamp) {
                try (Statement stmt = connection.createStatement()) {
                    System.out.println("Dropping legacy 'activity_logs' table...");
                    stmt.execute("DROP TABLE IF EXISTS activity_logs");
                    hasActivityLogsTable = false; // Recreated by SQL script
                }
            } else {
                try (Statement stmt = connection.createStatement()) {
                    if (!hasRole) {
                        System.out.println("Adding column 'role' to 'activity_logs' table...");
                        stmt.execute("ALTER TABLE activity_logs ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'STUDENT'");
                    }
                    if (!hasBookId) {
                        System.out.println("Adding column 'book_id' to 'activity_logs' table...");
                        stmt.execute("ALTER TABLE activity_logs ADD COLUMN book_id VARCHAR(20)");
                    }
                    if (!hasStudentId) {
                        System.out.println("Adding column 'student_id' to 'activity_logs' table...");
                        stmt.execute("ALTER TABLE activity_logs ADD COLUMN student_id VARCHAR(20)");
                    }
                }
            }
        }
    }

    private static String[] loadSqlStatements() throws IOException {
        InputStream input = DatabaseInitializer.class.getClassLoader()
                .getResourceAsStream(SCHEMA_RESOURCE);

        if (input == null) {
            throw new IOException("Schema resource not found: " + SCHEMA_RESOURCE);
        }

        String script;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            script = reader.lines().collect(Collectors.joining("\n"));
        }

        return script.replace("\r\n", "\n")
                .lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"))
                .split(";");
    }
}
