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
import java.util.Date;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class VitalSignPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtBloodPressure, txtHeartRate, txtTemperature, txtWeight, txtHeight;
    private JComboBox<String> cmbPatient, cmbAppointment;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewTrends;
    private boolean isEditMode = false;
    private int currentEditVitalSignId = -1;

    public VitalSignPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing vital signs
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying vital signs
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
            BorderFactory.createTitledBorder("Vital Signs Information"),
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

        // Blood Pressure
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblBP = new JLabel("Blood Pressure:");
        lblBP.setForeground(Color.BLACK);
        formPanel.add(lblBP, gbc);
        gbc.gridx = 1;
        txtBloodPressure = new JTextField(20);
        txtBloodPressure.setForeground(Color.BLACK);
        txtBloodPressure.setBackground(Color.WHITE);
        txtBloodPressure.setToolTipText("Format: 120/80");
        formPanel.add(txtBloodPressure, gbc);

        // Heart Rate
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblHeartRate = new JLabel("Heart Rate (bpm):");
        lblHeartRate.setForeground(Color.BLACK);
        formPanel.add(lblHeartRate, gbc);
        gbc.gridx = 1;
        txtHeartRate = new JTextField(20);
        txtHeartRate.setForeground(Color.BLACK);
        txtHeartRate.setBackground(Color.WHITE);
        txtHeartRate.setToolTipText("Beats per minute");
        formPanel.add(txtHeartRate, gbc);

        // Temperature
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblTemp = new JLabel("Temperature (°C):");
        lblTemp.setForeground(Color.BLACK);
        formPanel.add(lblTemp, gbc);
        gbc.gridx = 1;
        txtTemperature = new JTextField(20);
        txtTemperature.setForeground(Color.BLACK);
        txtTemperature.setBackground(Color.WHITE);
        txtTemperature.setToolTipText("Normal: 36.1-37.2°C");
        formPanel.add(txtTemperature, gbc);

        // Weight
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblWeight = new JLabel("Weight (kg):");
        lblWeight.setForeground(Color.BLACK);
        formPanel.add(lblWeight, gbc);
        gbc.gridx = 1;
        txtWeight = new JTextField(20);
        txtWeight.setForeground(Color.BLACK);
        txtWeight.setBackground(Color.WHITE);
        formPanel.add(txtWeight, gbc);

        // Height
        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lblHeight = new JLabel("Height (cm):");
        lblHeight.setForeground(Color.BLACK);
        formPanel.add(lblHeight, gbc);
        gbc.gridx = 1;
        txtHeight = new JTextField(20);
        txtHeight.setForeground(Color.BLACK);
        txtHeight.setBackground(Color.WHITE);
        formPanel.add(txtHeight, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Vital Signs Records"),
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
                loadSelectedVitalSignData();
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

        btnAdd = new JButton("Add Vital Signs");
        btnEdit = new JButton("Edit Vital Signs");
        btnDelete = new JButton("Delete Vital Signs");
        btnRefresh = new JButton("Refresh");
        btnViewTrends = new JButton("View Trends");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewTrends, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addVitalSign());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteVitalSign());
        btnRefresh.addActionListener(e -> loadData());
        btnViewTrends.addActionListener(e -> viewTrends());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnViewTrends);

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
                btnViewTrends.setEnabled(true);
                break;
                
            case "staff":
                // Can add and edit, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                btnViewTrends.setEnabled(true);
                break;
                
            case "doctor":
                // Can manage vital signs for their patients
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnViewTrends.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own vital signs
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewTrends.setEnabled(true);
                break;
                
            default:
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewTrends.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Record ID");
        columns.add("Blood Pressure");
        columns.add("Heart Rate");
        columns.add("Temperature");
        columns.add("Weight");
        columns.add("Height");
        columns.add("Recorded Date");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT vs.*, p.FullName as PatientName " +
                "FROM vitalsign vs " +
                "JOIN patient p ON vs.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND vs.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND (vs.AppointmentID IN (SELECT AppointmentID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?)) OR vs.MedicalRecordID IN (SELECT MedicalRecordID FROM medicalrecord WHERE AppointmentID IN (SELECT AppointmentID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))))");
            }
            
            query.append(" ORDER BY vs.RecordedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role)) {
                pstmt.setInt(1, userId);
            } else if ("doctor".equals(role)) {
                pstmt.setInt(1, userId);
                pstmt.setInt(2, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("VitalSignID"));
                row.add(rs.getString("BloodPressure"));
                row.add(rs.getInt("HeartRate"));
                
                // Handle null values for temperature, weight, height
                Double temperature = rs.getDouble("Temperature");
                row.add(temperature != 0 ? temperature + "°C" : "N/A");
                
                Double weight = rs.getDouble("Weight");
                row.add(weight != 0 ? weight + " kg" : "N/A");
                
                Double height = rs.getDouble("Height");
                row.add(height != 0 ? height + " cm" : "N/A");
                
                // Format date
                Timestamp recordedAt = rs.getTimestamp("RecordedAt");
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(recordedAt);
                row.add(formattedDate);
                
                if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
                    row.add(rs.getString("PatientName"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading vital signs: " + ex.getMessage());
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
        cmbAppointment.addItem("-- No Appointment --");
        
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
            
            query.append(" ORDER BY a.Date DESC");
            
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

    private void addVitalSign() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO vitalsign (AppointmentID, MedicalRecordID, PatientID, BloodPressure, HeartRate, Temperature, Weight, Height, RecordedAt) " +
                        "VALUES (?, NULL, ?, ?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            int appointmentId = getSelectedAppointmentId();
            if (appointmentId > 0) {
                pstmt.setInt(1, appointmentId);
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }
            
            pstmt.setInt(2, getSelectedPatientId());
            pstmt.setString(3, txtBloodPressure.getText().trim());
            
            // Handle numeric fields with validation
            if (!txtHeartRate.getText().trim().isEmpty()) {
                pstmt.setInt(4, Integer.parseInt(txtHeartRate.getText().trim()));
            } else {
                pstmt.setNull(4, java.sql.Types.INTEGER);
            }
            
            if (!txtTemperature.getText().trim().isEmpty()) {
                pstmt.setDouble(5, Double.parseDouble(txtTemperature.getText().trim()));
            } else {
                pstmt.setNull(5, java.sql.Types.DOUBLE);
            }
            
            if (!txtWeight.getText().trim().isEmpty()) {
                pstmt.setDouble(6, Double.parseDouble(txtWeight.getText().trim()));
            } else {
                pstmt.setNull(6, java.sql.Types.DOUBLE);
            }
            
            if (!txtHeight.getText().trim().isEmpty()) {
                pstmt.setDouble(7, Double.parseDouble(txtHeight.getText().trim()));
            } else {
                pstmt.setNull(7, java.sql.Types.DOUBLE);
            }
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "vitalsign", "Added vital signs record");
                
                showSuccess("Vital signs recorded successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding vital signs: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a vital signs record to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditVitalSignId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewTrends.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateVitalSign();
            }
        }
    }

    private void updateVitalSign() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE vitalsign SET BloodPressure = ?, HeartRate = ?, Temperature = ?, Weight = ?, Height = ? WHERE VitalSignID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtBloodPressure.getText().trim());
            
            // Handle numeric fields with validation
            if (!txtHeartRate.getText().trim().isEmpty()) {
                pstmt.setInt(2, Integer.parseInt(txtHeartRate.getText().trim()));
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }
            
            if (!txtTemperature.getText().trim().isEmpty()) {
                pstmt.setDouble(3, Double.parseDouble(txtTemperature.getText().trim()));
            } else {
                pstmt.setNull(3, java.sql.Types.DOUBLE);
            }
            
            if (!txtWeight.getText().trim().isEmpty()) {
                pstmt.setDouble(4, Double.parseDouble(txtWeight.getText().trim()));
            } else {
                pstmt.setNull(4, java.sql.Types.DOUBLE);
            }
            
            if (!txtHeight.getText().trim().isEmpty()) {
                pstmt.setDouble(5, Double.parseDouble(txtHeight.getText().trim()));
            } else {
                pstmt.setNull(5, java.sql.Types.DOUBLE);
            }
            
            pstmt.setInt(6, currentEditVitalSignId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "vitalsign", "Updated vital signs ID: " + currentEditVitalSignId);
                
                showSuccess("Vital signs updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating vital signs: " + ex.getMessage());
        }
    }

    private void deleteVitalSign() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete vital signs records.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a vital signs record to delete.");
            return;
        }

        int vitalSignId = (int) model.getValueAt(selectedRow, 0);
        String bp = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete vital signs record:<br>" +
            "ID: <b>" + vitalSignId + "</b><br>" +
            "Blood Pressure: <b>" + bp + "</b></html>",
            "Confirm Vital Signs Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                String sql = "DELETE FROM vitalsign WHERE VitalSignID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, vitalSignId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "vitalsign", "Deleted vital signs ID: " + vitalSignId);
                    
                    showSuccess("Vital signs record deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting vital signs: " + ex.getMessage());
            }
        }
    }

    private void viewTrends() {
        int patientId = getSelectedPatientIdForTrends();
        if (patientId == -1) {
            showWarning("Please select a patient to view trends.");
            return;
        }

        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT RecordedAt, BloodPressure, HeartRate, Temperature, Weight " +
                        "FROM vitalsign WHERE PatientID = ? ORDER BY RecordedAt DESC LIMIT 10";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            StringBuilder trends = new StringBuilder();
            trends.append("<html><b>Recent Vital Signs Trends</b><br><br>");
            trends.append("<table border='1' style='border-collapse: collapse; width: 100%'>");
            trends.append("<tr><th>Date</th><th>Blood Pressure</th><th>Heart Rate</th><th>Temperature</th><th>Weight</th></tr>");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                trends.append("<tr>");
                trends.append("<td>").append(new SimpleDateFormat("MM-dd HH:mm").format(rs.getTimestamp("RecordedAt"))).append("</td>");
                trends.append("<td>").append(rs.getString("BloodPressure")).append("</td>");
                trends.append("<td>").append(rs.getInt("HeartRate")).append("</td>");
                trends.append("<td>").append(rs.getDouble("Temperature")).append("°C</td>");
                trends.append("<td>").append(rs.getDouble("Weight")).append(" kg</td>");
                trends.append("</tr>");
            }
            trends.append("</table></html>");
            
            if (hasData) {
                JOptionPane.showMessageDialog(this, trends.toString(), "Vital Signs Trends", JOptionPane.INFORMATION_MESSAGE);
            } else {
                showWarning("No vital signs data available for trends analysis.");
            }
        } catch (Exception ex) {
            showError("Error loading trends: " + ex.getMessage());
        }
    }

    private void loadSelectedVitalSignData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int vitalSignId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM vitalsign WHERE VitalSignID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, vitalSignId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtBloodPressure.setText(rs.getString("BloodPressure"));
                
                int heartRate = rs.getInt("HeartRate");
                txtHeartRate.setText(heartRate != 0 ? String.valueOf(heartRate) : "");
                
                double temperature = rs.getDouble("Temperature");
                txtTemperature.setText(temperature != 0 ? String.valueOf(temperature) : "");
                
                double weight = rs.getDouble("Weight");
                txtWeight.setText(weight != 0 ? String.valueOf(weight) : "");
                
                double height = rs.getDouble("Height");
                txtHeight.setText(height != 0 ? String.valueOf(height) : "");
            }
        } catch (Exception ex) {
            showError("Error loading vital signs data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        // Validate blood pressure format
        String bp = txtBloodPressure.getText().trim();
        if (!bp.isEmpty() && !bp.matches("\\d{2,3}/\\d{2,3}")) {
            showWarning("Please enter blood pressure in format: 120/80");
            txtBloodPressure.requestFocus();
            return false;
        }

        // Validate heart rate
        String hr = txtHeartRate.getText().trim();
        if (!hr.isEmpty()) {
            try {
                int heartRate = Integer.parseInt(hr);
                if (heartRate < 30 || heartRate > 200) {
                    showWarning("Heart rate should be between 30 and 200 bpm.");
                    txtHeartRate.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter a valid number for heart rate.");
                txtHeartRate.requestFocus();
                return false;
            }
        }

        // Validate temperature
        String temp = txtTemperature.getText().trim();
        if (!temp.isEmpty()) {
            try {
                double temperature = Double.parseDouble(temp);
                if (temperature < 30 || temperature > 45) {
                    showWarning("Temperature should be between 30°C and 45°C.");
                    txtTemperature.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter a valid number for temperature.");
                txtTemperature.requestFocus();
                return false;
            }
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

    private int getSelectedPatientIdForTrends() {
        if (table.getSelectedRow() != -1) {
            // If a row is selected, get patient from that record
            try (Connection conn = DB.getConnection()) {
                int vitalSignId = (int) model.getValueAt(table.getSelectedRow(), 0);
                String sql = "SELECT PatientID FROM vitalsign WHERE VitalSignID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, vitalSignId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("PatientID");
                }
            } catch (Exception ex) {
                // Fall through to other methods
            }
        }
        return getSelectedPatientId();
    }

    private int getSelectedAppointmentId() {
        if (cmbAppointment != null && cmbAppointment.getSelectedIndex() > 0) {
            String selected = (String) cmbAppointment.getSelectedItem();
            if (selected.equals("-- No Appointment --")) {
                return -1;
            }
            String[] parts = selected.split("ID: ");
            if (parts.length > 1) {
                return Integer.parseInt(parts[1].replace(")", ""));
            }
        }
        return -1;
    }

    private void clearForm() {
        txtBloodPressure.setText("");
        txtHeartRate.setText("");
        txtTemperature.setText("");
        txtWeight.setText("");
        txtHeight.setText("");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditVitalSignId = -1;
        btnEdit.setText("Edit Vital Signs");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled(true);
        btnDelete.setEnabled("admin".equals(role) || "doctor".equals(role));
        btnViewTrends.setEnabled(true);
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditVitalSignId);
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