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
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class AppointmentPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtDate, txtTime;
    private JComboBox<String> cmbPatient, cmbDoctor, cmbStatus;
    private JTextArea txtNotes;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnSchedule;
    private boolean isEditMode = false;
    private int currentEditAppointmentId = -1;

    public AppointmentPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing appointments
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying appointments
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
            BorderFactory.createTitledBorder("Appointment Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Patient (for admin/staff/doctor)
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

        // Doctor (for admin/staff/patient)
        if (!"doctor".equals(role)) {
            gbc.gridx = 0; gbc.gridy = 1;
            JLabel lblDoctor = new JLabel("Doctor *:");
            lblDoctor.setForeground(Color.BLACK);
            formPanel.add(lblDoctor, gbc);
            gbc.gridx = 1;
            cmbDoctor = new JComboBox<>();
            cmbDoctor.setForeground(Color.BLACK);
            cmbDoctor.setBackground(Color.WHITE);
            loadDoctors();
            formPanel.add(cmbDoctor, gbc);
        }

        // Date
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblDate = new JLabel("Date (YYYY-MM-DD) *:");
        lblDate.setForeground(Color.BLACK);
        formPanel.add(lblDate, gbc);
        gbc.gridx = 1;
        txtDate = new JTextField(20);
        txtDate.setForeground(Color.BLACK);
        txtDate.setBackground(Color.WHITE);
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        formPanel.add(txtDate, gbc);

        // Time
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblTime = new JLabel("Time (HH:MM:SS) *:");
        lblTime.setForeground(Color.BLACK);
        formPanel.add(lblTime, gbc);
        gbc.gridx = 1;
        txtTime = new JTextField(20);
        txtTime.setForeground(Color.BLACK);
        txtTime.setBackground(Color.WHITE);
        txtTime.setText("09:00:00");
        formPanel.add(txtTime, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setForeground(Color.BLACK);
        formPanel.add(lblStatus, gbc);
        gbc.gridx = 1;
        cmbStatus = new JComboBox<>(new String[]{"scheduled", "completed", "cancelled", "no-show"});
        cmbStatus.setForeground(Color.BLACK);
        cmbStatus.setBackground(Color.WHITE);
        formPanel.add(cmbStatus, gbc);

        // Notes
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblNotes = new JLabel("Notes:");
        lblNotes.setForeground(Color.BLACK);
        formPanel.add(lblNotes, gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        txtNotes = new JTextArea(4, 20);
        txtNotes.setForeground(Color.BLACK);
        txtNotes.setBackground(Color.WHITE);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        JScrollPane notesScrollPane = new JScrollPane(txtNotes);
        notesScrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formPanel.add(notesScrollPane, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Appointment Records"),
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
                loadSelectedAppointmentData();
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

        btnAdd = new JButton("Add Appointment");
        btnEdit = new JButton("Edit Appointment");
        btnDelete = new JButton("Delete Appointment");
        btnRefresh = new JButton("Refresh");
        btnSchedule = new JButton("Quick Schedule");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnSchedule, new Color(155, 89, 182)); // Purple

        // Add action listeners
        btnAdd.addActionListener(e -> addAppointment());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteAppointment());
        btnRefresh.addActionListener(e -> loadData());
        btnSchedule.addActionListener(e -> quickSchedule());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnSchedule);

        return buttonPanel;
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.BLACK); // Changed to black for better readability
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
                btnSchedule.setEnabled(true);
                break;
                
            case "staff":
                // Can add and edit, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                btnSchedule.setEnabled(true);
                break;
                
            case "doctor":
                // Can manage own appointments
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(true);
                btnSchedule.setEnabled(true);
                break;
                
            case "patient":
                // Can only view and request appointments
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnSchedule.setEnabled(false);
                break;
                
            default:
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnSchedule.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Appointment ID");
        columns.add("Date & Time");
        columns.add("Status");
        columns.add("Patient Name");
        columns.add("Doctor Name");
        columns.add("Notes");
        
        if ("admin".equals(role) || "staff".equals(role)) {
            columns.add("Order Number");
            columns.add("Total Amount");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT a.*, p.FullName as PatientName, d.Name as DoctorName " +
                "FROM appointment a " +
                "JOIN patient p ON a.PatientID = p.PatientID " +
                "JOIN doctor d ON a.DoctorID = d.DoctorID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND a.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND a.DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?)");
            }
            
            query.append(" ORDER BY a.Date DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AppointmentID"));
                
                // Format date and time
                Timestamp appointmentTime = rs.getTimestamp("Date");
                String formattedDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(appointmentTime);
                row.add(formattedDateTime);
                
                row.add(rs.getString("Status"));
                row.add(rs.getString("PatientName"));
                row.add(rs.getString("DoctorName"));
                row.add(rs.getString("Notes"));
                
                if ("admin".equals(role) || "staff".equals(role)) {
                    row.add(rs.getString("OrderNumber"));
                    row.add(rs.getBigDecimal("TotalAmount"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading appointment data: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
    }

    private void loadPatients() {
        if (cmbPatient == null) return;
        
        cmbPatient.removeAllItems();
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

    private void loadDoctors() {
        if (cmbDoctor == null) return;
        
        cmbDoctor.removeAllItems();
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT DoctorID, Name, Specialty FROM doctor WHERE Status = 'active' ORDER BY Name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                cmbDoctor.addItem(rs.getString("Name") + " - " + rs.getString("Specialty") + " (ID: " + rs.getInt("DoctorID") + ")");
            }
        } catch (Exception ex) {
            showError("Error loading doctors: " + ex.getMessage());
        }
    }

    private void addAppointment() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            // Generate order number
            String orderNumber = "APPT" + System.currentTimeMillis();
            
            String sql = "INSERT INTO appointment (PatientID, DoctorID, OrderNumber, Date, Status, Notes, TotalAmount) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedPatientId());
            pstmt.setInt(2, getSelectedDoctorId());
            pstmt.setString(3, orderNumber);
            
            // Combine date and time
            String dateTimeStr = txtDate.getText().trim() + " " + txtTime.getText().trim();
            pstmt.setString(4, dateTimeStr);
            
            pstmt.setString(5, (String) cmbStatus.getSelectedItem());
            pstmt.setString(6, txtNotes.getText().trim());
            pstmt.setBigDecimal(7, new java.math.BigDecimal("100.00")); // Default amount
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "appointment", "Added new appointment");
                
                // Create billing record
                createBillingRecord(conn, orderNumber);
                
                showSuccess("Appointment scheduled successfully!\nOrder Number: " + orderNumber);
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error scheduling appointment: " + ex.getMessage());
        }
    }

    private void createBillingRecord(Connection conn, String orderNumber) throws SQLException {
        String sql = "INSERT INTO billing (AppointmentID, PatientID, Amount, Status, BillingDate) " +
                    "SELECT a.AppointmentID, a.PatientID, a.TotalAmount, 'pending', CURDATE() " +
                    "FROM appointment a WHERE a.OrderNumber = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, orderNumber);
        pstmt.executeUpdate();
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select an appointment to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditAppointmentId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnSchedule.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateAppointment();
            }
        }
    }

    private void updateAppointment() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE appointment SET Date = ?, Status = ?, Notes = ? WHERE AppointmentID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            // Combine date and time
            String dateTimeStr = txtDate.getText().trim() + " " + txtTime.getText().trim();
            pstmt.setString(1, dateTimeStr);
            pstmt.setString(2, (String) cmbStatus.getSelectedItem());
            pstmt.setString(3, txtNotes.getText().trim());
            pstmt.setInt(4, currentEditAppointmentId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "appointment", "Updated appointment ID: " + currentEditAppointmentId);
                
                showSuccess("Appointment updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating appointment: " + ex.getMessage());
        }
    }

    private void deleteAppointment() {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            showWarning("Only administrators and doctors can delete appointments.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an appointment to delete.");
            return;
        }

        int appointmentId = (int) model.getValueAt(selectedRow, 0);
        String appointmentDate = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete appointment:<br>" +
            "ID: <b>" + appointmentId + "</b><br>" +
            "Date: <b>" + appointmentDate + "</b></html>",
            "Confirm Appointment Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                conn.setAutoCommit(false);
                
                try {
                    // Delete related billing records first
                    String deleteBillingSql = "DELETE FROM billing WHERE AppointmentID = ?";
                    PreparedStatement deleteBillingStmt = conn.prepareStatement(deleteBillingSql);
                    deleteBillingStmt.setInt(1, appointmentId);
                    deleteBillingStmt.executeUpdate();
                    
                    // Delete appointment
                    String deleteAppointmentSql = "DELETE FROM appointment WHERE AppointmentID = ?";
                    PreparedStatement deleteAppointmentStmt = conn.prepareStatement(deleteAppointmentSql);
                    deleteAppointmentStmt.setInt(1, appointmentId);
                    
                    int affectedRows = deleteAppointmentStmt.executeUpdate();
                    
                    if (affectedRows > 0) {
                        conn.commit();
                        
                        // Log the action
                        logUserAction("delete", "appointment", "Deleted appointment ID: " + appointmentId);
                        
                        showSuccess("Appointment deleted successfully!");
                        loadData();
                    }
                    
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
                
            } catch (Exception ex) {
                showError("Error deleting appointment: " + ex.getMessage());
            }
        }
    }

    private void quickSchedule() {
        // Auto-schedule for next available slot
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 1); // Tomorrow
        calendar.set(Calendar.HOUR_OF_DAY, 9); // 9 AM
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime()));
        txtTime.setText("09:00:00");
        cmbStatus.setSelectedItem("scheduled");
        txtNotes.setText("Automatically scheduled appointment");
        
        JOptionPane.showMessageDialog(this, 
            "Quick schedule set for tomorrow at 9:00 AM.\nPlease review and save.", 
            "Quick Schedule", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadSelectedAppointmentData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        try {
            String dateTime = model.getValueAt(selectedRow, 1).toString();
            String[] parts = dateTime.split(" ");
            if (parts.length >= 2) {
                txtDate.setText(parts[0]);
                txtTime.setText(parts[1] + ":00");
            }
            
            cmbStatus.setSelectedItem(model.getValueAt(selectedRow, 2));
            txtNotes.setText(model.getValueAt(selectedRow, 5) != null ? model.getValueAt(selectedRow, 5).toString() : "");
            
        } catch (Exception ex) {
            showError("Error loading appointment data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        // Validate date format
        if (!txtDate.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Date in YYYY-MM-DD format.");
            txtDate.requestFocus();
            return false;
        }

        // Validate time format
        if (!txtTime.getText().matches("\\d{2}:\\d{2}:\\d{2}")) {
            showWarning("Please enter Time in HH:MM:SS format.");
            txtTime.requestFocus();
            return false;
        }

        // Validate patient selection (for non-patient roles)
        if (!"patient".equals(role) && (cmbPatient == null || cmbPatient.getSelectedIndex() == -1)) {
            showWarning("Please select a patient.");
            return false;
        }

        // Validate doctor selection (for non-doctor roles)
        if (!"doctor".equals(role) && (cmbDoctor == null || cmbDoctor.getSelectedIndex() == -1)) {
            showWarning("Please select a doctor.");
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
        } else {
            // Extract patient ID from combo box
            String selected = (String) cmbPatient.getSelectedItem();
            return Integer.parseInt(selected.split("ID: ")[1].replace(")", ""));
        }
    }

    private int getSelectedDoctorId() {
        if ("doctor".equals(role)) {
            // Get doctor ID from current user
            try (Connection conn = DB.getConnection()) {
                String sql = "SELECT DoctorID FROM doctor WHERE UserID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("DoctorID");
                }
            } catch (Exception ex) {
                showError("Error getting doctor ID: " + ex.getMessage());
            }
            return -1;
        } else {
            // Extract doctor ID from combo box
            String selected = (String) cmbDoctor.getSelectedItem();
            return Integer.parseInt(selected.split("ID: ")[1].replace(")", ""));
        }
    }

    private void clearForm() {
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtTime.setText("09:00:00");
        cmbStatus.setSelectedItem("scheduled");
        txtNotes.setText("");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditAppointmentId = -1;
        btnEdit.setText("Edit Appointment");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled(true);
        btnDelete.setEnabled("admin".equals(role) || "doctor".equals(role));
        btnSchedule.setEnabled("admin".equals(role) || "staff".equals(role) || "doctor".equals(role));
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditAppointmentId);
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