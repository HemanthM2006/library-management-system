package ui;

import interfaces.LibraryException;
import interfaces.LibraryService;
import model.Student;
import service.BookService;
import utility.AppConstants;
import utility.DialogUtil;
import utility.LogoUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

/**
 * Modern login screen with dark theme and gradient accents.
 * Supports Student, Teacher, and Admin roles.
 * Teachers are authenticated via the database and receive admin-level access.
 */
public class LoginFrame extends JFrame {

    // Dark theme colors
    private static final Color BG_DARK = new Color(13, 13, 20);
    private static final Color BG_GRADIENT_END = new Color(20, 18, 30);
    private static final Color CARD_BG = new Color(24, 24, 38, 220);
    private static final Color CARD_BORDER = new Color(60, 60, 90, 100);
    private static final Color ACCENT = new Color(99, 102, 241);       // Indigo-500
    private static final Color ACCENT_HOVER = new Color(129, 140, 248);
    private static final Color ACCENT_GLOW = new Color(99, 102, 241, 40);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color TEXT_DIM = new Color(100, 116, 139);
    private static final Color FIELD_BG = new Color(30, 30, 48);
    private static final Color FIELD_BORDER = new Color(50, 50, 75);
    private static final Color FIELD_FOCUS_BORDER = new Color(99, 102, 241, 180);
    private static final Color REGISTER_COLOR = new Color(16, 185, 129);   // Emerald-500
    private static final Color REGISTER_HOVER = new Color(52, 211, 153);
    private static final Color EXIT_COLOR = new Color(71, 85, 105);
    private static final Color EXIT_HOVER = new Color(100, 116, 139);
    private static final Color ERROR_COLOR = new Color(239, 68, 68);
    private static final Color TEACHER_COLOR = new Color(245, 158, 11);    // Amber-500

    private final LibraryService libraryService;

    private JComboBox<String> roleComboBox;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel usernameLabel;
    private JLabel roleIcon;

    public LoginFrame() {
        this(new BookService());
    }

    public LoginFrame(LibraryService libraryService) {
        this.libraryService = libraryService;
        initializeFrame();
        buildLayout();
    }

    private void initializeFrame() {
        setTitle(AppConstants.APP_TITLE + " - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 620);
        setResizable(false);
        setLocationRelativeTo(null);

        Image icon = LogoUtil.getWindowIcon();
        if (icon != null) {
            setIconImage(icon);
        }
    }

    private void buildLayout() {
        JPanel rootPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Deep gradient background
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, getWidth(), getHeight(), BG_GRADIENT_END);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Subtle decorative circles
                g2.setColor(new Color(99, 102, 241, 8));
                g2.fillOval(-80, -80, 280, 280);
                g2.setColor(new Color(16, 185, 129, 6));
                g2.fillOval(getWidth() - 150, getHeight() - 200, 300, 300);

                g2.dispose();
            }
        };
        rootPanel.setBorder(new EmptyBorder(24, 36, 24, 36));

        // Card panel with glassmorphism-like effect
        JPanel cardPanel = new JPanel(new BorderLayout(0, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Card background with rounded corners
                RoundRectangle2D roundRect = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(CARD_BG);
                g2.fill(roundRect);

                // Subtle border
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(roundRect);

                g2.dispose();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setBorder(new EmptyBorder(24, 24, 24, 24));

        cardPanel.add(createHeader(), BorderLayout.NORTH);
        cardPanel.add(createForm(), BorderLayout.CENTER);
        cardPanel.add(createButtons(), BorderLayout.SOUTH);

        rootPanel.add(cardPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        // Logo
        ImageIcon scaledLogo = LogoUtil.getScaledLogo(160, 80);
        if (scaledLogo != null) {
            JLabel logoLabel = new JLabel(scaledLogo);
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            header.add(logoLabel);
            header.add(Box.createVerticalStrut(14));
        }

        // Title
        JLabel titleLabel = new JLabel("ATRIA LIBRARY");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(subtitleLabel);

        header.add(Box.createVerticalStrut(10));

        // Gradient accent line
        JPanel accentLine = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth() / 2f, 0, TEACHER_COLOR,
                        true);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        accentLine.setPreferredSize(new Dimension(140, 3));
        accentLine.setMaximumSize(new Dimension(140, 3));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        accentLine.setOpaque(false);
        header.add(accentLine);

        return header;
    }

    private JPanel createForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);

        // Role dropdown
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.0;
        JLabel roleLabel = createLabel("Role:");
        formPanel.add(roleLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        roleComboBox = new JComboBox<>(new String[]{"Student Login", "Teacher Login", "Admin Login"});
        styleComboBox(roleComboBox);
        roleComboBox.addActionListener(this::handleRoleChanged);
        formPanel.add(roleComboBox, gbc);

        // Username field
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        usernameLabel = createLabel("Student ID:");
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        usernameField = createStyledField("Enter your student ID");
        formPanel.add(usernameField, gbc);

        // Password field
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        JLabel pwdLabel = createLabel("Password:");
        formPanel.add(pwdLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        passwordField = new JPasswordField();
        stylePasswordField(passwordField);
        formPanel.add(passwordField, gbc);

        return formPanel;
    }

    private JPanel createButtons() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);

        // Login button (full width, prominent)
        JButton loginButton = createStyledButton("Login", ACCENT, ACCENT_HOVER, Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setPreferredSize(new Dimension(0, 44));
        loginButton.addActionListener(e -> handleLogin());
        wrapper.add(loginButton, BorderLayout.NORTH);

        // Register + Exit row
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);

        JButton registerButton = createStyledButton("Register", REGISTER_COLOR, REGISTER_HOVER, Color.WHITE);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.addActionListener(e -> handleRegister());
        row.add(registerButton);

        JButton exitButton = createStyledButton("Exit", EXIT_COLOR, EXIT_HOVER, Color.WHITE);
        exitButton.addActionListener(e -> System.exit(0));
        row.add(exitButton);

        wrapper.add(row, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        return wrapper;
    }

    // ========= Styling Helpers =========

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JTextField createStyledField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setToolTipText(placeholder);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1),
                new EmptyBorder(9, 12, 9, 12)));
        return field;
    }

    private void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1),
                new EmptyBorder(9, 12, 9, 12)));
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(FIELD_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                if (isSelected) {
                    setBackground(ACCENT);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(FIELD_BG);
                    setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
    }

    private JButton createStyledButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(hoverBg);
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 38));
        return button;
    }

    // ========= Event Handlers =========

    private void handleRoleChanged(ActionEvent e) {
        int selected = roleComboBox.getSelectedIndex();
        switch (selected) {
            case 0: // Student Login
                usernameLabel.setText("Student ID:");
                usernameField.setToolTipText("Enter your student ID");
                break;
            case 1: // Teacher Login
                usernameLabel.setText("Teacher ID:");
                usernameField.setToolTipText("Enter your teacher ID");
                break;
            case 2: // Admin Login
                usernameLabel.setText("Username:");
                usernameField.setToolTipText("Enter admin username");
                break;
        }
    }

    private void handleLogin() {
        String inputUser = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        int selectedRole = roleComboBox.getSelectedIndex();
        // 0 = Student, 1 = Teacher, 2 = Admin

        if (inputUser.isEmpty()) {
            String fieldName = selectedRole == 0 ? "Student ID" : selectedRole == 1 ? "Teacher ID" : "Username";
            DialogUtil.showWarning(this, fieldName + " is required.");
            usernameField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            DialogUtil.showWarning(this, "Password is required.");
            passwordField.requestFocusInWindow();
            return;
        }

        try {
            switch (selectedRole) {
                case 0: // Student Login
                    handleStudentLogin(inputUser, password);
                    break;
                case 1: // Teacher Login
                    handleTeacherLogin(inputUser, password);
                    break;
                case 2: // Admin Login
                    handleAdminLogin(inputUser, password);
                    break;
            }
        } catch (LibraryException ex) {
            DialogUtil.showError(this, "Login Error: " + ex.getMessage());
        }
    }

    private void handleStudentLogin(String inputUser, String password) throws LibraryException {
        // Verify user exists and is a STUDENT
        Optional<Student> studentOpt = libraryService.searchStudent(inputUser);
        if (studentOpt.isPresent() && "STUDENT".equalsIgnoreCase(studentOpt.get().getMemberType())) {
            if (libraryService.authenticateStudent(inputUser, password)) {
                libraryService.logLogin(inputUser, "STUDENT", "SUCCESS");
                libraryService.logActivity(inputUser, "STUDENT", "Student Logged In", null, null);
                openDashboard(inputUser, "STUDENT");
            } else {
                libraryService.logLogin(inputUser, "STUDENT", "FAILED");
                DialogUtil.showError(this, "Invalid Student ID or Password.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } else if (studentOpt.isPresent() && "TEACHER".equalsIgnoreCase(studentOpt.get().getMemberType())) {
            DialogUtil.showWarning(this, "This ID belongs to a Teacher account.\nPlease select 'Teacher Login' from the Role dropdown.");
            passwordField.setText("");
        } else {
            libraryService.logLogin(inputUser, "STUDENT", "FAILED");
            DialogUtil.showError(this, "Invalid Student ID or Password.");
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void handleTeacherLogin(String inputUser, String password) throws LibraryException {
        // Verify user exists and is a TEACHER
        Optional<Student> teacherOpt = libraryService.searchStudent(inputUser);
        if (teacherOpt.isPresent() && "TEACHER".equalsIgnoreCase(teacherOpt.get().getMemberType())) {
            if (libraryService.authenticateStudent(inputUser, password)) {
                libraryService.logLogin(inputUser, "TEACHER", "SUCCESS");
                libraryService.logActivity(inputUser, "TEACHER", "Teacher Logged In", null, null);
                // Teachers get ADMIN-level access to the dashboard
                openDashboard(inputUser, "ADMIN");
            } else {
                libraryService.logLogin(inputUser, "TEACHER", "FAILED");
                DialogUtil.showError(this, "Invalid Teacher ID or Password.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } else if (teacherOpt.isPresent() && "STUDENT".equalsIgnoreCase(teacherOpt.get().getMemberType())) {
            DialogUtil.showWarning(this, "This ID belongs to a Student account.\nPlease select 'Student Login' from the Role dropdown.");
            passwordField.setText("");
        } else {
            libraryService.logLogin(inputUser, "TEACHER", "FAILED");
            DialogUtil.showError(this, "Invalid Teacher ID or Password.");
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void handleAdminLogin(String inputUser, String password) throws LibraryException {
        // Superadmin hardcoded credentials
        if ("admin".equals(inputUser) && "admin123".equals(password)) {
            libraryService.logLogin(inputUser, "ADMIN", "SUCCESS");
            libraryService.logActivity(inputUser, "ADMIN", "Admin Logged In", null, null);
            openDashboard(inputUser, "ADMIN");
        } else {
            libraryService.logLogin(inputUser, "ADMIN", "FAILED");
            DialogUtil.showError(this, "Invalid Admin credentials.\nOnly the system administrator can use Admin Login.");
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    private void openDashboard(String username, String role) {
        SwingUtilities.invokeLater(() -> {
            LibraryManagementUI ui = new LibraryManagementUI(libraryService, username, role);
            ui.setVisible(true);
            this.dispose();
        });
    }

    private void handleRegister() {
        RegisterDialog dialog = new RegisterDialog(this, libraryService);
        dialog.setVisible(true);
        if (dialog.isRegistered()) {
            // Auto-select the matching role based on what was registered
            String registeredType = dialog.getRegisteredMemberType();
            if ("TEACHER".equalsIgnoreCase(registeredType)) {
                roleComboBox.setSelectedIndex(1); // Teacher Login
            } else {
                roleComboBox.setSelectedIndex(0); // Student Login
            }
            usernameField.setText("");
            passwordField.setText("");
            usernameField.requestFocusInWindow();
        }
    }
}
