package com.panel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.db.DB;

import java.awt.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

public class DoctorPanel extends JPanel {
    private int userId;
    private String role;
    private JTable doctorTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JTextField searchField;
    private JComboBox<String> searchComboBox;

    // Color scheme - Hospital theme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color BUTTON_TEXT_COLOR = new Color(41, 128, 185);
    private final Color TABLE_TEXT_COLOR = Color.BLACK;
    private final Color TABLE_HEADER_TEXT_COLOR = Color.BLACK;
    private final Color MIXED_RED_BLACK = new Color(139, 0, 0);
    private final Color WHITE_COLOR = Color.WHITE;

    public DoctorPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializePanel();
        try {
            loadDoctorData();
        } catch (Exception e) {
            showError("Error initializing doctor data: " + e.getMessage());
        }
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

        JLabel titleLabel = new JLabel("👨‍⚕️ Doctor Management", JLabel.LEFT);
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
            BorderFactory.createLineBorder(MIXED_RED_BLACK), "Search Doctors"));

        ((javax.swing.border.TitledBorder) searchPanel.getBorder())
            .setTitleColor(MIXED_RED_BLACK);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setForeground(MIXED_RED_BLACK);

        String[] searchOptions = {"All", "Name", "Identifier", "Specialty", "Status"};
        searchComboBox = new JComboBox<>(searchOptions);
        searchComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchComboBox.setForeground(MIXED_RED_BLACK);
        searchComboBox.setBackground(WHITE_COLOR);

        JButton searchButton = new JButton("🔍 Search");
        styleButton(searchButton, PRIMARY_COLOR);
        searchButton.addActionListener(e -> {
            try {
                searchDoctors();
            } catch (Exception e1) {
                showError("Error searching doctors: " + e1.getMessage());
            }
        });

        JButton clearButton = new JButton("🔄 Clear");
        styleButton(clearButton, SECONDARY_COLOR);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            try {
                loadDoctorData();
            } catch (Exception e1) {
                showError("Error loading doctor data: " + e1.getMessage());
            }
        });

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

        String[] columns = {"Doctor ID", "Name", "Identifier", "Specialty", "Status", "Location", "Contact", "Assigned Since"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        doctorTable = new JTable(tableModel);
        doctorTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        doctorTable.setForeground(TABLE_TEXT_COLOR);
        doctorTable.setBackground(WHITE_COLOR);
        doctorTable.setRowHeight(25);
        doctorTable.setSelectionBackground(SECONDARY_COLOR);
        doctorTable.setSelectionForeground(WHITE_COLOR);
        
        doctorTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        doctorTable.getTableHeader().setBackground(PRIMARY_COLOR);
        doctorTable.getTableHeader().setForeground(TABLE_HEADER_TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(doctorTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(MIXED_RED_BLACK));
        scrollPane.getViewport().setBackground(WHITE_COLOR);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        addButton = new JButton("➕ Add Doctor");
        editButton = new JButton("✏️ Edit Doctor");
        deleteButton = new JButton("🗑️ Delete Doctor");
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

        setupEventListeners();

        return buttonPanel;
    }

    private void styleButton(JButton button, Color backgroundColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(backgroundColor);
        button.setForeground(BUTTON_TEXT_COLOR);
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
                addButton.setVisible(false);
                editButton.setVisible(false);
                deleteButton.setVisible(false);
                viewButton.setText("👁️ View Doctor");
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
                loadDoctorData();
            } catch (Exception e1) {
                showError("Error loading doctor data: " + e1.getMessage());
            }
        });
        addButton.addActionListener(e -> showAddDoctorDialog());
        editButton.addActionListener(e -> {
            try {
                showEditDoctorDialog();
            } catch (Exception e1) {
                showError("Error editing doctor: " + e1.getMessage());
            }
        });
        deleteButton.addActionListener(e -> {
            try {
                deleteSelectedDoctor();
            } catch (Exception e1) {
                showError("Error deleting doctor: " + e1.getMessage());
            }
        });
        viewButton.addActionListener(e -> {
            try {
                viewDoctorDetails();
            } catch (Exception e1) {
                showError("Error viewing doctor details: " + e1.getMessage());
            }
        });
    }

    private void loadDoctorData() throws Exception {
        try {
            tableModel.setRowCount(0);
            
            Connection conn = DB.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT d.DoctorID, d.Name, d.Identifier, d.Specialty, d.Status, " +
                "d.Location, d.Contact, d.AssignedSince, u.Username " +
                "FROM doctor d LEFT JOIN user u ON d.UserID = u.UserID WHERE 1=1"
            );

            // Role-based filtering
            switch (role) {
                case "doctor":
                    sql.append(" AND d.UserID = ?");
                    break;
                case "patient":
                    // Patients can see all doctors
                    break;
                case "staff":
                    // Staff can see all doctors
                    break;
                // Admin can see all doctors
            }

            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            
            if ("doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String status = rs.getString("Status");
                String statusDisplay = getStatusWithIcon(status);
                
                Date assignedSince = rs.getDate("AssignedSince");
                String assignedSinceDisplay = "Not assigned";
                if (assignedSince != null) {
                    assignedSinceDisplay = new SimpleDateFormat("yyyy-MM-dd").format(assignedSince);
                }
                
                Object[] row = {
                    rs.getInt("DoctorID"),
                    rs.getString("Name"),
                    rs.getString("Identifier"),
                    rs.getString("Specialty"),
                    statusDisplay,
                    rs.getString("Location") != null ? rs.getString("Location") : "Not specified",
                    rs.getString("Contact") != null ? rs.getString("Contact") : "Not specified",
                    assignedSinceDisplay
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException ex) {
            throw new Exception("Error loading doctor data: " + ex.getMessage(), ex);
        }
    }

    private String getStatusWithIcon(String status) {
        if (status == null) return "❓ Unknown";
        
        switch (status.toLowerCase()) {
            case "active": return "🟢 Active";
            case "inactive": return "🔴 Inactive";
            case "suspended": return "⏸️ Suspended";
            default: return "❓ " + status;
        }
    }

    private void searchDoctors() throws Exception {
        String searchText = searchField.getText().trim();
        String searchType = (String) searchComboBox.getSelectedItem();

        if (searchText.isEmpty()) {
            loadDoctorData();
            return;
        }

        try {
            tableModel.setRowCount(0);
            Connection conn = DB.getConnection();
            
            StringBuilder sql = new StringBuilder(
                "SELECT d.DoctorID, d.Name, d.Identifier, d.Specialty, d.Status, " +
                "d.Location, d.Contact, d.AssignedSince, u.Username " +
                "FROM doctor d LEFT JOIN user u ON d.UserID = u.UserID WHERE "
            );

            switch (searchType) {
                case "Name":
                    sql.append("d.Name LIKE ?");
                    break;
                case "Identifier":
                    sql.append("d.Identifier LIKE ?");
                    break;
                case "Specialty":
                    sql.append("d.Specialty LIKE ?");
                    break;
                case "Status":
                    sql.append("d.Status LIKE ?");
                    break;
                default:
                    sql.append("(d.Name LIKE ? OR d.Identifier LIKE ? OR d.Specialty LIKE ? OR d.Status LIKE ?)");
                    break;
            }

            // Add role-based filtering
            if ("doctor".equals(role)) {
                sql.append(" AND d.UserID = ?");
            }

            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            String searchParam = "%" + searchText + "%";

            if ("All".equals(searchType)) {
                pstmt.setString(1, searchParam);
                pstmt.setString(2, searchParam);
                pstmt.setString(3, searchParam);
                pstmt.setString(4, searchParam);
                if ("doctor".equals(role)) {
                    pstmt.setInt(5, userId);
                }
            } else {
                pstmt.setString(1, searchParam);
                if ("doctor".equals(role)) {
                    pstmt.setInt(2, userId);
                }
            }

            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String status = rs.getString("Status");
                String statusDisplay = getStatusWithIcon(status);
                
                Date assignedSince = rs.getDate("AssignedSince");
                String assignedSinceDisplay = "Not assigned";
                if (assignedSince != null) {
                    assignedSinceDisplay = new SimpleDateFormat("yyyy-MM-dd").format(assignedSince);
                }
                
                Object[] row = {
                    rs.getInt("DoctorID"),
                    rs.getString("Name"),
                    rs.getString("Identifier"),
                    rs.getString("Specialty"),
                    statusDisplay,
                    rs.getString("Location") != null ? rs.getString("Location") : "Not specified",
                    rs.getString("Contact") != null ? rs.getString("Contact") : "Not specified",
                    assignedSinceDisplay
                };
                tableModel.addRow(row);
            }
            
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No doctors found matching your search criteria.",
                    "Search Results", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException ex) {
            throw new Exception("Error searching doctors: " + ex.getMessage(), ex);
        }
    }

    private void showAddDoctorDialog() {
        JDialog dialog = createDoctorDialog("Add New Doctor", null);
        dialog.setVisible(true);
    }

    private void showEditDoctorDialog() throws Exception {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a doctor to edit.");
            return;
        }

        int doctorId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Doctor doctor = getDoctorById(doctorId);
        
        if (doctor != null) {
            JDialog dialog = createDoctorDialog("Edit Doctor", doctor);
            dialog.setVisible(true);
        }
    }

    private JDialog createDoctorDialog(String title, Doctor doctor) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(BACKGROUND_COLOR);

        // Form fields
        JTextField nameField = new JTextField();
        JTextField identifierField = new JTextField();
        JTextField specialtyField = new JTextField();
        JComboBox<String> statusComboBox = new JComboBox<>(new String[]{"active", "inactive", "suspended"});
        JTextField locationField = new JTextField();
        JTextField contactField = new JTextField();
        JComboBox<String> userComboBox = new JComboBox<>();
        
        // Load available users for assignment
        loadAvailableUsers(userComboBox);

        // Style form components
        Component[] fields = {nameField, identifierField, specialtyField, statusComboBox, locationField, contactField, userComboBox};
        for (Component field : fields) {
            if (field instanceof JTextField) {
                ((JTextField) field).setForeground(MIXED_RED_BLACK);
            } else if (field instanceof JComboBox) {
                ((JComboBox<?>) field).setForeground(MIXED_RED_BLACK);
                ((JComboBox<?>) field).setBackground(WHITE_COLOR);
            }
        }

        // Pre-fill data if editing
        if (doctor != null) {
            nameField.setText(doctor.getName());
            identifierField.setText(doctor.getIdentifier());
            specialtyField.setText(doctor.getSpecialty() != null ? doctor.getSpecialty() : "");
            statusComboBox.setSelectedItem(doctor.getStatus());
            locationField.setText(doctor.getLocation() != null ? doctor.getLocation() : "");
            contactField.setText(doctor.getContact() != null ? doctor.getContact() : "");
            
            // For editing, show current user and disable selection
            userComboBox.removeAllItems();
            userComboBox.addItem("Current User: " + doctor.getUserId());
            userComboBox.setEnabled(false);
        }

        // Create labels and add to form
        addFormRow(formPanel, "Name*:", nameField);
        addFormRow(formPanel, "Identifier*:", identifierField);
        addFormRow(formPanel, "Specialty:", specialtyField);
        addFormRow(formPanel, "Status:", statusComboBox);
        addFormRow(formPanel, "Location:", locationField);
        addFormRow(formPanel, "Contact:", contactField);
        if (doctor == null) {
            addFormRow(formPanel, "Assign to User*:", userComboBox);
        } else {
            addFormRow(formPanel, "Assigned User:", userComboBox);
        }

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);
        JButton saveButton = new JButton("💾 Save");
        JButton cancelButton = new JButton("❌ Cancel");

        styleButton(saveButton, ACCENT_COLOR);
        styleButton(cancelButton, WARNING_COLOR);

        saveButton.addActionListener(e -> {
            if (validateDoctorInput(nameField, identifierField, userComboBox, doctor == null)) {
                if (doctor == null) {
                    // Add new doctor
                    try {
                        addDoctorToDatabase(
                            nameField.getText().trim(),
                            identifierField.getText().trim(),
                            specialtyField.getText().trim(),
                            (String) statusComboBox.getSelectedItem(),
                            locationField.getText().trim(),
                            contactField.getText().trim(),
                            getUserIDFromComboBox(userComboBox)
                        );
                        dialog.dispose();
                    } catch (Exception ex) {
                        showError("Error adding doctor: " + ex.getMessage());
                    }
                } else {
                    // Update existing doctor
                    try {
                        updateDoctorInDatabase(
                            doctor.getDoctorId(),
                            nameField.getText().trim(),
                            identifierField.getText().trim(),
                            specialtyField.getText().trim(),
                            (String) statusComboBox.getSelectedItem(),
                            locationField.getText().trim(),
                            contactField.getText().trim()
                        );
                        dialog.dispose();
                    } catch (Exception ex) {
                        showError("Error updating doctor: " + ex.getMessage());
                    }
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        return dialog;
    }

    private void addFormRow(JPanel panel, String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(MIXED_RED_BLACK);
        panel.add(label);
        panel.add(field);
    }

    private void loadAvailableUsers(JComboBox<String> comboBox) {
        try {
            Connection conn = DB.getConnection();
            // Get all doctor users (including those already assigned)
            String sql = "SELECT u.UserID, u.Username, u.Role, " +
                        "CASE WHEN d.DoctorID IS NOT NULL THEN ' (Already a Doctor)' ELSE '' END as status " +
                        "FROM user u " +
                        "LEFT JOIN doctor d ON u.UserID = d.UserID " +
                        "WHERE u.Role = 'doctor' " +
                        "ORDER BY d.DoctorID, u.Username";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            comboBox.removeAllItems();
            comboBox.addItem("Select User...");
            
            while (rs.next()) {
                int userId = rs.getInt("UserID");
                String username = rs.getString("Username");
                String status = rs.getString("status");
                comboBox.addItem(userId + " - " + username + status);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
        } catch (Exception ex) {
            comboBox.addItem("Error loading users");
            comboBox.setEnabled(false);
            System.err.println("Error loading available users: " + ex.getMessage());
        }
    }

    private int getUserIDFromComboBox(JComboBox<String> comboBox) {
        String selected = (String) comboBox.getSelectedItem();
        if (selected == null || selected.equals("Select User...") || selected.contains("Error")) {
            return -1;
        }
        try {
            // Extract UserID from format: "2 - doctor1 (Already a Doctor)"
            String[] parts = selected.split(" - ");
            return Integer.parseInt(parts[0]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return -1;
        }
    }

    private boolean validateDoctorInput(JTextField nameField, JTextField identifierField, JComboBox<String> userComboBox, boolean isNewDoctor) {
        if (nameField.getText().trim().isEmpty()) {
            showWarning("Doctor name cannot be empty.");
            nameField.requestFocus();
            return false;
        }
        if (identifierField.getText().trim().isEmpty()) {
            showWarning("Identifier cannot be empty.");
            identifierField.requestFocus();
            return false;
        }
        if (isNewDoctor) {
            String selectedUser = (String) userComboBox.getSelectedItem();
            if (selectedUser == null || selectedUser.equals("Select User...")) {
                showWarning("Please select a user for this doctor.");
                userComboBox.requestFocus();
                return false;
            }
            if (selectedUser.contains("(Already a Doctor)")) {
                showWarning("Selected user is already assigned to another doctor. Please choose a different user.");
                userComboBox.requestFocus();
                return false;
            }
        }
        return true;
    }

    private void addDoctorToDatabase(String name, String identifier, String specialty, String status, String location, String contact, int userId) throws Exception {
        try {
            // Validate user selection
            if (userId <= 0) {
                throw new Exception("Please select a valid user for the doctor.");
            }
            
            // Check if user is already a doctor
            Connection checkConn = DB.getConnection();
            String checkSql = "SELECT COUNT(*) FROM doctor WHERE UserID = ?";
            PreparedStatement checkStmt = checkConn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int existingCount = rs.getInt(1);
            rs.close();
            checkStmt.close();
            checkConn.close();
            
            if (existingCount > 0) {
                throw new Exception("Selected user is already assigned to another doctor. Please choose a different user.");
            }
            
            // Insert new doctor
            Connection conn = DB.getConnection();
            String sql = "INSERT INTO doctor (UserID, Name, Identifier, Status, Location, Contact, Specialty, AssignedSince) VALUES (?, ?, ?, ?, ?, ?, ?, CURDATE())";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, name);
            pstmt.setString(3, identifier);
            pstmt.setString(4, status != null ? status : "active");
            pstmt.setString(5, location.isEmpty() ? null : location);
            pstmt.setString(6, contact.isEmpty() ? null : contact);
            pstmt.setString(7, specialty.isEmpty() ? null : specialty);
            
            pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            showSuccess("Doctor added successfully!");
            loadDoctorData();
            
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new Exception("Doctor identifier already exists.");
            } else if (ex.getErrorCode() == 1452) {
                throw new Exception("Invalid user selected. Please choose a valid doctor user.");
            } else {
                throw new Exception("Database error: " + ex.getMessage());
            }
        }
    }

    private void updateDoctorInDatabase(int doctorId, String name, String identifier, String specialty, String status, String location, String contact) throws Exception {
        try {
            Connection conn = DB.getConnection();
            String sql = "UPDATE doctor SET Name=?, Identifier=?, Specialty=?, Status=?, Location=?, Contact=? WHERE DoctorID=?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, identifier);
            pstmt.setString(3, specialty.isEmpty() ? null : specialty);
            pstmt.setString(4, status != null ? status : "active");
            pstmt.setString(5, location.isEmpty() ? null : location);
            pstmt.setString(6, contact.isEmpty() ? null : contact);
            pstmt.setInt(7, doctorId);
            
            int affectedRows = pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            if (affectedRows > 0) {
                showSuccess("Doctor updated successfully!");
                loadDoctorData();
            } else {
                throw new Exception("No doctor found with the specified ID.");
            }
            
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new Exception("Doctor identifier already exists.");
            } else {
                throw new Exception("Database error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelectedDoctor() throws Exception {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a doctor to delete.");
            return;
        }

        int doctorId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String doctorName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Are you sure you want to delete doctor?</b><br><br>" +
            "Doctor: " + doctorName + "<br>" +
            "Doctor ID: " + doctorId + "</html>",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            deleteDoctorFromDatabase(doctorId);
        }
    }

    private void deleteDoctorFromDatabase(int doctorId) throws Exception {
        try {
            Connection conn = DB.getConnection();
            
            // Check if doctor has appointments
            String checkSql = "SELECT COUNT(*) FROM appointment WHERE DoctorID = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, doctorId);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int appointmentCount = rs.getInt(1);
            rs.close();
            checkStmt.close();
            
            if (appointmentCount > 0) {
                throw new Exception("Cannot delete doctor. There are " + appointmentCount + " appointments associated with this doctor.");
            }
            
            String sql = "DELETE FROM doctor WHERE DoctorID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, doctorId);
            
            int affectedRows = pstmt.executeUpdate();
            pstmt.close();
            conn.close();
            
            if (affectedRows > 0) {
                showSuccess("Doctor deleted successfully!");
                loadDoctorData();
            } else {
                throw new Exception("No doctor found with the specified ID.");
            }
            
        } catch (SQLException ex) {
            throw new Exception("Database error: " + ex.getMessage());
        }
    }

    private void viewDoctorDetails() throws Exception {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a doctor to view details.");
            return;
        }

        int doctorId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Doctor doctor = getDoctorById(doctorId);
        
        if (doctor != null) {
            String details = String.format(
                "<html>" +
                "<h2>Doctor Details</h2>" +
                "<table border='0' cellpadding='5'>" +
                "<tr><td><b>Doctor ID:</b></td><td>%d</td></tr>" +
                "<tr><td><b>Name:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Identifier:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Specialty:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Status:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Location:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Contact:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Assigned Since:</b></td><td>%s</td></tr>" +
                "<tr><td><b>User ID:</b></td><td>%d</td></tr>" +
                "</table>" +
                "</html>",
                doctor.getDoctorId(),
                doctor.getName(),
                doctor.getIdentifier(),
                doctor.getSpecialty() != null ? doctor.getSpecialty() : "Not specified",
                getStatusWithIcon(doctor.getStatus()),
                doctor.getLocation() != null ? doctor.getLocation() : "Not specified",
                doctor.getContact() != null ? doctor.getContact() : "Not specified",
                new SimpleDateFormat("yyyy-MM-dd").format(doctor.getAssignedSince()),
                doctor.getUserId()
            );

            JOptionPane.showMessageDialog(this, details, "Doctor Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Doctor getDoctorById(int doctorId) throws Exception {
        try {
            Connection conn = DB.getConnection();
            String sql = "SELECT * FROM doctor WHERE DoctorID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, doctorId);
            
            ResultSet rs = pstmt.executeQuery();
            Doctor doctor = null;
            
            if (rs.next()) {
                doctor = new Doctor(
                    rs.getInt("DoctorID"),
                    rs.getInt("UserID"),
                    rs.getString("Name"),
                    rs.getString("Identifier"),
                    rs.getString("Status"),
                    rs.getString("Location"),
                    rs.getString("Contact"),
                    rs.getString("Specialty"),
                    rs.getDate("AssignedSince")
                );
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
            if (doctor == null) {
                throw new Exception("Doctor not found with ID: " + doctorId);
            }
            
            return doctor;
            
        } catch (SQLException ex) {
            throw new Exception("Error fetching doctor details: " + ex.getMessage());
        }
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

    // Doctor data class
    private static class Doctor {
        private int doctorId;
        private int userId;
        private String name;
        private String identifier;
        private String status;
        private String location;
        private String contact;
        private String specialty;
        private Date assignedSince;

        public Doctor(int doctorId, int userId, String name, String identifier, String status, String location, String contact, String specialty, Date assignedSince) {
            this.doctorId = doctorId;
            this.userId = userId;
            this.name = name;
            this.identifier = identifier;
            this.status = status;
            this.location = location;
            this.contact = contact;
            this.specialty = specialty;
            this.assignedSince = assignedSince;
        }

        // Getters
        public int getDoctorId() { return doctorId; }
        public int getUserId() { return userId; }
        public String getName() { return name; }
        public String getIdentifier() { return identifier; }
        public String getStatus() { return status; }
        public String getLocation() { return location; }
        public String getContact() { return contact; }
        public String getSpecialty() { return specialty; }
        public Date getAssignedSince() { return assignedSince; }
    }
}