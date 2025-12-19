package com.panel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class AllergyPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtAllergen, txtNotedDate;
    private JTextArea txtReaction;
    private JComboBox<String> cmbPatient, cmbSeverity;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetails;
    private boolean isEditMode = false;
    private int currentEditAllergyId = -1;

    public AllergyPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing allergies
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying allergies
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Allergy Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Patient selection (for admin/staff/doctor)
        if (!"patient".equals(role)) {
            gbc.gridx = 0; gbc.gridy = 0;
            JLabel lblPatient = new JLabel("Patient *:");
            lblPatient.setForeground(Color.BLACK);
            formPanel.add(lblPatient, gbc);
            gbc.gridx = 1;
            cmbPatient = new JComboBox<>();
            cmbPatient.setForeground(Color.BLACK);
            cmbPatient.setBackground(Color.WHITE);
            loadPatients();
            formPanel.add(cmbPatient, gbc);
        }

        // Allergen
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblAllergen = new JLabel("Allergen *:");
        lblAllergen.setForeground(Color.BLACK);
        formPanel.add(lblAllergen, gbc);
        gbc.gridx = 1;
        txtAllergen = new JTextField(20);
        txtAllergen.setForeground(Color.BLACK);
        txtAllergen.setBackground(Color.WHITE);
        txtAllergen.setToolTipText("e.g., Peanuts, Penicillin, Dust Mites, etc.");
        formPanel.add(txtAllergen, gbc);

        // Reaction
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblReaction = new JLabel("Reaction:");
        lblReaction.setForeground(Color.BLACK);
        formPanel.add(lblReaction, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        txtReaction = new JTextArea(3, 20);
        txtReaction.setForeground(Color.BLACK);
        txtReaction.setBackground(Color.WHITE);
        txtReaction.setLineWrap(true);
        txtReaction.setWrapStyleWord(true);
        JScrollPane reactionScrollPane = new JScrollPane(txtReaction);
        reactionScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(reactionScrollPane, gbc);

        // Severity
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblSeverity = new JLabel("Severity:");
        lblSeverity.setForeground(Color.BLACK);
        formPanel.add(lblSeverity, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        cmbSeverity = new JComboBox<>(new String[]{"mild", "moderate", "severe"});
        cmbSeverity.setForeground(Color.BLACK);
        cmbSeverity.setBackground(Color.WHITE);
        cmbSeverity.setSelectedItem("moderate");
        formPanel.add(cmbSeverity, gbc);

        // Noted Date
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblNotedDate = new JLabel("Noted Date:");
        lblNotedDate.setForeground(Color.BLACK);
        formPanel.add(lblNotedDate, gbc);
        gbc.gridx = 1;
        txtNotedDate = new JTextField(20);
        txtNotedDate.setForeground(Color.BLACK);
        txtNotedDate.setBackground(Color.WHITE);
        txtNotedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtNotedDate.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtNotedDate, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Allergy Records"),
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
                loadSelectedAllergyData();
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

        btnAdd = new JButton("Add Allergy");
        btnEdit = new JButton("Edit Allergy");
        btnDelete = new JButton("Delete Allergy");
        btnRefresh = new JButton("Refresh");
        btnViewDetails = new JButton("View Details");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewDetails, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addAllergy());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteAllergy());
        btnRefresh.addActionListener(e -> loadData());
        btnViewDetails.addActionListener(e -> viewAllergyDetails());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnViewDetails);

        return buttonPanel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private void applyRoleBasedAccess() {
        switch (role) {
            case "admin":
                // Full access
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewDetails.setEnabled(true);
                break;
                
            case "staff":
                // Can add and edit, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(true);
                break;
                
            case "doctor":
                // Can manage allergies for their patients
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewDetails.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own allergies
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(true);
                break;
                
            default:
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Allergy ID");
        columns.add("Allergen");
        columns.add("Reaction");
        columns.add("Severity");
        columns.add("Noted Date");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT a.*, p.FullName as PatientName " +
                "FROM allergy a " +
                "JOIN patient p ON a.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND a.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND a.PatientID IN (SELECT DISTINCT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            }
            
            query.append(" ORDER BY a.NotedDate DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AllergyID"));
                row.add(rs.getString("Allergen"));
                
                // Truncate reaction for table display
                String reaction = rs.getString("Reaction");
                String displayReaction = reaction != null && reaction.length() > 50 ? 
                    reaction.substring(0, 47) + "..." : reaction;
                row.add(displayReaction);
                
                // Severity with color coding
                String severity = rs.getString("Severity");
                String severityDisplay = getSeverityDisplay(severity);
                row.add(severityDisplay);
                
                // Format date
                Date notedDate = rs.getDate("NotedDate");
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(notedDate);
                row.add(formattedDate);
                
                if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
                    row.add(rs.getString("PatientName"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading allergies: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
    }

    private String getSeverityDisplay(String severity) {
        switch (severity.toLowerCase()) {
            case "mild":
                return "🟢 Mild";
            case "moderate":
                return "🟡 Moderate";
            case "severe":
                return "🔴 Severe";
            default:
                return severity;
        }
    }

    private void loadPatients() {
        if (cmbPatient == null) return;
        
        cmbPatient.removeAllItems();
        cmbPatient.addItem("-- Select Patient --");
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT PatientID, FullName FROM patient ORDER BY FullName";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                cmbPatient.addItem(rs.getString("FullName") + " (ID: " + rs.getInt("PatientID") + ")");
            }
        } catch (Exception ex) {
            showError("Error loading patients: " + ex.getMessage());
        }
    }

    private void addAllergy() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO allergy (PatientID, Allergen, Reaction, Severity, NotedDate) " +
                        "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedPatientId());
            pstmt.setString(2, txtAllergen.getText().trim());
            
            String reaction = txtReaction.getText().trim();
            if (!reaction.isEmpty()) {
                pstmt.setString(3, reaction);
            } else {
                pstmt.setNull(3, java.sql.Types.VARCHAR);
            }
            
            pstmt.setString(4, (String) cmbSeverity.getSelectedItem());
            pstmt.setString(5, txtNotedDate.getText().trim());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "allergy", "Added allergy: " + txtAllergen.getText());
                
                showSuccess("Allergy recorded successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding allergy: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select an allergy to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditAllergyId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewDetails.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateAllergy();
            }
        }
    }

    private void updateAllergy() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE allergy SET Allergen = ?, Reaction = ?, Severity = ?, NotedDate = ? WHERE AllergyID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtAllergen.getText().trim());
            
            String reaction = txtReaction.getText().trim();
            if (!reaction.isEmpty()) {
                pstmt.setString(2, reaction);
            } else {
                pstmt.setNull(2, java.sql.Types.VARCHAR);
            }
            
            pstmt.setString(3, (String) cmbSeverity.getSelectedItem());
            pstmt.setString(4, txtNotedDate.getText().trim());
            pstmt.setInt(5, currentEditAllergyId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "allergy", "Updated allergy ID: " + currentEditAllergyId);
                
                showSuccess("Allergy updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating allergy: " + ex.getMessage());
        }
    }

    private void deleteAllergy() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete allergies.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an allergy to delete.");
            return;
        }

        int allergyId = (int) model.getValueAt(selectedRow, 0);
        String allergen = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete allergy:<br>" +
            "ID: <b>" + allergyId + "</b><br>" +
            "Allergen: <b>" + allergen + "</b></html>",
            "Confirm Allergy Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                String sql = "DELETE FROM allergy WHERE AllergyID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, allergyId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "allergy", "Deleted allergy ID: " + allergyId);
                    
                    showSuccess("Allergy deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting allergy: " + ex.getMessage());
            }
        }
    }

    private void viewAllergyDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an allergy to view details.");
            return;
        }

        int allergyId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT a.*, p.FullName as PatientName " +
                        "FROM allergy a " +
                        "JOIN patient p ON a.PatientID = p.PatientID " +
                        "WHERE a.AllergyID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, allergyId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String severity = getSeverityDisplay(rs.getString("Severity"));
                
                String details = "<html><b>Allergy Details</b><br><br>" +
                    "<b>Allergy ID:</b> " + rs.getInt("AllergyID") + "<br>" +
                    "<b>Patient:</b> " + rs.getString("PatientName") + "<br>" +
                    "<b>Allergen:</b> " + rs.getString("Allergen") + "<br>" +
                    "<b>Reaction:</b> " + (rs.getString("Reaction") != null ? rs.getString("Reaction") : "N/A") + "<br>" +
                    "<b>Severity:</b> " + severity + "<br>" +
                    "<b>Noted Date:</b> " + new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("NotedDate")) + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, details, "Allergy Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error loading allergy details: " + ex.getMessage());
        }
    }

    private void loadSelectedAllergyData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int allergyId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM allergy WHERE AllergyID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, allergyId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtAllergen.setText(rs.getString("Allergen"));
                txtReaction.setText(rs.getString("Reaction") != null ? rs.getString("Reaction") : "");
                cmbSeverity.setSelectedItem(rs.getString("Severity"));
                txtNotedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("NotedDate")));
            }
        } catch (Exception ex) {
            showError("Error loading allergy data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        if (txtAllergen.getText().trim().isEmpty()) {
            showWarning("Allergen is required.");
            txtAllergen.requestFocus();
            return false;
        }

        // Validate date format
        if (!txtNotedDate.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Noted Date in YYYY-MM-DD format.");
            txtNotedDate.requestFocus();
            return false;
        }

        // Validate patient selection (for non-patient roles)
        if (!"patient".equals(role) && (cmbPatient == null || cmbPatient.getSelectedIndex() == 0)) {
            showWarning("Please select a patient.");
            return false;
        }

        return true;
    }

    private int getSelectedPatientId() {
        if ("patient".equals(role)) {
            // Get patient ID from current user
            try (Connection conn = DB.getConnection()) {
                String sql = "SELECT PatientID FROM patient WHERE UserID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("PatientID");
                }
            } catch (Exception ex) {
                showError("Error getting patient ID: " + ex.getMessage());
            }
            return -1;
        } else if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
            // Extract patient ID from combo box
            String selected = (String) cmbPatient.getSelectedItem();
            return Integer.parseInt(selected.split("ID: ")[1].replace(")", ""));
        }
        return -1;
    }

    private void clearForm() {
        txtAllergen.setText("");
        txtReaction.setText("");
        cmbSeverity.setSelectedItem("moderate");
        txtNotedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditAllergyId = -1;
        btnEdit.setText("Edit Allergy");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled(true);
        btnDelete.setEnabled("admin".equals(role) || "doctor".equals(role));
        btnViewDetails.setEnabled(true);
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditAllergyId);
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