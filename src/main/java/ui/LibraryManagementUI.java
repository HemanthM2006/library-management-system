package ui;

import interfaces.LibraryException;
import interfaces.LibraryService;
import model.Book;
import model.Student;
import model.BorrowRecord;
import model.ActivityLog;
import model.LoginLog;
import service.BookService;
import utility.AppConstants;
import utility.DialogUtil;
import utility.ValidationUtil;
import utility.LogoUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

/**
 * Main Swing presentation layer.
 * Structures the view based on role (ADMIN/STUDENT).
 * Delegates business logic to LibraryService.
 */
public class LibraryManagementUI extends JFrame {

    // Modern dark theme palette
    private static final Color BG_DARK = new Color(18, 18, 24);
    private static final Color BG_CARD = new Color(28, 28, 40);
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241);   // Indigo-500
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);    // Emerald-500
    private static final Color ACCENT_RED = new Color(239, 68, 68);       // Red-500
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);    // Amber-500
    private static final Color PANEL_BG = new Color(18, 18, 24);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color FIELD_BG = new Color(38, 38, 55);
    private static final Color FIELD_BORDER_COLOR = new Color(55, 55, 80);
    private static final Color BORDER_COLOR = new Color(45, 45, 65);
    private static final Color TAB_BG = new Color(22, 22, 32);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private final LibraryService libraryService;
    private final String loggedInUser;
    private final String loggedInRole; // "ADMIN" or "STUDENT"

    // --- Book Tab Fields ---
    private JTextField bookIdField;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField categoryField;
    private JTextField publisherField;
    private JTextField priceField;
    private JComboBox<String> bookSearchCriteriaCombo;
    private JTextField bookSearchField;
    private JTextField issueBookIdField;
    private JTextField issueStudentIdField;
    private JTextField returnBookIdField;
    private BookTableModel bookTableModel;
    private JTable bookTable;

    // --- Student Tab Fields ---
    private JTextField studentIdField;
    private JTextField studentNameField;
    private JTextField studentPasswordField;
    private JTextField studentEmailField;
    private JTextField studentDeptField;
    private JTextField studentSearchField;
    private DefaultTableModel studentTableModel;
    private JTable studentTable;

    // --- Borrow History Tab Fields ---
    private JTextField historySearchField;
    private JComboBox<String> historySearchCriteriaCombo;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;

    // --- Logs Tab Fields ---
    private DefaultTableModel activityLogTableModel;
    private JTable activityLogTable;
    private DefaultTableModel loginLogTableModel;
    private JTable loginLogTable;

    // --- Global Footer ---
    private JLabel statusLabel;
    private JLabel recordCountLabel;

    public LibraryManagementUI() {
        this(new BookService(), "admin", "ADMIN");
    }

    public LibraryManagementUI(LibraryService libraryService, String username, String role) {
        this.libraryService = libraryService;
        this.loggedInUser = username;
        this.loggedInRole = role;
        initializeFrame();
        buildLayout();
        refreshBookTable();
        if ("ADMIN".equalsIgnoreCase(loggedInRole)) {
            refreshStudentTable();
            refreshHistoryTable();
            refreshLogsTable();
        } else {
            refreshStudentIssuedBooks();
            refreshStudentBorrowHistory();
        }
    }

    private void initializeFrame() {
        setTitle(AppConstants.APP_TITLE);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                handleWindowClose();
            }
        });
        setSize(1050, 750);
        setMinimumSize(new Dimension(950, 680));
        setLocationRelativeTo(null);
        
        Image icon = LogoUtil.getWindowIcon();
        if (icon != null) {
            setIconImage(icon);
        }

        buildMenuBar();
    }

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BG_CARD);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(FIELD_FONT);
        fileMenu.setForeground(TEXT_PRIMARY);
        
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setFont(FIELD_FONT);
        logoutItem.addActionListener(e -> handleLogout());
        fileMenu.add(logoutItem);

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setFont(FIELD_FONT);
        exitItem.addActionListener(e -> handleWindowClose());
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(FIELD_FONT);
        helpMenu.setForeground(TEXT_PRIMARY);

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setFont(FIELD_FONT);
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void buildLayout() {
        JPanel rootPanel = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, 0, getHeight(), new Color(22, 22, 32));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        rootPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(TAB_BG);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setOpaque(false);
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                focus = PRIMARY_COLOR;
                contentBorderInsets = new Insets(0, 0, 0, 0);
            }
            @Override
            protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(TAB_BG);
                g2.fillRect(0, 0, tabPane.getWidth(), calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight));
                g2.dispose();
                super.paintTabArea(g, tabPlacement, selectedIndex);
            }
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected) {
                    g2.setColor(PRIMARY_COLOR);
                } else {
                    g2.setColor(BG_CARD);
                }
                g2.fillRoundRect(x + 1, y + 1, w - 2, h - 1, 8, 8);
                g2.dispose();
            }
            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                // no border
            }
            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // no content border
            }
            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement,
                    java.awt.Rectangle[] rects, int tabIndex, java.awt.Rectangle iconRect,
                    java.awt.Rectangle textRect, boolean isSelected) {
                // no focus indicator
            }
        });

        if ("ADMIN".equalsIgnoreCase(loggedInRole)) {
            tabbedPane.addTab("Books Management", createBooksTab());
            tabbedPane.addTab("Students Management", createStudentsTab());
            tabbedPane.addTab("Borrow History", createBorrowHistoryTab());
            tabbedPane.addTab("System Logs", createLogsTab());
        } else {
            tabbedPane.addTab("Search & Catalog", createStudentBooksTab());
            tabbedPane.addTab("My Issued Books", createStudentIssuedBooksTab());
            tabbedPane.addTab("My Borrow History", createStudentBorrowHistoryTab());
            tabbedPane.addTab("My Profile", createStudentProfileTab());
        }

        rootPanel.add(tabbedPane, BorderLayout.CENTER);
        rootPanel.add(createStatusBar(), BorderLayout.SOUTH);

        setContentPane(rootPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 8, 0));

        // Logo
        ImageIcon logoIcon = LogoUtil.getScaledLogo(120, 60);
        if (logoIcon != null) {
            JLabel logoLabel = new JLabel(logoIcon);
            header.add(logoLabel, BorderLayout.WEST);
        }

        // Title and user info
        JLabel titleLabel = new JLabel(AppConstants.APP_TITLE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);

        String roleBadge = "ADMIN".equalsIgnoreCase(loggedInRole) ? "⭐ Admin" : "👤 " + loggedInRole;
        JLabel subtitleLabel = new JLabel(
                String.format("%s  ·  %s  ·  DB: %s", 
                        loggedInUser, roleBadge, AppConstants.DATABASE_NAME));
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        header.add(textPanel, BorderLayout.CENTER);

        // Logout button
        JButton logoutBtn = createDarkStyledButton("Logout", ACCENT_RED, Color.WHITE);
        logoutBtn.addActionListener(e -> handleLogout());

        JPanel logoutPanel = new JPanel(new GridBagLayout());
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutBtn);
        header.add(logoutPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));

        statusLabel = new JLabel("✔ Ready");
        statusLabel.setFont(FIELD_FONT);
        statusLabel.setForeground(ACCENT_GREEN);
        statusLabel.setBorder(new EmptyBorder(8, 4, 0, 4));
        statusBar.add(statusLabel, BorderLayout.WEST);

        recordCountLabel = new JLabel("0 items");
        recordCountLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        recordCountLabel.setForeground(TEXT_SECONDARY);
        recordCountLabel.setBorder(new EmptyBorder(8, 4, 0, 4));
        statusBar.add(recordCountLabel, BorderLayout.EAST);

        return statusBar;
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new TitledBorder(
                        BorderFactory.createEmptyBorder(),
                        title,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        TEXT_PRIMARY
                )
        ));
        return panel;
    }

    private GridBagConstraints createFormConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private JTextField addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                                  String labelText, String tooltip) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;

        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        JTextField field = new JTextField();
        field.setFont(FIELD_FONT);
        field.setToolTipText(tooltip);
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1),
                new EmptyBorder(5, 8, 5, 8)));
        panel.add(field, gbc);
        return field;
    }

    private JButton createPrimaryButton(String text, Runnable action) {
        JButton button = createDarkStyledButton(text, PRIMARY_COLOR, Color.WHITE);
        button.addActionListener(e -> runSafely(action));
        return button;
    }

    private JButton createSecondaryButton(String text, Runnable action) {
        JButton button = createDarkStyledButton(text, BG_CARD.brighter(), TEXT_PRIMARY);
        button.addActionListener(e -> runSafely(action));
        return button;
    }

    private JButton createDarkStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(LABEL_FONT);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Apply dark theme to a JTable */
    private void styleTable(JTable table) {
        table.setFont(FIELD_FONT);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Custom header renderer to force dark background and light text
        // (prevents white-on-white issue caused by Swing L&F overrides)
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(30, 30, 45));
                label.setForeground(TEXT_PRIMARY);
                label.setFont(LABEL_FONT);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY_COLOR),
                        new EmptyBorder(6, 8, 6, 8)));
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        };
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.getTableHeader().setReorderingAllowed(false);
    }

    /** Apply dark theme to a JScrollPane */
    private JScrollPane createDarkScrollPane(JTable table) {
        styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        sp.getViewport().setBackground(BG_CARD);
        return sp;
    }

    /** Apply dark theme to a standalone JTextField */
    private void styleField(JTextField field) {
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1),
                new EmptyBorder(5, 8, 5, 8)));
    }

    /** Apply dark theme to a JComboBox */
    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(FIELD_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1));
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            DialogUtil.showError(this, "An unexpected error occurred: " + ex.getMessage());
            setStatus("Unexpected error.");
            ex.printStackTrace();
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void handleLogout() {
        if (!DialogUtil.confirm(this, "Are you sure you want to logout?", "Confirm Logout")) {
            return;
        }
        try {
            libraryService.logActivity(loggedInUser, loggedInRole, "Logged Out", null, null);
        } catch (LibraryException ex) {
            System.err.println("Failed to log logout action: " + ex.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(libraryService);
            loginFrame.setVisible(true);
            this.dispose();
        });
    }

    private void handleWindowClose() {
        boolean dirty = false;
        if ("ADMIN".equalsIgnoreCase(loggedInRole)) {
            dirty = isAddBookFormDirty() || isAddStudentFormDirty();
        }
        if (dirty) {
            if (!DialogUtil.confirm(this, "You have unsaved changes. Exit anyway?", "Confirm Exit")) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    // =========================================================================
    // ADMIN TABS CREATION
    // =========================================================================

    private JPanel createBooksTab() {
        JPanel booksPanel = new JPanel(new BorderLayout(12, 0));
        booksPanel.setOpaque(false);

        // Left controls panel
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(350, 0));

        // Form: Add/Edit Book
        JPanel formPanel = createSectionPanel("Manage Book Catalog");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createFormConstraints();

        bookIdField = addFormRow(formPanel, gbc, 0, "Book ID *", "Unique ID (letters, numbers, -, _)");
        titleField = addFormRow(formPanel, gbc, 1, "Title *", "Book title");
        authorField = addFormRow(formPanel, gbc, 2, "Author *", "Author name");
        categoryField = addFormRow(formPanel, gbc, 3, "Category *", "e.g. Programming");
        publisherField = addFormRow(formPanel, gbc, 4, "Publisher *", "Publisher name");
        priceField = addFormRow(formPanel, gbc, 5, "Price *", "Numeric, e.g. 29.99");

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 4, 4, 4);

        JPanel buttonRow1 = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonRow1.setOpaque(false);
        buttonRow1.add(createPrimaryButton("Add Book", this::handleAddBook));
        buttonRow1.add(createPrimaryButton("Update Book", this::handleUpdateBook));

        JPanel buttonRow2 = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonRow2.setOpaque(false);
        buttonRow2.add(createSecondaryButton("Delete Book", this::handleDeleteBook));
        buttonRow2.add(createSecondaryButton("Clear Form", this::handleClearForm));

        JPanel formButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        formButtonsPanel.setOpaque(false);
        formButtonsPanel.add(buttonRow1);
        formButtonsPanel.add(buttonRow2);
        formPanel.add(formButtonsPanel, gbc);

        leftPanel.add(formPanel);
        leftPanel.add(Box.createVerticalStrut(10));

        // Form: Library Operations
        JPanel opsPanel = createSectionPanel("Library Operations");
        opsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbcOps = createFormConstraints();

        issueBookIdField = addFormRow(opsPanel, gbcOps, 0, "Issue Book ID", "ID of book to issue");
        issueStudentIdField = addFormRow(opsPanel, gbcOps, 1, "Student ID", "ID of borrowing student");
        
        gbcOps.gridx = 0;
        gbcOps.gridy = 2;
        gbcOps.gridwidth = 2;
        gbcOps.insets = new Insets(4, 4, 8, 4);
        opsPanel.add(createPrimaryButton("Issue Book", this::handleIssueBook), gbcOps);

        returnBookIdField = addFormRow(opsPanel, gbcOps, 3, "Return Book ID", "ID of book to return");
        
        gbcOps.gridx = 0;
        gbcOps.gridy = 4;
        gbcOps.gridwidth = 2;
        gbcOps.insets = new Insets(4, 4, 8, 4);
        opsPanel.add(createPrimaryButton("Return Book", this::handleReturnBook), gbcOps);

        gbcOps.gridy = 5;
        opsPanel.add(createSecondaryButton("Show Available Books", this::handleShowAvailable), gbcOps);
        gbcOps.gridy = 6;
        opsPanel.add(createSecondaryButton("Refresh All Books", this::refreshBookTable), gbcOps);

        leftPanel.add(opsPanel);
        booksPanel.add(leftPanel, BorderLayout.WEST);

        // Right table panel
        JPanel rightPanel = createSectionPanel("Book Catalog");
        rightPanel.setLayout(new BorderLayout(0, 8));

        // Search Bar
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        
        bookSearchCriteriaCombo = new JComboBox<>(new String[]{"All Fields", "Book ID", "Title", "Author", "Publisher", "Category"});
        bookSearchCriteriaCombo.setFont(FIELD_FONT);
        styleCombo(bookSearchCriteriaCombo);
        searchBar.add(bookSearchCriteriaCombo, BorderLayout.WEST);

        bookSearchField = new JTextField();
        bookSearchField.setFont(FIELD_FONT);
        bookSearchField.setToolTipText("Enter search term...");
        styleField(bookSearchField);
        searchBar.add(bookSearchField, BorderLayout.CENTER);

        JPanel searchBtnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        searchBtnRow.setOpaque(false);
        searchBtnRow.add(createPrimaryButton("Search", this::handleBookSearch));
        
        JButton clearSearchBtn = new JButton("Clear");
        clearSearchBtn.setFont(FIELD_FONT);
        clearSearchBtn.addActionListener(e -> {
            bookSearchField.setText("");
            refreshBookTable();
        });
        searchBtnRow.add(clearSearchBtn);

        searchBar.add(searchBtnRow, BorderLayout.EAST);
        rightPanel.add(searchBar, BorderLayout.NORTH);

        bookTableModel = new BookTableModel();
        bookTable = new JTable(bookTableModel);
        bookTable.setFont(FIELD_FONT);
        bookTable.setRowHeight(26);
        bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setAutoCreateRowSorter(true);

        bookTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    fillBookFieldsFromSelectedRow();
                }
            }
        });

        JScrollPane scrollPane = createDarkScrollPane(bookTable);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        booksPanel.add(rightPanel, BorderLayout.CENTER);

        return booksPanel;
    }

    private JPanel createStudentsTab() {
        JPanel studentsPanel = new JPanel(new BorderLayout(12, 0));
        studentsPanel.setOpaque(false);

        // Left Panel
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(350, 0));

        JPanel formPanel = createSectionPanel("Manage Students");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createFormConstraints();

        studentIdField = addFormRow(formPanel, gbc, 0, "Student ID *", "Unique Student ID");
        studentNameField = addFormRow(formPanel, gbc, 1, "Full Name *", "Student full name");
        studentPasswordField = addFormRow(formPanel, gbc, 2, "Password *", "Login password");
        studentEmailField = addFormRow(formPanel, gbc, 3, "Email", "e.g. name@atria.edu");
        studentDeptField = addFormRow(formPanel, gbc, 4, "Department", "e.g. Computer Science");

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 4, 4, 4);

        JPanel buttonRow1 = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonRow1.setOpaque(false);
        buttonRow1.add(createPrimaryButton("Add Student", this::handleAddStudent));
        buttonRow1.add(createPrimaryButton("Update Student", this::handleUpdateStudent));

        JPanel buttonRow2 = new JPanel(new GridLayout(1, 2, 8, 0));
        buttonRow2.setOpaque(false);
        buttonRow2.add(createSecondaryButton("Delete Student", this::handleDeleteStudent));
        buttonRow2.add(createSecondaryButton("Clear Form", this::handleClearStudentForm));

        JPanel formButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        formButtonsPanel.setOpaque(false);
        formButtonsPanel.add(buttonRow1);
        formButtonsPanel.add(buttonRow2);
        formPanel.add(formButtonsPanel, gbc);

        leftPanel.add(formPanel);
        leftPanel.add(Box.createVerticalGlue()); // Push elements up
        studentsPanel.add(leftPanel, BorderLayout.WEST);

        // Right Panel (Table)
        JPanel rightPanel = createSectionPanel("Student Records");
        rightPanel.setLayout(new BorderLayout(0, 8));

        // Search Student Bar
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);

        JLabel searchLbl = new JLabel("Search (ID/Name): ");
        searchLbl.setFont(LABEL_FONT);
        searchLbl.setForeground(TEXT_SECONDARY);
        searchBar.add(searchLbl, BorderLayout.WEST);

        studentSearchField = new JTextField();
        studentSearchField.setFont(FIELD_FONT);
        styleField(studentSearchField);
        searchBar.add(studentSearchField, BorderLayout.CENTER);

        JPanel searchBtnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        searchBtnRow.setOpaque(false);
        searchBtnRow.add(createPrimaryButton("Search", this::handleStudentSearch));
        JButton clearSearchBtn = new JButton("Clear");
        clearSearchBtn.setFont(FIELD_FONT);
        clearSearchBtn.addActionListener(e -> {
            studentSearchField.setText("");
            refreshStudentTable();
        });
        searchBtnRow.add(clearSearchBtn);
        searchBar.add(searchBtnRow, BorderLayout.EAST);

        rightPanel.add(searchBar, BorderLayout.NORTH);

        studentTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Password", "Email", "Department"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentTableModel);
        studentTable.setFont(FIELD_FONT);
        studentTable.setRowHeight(26);
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setAutoCreateRowSorter(true);

        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    fillStudentFieldsFromSelectedRow();
                }
            }
        });

        JScrollPane scrollPane = createDarkScrollPane(studentTable);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        studentsPanel.add(rightPanel, BorderLayout.CENTER);

        return studentsPanel;
    }

    private JPanel createBorrowHistoryTab() {
        JPanel panel = createSectionPanel("Borrowing Transaction History");
        panel.setLayout(new BorderLayout(0, 8));

        // Filter panel
        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        filterPanel.setOpaque(false);

        historySearchCriteriaCombo = new JComboBox<>(new String[]{"All Records", "Book ID", "Student ID"});
        historySearchCriteriaCombo.setFont(FIELD_FONT);
        styleCombo(historySearchCriteriaCombo);
        filterPanel.add(historySearchCriteriaCombo, BorderLayout.WEST);

        historySearchField = new JTextField();
        historySearchField.setFont(FIELD_FONT);
        styleField(historySearchField);
        filterPanel.add(historySearchField, BorderLayout.CENTER);

        JPanel searchBtnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        searchBtnRow.setOpaque(false);
        searchBtnRow.add(createPrimaryButton("Search", this::handleHistorySearch));
        JButton clearSearchBtn = new JButton("Clear");
        clearSearchBtn.setFont(FIELD_FONT);
        clearSearchBtn.addActionListener(e -> {
            historySearchField.setText("");
            refreshHistoryTable();
        });
        searchBtnRow.add(clearSearchBtn);
        filterPanel.add(searchBtnRow, BorderLayout.EAST);

        panel.add(filterPanel, BorderLayout.NORTH);

        historyTableModel = new DefaultTableModel(
                new String[]{"History ID", "Book ID", "Book Title", "Student ID", "Student Name", "Issue Date", "Due Date", "Return Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyTableModel);
        historyTable.setFont(FIELD_FONT);
        historyTable.setRowHeight(26);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = createDarkScrollPane(historyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLogsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JTabbedPane subTabbedPane = new JTabbedPane();
        subTabbedPane.setFont(FIELD_FONT);
        subTabbedPane.setBackground(TAB_BG);
        subTabbedPane.setForeground(TEXT_PRIMARY);

        // Activity Logs
        JPanel actPanel = new JPanel(new BorderLayout(0, 8));
        actPanel.setBackground(BG_CARD);
        
        JPanel actHeader = new JPanel(new BorderLayout());
        actHeader.setOpaque(false);
        actHeader.setBorder(new EmptyBorder(6, 6, 6, 6));
        JLabel actLabel = new JLabel("General Activity Logs");
        actLabel.setForeground(TEXT_PRIMARY);
        actHeader.add(actLabel, BorderLayout.WEST);
        actHeader.add(createPrimaryButton("Refresh Logs", this::refreshLogsTable), BorderLayout.EAST);
        actPanel.add(actHeader, BorderLayout.NORTH);

        activityLogTableModel = new DefaultTableModel(
                new String[]{"Log ID", "Timestamp", "User", "Role", "Action", "Book ID", "Student ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityLogTable = new JTable(activityLogTableModel);
        activityLogTable.setFont(FIELD_FONT);
        activityLogTable.setRowHeight(25);
        activityLogTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        activityLogTable.setAutoCreateRowSorter(true);
        actPanel.add(createDarkScrollPane(activityLogTable), BorderLayout.CENTER);

        // Login Logs
        JPanel logPanel = new JPanel(new BorderLayout(0, 8));
        logPanel.setBackground(BG_CARD);
        
        JPanel logHeader = new JPanel(new BorderLayout());
        logHeader.setOpaque(false);
        logHeader.setBorder(new EmptyBorder(6, 6, 6, 6));
        JLabel logLabel = new JLabel("Authentication Logs");
        logLabel.setForeground(TEXT_PRIMARY);
        logHeader.add(logLabel, BorderLayout.WEST);
        logHeader.add(createPrimaryButton("Refresh Logs", this::refreshLogsTable), BorderLayout.EAST);
        logPanel.add(logHeader, BorderLayout.NORTH);

        loginLogTableModel = new DefaultTableModel(
                new String[]{"Login Log ID", "Username", "Role", "Timestamp", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        loginLogTable = new JTable(loginLogTableModel);
        loginLogTable.setFont(FIELD_FONT);
        loginLogTable.setRowHeight(25);
        loginLogTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginLogTable.setAutoCreateRowSorter(true);
        logPanel.add(createDarkScrollPane(loginLogTable), BorderLayout.CENTER);

        subTabbedPane.addTab("Activity Logs", actPanel);
        subTabbedPane.addTab("Authentication Logs", logPanel);

        panel.add(subTabbedPane, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // STUDENT TABS CREATION
    // =========================================================================

    private JPanel createStudentBooksTab() {
        JPanel booksPanel = new JPanel(new BorderLayout(12, 0));
        booksPanel.setOpaque(false);

        // Left Panel (Search controls and borrow)
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(300, 0));

        JPanel searchPanel = createSectionPanel("Search Catalog");
        searchPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = createFormConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        JLabel searchByLbl = new JLabel("Search By:");
        searchByLbl.setFont(LABEL_FONT);
        searchByLbl.setForeground(TEXT_SECONDARY);
        searchPanel.add(searchByLbl, gbc);

        gbc.gridx = 1;
        bookSearchCriteriaCombo = new JComboBox<>(new String[]{"All Fields", "Book ID", "Title", "Author", "Publisher", "Category"});
        bookSearchCriteriaCombo.setFont(FIELD_FONT);
        styleCombo(bookSearchCriteriaCombo);
        searchPanel.add(bookSearchCriteriaCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel termLbl = new JLabel("Term:");
        termLbl.setFont(LABEL_FONT);
        termLbl.setForeground(TEXT_SECONDARY);
        searchPanel.add(termLbl, gbc);

        gbc.gridx = 1;
        bookSearchField = new JTextField();
        bookSearchField.setFont(FIELD_FONT);
        styleField(bookSearchField);
        searchPanel.add(bookSearchField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 4, 4);
        searchPanel.add(createPrimaryButton("Search Books", this::handleBookSearch), gbc);

        gbc.gridy = 3;
        searchPanel.add(createPrimaryButton("Borrow Selected Book", this::handleStudentBorrow), gbc);

        gbc.gridy = 4;
        searchPanel.add(createSecondaryButton("Show Available Books", this::handleShowAvailable), gbc);

        gbc.gridy = 5;
        searchPanel.add(createSecondaryButton("Refresh Catalog", this::refreshBookTable), gbc);

        leftPanel.add(searchPanel);
        leftPanel.add(Box.createVerticalGlue());
        booksPanel.add(leftPanel, BorderLayout.WEST);

        // Right Panel (Table)
        JPanel rightPanel = createSectionPanel("Books");
        rightPanel.setLayout(new BorderLayout());

        bookTableModel = new BookTableModel();
        bookTable = new JTable(bookTableModel);
        bookTable.setFont(FIELD_FONT);
        bookTable.setRowHeight(26);
        bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = createDarkScrollPane(bookTable);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        booksPanel.add(rightPanel, BorderLayout.CENTER);

        return booksPanel;
    }

    private JPanel createStudentIssuedBooksTab() {
        JPanel panel = createSectionPanel("My Currently Issued Books");
        panel.setLayout(new BorderLayout(0, 10));

        historyTableModel = new DefaultTableModel(
                new String[]{"Issue ID", "Book ID", "Book Title", "Issue Date", "Due Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setFont(FIELD_FONT);
        historyTable.setRowHeight(26);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = createDarkScrollPane(historyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Return button at bottom
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(createPrimaryButton("Return Selected Book", this::handleStudentReturn));
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStudentBorrowHistoryTab() {
        JPanel panel = createSectionPanel("My Complete Borrow History");
        panel.setLayout(new BorderLayout());

        // Same structure as history table but filter/scope is student
        activityLogTableModel = new DefaultTableModel(
                new String[]{"History ID", "Book ID", "Book Title", "Issue Date", "Due Date", "Return Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        activityLogTable = new JTable(activityLogTableModel);
        activityLogTable.setFont(FIELD_FONT);
        activityLogTable.setRowHeight(26);
        activityLogTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = createDarkScrollPane(activityLogTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentProfileTab() {
        JPanel panel = createSectionPanel("My Profile Details");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 20, 10, 20);

        try {
            Optional<Student> studentOpt = libraryService.searchStudent(loggedInUser);
            if (studentOpt.isPresent()) {
                Student s = studentOpt.get();

                // Logo in Card
                ImageIcon logoIcon = LogoUtil.getScaledLogo(150, 75);
                if (logoIcon != null) {
                    gbc.gridx = 0;
                    gbc.gridy = 0;
                    gbc.gridwidth = 2;
                    gbc.anchor = GridBagConstraints.CENTER;
                    panel.add(new JLabel(logoIcon), gbc);
                    gbc.anchor = GridBagConstraints.WEST;
                    gbc.gridwidth = 1;
                }

                addProfileRow(panel, gbc, 1, "Member ID:", s.getStudentId());
                addProfileRow(panel, gbc, 2, "Full Name:", s.getName());
                addProfileRow(panel, gbc, 3, "Member Type:", s.getMemberType());
                addProfileRow(panel, gbc, 4, "Email:", s.getEmail() != null ? s.getEmail() : "N/A");
                addProfileRow(panel, gbc, 5, "Department:", s.getDepartment() != null ? s.getDepartment() : "N/A");
            }
        } catch (LibraryException ex) {
            gbc.gridx = 0;
            gbc.gridy = 0;
            JLabel errLbl = new JLabel("Failed to load profile: " + ex.getMessage());
            errLbl.setForeground(ACCENT_RED);
            panel.add(errLbl, gbc);
        }

        return panel;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        val.setForeground(TEXT_PRIMARY);
        panel.add(val, gbc);
    }

    // =========================================================================
    // EVENT HANDLERS - BOOKS
    // =========================================================================

    private void refreshBookTable() {
        try {
            List<Book> allBooks = libraryService.getAllBooks();
            bookTableModel.setBooks(allBooks);
            updateRecordCount(allBooks.size(), "total book(s)");
            setStatus("Catalog refreshed.");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
            setStatus("Error refreshing books.");
        }
    }

    private void handleAddBook() {
        try {
            Book book = buildBookFromForm();
            libraryService.addBook(book);
            libraryService.logActivity(loggedInUser, loggedInRole, "Book Added", book.getBookId(), null);
            
            DialogUtil.showSuccess(this, "Book '" + book.getTitle() + "' added successfully.");
            clearAddBookForm();
            refreshBookTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
            setStatus("Error: " + ex.getMessage());
        }
    }

    private void handleUpdateBook() {
        try {
            Book book = buildBookFromForm();
            // Note: Since ID might be disabled in double-click edit, buildBookFromForm reads the field
            libraryService.updateBook(book);
            libraryService.logActivity(loggedInUser, loggedInRole, "Book Updated", book.getBookId(), null);
            
            DialogUtil.showSuccess(this, "Book '" + book.getTitle() + "' updated successfully.");
            clearAddBookForm();
            refreshBookTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
            setStatus("Error: " + ex.getMessage());
        }
    }

    private void handleDeleteBook() {
        String bookId = bookIdField.getText().trim();
        if (bookId.isEmpty()) {
            DialogUtil.showWarning(this, "Select a book from the table or enter a Book ID to delete.");
            return;
        }

        if (!DialogUtil.confirm(this, "Are you sure you want to delete book '" + bookId + "'?", "Confirm Delete")) {
            return;
        }

        try {
            libraryService.deleteBook(bookId);
            libraryService.logActivity(loggedInUser, loggedInRole, "Book Deleted", bookId, null);
            
            DialogUtil.showSuccess(this, "Book deleted successfully.");
            clearAddBookForm();
            refreshBookTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
            setStatus("Error: " + ex.getMessage());
        }
    }

    private void handleBookSearch() {
        String criteria = (String) bookSearchCriteriaCombo.getSelectedItem();
        String term = bookSearchField.getText();
        try {
            List<Book> books = libraryService.searchBooks(criteria, term);
            bookTableModel.setBooks(books);
            updateRecordCount(books.size(), "search result");
            setStatus("Search returned " + books.size() + " records.");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleShowAvailable() {
        try {
            List<Book> available = libraryService.getAvailableBooks();
            bookTableModel.setBooks(available);
            updateRecordCount(available.size(), "available book(s)");
            setStatus("Showing available books.");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleIssueBook() {
        String bookId = issueBookIdField.getText().trim();
        String studentId = issueStudentIdField.getText().trim();

        if (bookId.isEmpty() || studentId.isEmpty()) {
            DialogUtil.showWarning(this, "Book ID and Student ID are both required to issue.");
            return;
        }

        if (!DialogUtil.confirm(this, String.format("Issue Book '%s' to Student '%s'?", bookId, studentId), "Confirm Issue")) {
            return;
        }

        try {
            libraryService.issueBook(bookId, studentId);
            libraryService.logActivity(loggedInUser, loggedInRole, "Book Issued", bookId, studentId);
            
            DialogUtil.showSuccess(this, "Book issued successfully.");
            issueBookIdField.setText("");
            issueStudentIdField.setText("");
            refreshBookTable();
            refreshHistoryTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleReturnBook() {
        String bookId = returnBookIdField.getText().trim();

        if (bookId.isEmpty()) {
            DialogUtil.showWarning(this, "Book ID is required to return.");
            return;
        }

        // Retrieve active borrowing to find student ID
        String studentId = "UNKNOWN";
        try {
            Optional<Book> bookOpt = libraryService.searchBook(bookId);
            if (bookOpt.isPresent()) {
                // If it is indeed issued, try resolving who has it
                if (!bookOpt.get().isAvailable()) {
                    List<BorrowRecord> allHist = libraryService.getAllBorrowHistory();
                    for (BorrowRecord br : allHist) {
                        if (bookId.equals(br.getBookId()) && "ISSUED".equalsIgnoreCase(br.getStatus())) {
                            studentId = br.getStudentId();
                            break;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        if (!DialogUtil.confirm(this, String.format("Return Book '%s'?", bookId), "Confirm Return")) {
            return;
        }

        try {
            libraryService.returnBook(bookId);
            libraryService.logActivity(loggedInUser, loggedInRole, "Book Returned", bookId, studentId);
            
            DialogUtil.showSuccess(this, "Book returned successfully.");
            returnBookIdField.setText("");
            refreshBookTable();
            refreshHistoryTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void fillBookFieldsFromSelectedRow() {
        int row = bookTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = bookTable.convertRowIndexToModel(row);
        String bookId = bookTableModel.getBookIdAt(modelRow);
        if (bookId != null) {
            try {
                libraryService.searchBook(bookId).ifPresent(book -> {
                    bookIdField.setText(book.getBookId());
                    bookIdField.setEditable(false);
                    titleField.setText(book.getTitle());
                    authorField.setText(book.getAuthor());
                    categoryField.setText(book.getCategory());
                    publisherField.setText(book.getPublisher());
                    priceField.setText(book.getPrice().toString());

                    issueBookIdField.setText(book.getBookId());
                    returnBookIdField.setText(book.getBookId());
                    setStatus("Loaded book: " + book.getTitle());
                });
            } catch (LibraryException ex) {
                DialogUtil.showError(this, ex.getMessage());
            }
        }
    }

    private Book buildBookFromForm() throws LibraryException {
        String bookId = ValidationUtil.validateBookId(bookIdField.getText());
        String title = ValidationUtil.validateRequiredText(titleField.getText(), "Title", AppConstants.MAX_TITLE_LENGTH);
        String author = ValidationUtil.validateRequiredText(authorField.getText(), "Author", AppConstants.MAX_AUTHOR_LENGTH);
        String category = ValidationUtil.validateRequiredText(categoryField.getText(), "Category", AppConstants.MAX_CATEGORY_LENGTH);
        String publisher = ValidationUtil.validateRequiredText(publisherField.getText(), "Publisher", AppConstants.MAX_PUBLISHER_LENGTH);
        BigDecimal price = ValidationUtil.parseAndValidatePrice(priceField.getText());

        return new Book(bookId, title, author, category, publisher, price);
    }

    private void handleClearForm() {
        if (isAddBookFormDirty()) {
            if (!DialogUtil.confirm(this, "Clear all entered book details?", "Confirm Clear")) {
                return;
            }
        }
        clearAddBookForm();
        setStatus("Book form cleared.");
    }

    private void clearAddBookForm() {
        bookIdField.setText("");
        bookIdField.setEditable(true);
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        publisherField.setText("");
        priceField.setText("");
        bookIdField.requestFocusInWindow();
    }

    private boolean isAddBookFormDirty() {
        return !ValidationUtil.isBlank(bookIdField.getText())
                || !ValidationUtil.isBlank(titleField.getText())
                || !ValidationUtil.isBlank(authorField.getText())
                || !ValidationUtil.isBlank(categoryField.getText())
                || !ValidationUtil.isBlank(publisherField.getText())
                || !ValidationUtil.isBlank(priceField.getText());
    }

    // =========================================================================
    // EVENT HANDLERS - STUDENTS (ADMIN ONLY)
    // =========================================================================

    private void refreshStudentTable() {
        try {
            List<Student> students = libraryService.getAllStudents();
            studentTableModel.setRowCount(0);
            for (Student s : students) {
                studentTableModel.addRow(new Object[]{
                        s.getStudentId(),
                        s.getName(),
                        s.getPassword(),
                        s.getEmail() != null ? s.getEmail() : "",
                        s.getDepartment() != null ? s.getDepartment() : ""
                });
            }
            updateRecordCount(students.size(), "student(s)");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleAddStudent() {
        try {
            Student s = buildStudentFromForm();
            libraryService.addStudent(s);
            libraryService.logActivity(loggedInUser, loggedInRole, "Student Added", null, s.getStudentId());
            
            DialogUtil.showSuccess(this, "Student '" + s.getName() + "' added successfully.");
            handleClearStudentForm();
            refreshStudentTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleUpdateStudent() {
        try {
            Student s = buildStudentFromForm();
            libraryService.updateStudent(s);
            libraryService.logActivity(loggedInUser, loggedInRole, "Student Updated", null, s.getStudentId());
            
            DialogUtil.showSuccess(this, "Student '" + s.getName() + "' updated successfully.");
            handleClearStudentForm();
            refreshStudentTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleDeleteStudent() {
        String studentId = studentIdField.getText().trim();
        if (studentId.isEmpty()) {
            DialogUtil.showWarning(this, "Select a student from the table or enter a Student ID to delete.");
            return;
        }

        if (!DialogUtil.confirm(this, "Are you sure you want to delete student '" + studentId + "'?", "Confirm Delete")) {
            return;
        }

        try {
            libraryService.deleteStudent(studentId);
            libraryService.logActivity(loggedInUser, loggedInRole, "Student Deleted", null, studentId);
            
            DialogUtil.showSuccess(this, "Student deleted successfully.");
            handleClearStudentForm();
            refreshStudentTable();
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void handleStudentSearch() {
        String term = studentSearchField.getText();
        try {
            List<Student> list = libraryService.searchStudents(term);
            studentTableModel.setRowCount(0);
            for (Student s : list) {
                studentTableModel.addRow(new Object[]{
                        s.getStudentId(),
                        s.getName(),
                        s.getPassword(),
                        s.getEmail() != null ? s.getEmail() : "",
                        s.getDepartment() != null ? s.getDepartment() : ""
                });
            }
            updateRecordCount(list.size(), "search result");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void fillStudentFieldsFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = studentTable.convertRowIndexToModel(row);
        String studentId = studentTableModel.getValueAt(modelRow, 0).toString();
        if (studentId != null) {
            try {
                libraryService.searchStudent(studentId).ifPresent(s -> {
                    studentIdField.setText(s.getStudentId());
                    studentIdField.setEditable(false);
                    studentNameField.setText(s.getName());
                    studentPasswordField.setText(s.getPassword());
                    studentEmailField.setText(s.getEmail() != null ? s.getEmail() : "");
                    studentDeptField.setText(s.getDepartment() != null ? s.getDepartment() : "");

                    issueStudentIdField.setText(s.getStudentId());
                    setStatus("Loaded student: " + s.getName());
                });
            } catch (LibraryException ex) {
                DialogUtil.showError(this, ex.getMessage());
            }
        }
    }

    private Student buildStudentFromForm() throws LibraryException {
        String id = studentIdField.getText().trim();
        String name = studentNameField.getText().trim();
        String pass = studentPasswordField.getText().trim();
        String email = studentEmailField.getText().trim();
        String dept = studentDeptField.getText().trim();

        // Validations
        if (id.isEmpty()) throw new LibraryException("Student ID is required.");
        if (name.isEmpty()) throw new LibraryException("Full Name is required.");
        if (pass.isEmpty()) throw new LibraryException("Password is required.");

        Student s = new Student(id, name, pass, email.isEmpty() ? null : email, dept.isEmpty() ? null : dept);
        return s;
    }

    private void handleClearStudentForm() {
        studentIdField.setText("");
        studentIdField.setEditable(true);
        studentNameField.setText("");
        studentPasswordField.setText("");
        studentEmailField.setText("");
        studentDeptField.setText("");
        studentIdField.requestFocusInWindow();
    }

    private boolean isAddStudentFormDirty() {
        return !ValidationUtil.isBlank(studentIdField.getText())
                || !ValidationUtil.isBlank(studentNameField.getText())
                || !ValidationUtil.isBlank(studentPasswordField.getText())
                || !ValidationUtil.isBlank(studentEmailField.getText())
                || !ValidationUtil.isBlank(studentDeptField.getText());
    }

    // =========================================================================
    // EVENT HANDLERS - BORROW HISTORY (ADMIN ONLY)
    // =========================================================================

    private void refreshHistoryTable() {
        try {
            List<BorrowRecord> history = libraryService.getAllBorrowHistory();
            populateHistoryTable(history);
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void populateHistoryTable(List<BorrowRecord> history) {
        historyTableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (BorrowRecord r : history) {
            historyTableModel.addRow(new Object[]{
                    r.getHistoryId(),
                    r.getBookId(),
                    r.getBookTitle(),
                    r.getStudentId(),
                    r.getStudentName(),
                    sdf.format(r.getIssueDate()),
                    sdf.format(r.getDueDate()),
                    r.getReturnDate() != null ? sdf.format(r.getReturnDate()) : "-",
                    r.getStatus()
            });
        }
        updateRecordCount(history.size(), "history record(s)");
    }

    private void handleHistorySearch() {
        String criteria = (String) historySearchCriteriaCombo.getSelectedItem();
        String term = historySearchField.getText().trim();
        try {
            List<BorrowRecord> history = libraryService.getAllBorrowHistory();
            if (!term.isEmpty()) {
                history.removeIf(r -> {
                    if ("Book ID".equalsIgnoreCase(criteria)) {
                        return !r.getBookId().toLowerCase().contains(term.toLowerCase());
                    } else if ("Student ID".equalsIgnoreCase(criteria)) {
                        return !r.getStudentId().toLowerCase().contains(term.toLowerCase());
                    } else {
                        // All Fields
                        return !r.getBookId().toLowerCase().contains(term.toLowerCase())
                                && !r.getStudentId().toLowerCase().contains(term.toLowerCase())
                                && !r.getBookTitle().toLowerCase().contains(term.toLowerCase())
                                && !r.getStudentName().toLowerCase().contains(term.toLowerCase());
                    }
                });
            }
            populateHistoryTable(history);
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    // =========================================================================
    // EVENT HANDLERS - SYSTEM LOGS (ADMIN ONLY)
    // =========================================================================

    private void refreshLogsTable() {
        try {
            // Activity Logs
            List<ActivityLog> actLogs = libraryService.getActivityLogs();
            activityLogTableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (ActivityLog log : actLogs) {
                activityLogTableModel.addRow(new Object[]{
                        log.getLogId(),
                        sdf.format(log.getLogTimestamp()),
                        log.getUsername(),
                        log.getRole(),
                        log.getAction(),
                        log.getBookId() != null ? log.getBookId() : "-",
                        log.getStudentId() != null ? log.getStudentId() : "-"
                });
            }

            // Login Logs
            List<LoginLog> loginLogs = libraryService.getLoginLogs();
            loginLogTableModel.setRowCount(0);
            for (LoginLog log : loginLogs) {
                loginLogTableModel.addRow(new Object[]{
                        log.getLoginLogId(),
                        log.getUsername(),
                        log.getRole(),
                        sdf.format(log.getLoginTimestamp()),
                        log.getStatus()
                });
            }

            setStatus("System logs refreshed.");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    // =========================================================================
    // EVENT HANDLERS - STUDENT VIEWS (STUDENT ONLY)
    // =========================================================================

    private void refreshStudentIssuedBooks() {
        try {
            List<BorrowRecord> active = libraryService.getActiveIssues(loggedInUser);
            historyTableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (BorrowRecord r : active) {
                historyTableModel.addRow(new Object[]{
                        r.getHistoryId(),
                        r.getBookId(),
                        r.getBookTitle(),
                        sdf.format(r.getIssueDate()),
                        sdf.format(r.getDueDate())
                });
            }
            updateRecordCount(active.size(), "currently borrowed book(s)");
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void refreshStudentBorrowHistory() {
        try {
            List<BorrowRecord> history = libraryService.getBorrowHistory(loggedInUser);
            activityLogTableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (BorrowRecord r : history) {
                activityLogTableModel.addRow(new Object[]{
                        r.getHistoryId(),
                        r.getBookId(),
                        r.getBookTitle(),
                        sdf.format(r.getIssueDate()),
                        sdf.format(r.getDueDate()),
                        r.getReturnDate() != null ? sdf.format(r.getReturnDate()) : "-",
                        r.getStatus()
                });
            }
        } catch (LibraryException ex) {
            DialogUtil.showError(this, ex.getMessage());
        }
    }

    private void refreshAllTables() {
        refreshBookTable();
        refreshStudentIssuedBooks();
        refreshStudentBorrowHistory();
    }

    private void handleStudentBorrow() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            DialogUtil.showWarning(this, "Please select a book from the catalog first.");
            return;
        }

        int modelRow = bookTable.convertRowIndexToModel(selectedRow);
        String bookId = (String) bookTableModel.getValueAt(modelRow, 0);
        String status = (String) bookTableModel.getValueAt(modelRow, 6);

        if (!"AVAILABLE".equalsIgnoreCase(status)) {
            DialogUtil.showWarning(this, "This book is currently issued to another member.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to borrow book '" + bookId + "'?",
                "Borrow Confirmation", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                libraryService.issueBook(bookId, loggedInUser);
                libraryService.logActivity(loggedInUser, loggedInRole, "Book Borrowed", bookId, loggedInUser);
                DialogUtil.showSuccess(this, "Book '" + bookId + "' successfully issued to you.");
                refreshAllTables();
                setStatus("Successfully issued book: " + bookId);
            } catch (LibraryException ex) {
                DialogUtil.showError(this, ex.getMessage());
            }
        }
    }

    private void handleStudentReturn() {
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow == -1) {
            DialogUtil.showWarning(this, "Please select a book from your issued books list first.");
            return;
        }

        String bookId = (String) historyTableModel.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to return book '" + bookId + "'?",
                "Return Confirmation", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                libraryService.returnBook(bookId);
                libraryService.logActivity(loggedInUser, loggedInRole, "Book Returned", bookId, loggedInUser);
                DialogUtil.showSuccess(this, "Book '" + bookId + "' successfully returned.");
                refreshAllTables();
                setStatus("Successfully returned book: " + bookId);
            } catch (LibraryException ex) {
                DialogUtil.showError(this, ex.getMessage());
            }
        }
    }

    // =========================================================================
    // ABOUT DIALOG
    // =========================================================================

    private void showAboutDialog() {
        // Retrieve MySQL Version
        String mysqlVer = "Unknown";
        try {
            mysqlVer = database.DatabaseConnection.getConnection().getMetaData().getDatabaseProductVersion();
        } catch (Exception ignored) {}

        JPanel aboutPanel = new JPanel(new GridBagLayout());
        aboutPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.CENTER;

        // Scaled Logo
        ImageIcon logo = LogoUtil.getScaledLogo(180, 90);
        if (logo != null) {
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            aboutPanel.add(new JLabel(logo), gbc);
            gbc.gridwidth = 1;
        }

        // Title
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("ATRIA LIBRARY MANAGEMENT SYSTEM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(PRIMARY_COLOR);
        aboutPanel.add(title, gbc);
        gbc.gridwidth = 1;

        // Details
        int y = 2;
        addAboutRow(aboutPanel, "Developed for:", "OOP with Java Hackathon", y++);
        addAboutRow(aboutPanel, "Java Version:", System.getProperty("java.version"), y++);
        addAboutRow(aboutPanel, "MySQL Version:", mysqlVer, y++);

        JOptionPane.showMessageDialog(this, aboutPanel, "About", JOptionPane.PLAIN_MESSAGE);
    }

    private void addAboutRow(JPanel panel, String labelText, String valueText, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(LABEL_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel val = new JLabel(valueText);
        val.setFont(FIELD_FONT);
        panel.add(val, gbc);
    }

    private void updateRecordCount(int count, String label) {
        recordCountLabel.setText(count + " " + label);
    }
}
