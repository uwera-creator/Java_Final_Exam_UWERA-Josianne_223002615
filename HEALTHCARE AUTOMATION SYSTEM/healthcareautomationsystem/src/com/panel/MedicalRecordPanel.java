package com.panel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class MedicalRecordPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtDiagnosis;
    private JTextArea txtSymptoms, txtTreatmentNotes;
    private JComboBox<String> cmbPatient, cmbAppointment;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetails;
    private boolean isEditMode = false;
    private int currentEditRecordId = -1;

    public MedicalRecordPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing medical records
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying medical records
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
            BorderFactory.createTitledBorder("Medical Record Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 600));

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
            cmbPatient.addActionListener(e -> loadAppointments());
            loadPatients();
            formPanel.add(cmbPatient, gbc);
        }

        // Appointment selection
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblAppointment = new JLabel("Appointment:");
        lblAppointment.setForeground(Color.BLACK);
        formPanel.add(lblAppointment, gbc);
        gbc.gridx = 1;
        cmbAppointment = new JComboBox<>();
        cmbAppointment.setForeground(Color.BLACK);
        cmbAppointment.setBackground(Color.WHITE);
        loadAppointments();
        formPanel.add(cmbAppointment, gbc);

        // Diagnosis
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblDiagnosis = new JLabel("Diagnosis *:");
        lblDiagnosis.setForeground(Color.BLACK);
        formPanel.add(lblDiagnosis, gbc);
        gbc.gridx = 1;
        txtDiagnosis = new JTextField(20);
        txtDiagnosis.setForeground(Color.BLACK);
        txtDiagnosis.setBackground(Color.WHITE);
        formPanel.add(txtDiagnosis, gbc);

        // Symptoms
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblSymptoms = new JLabel("Symptoms:");
        lblSymptoms.setForeground(Color.BLACK);
        formPanel.add(lblSymptoms, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        txtSymptoms = new JTextArea(3, 20);
        txtSymptoms.setForeground(Color.BLACK);
        txtSymptoms.setBackground(Color.WHITE);
        txtSymptoms.setLineWrap(true);
        txtSymptoms.setWrapStyleWord(true);
        JScrollPane symptomsScrollPane = new JScrollPane(txtSymptoms);
        symptomsScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(symptomsScrollPane, gbc);

        // Treatment Notes
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblTreatment = new JLabel("Treatment Notes:");
        lblTreatment.setForeground(Color.BLACK);
        formPanel.add(lblTreatment, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        txtTreatmentNotes = new JTextArea(3, 20);
        txtTreatmentNotes.setForeground(Color.BLACK);
        txtTreatmentNotes.setBackground(Color.WHITE);
        txtTreatmentNotes.setLineWrap(true);
        txtTreatmentNotes.setWrapStyleWord(true);
        JScrollPane treatmentScrollPane = new JScrollPane(txtTreatmentNotes);
        treatmentScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(treatmentScrollPane, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Medical Records"),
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
                loadSelectedRecordData();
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

        btnAdd = new JButton("Add Record");
        btnEdit = new JButton("Edit Record");
        btnDelete = new JButton("Delete Record");
        btnRefresh = new JButton("Refresh");
        btnViewDetails = new JButton("View Details");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewDetails, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addMedicalRecord());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteMedicalRecord());
        btnRefresh.addActionListener(e -> loadData());
        btnViewDetails.addActionListener(e -> viewRecordDetails());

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
                // Can manage medical records for their patients
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewDetails.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own records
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
        columns.add("Record ID");
        columns.add("Diagnosis");
        columns.add("Symptoms");
        columns.add("Created Date");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT mr.*, p.FullName as PatientName " +
                "FROM medicalrecord mr " +
                "JOIN patient p ON mr.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND mr.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND mr.AppointmentID IN (SELECT AppointmentID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            }
            
            query.append(" ORDER BY mr.CreatedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("MedicalRecordID"));
                row.add(rs.getString("Diagnosis"));
                
                // Truncate symptoms for table display
                String symptoms = rs.getString("Symptoms");
                String displaySymptoms = symptoms != null && symptoms.length() > 50 ? 
                    symptoms.substring(0, 47) + "..." : symptoms;
                row.add(displaySymptoms);
                
                // Format date
                Timestamp createdAt = rs.getTimestamp("CreatedAt");
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(createdAt);
                row.add(formattedDate);
                
                if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
                    row.add(rs.getString("PatientName"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading medical records: " + ex.getMessage());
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

    private void loadAppointments() {
        if (cmbAppointment == null) return;
        
        cmbAppointment.removeAllItems();
        cmbAppointment.addItem("-- Select Appointment --");
        
        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT a.AppointmentID, a.Date, p.FullName " +
                "FROM appointment a " +
                "JOIN patient p ON a.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND a.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND a.DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?)");
            } else if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
                // For admin/staff, filter by selected patient
                int patientId = getSelectedPatientId();
                query.append(" AND a.PatientID = ?");
            }
            
            query.append(" AND a.Status = 'completed' ORDER BY a.Date DESC");
            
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
                String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("Date"));
                cmbAppointment.addItem(dateStr + " - " + rs.getString("FullName") + " (ID: " + rs.getInt("AppointmentID") + ")");
            }
        } catch (Exception ex) {
            showError("Error loading appointments: " + ex.getMessage());
        }
    }

    private void addMedicalRecord() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO medicalrecord (PatientID, AppointmentID, Diagnosis, Symptoms, TreatmentNotes, CreatedAt) " +
                        "VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedPatientId());
            
            int appointmentId = getSelectedAppointmentId();
            if (appointmentId > 0) {
                pstmt.setInt(2, appointmentId);
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }
            
            pstmt.setString(3, txtDiagnosis.getText().trim());
            pstmt.setString(4, txtSymptoms.getText().trim());
            pstmt.setString(5, txtTreatmentNotes.getText().trim());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "medicalrecord", "Added medical record for diagnosis: " + txtDiagnosis.getText());
                
                showSuccess("Medical record added successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding medical record: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a medical record to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditRecordId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewDetails.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateMedicalRecord();
            }
        }
    }

    private void updateMedicalRecord() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE medicalrecord SET Diagnosis = ?, Symptoms = ?, TreatmentNotes = ? WHERE MedicalRecordID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtDiagnosis.getText().trim());
            pstmt.setString(2, txtSymptoms.getText().trim());
            pstmt.setString(3, txtTreatmentNotes.getText().trim());
            pstmt.setInt(4, currentEditRecordId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "medicalrecord", "Updated medical record ID: " + currentEditRecordId);
                
                showSuccess("Medical record updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating medical record: " + ex.getMessage());
        }
    }

    private void deleteMedicalRecord() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete medical records.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a medical record to delete.");
            return;
        }

        int recordId = (int) model.getValueAt(selectedRow, 0);
        String diagnosis = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete medical record:<br>" +
            "ID: <b>" + recordId + "</b><br>" +
            "Diagnosis: <b>" + diagnosis + "</b></html>",
            "Confirm Medical Record Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                String sql = "DELETE FROM medicalrecord WHERE MedicalRecordID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, recordId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "medicalrecord", "Deleted medical record ID: " + recordId);
                    
                    showSuccess("Medical record deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting medical record: " + ex.getMessage());
            }
        }
    }

    private void viewRecordDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a medical record to view details.");
            return;
        }

        int recordId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT mr.*, p.FullName as PatientName, a.Date as AppointmentDate " +
                        "FROM medicalrecord mr " +
                        "JOIN patient p ON mr.PatientID = p.PatientID " +
                        "LEFT JOIN appointment a ON mr.AppointmentID = a.AppointmentID " +
                        "WHERE mr.MedicalRecordID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, recordId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String appointmentDate = rs.getTimestamp("AppointmentDate") != null ?
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("AppointmentDate")) : "N/A";
                
                String details = "<html><b>Medical Record Details</b><br><br>" +
                    "<b>Record ID:</b> " + rs.getInt("MedicalRecordID") + "<br>" +
                    "<b>Patient:</b> " + rs.getString("PatientName") + "<br>" +
                    "<b>Appointment Date:</b> " + appointmentDate + "<br>" +
                    "<b>Diagnosis:</b> " + rs.getString("Diagnosis") + "<br>" +
                    "<b>Symptoms:</b> " + (rs.getString("Symptoms") != null ? rs.getString("Symptoms") : "N/A") + "<br>" +
                    "<b>Treatment Notes:</b> " + (rs.getString("TreatmentNotes") != null ? rs.getString("TreatmentNotes") : "N/A") + "<br>" +
                    "<b>Created:</b> " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("CreatedAt")) + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, details, "Medical Record Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error loading record details: " + ex.getMessage());
        }
    }

    private void loadSelectedRecordData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int recordId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM medicalrecord WHERE MedicalRecordID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, recordId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtDiagnosis.setText(rs.getString("Diagnosis"));
                txtSymptoms.setText(rs.getString("Symptoms"));
                txtTreatmentNotes.setText(rs.getString("TreatmentNotes"));
            }
        } catch (Exception ex) {
            showError("Error loading record data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        if (txtDiagnosis.getText().trim().isEmpty()) {
            showWarning("Diagnosis is required.");
            txtDiagnosis.requestFocus();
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

    private int getSelectedAppointmentId() {
        if (cmbAppointment != null && cmbAppointment.getSelectedIndex() > 0) {
            String selected = (String) cmbAppointment.getSelectedItem();
            String[] parts = selected.split("ID: ");
            if (parts.length > 1) {
                return Integer.parseInt(parts[1].replace(")", ""));
            }
        }
        return -1;
    }

    private void clearForm() {
        txtDiagnosis.setText("");
        txtSymptoms.setText("");
        txtTreatmentNotes.setText("");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditRecordId = -1;
        btnEdit.setText("Edit Record");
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
            pstmt.setInt(4, currentEditRecordId);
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