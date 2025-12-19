package com.panel;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class LabResultPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtTestName, txtReferenceRange, txtPerformedDate;
    private JTextArea txtResult;
    private JCheckBox chkAbnormal;
    private JComboBox<String> cmbPatient, cmbAppointment, cmbMedicalRecord;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetails;
    private boolean isEditMode = false;
    private int currentEditLabResultId = -1;

    public LabResultPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing lab results
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying lab results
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
            BorderFactory.createTitledBorder("Lab Result Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(450, 600));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Patient selection (for admin/staff/doctor)
        if (!"patient".equals(role)) {
            gbc.gridx = 0; gbc.gridy = 0;
            JLabel lblPatient = new JLabel("Patient:");
            lblPatient.setForeground(Color.BLACK);
            formPanel.add(lblPatient, gbc);
            gbc.gridx = 1;
            cmbPatient = new JComboBox<>();
            cmbPatient.setForeground(Color.BLACK);
            cmbPatient.setBackground(Color.WHITE);
            cmbPatient.addActionListener(e -> loadMedicalRecords());
            loadPatients();
            formPanel.add(cmbPatient, gbc);
        }

        // Medical Record selection
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblMedicalRecord = new JLabel("Medical Record:");
        lblMedicalRecord.setForeground(Color.BLACK);
        formPanel.add(lblMedicalRecord, gbc);
        gbc.gridx = 1;
        cmbMedicalRecord = new JComboBox<>();
        cmbMedicalRecord.setForeground(Color.BLACK);
        cmbMedicalRecord.setBackground(Color.WHITE);
        loadMedicalRecords();
        formPanel.add(cmbMedicalRecord, gbc);

        // Test Name
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblTestName = new JLabel("Test Name *:");
        lblTestName.setForeground(Color.BLACK);
        formPanel.add(lblTestName, gbc);
        gbc.gridx = 1;
        txtTestName = new JTextField(20);
        txtTestName.setForeground(Color.BLACK);
        txtTestName.setBackground(Color.WHITE);
        formPanel.add(txtTestName, gbc);

        // Result
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblResult = new JLabel("Result:");
        lblResult.setForeground(Color.BLACK);
        formPanel.add(lblResult, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        txtResult = new JTextArea(3, 20);
        txtResult.setForeground(Color.BLACK);
        txtResult.setBackground(Color.WHITE);
        txtResult.setLineWrap(true);
        txtResult.setWrapStyleWord(true);
        JScrollPane resultScrollPane = new JScrollPane(txtResult);
        resultScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(resultScrollPane, gbc);

        // Reference Range
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblReference = new JLabel("Reference Range:");
        lblReference.setForeground(Color.BLACK);
        formPanel.add(lblReference, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        txtReferenceRange = new JTextField(20);
        txtReferenceRange.setForeground(Color.BLACK);
        txtReferenceRange.setBackground(Color.WHITE);
        txtReferenceRange.setToolTipText("e.g., 0-100 mg/dL, 3.5-5.0 mmol/L");
        formPanel.add(txtReferenceRange, gbc);

        // Abnormal Flag
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblAbnormal = new JLabel("Abnormal Result:");
        lblAbnormal.setForeground(Color.BLACK);
        formPanel.add(lblAbnormal, gbc);
        gbc.gridx = 1;
        chkAbnormal = new JCheckBox();
        chkAbnormal.setForeground(Color.BLACK);
        chkAbnormal.setBackground(Color.WHITE);
        formPanel.add(chkAbnormal, gbc);

        // Performed Date
        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lblPerformedDate = new JLabel("Performed Date:");
        lblPerformedDate.setForeground(Color.BLACK);
        formPanel.add(lblPerformedDate, gbc);
        gbc.gridx = 1;
        txtPerformedDate = new JTextField(20);
        txtPerformedDate.setForeground(Color.BLACK);
        txtPerformedDate.setBackground(Color.WHITE);
        txtPerformedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtPerformedDate.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtPerformedDate, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Laboratory Results"),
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
                loadSelectedLabResultData();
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

        btnAdd = new JButton("Add Lab Result");
        btnEdit = new JButton("Edit Lab Result");
        btnDelete = new JButton("Delete Lab Result");
        btnRefresh = new JButton("Refresh");
        btnViewDetails = new JButton("View Details");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewDetails, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addLabResult());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteLabResult());
        btnRefresh.addActionListener(e -> loadData());
        btnViewDetails.addActionListener(e -> viewResultDetails());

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
                // Can manage lab results for their patients
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewDetails.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own lab results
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
        columns.add("Lab Result ID");
        columns.add("Test Name");
        columns.add("Result");
        columns.add("Abnormal");
        columns.add("Performed Date");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
            columns.add("Reference Range");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT lr.*, p.FullName as PatientName, mr.Diagnosis " +
                "FROM labresult lr " +
                "JOIN medicalrecord mr ON lr.MedicalRecordID = mr.MedicalRecordID " +
                "JOIN patient p ON mr.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND mr.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND mr.AppointmentID IN (SELECT AppointmentID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            }
            
            query.append(" ORDER BY lr.PerformedDate DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("LabResultID"));
                row.add(rs.getString("TestName"));
                
                // Truncate result for table display
                String result = rs.getString("Result");
                String displayResult = result != null && result.length() > 50 ? 
                    result.substring(0, 47) + "..." : result;
                row.add(displayResult);
                
                // Abnormal flag with icon representation
                boolean abnormal = rs.getBoolean("AbnormalFlag");
                row.add(abnormal ? "⚠️ YES" : "✓ Normal");
                
                // Format date
                Date performedDate = rs.getDate("PerformedDate");
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(performedDate);
                row.add(formattedDate);
                
                if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
                    row.add(rs.getString("PatientName"));
                    row.add(rs.getString("ReferenceRange"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading lab results: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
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

    private void loadMedicalRecords() {
        if (cmbMedicalRecord == null) return;
        
        cmbMedicalRecord.removeAllItems();
        cmbMedicalRecord.addItem("-- Select Medical Record --");
        
        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT mr.MedicalRecordID, mr.Diagnosis, mr.CreatedAt, p.FullName " +
                "FROM medicalrecord mr " +
                "JOIN patient p ON mr.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND mr.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND mr.AppointmentID IN (SELECT AppointmentID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            } else if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
                // For admin/staff, filter by selected patient
                int patientId = getSelectedPatientId();
                query.append(" AND mr.PatientID = ?");
            }
            
            query.append(" ORDER BY mr.CreatedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            int paramIndex = 1;
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(paramIndex++, userId);
            } else if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
                int patientId = getSelectedPatientId();
                pstmt.setInt(paramIndex++, patientId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(rs.getTimestamp("CreatedAt"));
                cmbMedicalRecord.addItem(dateStr + " - " + rs.getString("Diagnosis") + 
                    " (" + rs.getString("FullName") + ") - ID: " + rs.getInt("MedicalRecordID"));
            }
        } catch (Exception ex) {
            showError("Error loading medical records: " + ex.getMessage());
        }
    }

    private void addLabResult() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO labresult (MedicalRecordID, TestName, Result, ReferenceRange, AbnormalFlag, PerformedDate) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedMedicalRecordId());
            pstmt.setString(2, txtTestName.getText().trim());
            pstmt.setString(3, txtResult.getText().trim());
            
            String referenceRange = txtReferenceRange.getText().trim();
            if (!referenceRange.isEmpty()) {
                pstmt.setString(4, referenceRange);
            } else {
                pstmt.setNull(4, java.sql.Types.VARCHAR);
            }
            
            pstmt.setBoolean(5, chkAbnormal.isSelected());
            pstmt.setString(6, txtPerformedDate.getText().trim());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "labresult", "Added lab result: " + txtTestName.getText());
                
                showSuccess("Lab result added successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding lab result: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a lab result to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditLabResultId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewDetails.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateLabResult();
            }
        }
    }

    private void updateLabResult() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE labresult SET TestName = ?, Result = ?, ReferenceRange = ?, AbnormalFlag = ?, PerformedDate = ? WHERE LabResultID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtTestName.getText().trim());
            pstmt.setString(2, txtResult.getText().trim());
            
            String referenceRange = txtReferenceRange.getText().trim();
            if (!referenceRange.isEmpty()) {
                pstmt.setString(3, referenceRange);
            } else {
                pstmt.setNull(3, java.sql.Types.VARCHAR);
            }
            
            pstmt.setBoolean(4, chkAbnormal.isSelected());
            pstmt.setString(5, txtPerformedDate.getText().trim());
            pstmt.setInt(6, currentEditLabResultId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "labresult", "Updated lab result ID: " + currentEditLabResultId);
                
                showSuccess("Lab result updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating lab result: " + ex.getMessage());
        }
    }

    private void deleteLabResult() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete lab results.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a lab result to delete.");
            return;
        }

        int labResultId = (int) model.getValueAt(selectedRow, 0);
        String testName = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete lab result:<br>" +
            "ID: <b>" + labResultId + "</b><br>" +
            "Test: <b>" + testName + "</b></html>",
            "Confirm Lab Result Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                String sql = "DELETE FROM labresult WHERE LabResultID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, labResultId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "labresult", "Deleted lab result ID: " + labResultId);
                    
                    showSuccess("Lab result deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting lab result: " + ex.getMessage());
            }
        }
    }

    private void viewResultDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a lab result to view details.");
            return;
        }

        int labResultId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT lr.*, p.FullName as PatientName, mr.Diagnosis, mr.CreatedAt as RecordDate " +
                        "FROM labresult lr " +
                        "JOIN medicalrecord mr ON lr.MedicalRecordID = mr.MedicalRecordID " +
                        "JOIN patient p ON mr.PatientID = p.PatientID " +
                        "WHERE lr.LabResultID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, labResultId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String details = "<html><b>Lab Result Details</b><br><br>" +
                    "<b>Lab Result ID:</b> " + rs.getInt("LabResultID") + "<br>" +
                    "<b>Patient:</b> " + rs.getString("PatientName") + "<br>" +
                    "<b>Medical Record Date:</b> " + new SimpleDateFormat("yyyy-MM-dd").format(rs.getTimestamp("RecordDate")) + "<br>" +
                    "<b>Diagnosis:</b> " + rs.getString("Diagnosis") + "<br>" +
                    "<b>Test Name:</b> " + rs.getString("TestName") + "<br>" +
                    "<b>Result:</b> " + (rs.getString("Result") != null ? rs.getString("Result") : "N/A") + "<br>" +
                    "<b>Reference Range:</b> " + (rs.getString("ReferenceRange") != null ? rs.getString("ReferenceRange") : "N/A") + "<br>" +
                    "<b>Abnormal:</b> " + (rs.getBoolean("AbnormalFlag") ? "⚠️ YES" : "✓ Normal") + "<br>" +
                    "<b>Performed Date:</b> " + new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("PerformedDate")) + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, details, "Lab Result Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error loading result details: " + ex.getMessage());
        }
    }

    private void loadSelectedLabResultData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int labResultId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM labresult WHERE LabResultID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, labResultId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtTestName.setText(rs.getString("TestName"));
                txtResult.setText(rs.getString("Result"));
                txtReferenceRange.setText(rs.getString("ReferenceRange") != null ? rs.getString("ReferenceRange") : "");
                chkAbnormal.setSelected(rs.getBoolean("AbnormalFlag"));
                txtPerformedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("PerformedDate")));
            }
        } catch (Exception ex) {
            showError("Error loading lab result data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        if (txtTestName.getText().trim().isEmpty()) {
            showWarning("Test Name is required.");
            txtTestName.requestFocus();
            return false;
        }

        // Validate date format
        if (!txtPerformedDate.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Performed Date in YYYY-MM-DD format.");
            txtPerformedDate.requestFocus();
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

    private int getSelectedMedicalRecordId() {
        if (cmbMedicalRecord != null && cmbMedicalRecord.getSelectedIndex() > 0) {
            String selected = (String) cmbMedicalRecord.getSelectedItem();
            String[] parts = selected.split("ID: ");
            if (parts.length > 1) {
                return Integer.parseInt(parts[1]);
            }
        }
        return -1;
    }

    private void clearForm() {
        txtTestName.setText("");
        txtResult.setText("");
        txtReferenceRange.setText("");
        chkAbnormal.setSelected(false);
        txtPerformedDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditLabResultId = -1;
        btnEdit.setText("Edit Lab Result");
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
            pstmt.setInt(4, currentEditLabResultId);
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