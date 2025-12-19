package com.panel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.util.Vector;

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

public class DoctorSchedulePanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    
    // Form fields
    private JComboBox<String> cmbDayOfWeek;
    private JTextField txtStartTime;
    private JTextField txtEndTime;
    private JComboBox<String> cmbIsAvailable;
    private JComboBox<String> cmbDoctor; // For admin/staff to select doctor
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private int selectedScheduleId = -1;

    public DoctorSchedulePanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        setupRoleBasedPermissions();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Doctor selection (only for admin/staff)
        if ("admin".equals(role) || "staff".equals(role)) {
            gbc.gridx = 0;
            gbc.gridy = row;
            formPanel.add(new JLabel("Doctor:"), gbc);
            gbc.gridx = 1;
            cmbDoctor = new JComboBox<>();
            loadDoctors();
            formPanel.add(cmbDoctor, gbc);
            row++;
        }

        // Day of Week
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Day of Week:"), gbc);
        gbc.gridx = 1;
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        cmbDayOfWeek = new JComboBox<>(days);
        formPanel.add(cmbDayOfWeek, gbc);
        row++;

        // Start Time
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Start Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        txtStartTime = new JTextField(20);
        txtStartTime.setToolTipText("Format: HH:MM (24-hour format)");
        formPanel.add(txtStartTime, gbc);
        row++;

        // End Time
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("End Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        txtEndTime = new JTextField(20);
        txtEndTime.setToolTipText("Format: HH:MM (24-hour format)");
        formPanel.add(txtEndTime, gbc);
        row++;

        // Is Available
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Available:"), gbc);
        gbc.gridx = 1;
        String[] availability = {"Yes", "No"};
        cmbIsAvailable = new JComboBox<>(availability);
        formPanel.add(cmbIsAvailable, gbc);
        row++;

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        btnAdd = new JButton("Add Schedule");
        btnUpdate = new JButton("Update Schedule");
        btnDelete = new JButton("Delete Schedule");
        btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                onTableRowSelected();
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Add event listeners
        setupEventListeners();
    }

    private void setupRoleBasedPermissions() {
        switch (role) {
            case "admin":
                // Admin has FULL ACCESS to everything
                btnAdd.setEnabled(true);
                btnUpdate.setEnabled(false); // Will be enabled when row selected
                btnDelete.setEnabled(false); // Will be enabled when row selected
                btnClear.setEnabled(true);
                break;
            case "doctor":
                // Doctors can only manage their own schedules
                btnAdd.setEnabled(true);
                btnUpdate.setEnabled(false);
                btnDelete.setEnabled(false);
                btnClear.setEnabled(true);
                break;
            case "staff":
                // Staff can add but not modify/delete existing schedules
                btnAdd.setEnabled(true);
                btnUpdate.setEnabled(false);
                btnDelete.setEnabled(false);
                btnClear.setEnabled(true);
                break;
            case "patient":
                // Patients can only view - disable all buttons
                btnAdd.setEnabled(false);
                btnUpdate.setEnabled(false);
                btnDelete.setEnabled(false);
                btnClear.setEnabled(false);
                break;
        }
    }

    private void onTableRowSelected() {
        if (table.getSelectedRow() == -1) return;

        int selectedRow = table.getSelectedRow();
        selectedScheduleId = (int) model.getValueAt(selectedRow, 0);
        
        // Fill form with selected data
        cmbDayOfWeek.setSelectedItem(model.getValueAt(selectedRow, 1).toString());
        txtStartTime.setText(model.getValueAt(selectedRow, 2).toString());
        txtEndTime.setText(model.getValueAt(selectedRow, 3).toString());
        boolean isAvailable = model.getValueAt(selectedRow, 4).toString().equals("Yes");
        cmbIsAvailable.setSelectedItem(isAvailable ? "Yes" : "No");

        // Set doctor in combobox if admin/staff
        if (("admin".equals(role) || "staff".equals(role)) && cmbDoctor != null) {
            String doctorInfo = model.getValueAt(selectedRow, 5).toString();
            // Find and select the doctor in combobox
            for (int i = 0; i < cmbDoctor.getItemCount(); i++) {
                if (cmbDoctor.getItemAt(i).contains(doctorInfo)) {
                    cmbDoctor.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Enable buttons based on role
        if ("admin".equals(role)) {
            // Admin can always update/delete any schedule
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
        } else if ("doctor".equals(role)) {
            // Doctors can only modify their own schedules
            boolean canModify = canModifySchedule(selectedScheduleId);
            btnUpdate.setEnabled(canModify);
            btnDelete.setEnabled(canModify);
        }
        // Staff and patients remain disabled for update/delete
    }

    private boolean canModifySchedule(int scheduleId) {
        if ("admin".equals(role)) return true; // Admin can modify everything
        
        if ("doctor".equals(role)) {
            try (Connection conn = DB.getConnection()) {
                String query = "SELECT ds.DoctorID FROM DoctorSchedule ds " +
                              "WHERE ds.ScheduleID = ? AND ds.DoctorID = (SELECT DoctorID FROM Doctor WHERE UserID = ?)";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, scheduleId);
                pstmt.setInt(2, userId);
                ResultSet rs = pstmt.executeQuery();
                return rs.next(); // Returns true if this doctor owns the schedule
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }
        return false;
    }

    private void setupEventListeners() {
        btnAdd.addActionListener(e -> addSchedule());
        btnUpdate.addActionListener(e -> updateSchedule());
        btnDelete.addActionListener(e -> deleteSchedule());
        btnClear.addActionListener(e -> clearForm());
    }

    private void addSchedule() {
        if (!validateInput()) {
            return;
        }

        try (Connection conn = DB.getConnection()) {
            int doctorId = getDoctorIdForAdd(conn);
            if (doctorId == -1) {
                JOptionPane.showMessageDialog(this, "Doctor not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check for schedule conflicts
            if (hasScheduleConflict(conn, doctorId, cmbDayOfWeek.getSelectedItem().toString(), 
                                   txtStartTime.getText(), txtEndTime.getText(), -1)) {
                JOptionPane.showMessageDialog(this, 
                    "Schedule conflict detected! This doctor already has a schedule for this day and time.", 
                    "Conflict", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String query = "INSERT INTO DoctorSchedule (DoctorID, DayOfWeek, StartTime, EndTime, IsAvailable) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, doctorId);
            pstmt.setString(2, cmbDayOfWeek.getSelectedItem().toString());
            pstmt.setTime(3, Time.valueOf(txtStartTime.getText() + ":00"));
            pstmt.setTime(4, Time.valueOf(txtEndTime.getText() + ":00"));
            pstmt.setBoolean(5, cmbIsAvailable.getSelectedItem().equals("Yes"));

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Schedule added successfully!");
                clearForm();
                loadData();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding schedule: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSchedule() {
        if (selectedScheduleId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInput()) {
            return;
        }

        // For admin, no permission check needed - they can update anything
        if (!"admin".equals(role) && !canModifySchedule(selectedScheduleId)) {
            JOptionPane.showMessageDialog(this, "You don't have permission to modify this schedule!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            int doctorId = getDoctorIdForUpdate(conn);
            if (doctorId == -1) {
                JOptionPane.showMessageDialog(this, "Schedule not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check for schedule conflicts (excluding current schedule)
            if (hasScheduleConflict(conn, doctorId, cmbDayOfWeek.getSelectedItem().toString(), 
                                   txtStartTime.getText(), txtEndTime.getText(), selectedScheduleId)) {
                JOptionPane.showMessageDialog(this, 
                    "Schedule conflict detected! This doctor already has another schedule for this day and time.", 
                    "Conflict", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String query = "UPDATE DoctorSchedule SET DayOfWeek = ?, StartTime = ?, EndTime = ?, IsAvailable = ? WHERE ScheduleID = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, cmbDayOfWeek.getSelectedItem().toString());
            pstmt.setTime(2, Time.valueOf(txtStartTime.getText() + ":00"));
            pstmt.setTime(3, Time.valueOf(txtEndTime.getText() + ":00"));
            pstmt.setBoolean(4, cmbIsAvailable.getSelectedItem().equals("Yes"));
            pstmt.setInt(5, selectedScheduleId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Schedule updated successfully!");
                clearForm();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "No changes made to the schedule.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating schedule: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSchedule() {
        if (selectedScheduleId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // For admin, no permission check needed - they can delete anything
        if (!"admin".equals(role) && !canModifySchedule(selectedScheduleId)) {
            JOptionPane.showMessageDialog(this, "You don't have permission to delete this schedule!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this schedule?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DB.getConnection()) {
            String query = "DELETE FROM DoctorSchedule WHERE ScheduleID = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedScheduleId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Schedule deleted successfully!");
                clearForm();
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Schedule not found or already deleted.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting schedule: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        if (cmbDoctor != null && ("admin".equals(role) || "staff".equals(role))) {
            cmbDoctor.setSelectedIndex(0);
        }
        cmbDayOfWeek.setSelectedIndex(0);
        txtStartTime.setText("");
        txtEndTime.setText("");
        cmbIsAvailable.setSelectedIndex(0);
        selectedScheduleId = -1;
        table.clearSelection();
        
        // Reset button states after clear
        setupRoleBasedPermissions();
    }

    private boolean validateInput() {
        // Validate required fields
        if (txtStartTime.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter start time!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtStartTime.requestFocus();
            return false;
        }

        if (txtEndTime.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter end time!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtEndTime.requestFocus();
            return false;
        }

        // Validate time format
        if (!isValidTime(txtStartTime.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter start time in HH:MM format (24-hour)!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtStartTime.requestFocus();
            return false;
        }

        if (!isValidTime(txtEndTime.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter end time in HH:MM format (24-hour)!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtEndTime.requestFocus();
            return false;
        }

        // Check if end time is after start time
        Time startTime = Time.valueOf(txtStartTime.getText() + ":00");
        Time endTime = Time.valueOf(txtEndTime.getText() + ":00");
        if (!endTime.after(startTime)) {
            JOptionPane.showMessageDialog(this, "End time must be after start time!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtEndTime.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isValidTime(String time) {
        return time.matches("^([01]?[0-9]|2[0-3]):[0-5][0-9]$");
    }

    private int getDoctorIdForAdd(Connection conn) {
        try {
            if ("admin".equals(role) || "staff".equals(role)) {
                // Get selected doctor from combobox
                if (cmbDoctor.getSelectedItem() == null) {
                    return -1;
                }
                String selectedDoctor = cmbDoctor.getSelectedItem().toString();
                String doctorIdStr = selectedDoctor.split(" - ")[0]; // Format: "ID - Name"
                return Integer.parseInt(doctorIdStr);
            } else if ("doctor".equals(role)) {
                // Get current user's doctor ID
                String query = "SELECT DoctorID FROM Doctor WHERE UserID = ?";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("DoctorID");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    private int getDoctorIdForUpdate(Connection conn) {
        try {
            // For update, we need to maintain the same DoctorID
            String query = "SELECT DoctorID FROM DoctorSchedule WHERE ScheduleID = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedScheduleId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("DoctorID");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    private boolean hasScheduleConflict(Connection conn, int doctorId, String dayOfWeek, String startTime, String endTime, int excludeScheduleId) {
        try {
            String query = "SELECT ScheduleID FROM DoctorSchedule WHERE DoctorID = ? AND DayOfWeek = ? " +
                          "AND ((StartTime < ? AND EndTime > ?) OR (StartTime < ? AND EndTime > ?) OR (StartTime >= ? AND StartTime < ?))";
            
            if (excludeScheduleId != -1) {
                query += " AND ScheduleID != ?";
            }
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, doctorId);
            pstmt.setString(2, dayOfWeek);
            pstmt.setTime(3, Time.valueOf(endTime + ":00"));
            pstmt.setTime(4, Time.valueOf(startTime + ":00"));
            pstmt.setTime(5, Time.valueOf(endTime + ":00"));
            pstmt.setTime(6, Time.valueOf(endTime + ":00"));
            pstmt.setTime(7, Time.valueOf(startTime + ":00"));
            pstmt.setTime(8, Time.valueOf(endTime + ":00"));
            
            if (excludeScheduleId != -1) {
                pstmt.setInt(9, excludeScheduleId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); // Returns true if conflict exists
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private void loadDoctors() {
        if (cmbDoctor == null) return;
        
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT DoctorID, Name FROM Doctor WHERE Status = 'active' ORDER BY Name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();

            cmbDoctor.removeAllItems();
            while (rs.next()) {
                cmbDoctor.addItem(rs.getInt("DoctorID") + " - " + rs.getString("Name"));
            }
            
            if (cmbDoctor.getItemCount() > 0) {
                cmbDoctor.setSelectedIndex(0);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column identifiers based on role
        Vector<String> columns = new Vector<>();
        columns.add("ScheduleID");
        columns.add("DayOfWeek");
        columns.add("StartTime");
        columns.add("EndTime");
        columns.add("IsAvailable");
        
        if ("admin".equals(role) || "staff".equals(role) || "patient".equals(role)) {
            columns.add("DoctorName");
        } else {
            columns.add("DoctorID");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            String query = "SELECT ds.*, d.Name as DoctorName, d.DoctorID FROM DoctorSchedule ds " +
                          "JOIN Doctor d ON ds.DoctorID = d.DoctorID";
            
            if ("doctor".equals(role)) {
                query += " WHERE ds.DoctorID = (SELECT DoctorID FROM Doctor WHERE UserID = ?)";
            } else if ("patient".equals(role)) {
                query += " WHERE ds.IsAvailable = 1"; // Patients can only see available schedules
            }
            
            query += " ORDER BY d.Name, " +
                    "FIELD(ds.DayOfWeek, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'), " +
                    "ds.StartTime";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            if ("doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("ScheduleID"));
                row.add(rs.getString("DayOfWeek"));
                row.add(rs.getTime("StartTime"));
                row.add(rs.getTime("EndTime"));
                row.add(rs.getBoolean("IsAvailable") ? "Yes" : "No");
                
                if ("admin".equals(role) || "staff".equals(role) || "patient".equals(role)) {
                    row.add(rs.getString("DoctorName"));
                } else {
                    row.add(rs.getInt("DoctorID"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}