package com.panel;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class PrescriptionPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtDosage, txtRefills;
    private JTextArea txtInstructions;
    private JComboBox<String> cmbPatient, cmbAppointment, cmbMedication;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetails;
    private boolean isEditMode = false;
    private int currentEditPrescriptionId = -1;

    public PrescriptionPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing prescriptions
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying prescriptions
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
            BorderFactory.createTitledBorder("Prescription Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(450, 500));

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

        // Medication selection
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblMedication = new JLabel("Medication *:");
        lblMedication.setForeground(Color.BLACK);
        formPanel.add(lblMedication, gbc);
        gbc.gridx = 1;
        cmbMedication = new JComboBox<>();
        cmbMedication.setForeground(Color.BLACK);
        cmbMedication.setBackground(Color.WHITE);
        loadMedications();
        formPanel.add(cmbMedication, gbc);

        // Dosage
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblDosage = new JLabel("Dosage *:");
        lblDosage.setForeground(Color.BLACK);
        formPanel.add(lblDosage, gbc);
        gbc.gridx = 1;
        txtDosage = new JTextField(20);
        txtDosage.setForeground(Color.BLACK);
        txtDosage.setBackground(Color.WHITE);
        txtDosage.setToolTipText("e.g., 500mg, 1 tablet, 10ml, etc.");
        formPanel.add(txtDosage, gbc);

        // Instructions
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblInstructions = new JLabel("Instructions:");
        lblInstructions.setForeground(Color.BLACK);
        formPanel.add(lblInstructions, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        txtInstructions = new JTextArea(3, 20);
        txtInstructions.setForeground(Color.BLACK);
        txtInstructions.setBackground(Color.WHITE);
        txtInstructions.setLineWrap(true);
        txtInstructions.setWrapStyleWord(true);
        JScrollPane instructionsScrollPane = new JScrollPane(txtInstructions);
        instructionsScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(instructionsScrollPane, gbc);

        // Refills
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblRefills = new JLabel("Refills:");
        lblRefills.setForeground(Color.BLACK);
        formPanel.add(lblRefills, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        txtRefills = new JTextField(20);
        txtRefills.setForeground(Color.BLACK);
        txtRefills.setBackground(Color.WHITE);
        txtRefills.setText("0");
        txtRefills.setToolTipText("Number of refills allowed (0 for no refills)");
        formPanel.add(txtRefills, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Prescription Records"),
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
                loadSelectedPrescriptionData();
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

        btnAdd = new JButton("Add Prescription");
        btnEdit = new JButton("Edit Prescription");
        btnDelete = new JButton("Delete Prescription");
        btnRefresh = new JButton("Refresh");
        btnViewDetails = new JButton("View Details");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewDetails, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addPrescription());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deletePrescription());
        btnRefresh.addActionListener(e -> loadData());
        btnViewDetails.addActionListener(e -> viewPrescriptionDetails());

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
                // Can manage prescriptions for their patients
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewDetails.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own prescriptions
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
        columns.add("Prescription ID");
        columns.add("Medication");
        columns.add("Dosage");
        columns.add("Instructions");
        columns.add("Refills");
        columns.add("Created Date");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT p.*, m.Name as MedicationName, m.Strength, m.Form, " +
                "pt.FullName as PatientName, a.Date as AppointmentDate " +
                "FROM prescription p " +
                "JOIN medication m ON p.MedicationID = m.MedicationID " +
                "JOIN appointment a ON p.AppointmentID = a.AppointmentID " +
                "JOIN patient pt ON a.PatientID = pt.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND a.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND a.DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?)");
            }
            
            query.append(" ORDER BY p.CreatedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PrescriptionID"));
                
                // Medication info
                String medicationInfo = rs.getString("MedicationName") + " (" + 
                    rs.getString("Strength") + " - " + rs.getString("Form") + ")";
                row.add(medicationInfo);
                
                row.add(rs.getString("Dosage"));
                
                // Truncate instructions for table display
                String instructions = rs.getString("Instructions");
                String displayInstructions = instructions != null && instructions.length() > 50 ? 
                    instructions.substring(0, 47) + "..." : instructions;
                row.add(displayInstructions);
                
                row.add(rs.getInt("Refills"));
                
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
            showError("Error loading prescriptions: " + ex.getMessage());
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

    private void loadMedications() {
        if (cmbMedication == null) return;
        
        cmbMedication.removeAllItems();
        cmbMedication.addItem("-- Select Medication --");
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT MedicationID, Name, Strength, Form FROM medication ORDER BY Name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String medicationInfo = rs.getString("Name") + " (" + 
                    rs.getString("Strength") + " - " + rs.getString("Form") + ")";
                cmbMedication.addItem(medicationInfo + " (ID: " + rs.getInt("MedicationID") + ")");
            }
        } catch (Exception ex) {
            showError("Error loading medications: " + ex.getMessage());
        }
    }

    private void addPrescription() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO prescription (MedicationID, AppointmentID, Dosage, Instructions, Refills, CreatedAt) " +
                        "VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedMedicationId());
            pstmt.setInt(2, getSelectedAppointmentId());
            pstmt.setString(3, txtDosage.getText().trim());
            
            String instructions = txtInstructions.getText().trim();
            if (!instructions.isEmpty()) {
                pstmt.setString(4, instructions);
            } else {
                pstmt.setNull(4, java.sql.Types.VARCHAR);
            }
            
            pstmt.setInt(5, Integer.parseInt(txtRefills.getText().trim()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "prescription", "Added prescription");
                
                showSuccess("Prescription added successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding prescription: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a prescription to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditPrescriptionId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewDetails.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updatePrescription();
            }
        }
    }

    private void updatePrescription() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE prescription SET Dosage = ?, Instructions = ?, Refills = ? WHERE PrescriptionID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtDosage.getText().trim());
            
            String instructions = txtInstructions.getText().trim();
            if (!instructions.isEmpty()) {
                pstmt.setString(2, instructions);
            } else {
                pstmt.setNull(2, java.sql.Types.VARCHAR);
            }
            
            pstmt.setInt(3, Integer.parseInt(txtRefills.getText().trim()));
            pstmt.setInt(4, currentEditPrescriptionId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "prescription", "Updated prescription ID: " + currentEditPrescriptionId);
                
                showSuccess("Prescription updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating prescription: " + ex.getMessage());
        }
    }

    private void deletePrescription() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete prescriptions.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a prescription to delete.");
            return;
        }

        int prescriptionId = (int) model.getValueAt(selectedRow, 0);
        String medication = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete prescription:<br>" +
            "ID: <b>" + prescriptionId + "</b><br>" +
            "Medication: <b>" + medication + "</b></html>",
            "Confirm Prescription Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                // First delete from prescriptionmedicalrecord junction table
                String deleteJunctionSql = "DELETE FROM prescriptionmedicalrecord WHERE PrescriptionID = ?";
                PreparedStatement deleteJunctionStmt = conn.prepareStatement(deleteJunctionSql);
                deleteJunctionStmt.setInt(1, prescriptionId);
                deleteJunctionStmt.executeUpdate();
                
                // Then delete prescription
                String deletePrescriptionSql = "DELETE FROM prescription WHERE PrescriptionID = ?";
                PreparedStatement deletePrescriptionStmt = conn.prepareStatement(deletePrescriptionSql);
                deletePrescriptionStmt.setInt(1, prescriptionId);
                
                int affectedRows = deletePrescriptionStmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "prescription", "Deleted prescription ID: " + prescriptionId);
                    
                    showSuccess("Prescription deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting prescription: " + ex.getMessage());
            }
        }
    }

    private void viewPrescriptionDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a prescription to view details.");
            return;
        }

        int prescriptionId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT p.*, m.Name as MedicationName, m.Strength, m.Form, m.GenericName, " +
                        "pt.FullName as PatientName, a.Date as AppointmentDate, d.Name as DoctorName " +
                        "FROM prescription p " +
                        "JOIN medication m ON p.MedicationID = m.MedicationID " +
                        "JOIN appointment a ON p.AppointmentID = a.AppointmentID " +
                        "JOIN patient pt ON a.PatientID = pt.PatientID " +
                        "JOIN doctor d ON a.DoctorID = d.DoctorID " +
                        "WHERE p.PrescriptionID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, prescriptionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String details = "<html><b>Prescription Details</b><br><br>" +
                    "<b>Prescription ID:</b> " + rs.getInt("PrescriptionID") + "<br>" +
                    "<b>Patient:</b> " + rs.getString("PatientName") + "<br>" +
                    "<b>Doctor:</b> " + rs.getString("DoctorName") + "<br>" +
                    "<b>Appointment Date:</b> " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("AppointmentDate")) + "<br>" +
                    "<b>Medication:</b> " + rs.getString("MedicationName") + "<br>" +
                    "<b>Generic Name:</b> " + (rs.getString("GenericName") != null ? rs.getString("GenericName") : "N/A") + "<br>" +
                    "<b>Strength:</b> " + rs.getString("Strength") + "<br>" +
                    "<b>Form:</b> " + rs.getString("Form") + "<br>" +
                    "<b>Dosage:</b> " + rs.getString("Dosage") + "<br>" +
                    "<b>Instructions:</b> " + (rs.getString("Instructions") != null ? rs.getString("Instructions") : "N/A") + "<br>" +
                    "<b>Refills:</b> " + rs.getInt("Refills") + "<br>" +
                    "<b>Prescribed On:</b> " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("CreatedAt")) + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, details, "Prescription Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error loading prescription details: " + ex.getMessage());
        }
    }

    private void loadSelectedPrescriptionData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int prescriptionId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM prescription WHERE PrescriptionID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, prescriptionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtDosage.setText(rs.getString("Dosage"));
                txtInstructions.setText(rs.getString("Instructions") != null ? rs.getString("Instructions") : "");
                txtRefills.setText(String.valueOf(rs.getInt("Refills")));
            }
        } catch (Exception ex) {
            showError("Error loading prescription data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        if (txtDosage.getText().trim().isEmpty()) {
            showWarning("Dosage is required.");
            txtDosage.requestFocus();
            return false;
        }

        // Validate refills
        if (!txtRefills.getText().trim().isEmpty()) {
            try {
                int refills = Integer.parseInt(txtRefills.getText().trim());
                if (refills < 0) {
                    showWarning("Refills cannot be negative.");
                    txtRefills.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter a valid number for refills.");
                txtRefills.requestFocus();
                return false;
            }
        }

        // Validate medication selection
        if (cmbMedication == null || cmbMedication.getSelectedIndex() == 0) {
            showWarning("Please select a medication.");
            return false;
        }

        // Validate appointment selection
        if (cmbAppointment == null || cmbAppointment.getSelectedIndex() == 0) {
            showWarning("Please select an appointment.");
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

    private int getSelectedMedicationId() {
        if (cmbMedication != null && cmbMedication.getSelectedIndex() > 0) {
            String selected = (String) cmbMedication.getSelectedItem();
            String[] parts = selected.split("ID: ");
            if (parts.length > 1) {
                return Integer.parseInt(parts[1].replace(")", ""));
            }
        }
        return -1;
    }

    private void clearForm() {
        txtDosage.setText("");
        txtInstructions.setText("");
        txtRefills.setText("0");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditPrescriptionId = -1;
        btnEdit.setText("Edit Prescription");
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
            pstmt.setInt(4, currentEditPrescriptionId);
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