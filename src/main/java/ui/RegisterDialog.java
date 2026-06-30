package ui;

import interfaces.LibraryException;
import interfaces.LibraryService;
import model.Student;
import utility.DialogUtil;
import utility.LogoUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern registration dialog with dark theme matching LoginFrame.
 * Supports Student and Teacher registration with role-specific hints.
 */
public class RegisterDialog extends JDialog {

    private static final Color BG_DARK = new Color(13, 13, 20);
    private static final Color BG_GRADIENT_END = new Color(20, 18, 30);
    private static final Color CARD_BG = new Color(24, 24, 38, 220);
    private static final Color CARD_BORDER = new Color(60, 60, 90, 100);
    private static final Color ACCENT = new Color(99, 102, 241);
    private static final Color ACCENT_HOVER = new Color(129, 140, 248);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color FIELD_BG = new Color(30, 30, 48);
    private static final Color FIELD_BORDER = new Color(50, 50, 75);
    private static final Color REGISTER_COLOR = new Color(16, 185, 129);
    private static final Color REGISTER_HOVER = new Color(52, 211, 153);
    private static final Color CANCEL_COLOR = new Color(71, 85, 105);
    private static final Color CANCEL_HOVER = new Color(100, 116, 139);
    private static final Color TEACHER_COLOR = new Color(245, 158, 11);

    private final LibraryService libraryService;

    private JComboBox<String> typeComboBox;
    private JTextField idField;
    private JTextField nameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JTextField deptField;
    private JLabel idLabel;

    private boolean registered = false;
    private String registeredMemberType = null;

    public RegisterDialog(Frame owner, LibraryService libraryService) {
        super(owner, "Member Registration", true);
        this.libraryService = libraryService;
        initializeDialog();
        buildLayout();
    }

    private void initializeDialog() {
        setSize(440, 500);
        setResizable(false);
        setLocationRelativeTo(getOwner());
        
        Image icon = LogoUtil.getWindowIcon();
        if (icon != null) {
            setIconImage(icon);
        }
    }

    private void buildLayout() {
        JPanel rootPanel = new JPanel(new BorderLayout(12, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, getWidth(), getHeight(), BG_GRADIENT_END);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2.setColor(new Color(16, 185, 129, 8));
                g2.fillOval(-60, -60, 200, 200);
                g2.setColor(new Color(99, 102, 241, 6));
                g2.fillOval(getWidth() - 100, getHeight() - 150, 220, 220);

                g2.dispose();
            }
        };
        rootPanel.setBorder(new EmptyBorder(22, 30, 22, 30));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("Create Account");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerLabel.setForeground(TEXT_PRIMARY);
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(headerLabel);

        JLabel subLabel = new JLabel("Join the Atria Library System");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(subLabel);

        headerPanel.add(Box.createVerticalStrut(8));

        // Gradient accent line
        JPanel accentLine = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, REGISTER_COLOR, getWidth(), 0, ACCENT);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        accentLine.setPreferredSize(new Dimension(100, 3));
        accentLine.setMaximumSize(new Dimension(100, 3));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        accentLine.setOpaque(false);
        headerPanel.add(accentLine);

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        // Member Type Row
        gbc.gridy = 0; gbc.gridx = 0; gbc.weightx = 0.35;
        formPanel.add(createLabel("Member Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        typeComboBox = new JComboBox<>(new String[]{"Student", "Teacher"});
        styleComboBox(typeComboBox);
        typeComboBox.addActionListener(e -> handleTypeChanged());
        formPanel.add(typeComboBox, gbc);

        // ID Row
        gbc.gridy = 1; gbc.gridx = 0; gbc.weightx = 0.35;
        idLabel = createLabel("Student ID *:");
        formPanel.add(idLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        idField = createStyledField("Your unique student ID");
        formPanel.add(idField, gbc);

        // Name Row
        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0.35;
        formPanel.add(createLabel("Full Name *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        nameField = createStyledField("Your full name");
        formPanel.add(nameField, gbc);

        // Password Row
        gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0.35;
        formPanel.add(createLabel("Password *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        passwordField = new JPasswordField();
        stylePasswordField(passwordField);
        formPanel.add(passwordField, gbc);

        // Email Row
        gbc.gridy = 4; gbc.gridx = 0; gbc.weightx = 0.35;
        formPanel.add(createLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        emailField = createStyledField("name@atria.edu");
        formPanel.add(emailField, gbc);

        // Department Row
        gbc.gridy = 5; gbc.gridx = 0; gbc.weightx = 0.35;
        formPanel.add(createLabel("Department:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        deptField = createStyledField("e.g. Computer Science");
        formPanel.add(deptField, gbc);

        rootPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setOpaque(false);

        JButton registerButton = createStyledButton("Register", REGISTER_COLOR, REGISTER_HOVER, Color.WHITE);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setPreferredSize(new Dimension(0, 40));
        registerButton.addActionListener(e -> handleRegister());

        JButton cancelButton = createStyledButton("Cancel", CANCEL_COLOR, CANCEL_HOVER, Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(0, 40));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        rootPanel.add(buttonPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(registerButton);

        setContentPane(rootPanel);
    }

    // ========= Styling Helpers =========

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    private JTextField createStyledField(String tooltip) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setToolTipText(tooltip);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(FIELD_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                if (isSelected) {
                    setBackground(ACCENT);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(FIELD_BG);
                    setForeground(TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(5, 10, 5, 10));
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
        return button;
    }

    // ========= Event Handlers =========

    private void handleTypeChanged() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        if ("Teacher".equals(selectedType)) {
            idLabel.setText("Teacher ID *:");
            idField.setToolTipText("Your unique teacher ID");
        } else {
            idLabel.setText("Student ID *:");
            idField.setToolTipText("Your unique student ID");
        }
    }

    private void handleRegister() {
        String type = (String) typeComboBox.getSelectedItem();
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email = emailField.getText().trim();
        String dept = deptField.getText().trim();

        if (id.isEmpty()) {
            String idName = "Teacher".equals(type) ? "Teacher ID" : "Student ID";
            DialogUtil.showWarning(this, idName + " is required.");
            idField.requestFocusInWindow();
            return;
        }
        if (name.isEmpty()) {
            DialogUtil.showWarning(this, "Full Name is required.");
            nameField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            DialogUtil.showWarning(this, "Password is required.");
            passwordField.requestFocusInWindow();
            return;
        }

        String memberType = type != null ? type.toUpperCase() : "STUDENT";
        Student student = new Student(id, name, password, email.isEmpty() ? null : email, dept.isEmpty() ? null : dept, memberType);

        try {
            libraryService.addStudent(student);
            
            // Log registration activity
            try {
                libraryService.logActivity(id, memberType, "Self Registered", null, id);
            } catch (Exception ignored) {}

            String roleHint = "TEACHER".equals(memberType) 
                ? "You can now log in using 'Teacher Login'." 
                : "You can now log in using 'Student Login'.";
            DialogUtil.showSuccess(this, "Registration successful!\n" + roleHint);
            registered = true;
            registeredMemberType = memberType;
            dispose();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    public boolean isRegistered() {
        return registered;
    }

    /**
     * Returns the member type that was registered ("STUDENT" or "TEACHER").
     * Returns null if registration was not completed.
     */
    public String getRegisteredMemberType() {
        return registeredMemberType;
    }
}
