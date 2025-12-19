package com.panel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class BillingPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtAmount, txtPaidAmount, txtBillingDate;
    private JComboBox<String> cmbPatient, cmbAppointment, cmbStatus;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnProcessPayment, btnGenerateReport;
    private boolean isEditMode = false;
    private int currentEditBillingId = -1;
    private DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");

    public BillingPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing billing records
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying billing records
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
            BorderFactory.createTitledBorder("Billing Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(400, 450));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Patient selection (for admin/staff)
        if (!"patient".equals(role)) {
            gbc.gridx = 0; gbc.gridy = 0;
            JLabel lblPatient = new JLabel("Patient *:");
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

        // Amount
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblAmount = new JLabel("Amount *:");
        lblAmount.setForeground(Color.BLACK);
        formPanel.add(lblAmount, gbc);
        gbc.gridx = 1;
        txtAmount = new JTextField(20);
        txtAmount.setForeground(Color.BLACK);
        txtAmount.setBackground(Color.WHITE);
        txtAmount.setToolTipText("Enter amount in dollars (e.g., 150.00)");
        formPanel.add(txtAmount, gbc);

        // Paid Amount
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblPaidAmount = new JLabel("Paid Amount:");
        lblPaidAmount.setForeground(Color.BLACK);
        formPanel.add(lblPaidAmount, gbc);
        gbc.gridx = 1;
        txtPaidAmount = new JTextField(20);
        txtPaidAmount.setForeground(Color.BLACK);
        txtPaidAmount.setBackground(Color.WHITE);
        txtPaidAmount.setText("0.00");
        formPanel.add(txtPaidAmount, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setForeground(Color.BLACK);
        formPanel.add(lblStatus, gbc);
        gbc.gridx = 1;
        cmbStatus = new JComboBox<>(new String[]{"pending", "paid", "overdue"});
        cmbStatus.setForeground(Color.BLACK);
        cmbStatus.setBackground(Color.WHITE);
        formPanel.add(cmbStatus, gbc);

        // Billing Date
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblBillingDate = new JLabel("Billing Date:");
        lblBillingDate.setForeground(Color.BLACK);
        formPanel.add(lblBillingDate, gbc);
        gbc.gridx = 1;
        txtBillingDate = new JTextField(20);
        txtBillingDate.setForeground(Color.BLACK);
        txtBillingDate.setBackground(Color.WHITE);
        txtBillingDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtBillingDate.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtBillingDate, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Billing Records"),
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
                loadSelectedBillingData();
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

        btnAdd = new JButton("Add Billing");
        btnEdit = new JButton("Edit Billing");
        btnDelete = new JButton("Delete Billing");
        btnRefresh = new JButton("Refresh");
        btnProcessPayment = new JButton("Process Payment");
        btnGenerateReport = new JButton("Generate Report");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnProcessPayment, new Color(155, 89, 182)); // Purple
        styleButton(btnGenerateReport, new Color(241, 196, 15)); // Yellow

        // Add action listeners
        btnAdd.addActionListener(e -> addBilling());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteBilling());
        btnRefresh.addActionListener(e -> loadData());
        btnProcessPayment.addActionListener(e -> processPayment());
        btnGenerateReport.addActionListener(e -> generateReport());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnProcessPayment);
        buttonPanel.add(btnGenerateReport);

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
                btnProcessPayment.setEnabled(true);
                btnGenerateReport.setEnabled(true);
                break;
                
            case "staff":
                // Can add, edit, process payments, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                btnProcessPayment.setEnabled(true);
                btnGenerateReport.setEnabled(true);
                break;
                
            case "doctor":
                // Limited access - can only view
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnProcessPayment.setEnabled(false);
                btnGenerateReport.setEnabled(false);
                break;
                
            case "patient":
                // Can only view own bills and make payments
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnProcessPayment.setEnabled(true);
                btnGenerateReport.setEnabled(false);
                break;
                
            default:
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnProcessPayment.setEnabled(false);
                btnGenerateReport.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Billing ID");
        columns.add("Amount");
        columns.add("Paid Amount");
        columns.add("Balance");
        columns.add("Status");
        columns.add("Billing Date");
        
        if ("admin".equals(role) || "staff".equals(role)) {
            columns.add("Patient Name");
            columns.add("Appointment ID");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT b.*, p.FullName as PatientName, a.AppointmentID " +
                "FROM billing b " +
                "JOIN patient p ON b.PatientID = p.PatientID " +
                "LEFT JOIN appointment a ON b.AppointmentID = a.AppointmentID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND b.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND b.PatientID IN (SELECT DISTINCT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            }
            
            query.append(" ORDER BY b.BillingDate DESC, b.CreatedAt DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("BillingID"));
                
                // Format amounts
                double amount = rs.getDouble("Amount");
                double paidAmount = rs.getDouble("PaidAmount");
                double balance = amount - paidAmount;
                
                row.add(currencyFormat.format(amount));
                row.add(currencyFormat.format(paidAmount));
                row.add(currencyFormat.format(balance));
                
                // Status with color coding
                String status = rs.getString("Status");
                String statusDisplay = getStatusDisplay(status);
                row.add(statusDisplay);
                
                // Format date
                Date billingDate = rs.getDate("BillingDate");
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(billingDate);
                row.add(formattedDate);
                
                if ("admin".equals(role) || "staff".equals(role)) {
                    row.add(rs.getString("PatientName"));
                    row.add(rs.getInt("AppointmentID"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading billing records: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
    }

    private String getStatusDisplay(String status) {
        switch (status.toLowerCase()) {
            case "paid":
                return "🟢 Paid";
            case "pending":
                return "🟡 Pending";
            case "overdue":
                return "🔴 Overdue";
            default:
                return status;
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
            
            if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
                // Filter by selected patient
                int patientId = getSelectedPatientId();
                query.append(" AND a.PatientID = ?");
            }
            
            query.append(" ORDER BY a.Date DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if (cmbPatient != null && cmbPatient.getSelectedIndex() > 0) {
                int patientId = getSelectedPatientId();
                pstmt.setInt(1, patientId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(rs.getTimestamp("Date"));
                cmbAppointment.addItem(dateStr + " - " + rs.getString("FullName") + " (ID: " + rs.getInt("AppointmentID") + ")");
            }
        } catch (Exception ex) {
            showError("Error loading appointments: " + ex.getMessage());
        }
    }

    private void addBilling() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO billing (AppointmentID, PatientID, Amount, PaidAmount, Status, BillingDate, CreatedAt) " +
                        "VALUES (?, ?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            int appointmentId = getSelectedAppointmentId();
            if (appointmentId > 0) {
                pstmt.setInt(1, appointmentId);
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }
            
            pstmt.setInt(2, getSelectedPatientId());
            pstmt.setDouble(3, Double.parseDouble(txtAmount.getText().trim()));
            pstmt.setDouble(4, Double.parseDouble(txtPaidAmount.getText().trim()));
            pstmt.setString(5, (String) cmbStatus.getSelectedItem());
            pstmt.setString(6, txtBillingDate.getText().trim());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "billing", "Added billing record: " + currencyFormat.format(Double.parseDouble(txtAmount.getText().trim())));
                
                showSuccess("Billing record added successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding billing record: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select a billing record to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditBillingId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnProcessPayment.setEnabled(false);
            btnGenerateReport.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateBilling();
            }
        }
    }

    private void updateBilling() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE billing SET Amount = ?, PaidAmount = ?, Status = ?, BillingDate = ? WHERE BillingID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setDouble(1, Double.parseDouble(txtAmount.getText().trim()));
            pstmt.setDouble(2, Double.parseDouble(txtPaidAmount.getText().trim()));
            pstmt.setString(3, (String) cmbStatus.getSelectedItem());
            pstmt.setString(4, txtBillingDate.getText().trim());
            pstmt.setInt(5, currentEditBillingId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "billing", "Updated billing ID: " + currentEditBillingId);
                
                showSuccess("Billing record updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating billing record: " + ex.getMessage());
        }
    }

    private void deleteBilling() {
        if (!"admin".equals(role)) {
            showWarning("Only administrators can delete billing records.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a billing record to delete.");
            return;
        }

        int billingId = (int) model.getValueAt(selectedRow, 0);
        String amount = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete billing record:<br>" +
            "ID: <b>" + billingId + "</b><br>" +
            "Amount: <b>" + amount + "</b></html>",
            "Confirm Billing Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                // First delete related payments
                String deletePaymentsSql = "DELETE FROM payment WHERE BillingID = ?";
                PreparedStatement deletePaymentsStmt = conn.prepareStatement(deletePaymentsSql);
                deletePaymentsStmt.setInt(1, billingId);
                deletePaymentsStmt.executeUpdate();
                
                // Then delete billing record
                String deleteBillingSql = "DELETE FROM billing WHERE BillingID = ?";
                PreparedStatement deleteBillingStmt = conn.prepareStatement(deleteBillingSql);
                deleteBillingStmt.setInt(1, billingId);
                
                int affectedRows = deleteBillingStmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "billing", "Deleted billing ID: " + billingId);
                    
                    showSuccess("Billing record deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting billing record: " + ex.getMessage());
            }
        }
    }

    private void processPayment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a billing record to process payment.");
            return;
        }

        int billingId = (int) model.getValueAt(selectedRow, 0);
        double balance = getBalanceFromTable(selectedRow);
        
        if (balance <= 0) {
            showWarning("This bill has already been fully paid.");
            return;
        }

        String paymentAmountStr = JOptionPane.showInputDialog(this,
            "Enter payment amount:\nBalance Due: " + currencyFormat.format(balance),
            "Process Payment",
            JOptionPane.QUESTION_MESSAGE);

        if (paymentAmountStr != null && !paymentAmountStr.trim().isEmpty()) {
            try {
                double paymentAmount = Double.parseDouble(paymentAmountStr.trim());
                
                if (paymentAmount <= 0) {
                    showWarning("Payment amount must be greater than 0.");
                    return;
                }
                
                if (paymentAmount > balance) {
                    showWarning("Payment amount cannot exceed the balance due.");
                    return;
                }
                
                processPaymentTransaction(billingId, paymentAmount);
                
            } catch (NumberFormatException ex) {
                showWarning("Please enter a valid payment amount.");
            }
        }
    }

    private void processPaymentTransaction(int billingId, double paymentAmount) {
        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // Update billing record
                String updateBillingSql = "UPDATE billing SET PaidAmount = PaidAmount + ?, Status = CASE WHEN (Amount - (PaidAmount + ?)) <= 0 THEN 'paid' ELSE 'pending' END WHERE BillingID = ?";
                PreparedStatement updateBillingStmt = conn.prepareStatement(updateBillingSql);
                updateBillingStmt.setDouble(1, paymentAmount);
                updateBillingStmt.setDouble(2, paymentAmount);
                updateBillingStmt.setInt(3, billingId);
                updateBillingStmt.executeUpdate();
                
                // Create payment record
                String paymentSql = "INSERT INTO payment (BillingID, Amount, PaymentDate, Method, TransactionID, Status) " +
                                   "VALUES (?, ?, NOW(), 'manual', ?, 'successful')";
                PreparedStatement paymentStmt = conn.prepareStatement(paymentSql);
                paymentStmt.setInt(1, billingId);
                paymentStmt.setDouble(2, paymentAmount);
                paymentStmt.setString(3, "PMT" + System.currentTimeMillis());
                paymentStmt.executeUpdate();
                
                conn.commit();
                
                // Log the action
                logUserAction("update", "billing", "Processed payment of " + currencyFormat.format(paymentAmount) + " for billing ID: " + billingId);
                
                showSuccess("Payment processed successfully!\nAmount: " + currencyFormat.format(paymentAmount));
                loadData();
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (Exception ex) {
            showError("Error processing payment: " + ex.getMessage());
        }
    }

    private void generateReport() {
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT " +
                        "COUNT(*) as TotalBills, " +
                        "SUM(Amount) as TotalAmount, " +
                        "SUM(PaidAmount) as TotalPaid, " +
                        "SUM(Amount - PaidAmount) as TotalBalance, " +
                        "COUNT(CASE WHEN Status = 'paid' THEN 1 END) as PaidCount, " +
                        "COUNT(CASE WHEN Status = 'pending' THEN 1 END) as PendingCount, " +
                        "COUNT(CASE WHEN Status = 'overdue' THEN 1 END) as OverdueCount " +
                        "FROM billing";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String report = "<html><b>Billing Summary Report</b><br><br>" +
                    "<b>Total Bills:</b> " + rs.getInt("TotalBills") + "<br>" +
                    "<b>Total Amount:</b> " + currencyFormat.format(rs.getDouble("TotalAmount")) + "<br>" +
                    "<b>Total Paid:</b> " + currencyFormat.format(rs.getDouble("TotalPaid")) + "<br>" +
                    "<b>Total Balance:</b> " + currencyFormat.format(rs.getDouble("TotalBalance")) + "<br>" +
                    "<b>Paid Bills:</b> " + rs.getInt("PaidCount") + "<br>" +
                    "<b>Pending Bills:</b> " + rs.getInt("PendingCount") + "<br>" +
                    "<b>Overdue Bills:</b> " + rs.getInt("OverdueCount") + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, report, "Billing Report", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error generating report: " + ex.getMessage());
        }
    }

    private void loadSelectedBillingData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int billingId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM billing WHERE BillingID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, billingId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtAmount.setText(String.valueOf(rs.getDouble("Amount")));
                txtPaidAmount.setText(String.valueOf(rs.getDouble("PaidAmount")));
                cmbStatus.setSelectedItem(rs.getString("Status"));
                txtBillingDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("BillingDate")));
            }
        } catch (Exception ex) {
            showError("Error loading billing data: " + ex.getMessage());
        }
    }

    private double getBalanceFromTable(int row) {
        try {
            String balanceStr = model.getValueAt(row, 3).toString().replace("$", "").replace(",", "");
            return Double.parseDouble(balanceStr);
        } catch (Exception ex) {
            return 0.0;
        }
    }

    private boolean validateForm() {
        // Validate amount
        if (txtAmount.getText().trim().isEmpty()) {
            showWarning("Amount is required.");
            txtAmount.requestFocus();
            return false;
        }

        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            if (amount <= 0) {
                showWarning("Amount must be greater than 0.");
                txtAmount.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showWarning("Please enter a valid amount.");
            txtAmount.requestFocus();
            return false;
        }

        // Validate paid amount
        if (!txtPaidAmount.getText().trim().isEmpty()) {
            try {
                double paidAmount = Double.parseDouble(txtPaidAmount.getText().trim());
                if (paidAmount < 0) {
                    showWarning("Paid amount cannot be negative.");
                    txtPaidAmount.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter a valid paid amount.");
                txtPaidAmount.requestFocus();
                return false;
            }
        }

        // Validate date format
        if (!txtBillingDate.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Billing Date in YYYY-MM-DD format.");
            txtBillingDate.requestFocus();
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
        txtAmount.setText("");
        txtPaidAmount.setText("0.00");
        cmbStatus.setSelectedItem("pending");
        txtBillingDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditBillingId = -1;
        btnEdit.setText("Edit Billing");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled(true);
        btnDelete.setEnabled("admin".equals(role));
        btnProcessPayment.setEnabled(true);
        btnGenerateReport.setEnabled("admin".equals(role) || "staff".equals(role));
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditBillingId);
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