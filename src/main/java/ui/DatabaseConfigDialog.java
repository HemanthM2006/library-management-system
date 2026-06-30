package ui;

import database.DatabaseConnection;
import utility.AppConstants;
import utility.DialogUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/**
 * Modal dialog for configuring MySQL connection settings at startup.
 */
public class DatabaseConfigDialog extends JDialog {

    private boolean confirmed;
    private final JTextField urlField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;

    public DatabaseConfigDialog(Frame owner) {
        super(owner, "Database Connection", true);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel message = new JLabel("<html>Unable to connect to MySQL.<br>"
                + "Enter credentials for database: <b>" + AppConstants.DATABASE_NAME + "</b></html>");
        message.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(message, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        urlField = new JTextField(DatabaseConnection.getUrl(), 28);
        usernameField = new JTextField(DatabaseConnection.getUsername(), 28);
        passwordField = new JPasswordField(28);

        addField(form, gbc, 0, "JDBC URL", urlField);
        addField(form, gbc, 1, "Username", usernameField);
        addField(form, gbc, 2, "Password", passwordField);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton testButton = new JButton("Test Connection");
        JButton saveButton = new JButton("Save && Continue");
        JButton cancelButton = new JButton("Cancel");

        testButton.addActionListener(e -> testConnection());
        saveButton.addActionListener(e -> saveAndContinue());
        cancelButton.addActionListener(e -> dispose());

        buttons.add(testButton);
        buttons.add(cancelButton);
        buttons.add(saveButton);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveButton);
        setMinimumSize(new Dimension(480, 260));
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row,
                          String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.2;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        panel.add(field, gbc);
    }

    private void testConnection() {
        String url = urlField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (areFieldsEmpty(url, username)) {
            return;
        }

        if (DatabaseConnection.testConnection(url, username, password)) {
            DialogUtil.showSuccess(this, "Connection successful!");
        } else {
            DialogUtil.showError(this,
                    "Connection failed. Verify MySQL is running and credentials are correct.");
        }
    }

    private void saveAndContinue() {
        String url = urlField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (areFieldsEmpty(url, username)) {
            return;
        }

        if (!DatabaseConnection.testConnection(url, username, password)) {
            DialogUtil.showError(this,
                    "Connection failed. Please test the connection before continuing.");
            return;
        }

        try {
            DatabaseConnection.saveUserConfiguration(url, username, password);
            confirmed = true;
            dispose();
        } catch (IOException ex) {
            DialogUtil.showError(this,
                    "Connected, but failed to save settings: " + ex.getMessage());
        }
    }

    private boolean areFieldsEmpty(String url, String username) {
        if (url.isEmpty() || username.isEmpty()) {
            DialogUtil.showWarning(this, "JDBC URL and username are required.");
            return true;
        }
        return false;
    }
}
