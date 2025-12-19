package com.panel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.db.DB;

import java.awt.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class UserPanel extends JPanel {
    private int userId;
    private String role;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JTextField searchField;
    private JComboBox<String> searchComboBox;

    // Color scheme - Updated with mixed red and black colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color BUTTON_TEXT_COLOR = new Color(41, 128, 185); // Blue for buttons
    private final Color TABLE_TEXT_COLOR = Color.BLACK; // Black for table
    private final Color TABLE_HEADER_TEXT_COLOR = Color.BLACK; // Black for table header
    private final Color MIXED_RED_BLACK = new Color(139, 0, 0); // Dark red (mixed red and black)
    private final Color WHITE_COLOR = Color.WHITE;

    public UserPanel(int userId, String role) throws Exception {
        this.userId = userId;
        this.role = role;
        initializePanel();
        loadUserData();
    }

    private void initializePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = createSearchPanel();
        add(searchPanel, BorderLayout.NORTH);

        // Table Panel
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);

        // Set button visibility based on role
        setButtonAccess();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("👥 User Management", JLabel.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(WHITE_COLOR);

        JLabel roleLabel = new JLabel("Role: " + role.toUpperCase(), JLabel.RIGHT);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(WHITE_COLOR);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(roleLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(BACKGROUND_COLOR);
        searchPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(MIXED_RED_BLACK), "Search Users"));

        // Set title color to mixed red-black
        ((javax.swing.border.TitledBorder) searchPanel.getBorder())
            .setTitleColor(MIXED_RED_BLACK);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setForeground(MIXED_RED_BLACK); // Mixed red-black text

        String[] searchOptions = {"All", "Username", "Email", "Role", "Password"};
        searchComboBox = new JComboBox<>(searchOptions);
        searchComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchComboBox.setForeground(MIXED_RED_BLACK); // Mixed red-black text
        searchComboBox.setBackground(WHITE_COLOR);

        JButton searchButton = new JButton("🔍 Search");
        styleButton(searchButton, PRIMARY_COLOR);
        searchButton.addActionListener(e -> {
            try {
                searchUsers();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });

        JButton clearButton = new JButton("🔄 Clear");
        styleButton(clearButton, SECONDARY_COLOR);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            try {
                loadUserData();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });

        // Create labels with mixed red-black text
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(MIXED_RED_BLACK);
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel byLabel = new JLabel("By:");
        byLabel.setForeground(MIXED_RED_BLACK);
        byLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(byLabel);
        searchPanel.add(searchComboBox);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        return searchPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(BACKGROUND_COLOR);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[] columns = {"User ID", "Username", "Password", "Role", "Email", "Created Date", "Last Login"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        userTable = new JTable(tableModel);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userTable.setForeground(TABLE_TEXT_COLOR); // Black text in table
        userTable.setBackground(WHITE_COLOR);
        userTable.setRowHeight(25);
        userTable.setSelectionBackground(SECONDARY_COLOR);
        userTable.setSelectionForeground(WHITE_COLOR);
        
        // Table header - Black font color
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        userTable.getTableHeader().setBackground(PRIMARY_COLOR);
        userTable.getTableHeader().setForeground(TABLE_HEADER_TEXT_COLOR); // Black text for header

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(MIXED_RED_BLACK));
        scrollPane.getViewport().setBackground(WHITE_COLOR);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        addButton = new JButton("➕ Add User");
        editButton = new JButton("✏️ Edit User");
        deleteButton = new JButton("🗑️ Delete User");
        viewButton = new JButton("👁️ View Details");
        refreshButton = new JButton("🔄 Refresh");

        styleButton(addButton, ACCENT_COLOR);
        styleButton(editButton, SECONDARY_COLOR);
        styleButton(deleteButton, WARNING_COLOR);
        styleButton(viewButton, PRIMARY_COLOR);
        styleButton(refreshButton, new Color(155, 89, 182));

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        // Add event listeners
        setupEventListeners();

        return buttonPanel;
    }

    private void styleButton(JButton button, Color backgroundColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(backgroundColor);
        button.setForeground(BUTTON_TEXT_COLOR); // Blue text on buttons
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(backgroundColor.darker()),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void setButtonAccess() {
        switch (role) {
            case "admin":
                // Admin has full access
                break;
            case "doctor":
                addButton.setVisible(false);
                editButton.setVisible(false);
                deleteButton.setVisible(false);
                break;
            case "patient":
                // Patients can only view their own profile
                addButton.setVisible(false);
                editButton.setText("✏️ Edit My Profile");
                deleteButton.setVisible(false);
                break;
            case "staff":
                addButton.setVisible(false);
                editButton.setVisible(false);
                deleteButton.setVisible(false);
                break;
        }
    }

    private void setupEventListeners() {
        refreshButton.addActionListener(e -> {
            try {
                loadUserData();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });
        addButton.addActionListener(e -> showAddUserDialog());
        editButton.addActionListener(e -> {
            try {
                showEditUserDialog();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });
        deleteButton.addActionListener(e -> {
            try {
                deleteSelectedUser();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });
        viewButton.addActionListener(e -> {
            try {
                viewUserDetails();
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });
    }

    private void loadUserData() throws Exception {
        try {
            tableModel.setRowCount(0);
            
            Connection conn = DB.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT UserID, Username, PasswordHash, Role, Email, CreatedAt, LastLogin FROM user WHERE 1=1"
            );

            // Role-based filtering
            switch (role) {
                case "doctor":
                    sql.append(" AND Role IN ('doctor', 'patient')");
                    break;
                case "patient":
                    sql.append(" AND UserID = ?");
                    break;
                case "staff":
                    sql.append(" AND Role IN ('patient', 'staff')");
                    break;
                // Admin can see all users
            }

            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            
            if ("patient".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                // Safely handle LastLogin timestamp
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                String lastLoginDisplay = "Never";
                if (lastLogin != null && !isZeroDate(lastLogin)) {
                    lastLoginDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lastLogin);
                }
                
                // Safely handle CreatedAt timestamp
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                String createdAtDisplay = "Unknown";
                if (createdAt != null && !isZeroDate(createdAt)) {
                    createdAtDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(createdAt);
                }
                
                Object[] row = {
                    rs.getInt("UserID"),
                    rs.getString("Username"),
                    rs.getString("PasswordHash"),
                    getRoleWithIcon(rs.getString("Role")),
                    rs.getString("Email"),
                    createdAtDisplay,
                    lastLoginDisplay
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException ex) {
            showError("Error loading user data: " + ex.getMessage());
        }
    }

    // Helper method to check for zero dates
    private boolean isZeroDate(Timestamp timestamp) {
        if (timestamp == null) return true;
        
        // Check if it's a zero date (0000-00-00 00:00:00)
        Calendar cal = Calendar.getInstance();
        cal.setTime(timestamp);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1; // Calendar months are 0-based
        int day = cal.get(Calendar.DAY_OF_MONTH);
        
        return year == 0 && month == 1 && day == 1;
    }

    private String getRoleWithIcon(String role) {
        switch (role.toLowerCase()) {
            case "admin": return "👑 " + role;
            case "doctor": return "👨‍⚕️ " + role;
            case "patient": return "👤 " + role;
            case "staff": return "💼 " + role;
            default: return role;
        }
    }

    private void searchUsers() throws Exception {
        String searchText = searchField.getText().trim();
        String searchType = (String) searchComboBox.getSelectedItem();

        if (searchText.isEmpty()) {
            loadUserData();
            return;
        }

        try {
            tableModel.setRowCount(0);
            Connection conn = DB.getConnection();
            
            StringBuilder sql = new StringBuilder(
                "SELECT UserID, Username, PasswordHash, Role, Email, CreatedAt, LastLogin FROM user WHERE "
            );

            switch (searchType) {
                case "Username":
                    sql.append("Username LIKE ?");
                    break;
                case "Email":
                    sql.append("Email LIKE ?");
                    break;
                case "Role":
                    sql.append("Role LIKE ?");
                    break;
                case "Password":
                    sql.append("PasswordHash LIKE ?");
                    break;
                default:
                    sql.append("(Username LIKE ? OR Email LIKE ? OR Role LIKE ? OR PasswordHash LIKE ?)");
                    break;
            }

            // Add role-based filtering
            if (!"admin".equals(role)) {
                sql.append(" AND (");
                switch (role) {
                    case "doctor":
                        sql.append("Role IN ('doctor', 'patient')");
                        break;
                    case "patient":
                        sql.append("UserID = ?");
                        break;
                    case "staff":
                        sql.append("Role IN ('patient', 'staff')");
                        break;
                }
                sql.append(")");
            }

            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            String searchParam = "%" + searchText + "%";

            if ("All".equals(searchType)) {
                pstmt.setString(1, searchParam);
                pstmt.setString(2, searchParam);
                pstmt.setString(3, searchParam);
                pstmt.setString(4, searchParam);
                if ("patient".equals(role)) {
                    pstmt.setInt(5, userId);
                }
            } else {
                pstmt.setString(1, searchParam);
                if ("patient".equals(role)) {
                    pstmt.setInt(2, userId);
                }
            }

            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                // Safely handle LastLogin timestamp
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                String lastLoginDisplay = "Never";
                if (lastLogin != null && !isZeroDate(lastLogin)) {
                    lastLoginDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lastLogin);
                }
                
                // Safely handle CreatedAt timestamp
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                String createdAtDisplay = "Unknown";
                if (createdAt != null && !isZeroDate(createdAt)) {
                    createdAtDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(createdAt);
                }
                
                Object[] row = {
                    rs.getInt("UserID"),
                    rs.getString("Username"),
                    rs.getString("PasswordHash"),
                    getRoleWithIcon(rs.getString("Role")),
                    rs.getString("Email"),
                    createdAtDisplay,
                    lastLoginDisplay
                };
                tableModel.addRow(row);
            }
            
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No users found matching your search criteria.",
                    "Search Results", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException ex) {
            showError("Error searching users: " + ex.getMessage());
        }
    }

    private void showAddUserDialog() {
        JDialog dialog = createUserDialog("Add New User", null);
        dialog.setVisible(true);
    }

    private void showEditUserDialog() throws Exception {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to edit.");
            return;
        }

        int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
        User user = getUserById(userId);
        
        if (user != null) {
            JDialog dialog = createUserDialog("Edit User", user);
            dialog.setVisible(true);
        }
    }

    private JDialog createUserDialog(String title, User user) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, user == null ? 450 : 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(BACKGROUND_COLOR);

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"patient", "doctor", "admin", "staff"});

        // Style form components with mixed red-black text
        usernameField.setForeground(MIXED_RED_BLACK);
        passwordField.setForeground(MIXED_RED_BLACK);
        emailField.setForeground(MIXED_RED_BLACK);
        roleComboBox.setForeground(MIXED_RED_BLACK);
        roleComboBox.setBackground(WHITE_COLOR);

        // Pre-fill data if editing
        if (user != null) {
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            roleComboBox.setSelectedItem(user.getRole());
            passwordField.setText(""); // Don't show current password
        }

        // Create labels with mixed red-black text
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(MIXED_RED_BLACK);
        JLabel passwordLabel = new JLabel(user == null ? "Password:" : "New Password:");
        passwordLabel.setForeground(MIXED_RED_BLACK);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(MIXED_RED_BLACK);
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(MIXED_RED_BLACK);

        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(emailLabel);
        formPanel.add(emailField);
        formPanel.add(roleLabel);
        formPanel.add(roleComboBox);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);
        JButton saveButton = new JButton("💾 Save");
        JButton cancelButton = new JButton("❌ Cancel");

        styleButton(saveButton, ACCENT_COLOR);
        styleButton(cancelButton, WARNING_COLOR);

        saveButton.addActionListener(e -> {
            if (validateUserInput(usernameField, emailField, user == null ? passwordField : null)) {
                if (user == null) {
                    try {
                        addUserToDatabase(
                            usernameField.getText(),
                            new String(passwordField.getPassword()), // Store as plain text
                            emailField.getText(),
                            (String) roleComboBox.getSelectedItem()
                        );
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                } else {
                    try {
                        updateUserInDatabase(
                            user.getUserId(),
                            usernameField.getText(),
                            new String(passwordField.getPassword()), // Store as plain text
                            emailField.getText(),
                            (String) roleComboBox.getSelectedItem()
                        );
                    } catch (Exception e1) {
                        e1.printStackTrace();
                    }
                }
                dialog.dispose();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        return dialog;
    }

    private boolean validateUserInput(JTextField usernameField, JTextField emailField, JPasswordField passwordField) {
        if (usernameField.getText().trim().isEmpty()) {
            showWarning("Username cannot be empty.");
            return false;
        }
        if (emailField.getText().trim().isEmpty() || !emailField.getText().contains("@")) {
            showWarning("Please enter a valid email address.");
            return false;
        }
        if (passwordField != null && passwordField.getPassword().length < 6) {
            showWarning("Password must be at least 6 characters long.");
            return false;
        }
        return true;
    }

    private void addUserToDatabase(String username, String password, String email, String role) throws Exception {
        try {
            Connection conn = DB.getConnection();
            String sql = "INSERT INTO user (Username, PasswordHash, Email, Role, CreatedAt) VALUES (?, ?, ?, ?, NOW())";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password); // Store as plain text (no hashing)
            pstmt.setString(3, email);
            pstmt.setString(4, role);
            
            pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            showSuccess("User added successfully!");
            loadUserData();
            
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) { // Duplicate entry
                showError("Username or email already exists.");
            } else {
                showError("Error adding user: " + ex.getMessage());
            }
        }
    }

    private void updateUserInDatabase(int userId, String username, String password, String email, String role) throws Exception {
        try {
            Connection conn = DB.getConnection();
            String sql;
            PreparedStatement pstmt;

            if (password.isEmpty()) {
                sql = "UPDATE user SET Username=?, Email=?, Role=? WHERE UserID=?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, email);
                pstmt.setString(3, role);
                pstmt.setInt(4, userId);
            } else {
                sql = "UPDATE user SET Username=?, PasswordHash=?, Email=?, Role=? WHERE UserID=?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, password); // Store as plain text (no hashing)
                pstmt.setString(3, email);
                pstmt.setString(4, role);
                pstmt.setInt(5, userId);
            }
            
            int affectedRows = pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            if (affectedRows > 0) {
                showSuccess("User updated successfully!");
                loadUserData();
            } else {
                showError("Failed to update user.");
            }
            
        } catch (SQLException ex) {
            showError("Error updating user: " + ex.getMessage());
        }
    }

    private void deleteSelectedUser() throws Exception {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to delete.");
            return;
        }

        int userIdToDelete = (Integer) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);

        // Prevent users from deleting themselves
        if (userIdToDelete == this.userId) {
            showError("You cannot delete your own account.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Are you sure you want to delete user?</b><br><br>" +
            "Username: " + username + "<br>" +
            "User ID: " + userIdToDelete + "</html>",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            deleteUserFromDatabase(userIdToDelete);
        }
    }

    private void deleteUserFromDatabase(int userId) throws Exception {
        try {
            Connection conn = DB.getConnection();
            
            // Hard delete from database
            String sql = "DELETE FROM user WHERE UserID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            int affectedRows = pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            if (affectedRows > 0) {
                showSuccess("User deleted successfully!");
                loadUserData();
            } else {
                showError("Failed to delete user.");
            }
            
        } catch (SQLException ex) {
            showError("Error deleting user: " + ex.getMessage());
        }
    }

    private void viewUserDetails() throws Exception {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to view details.");
            return;
        }

        int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
        User user = getUserById(userId);
        
        if (user != null) {
            String lastLoginDisplay = "Never";
            if (user.getLastLogin() != null && !isZeroDate(user.getLastLogin())) {
                lastLoginDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(user.getLastLogin());
            }
            
            String createdAtDisplay = "Unknown";
            if (user.getCreatedAt() != null && !isZeroDate(user.getCreatedAt())) {
                createdAtDisplay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(user.getCreatedAt());
            }
            
            String details = String.format(
                "<html>" +
                "<h2>User Details</h2>" +
                "<table border='0' cellpadding='5'>" +
                "<tr><td><b>User ID:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Username:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Password:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Email:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Role:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Created Date:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Last Login:</b></td><td>%s</td></tr>" +
                "</table>" +
                "</html>",
                user.getUserId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getEmail(),
                user.getRole(),
                createdAtDisplay,
                lastLoginDisplay
            );

            JOptionPane.showMessageDialog(this, details, "User Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private User getUserById(int userId) throws Exception {
        try {
            Connection conn = DB.getConnection();
            String sql = "SELECT * FROM user WHERE UserID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            User user = null;
            
            if (rs.next()) {
                // Handle potential zero dates
                Timestamp lastLogin = rs.getTimestamp("LastLogin");
                if (lastLogin != null && isZeroDate(lastLogin)) {
                    lastLogin = null;
                }
                
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                if (createdAt != null && isZeroDate(createdAt)) {
                    createdAt = null;
                }
                
                user = new User(
                    rs.getInt("UserID"),
                    rs.getString("Username"),
                    rs.getString("PasswordHash"),
                    rs.getString("Email"),
                    rs.getString("Role"),
                    createdAt,
                    lastLogin
                );
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
            return user;
            
        } catch (SQLException ex) {
            showError("Error fetching user details: " + ex.getMessage());
            return null;
        }
    }

    // REMOVED PASSWORD HASHING - passwords are stored as plain text
    private String hashPassword(String password) {
        return password; // Return plain text password (no hashing)
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // User data class - Updated to include password field
    private static class User {
        private int userId;
        private String username;
        private String passwordHash;
        private String email;
        private String role;
        private Timestamp createdAt;
        private Timestamp lastLogin;

        public User(int userId, String username, String passwordHash, String email, String role, Timestamp createdAt, Timestamp lastLogin) {
            this.userId = userId;
            this.username = username;
            this.passwordHash = passwordHash;
            this.email = email;
            this.role = role;
            this.createdAt = createdAt;
            this.lastLogin = lastLogin;
        }

        // Getters
        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public Timestamp getCreatedAt() { return createdAt; }
        public Timestamp getLastLogin() { return lastLogin; }
    }
}