package main;

import database.DatabaseConnection;
import database.DatabaseInitializer;
import ui.DatabaseConfigDialog;
import ui.LoginFrame;
import utility.AppConstants;
import utility.DialogUtil;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

/**
 * Application entry point.
 * Validates database connectivity before launching the Swing UI.
 */
public final class LibraryApp {

    private LibraryApp() {
    }

    public static void main(String[] args) {
        applySystemLookAndFeel();
        installGlobalExceptionHandler();

        if (!ensureDatabaseConnection()) {
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default L&F
        }
    }

    /** Prevents silent crashes from uncaught exceptions on the Event Dispatch Thread. */
    private static void installGlobalExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
                SwingUtilities.invokeLater(() ->
                        DialogUtil.showError(null,
                                "Unexpected error in " + thread.getName() + ": "
                                        + throwable.getMessage())));

        SwingUtilities.invokeLater(() ->
                Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) ->
                        DialogUtil.showError(null,
                                "UI error: " + throwable.getMessage())));
    }

    private static boolean ensureDatabaseConnection() {
        if (!DatabaseConnection.testConnection()) {
            DatabaseConfigDialog dialog = new DatabaseConfigDialog(null);
            dialog.setVisible(true);

            if (!dialog.isConfirmed() || !DatabaseConnection.testConnection()) {
                JOptionPane.showMessageDialog(null,
                        "Application cannot start without a database connection.",
                        "Startup Cancelled",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }

        if (!DatabaseInitializer.initializeIfNeeded()) {
            JOptionPane.showMessageDialog(null,
                    "Connected to MySQL, but schema initialization failed.\n"
                            + "Run sql/library_management.sql manually and restart.",
                    "Schema Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            DatabaseConnection.ensureLibraryDatabaseInUrl();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Database ready, but failed to persist URL update: " + ex.getMessage(),
                    "Configuration Warning",
                    JOptionPane.WARNING_MESSAGE);
        }

        return DatabaseConnection.testConnection();
    }
}
