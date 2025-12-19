package com.panel;

import java.awt.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class PatientPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtFullName, txtDateOfBirth, txtPhone, txtAddress, txtSearch;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnSearch, btnClear;
    private boolean isEditMode = false;
    private int currentEditPatientId = -1;

    public PatientPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Search panel
        JPanel searchPanel = createSearchPanel();
        add(searchPanel, BorderLayout.NORTH);

        // Form panel for adding/editing patients
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying patients
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Search Patients"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setForeground(Color.BLACK);
        searchPanel.add(lblSearch, gbc);
        
        gbc.gridx = 1;
        txtSearch = new JTextField(20);
        txtSearch.setForeground(Color.BLACK);
        txtSearch.setBackground(Color.WHITE);
        searchPanel.add(txtSearch, gbc);

        gbc.gridx = 2;
        btnSearch = new JButton("Search");
        styleButton(btnSearch, new Color(52, 152, 219));
        btnSearch.addActionListener(e -> searchPatients());
        searchPanel.add(btnSearch, gbc);

        gbc.gridx = 3;
        btnClear = new JButton("Clear");
        styleButton(btnClear, new Color(149, 165, 166));
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });
        searchPanel.add(btnClear, gbc);

        return searchPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Patient Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 300));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Full Name
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblFullName = new JLabel("Full Name *:");
        lblFullName.setForeground(Color.BLACK);
        formPanel.add(lblFullName, gbc);
        gbc.gridx = 1;
        txtFullName = new JTextField(20);
        txtFullName.setForeground(Color.BLACK);
        txtFullName.setBackground(Color.WHITE);
        formPanel.add(txtFullName, gbc);

        // Date of Birth
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblDateOfBirth = new JLabel("Date of Birth *:");
        lblDateOfBirth.setForeground(Color.BLACK);
        formPanel.add(lblDateOfBirth, gbc);
        gbc.gridx = 1;
        txtDateOfBirth = new JTextField(20);
        txtDateOfBirth.setForeground(Color.BLACK);
        txtDateOfBirth.setBackground(Color.WHITE);
        txtDateOfBirth.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtDateOfBirth, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setForeground(Color.BLACK);
        formPanel.add(lblPhone, gbc);
        gbc.gridx = 1;
        txtPhone = new JTextField(20);
        txtPhone.setForeground(Color.BLACK);
        txtPhone.setBackground(Color.WHITE);
        formPanel.add(txtPhone, gbc);

        // Address
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblAddress = new JLabel("Address:");
        lblAddress.setForeground(Color.BLACK);
        formPanel.add(lblAddress, gbc);
        gbc.gridx = 1;
        txtAddress = new JTextField(20);
        txtAddress.setForeground(Color.BLACK);
        txtAddress.setBackground(Color.WHITE);
        formPanel.add(txtAddress, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Patient Records"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 200, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                loadSelectedPatientData();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnAdd = new JButton("Add Patient");
        btnEdit = new JButton("Edit Patient");
        btnDelete = new JButton("Delete Patient");
        btnRefresh = new JButton("Refresh");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray

        // Add action listeners
        btnAdd.addActionListener(e -> addPatient());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deletePatient());
        btnRefresh.addActionListener(e -> loadData());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        return buttonPanel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed to black
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void applyRoleBasedAccess() {
        // Real healthcare system role permissions
        switch (role) {
            case "admin":
                // Full access
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                break;
                
            case "staff":
                // Can add and edit, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                break;
                
            case "doctor":
                // Can view and edit medical info, but not add/delete patients
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                break;
                
            case "patient":
                // Can only view own profile
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                txtFullName.setEnabled(false);
                txtDateOfBirth.setEnabled(false);
                txtPhone.setEnabled(false);
                txtAddress.setEnabled(false);
                break;
                
            default:
                // No access for unknown roles
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Patient ID");
        columns.add("Full Name");
        columns.add("Date of Birth");
        columns.add("Phone");
        columns.add("Address");
        
        if ("admin".equals(role) || "staff".equals(role)) {
            columns.add("Username");
            columns.add("Email");
            columns.add("Created At");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT p.*, u.Username, u.Email, u.LastLogin " +
                "FROM patient p " +
                "JOIN user u ON p.UserID = u.UserID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND p.UserID = ?");
            } else if ("doctor".equals(role)) {
                query.append(" AND p.PatientID IN (SELECT DISTINCT PatientID FROM appointment WHERE DoctorID = ?)");
            }
            
            query.append(" ORDER BY p.CreatedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            int paramIndex = 1;
            if ("patient".equals(role)) {
                pstmt.setInt(paramIndex++, userId);
            } else if ("doctor".equals(role)) {
                int doctorId = getDoctorIdFromUserId(userId);
                pstmt.setInt(paramIndex++, doctorId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PatientID"));
                row.add(rs.getString("FullName"));
                row.add(rs.getDate("DateOfBirth"));
                row.add(rs.getString("Phone"));
                row.add(rs.getString("Address"));
                
                if ("admin".equals(role) || "staff".equals(role)) {
                    row.add(rs.getString("Username"));
                    row.add(rs.getString("Email"));
                    row.add(rs.getTimestamp("CreatedAt"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading patient data: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
    }

    private void searchPatients() {
        String searchTerm = txtSearch.getText().trim();
        if (searchTerm.isEmpty()) {
            loadData();
            return;
        }

        model.setRowCount(0);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT p.*, u.Username, u.Email " +
                "FROM patient p " +
                "JOIN user u ON p.UserID = u.UserID " +
                "WHERE (p.FullName LIKE ? OR p.Phone LIKE ? OR u.Email LIKE ?)"
            );
            
            // Add role-based restrictions
            if ("patient".equals(role)) {
                query.append(" AND p.UserID = ?");
            } else if ("doctor".equals(role)) {
                query.append(" AND p.PatientID IN (SELECT DISTINCT PatientID FROM appointment WHERE DoctorID = ?)");
            }
            
            query.append(" ORDER BY p.FullName");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            int paramIndex = 4;
            if ("patient".equals(role)) {
                pstmt.setInt(paramIndex++, userId);
            } else if ("doctor".equals(role)) {
                int doctorId = getDoctorIdFromUserId(userId);
                pstmt.setInt(paramIndex++, doctorId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PatientID"));
                row.add(rs.getString("FullName"));
                row.add(rs.getDate("DateOfBirth"));
                row.add(rs.getString("Phone"));
                row.add(rs.getString("Address"));
                
                if ("admin".equals(role) || "staff".equals(role)) {
                    row.add(rs.getString("Username"));
                    row.add(rs.getString("Email"));
                }
                
                model.addRow(row);
            }
            
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No patients found matching your search.", "Search Results", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error searching patients: " + ex.getMessage());
        }
    }

    private void addPatient() {
        if (!validateForm()) return;

        if (!"admin".equals(role) && !"staff".equals(role)) {
            showWarning("Only administrators and staff can add new patients.");
            return;
        }

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Generate unique username and email
                String username = generateUniqueUsername(txtFullName.getText().trim(), conn);
                String email = generateEmail(username);
                String tempPassword = generateTemporaryPassword();

                // Create user account
                String userSql = "INSERT INTO user (Username, PasswordHash, Email, Role, CreatedAt) VALUES (?, ?, ?, 'patient', NOW())";
                PreparedStatement userStmt = conn.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS);
                
                userStmt.setString(1, username);
                userStmt.setString(2, hashPassword(tempPassword));
                userStmt.setString(3, email);
                
                userStmt.executeUpdate();
                
                ResultSet generatedKeys = userStmt.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
                int newUserId = generatedKeys.getInt(1);
                
                // Create patient record
                String patientSql = "INSERT INTO patient (UserID, FullName, DateOfBirth, Phone, Address, CreatedAt) VALUES (?, ?, ?, ?, ?, NOW())";
                PreparedStatement patientStmt = conn.prepareStatement(patientSql);
                
                patientStmt.setInt(1, newUserId);
                patientStmt.setString(2, txtFullName.getText().trim());
                patientStmt.setString(3, txtDateOfBirth.getText().trim());
                patientStmt.setString(4, txtPhone.getText().trim());
                patientStmt.setString(5, txtAddress.getText().trim());
                
                patientStmt.executeUpdate();
                
                conn.commit();
                
                // Log the action
                logUserAction("create", "patient", "Added new patient: " + txtFullName.getText());
                
                JOptionPane.showMessageDialog(this,
                    "<html><b>Patient added successfully!</b><br>" +
                    "Username: <b>" + username + "</b><br>" +
                    "Temporary Password: <b>" + tempPassword + "</b><br>" +
                    "Please provide these credentials to the patient.</html>",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                    
                loadData();
                
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                throw e;
            }
            
        } catch (Exception ex) {
            showError("Error adding patient: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a patient to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditPatientId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updatePatient();
            }
        }
    }

    private void updatePatient() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE patient SET FullName = ?, DateOfBirth = ?, Phone = ?, Address = ? WHERE PatientID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtFullName.getText().trim());
            pstmt.setString(2, txtDateOfBirth.getText().trim());
            pstmt.setString(3, txtPhone.getText().trim());
            pstmt.setString(4, txtAddress.getText().trim());
            pstmt.setInt(5, currentEditPatientId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "patient", "Updated patient ID: " + currentEditPatientId);
                
                showSuccess("Patient updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating patient: " + ex.getMessage());
        }
    }

    private void deletePatient() {
        if (!"admin".equals(role)) {
            showWarning("Only administrators can delete patients.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a patient to delete.");
            return;
        }

        int patientId = (int) model.getValueAt(selectedRow, 0);
        String patientName = (String) model.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete patient:<br>" +
            "<b>" + patientName + "</b> (ID: " + patientId + ")?<br><br>" +
            "This will also delete all associated records.</html>",
            "Confirm Patient Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                conn.setAutoCommit(false);
                
                try {
                    // First get the UserID for logging and deletion
                    String getUserSql = "SELECT UserID FROM patient WHERE PatientID = ?";
                    PreparedStatement getUserStmt = conn.prepareStatement(getUserSql);
                    getUserStmt.setInt(1, patientId);
                    ResultSet rs = getUserStmt.executeQuery();
                    
                    if (rs.next()) {
                        int userID = rs.getInt("UserID");
                        
                        // Delete patient record (cascading deletes should handle related records)
                        String deletePatientSql = "DELETE FROM patient WHERE PatientID = ?";
                        PreparedStatement deletePatientStmt = conn.prepareStatement(deletePatientSql);
                        deletePatientStmt.setInt(1, patientId);
                        deletePatientStmt.executeUpdate();
                        
                        // Also delete user account
                        String deleteUserSql = "DELETE FROM user WHERE UserID = ?";
                        PreparedStatement deleteUserStmt = conn.prepareStatement(deleteUserSql);
                        deleteUserStmt.setInt(1, userID);
                        deleteUserStmt.executeUpdate();
                        
                        conn.commit();
                        
                        // Log the action
                        logUserAction("delete", "patient", "Deleted patient: " + patientName + " (ID: " + patientId + ")");
                        
                        showSuccess("Patient and associated records deleted successfully!");
                        loadData();
                    }
                    
                } catch (SQLException e) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                    throw e;
                }
                
            } catch (Exception ex) {
                showError("Error deleting patient: " + ex.getMessage() + 
                    "\nNote: Patient may have medical records that prevent deletion.");
            }
        }
    }

    private void loadSelectedPatientData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        txtFullName.setText(model.getValueAt(selectedRow, 1).toString());
        txtDateOfBirth.setText(model.getValueAt(selectedRow, 2).toString());
        txtPhone.setText(model.getValueAt(selectedRow, 3) != null ? model.getValueAt(selectedRow, 3).toString() : "");
        txtAddress.setText(model.getValueAt(selectedRow, 4) != null ? model.getValueAt(selectedRow, 4).toString() : "");
    }

    private boolean validateForm() {
        if (txtFullName.getText().trim().isEmpty()) {
            showWarning("Full Name is required.");
            txtFullName.requestFocus();
            return false;
        }

        if (txtDateOfBirth.getText().trim().isEmpty()) {
            showWarning("Date of Birth is required.");
            txtDateOfBirth.requestFocus();
            return false;
        }

        // Validate date format
        if (!txtDateOfBirth.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Date of Birth in YYYY-MM-DD format.");
            txtDateOfBirth.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtFullName.setText("");
        txtDateOfBirth.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditPatientId = -1;
        btnEdit.setText("Edit Patient");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled("admin".equals(role) || "staff".equals(role));
        btnDelete.setEnabled("admin".equals(role));
    }

    // Enhanced helper methods with real healthcare security
    private int getDoctorIdFromUserId(int userId) throws Exception {
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT DoctorID FROM doctor WHERE UserID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("DoctorID");
            } else {
                throw new SQLException("Doctor profile not found for user ID: " + userId);
            }
        }
    }

    private String generateUniqueUsername(String fullName, Connection conn) throws SQLException {
        String base = fullName.toLowerCase()
                .replaceAll("[^a-z0-9]", "")
                .replaceAll("\\s+", ".")
                .substring(0, Math.min(10, fullName.length()));
        
        String username = base;
        int counter = 1;
        
        // Check if username exists
        String checkSql = "SELECT COUNT(*) FROM user WHERE Username = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        
        while (true) {
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                break;
            }
            username = base + counter;
            counter++;
        }
        
        return username;
    }

    private String generateEmail(String username) {
        return username + "@hospital.com";
    }

    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(10);
        
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return sb.toString();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditPatientId);
            pstmt.setString(5, details);
            pstmt.executeUpdate();
        } catch (Exception ex) {
            System.err.println("Failed to log action: " + ex.getMessage());
        }
    }

    // Utility methods for consistent messaging
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}