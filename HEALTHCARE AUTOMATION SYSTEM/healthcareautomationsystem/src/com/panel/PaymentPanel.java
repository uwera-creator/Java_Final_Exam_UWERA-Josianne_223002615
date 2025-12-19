package com.panel;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Vector;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.JDialog;
import javax.swing.BoxLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;

import com.db.DB;

public class PaymentPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd, btnEdit, btnDelete, btnView;
    private JComboBox<String> cmbBillingID;

    public PaymentPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        loadBillingIDs(); // Load billing IDs for dropdown
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Payment Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Billing ID field
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Billing ID:"), gbc);
        gbc.gridx = 1;
        cmbBillingID = new JComboBox<>();
        formPanel.add(cmbBillingID, gbc);

        // Amount field
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        JTextField txtAmount = new JTextField(20);
        formPanel.add(txtAmount, gbc);

        // Payment Method field
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Method:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"cash", "card", "insurance", "online", "check"});
        formPanel.add(cmbMethod, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        btnAdd = new JButton("Add Payment");
        btnAdd.addActionListener(e -> showAddPaymentDialog());
        
        btnEdit = new JButton("Edit Payment");
        btnEdit.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                showEditPaymentDialog(selectedRow);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a payment to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        btnDelete = new JButton("Delete Payment");
        btnDelete.addActionListener(e -> deletePayment());
        
        btnView = new JButton("View Details");
        btnView.addActionListener(e -> viewPaymentDetails());

        // Set button permissions based on role
        setButtonPermissions();

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnView);

        // Top panel containing form and buttons
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(formPanel);
        topPanel.add(buttonPanel);

        add(topPanel, BorderLayout.NORTH);

        // Table setup
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void setButtonPermissions() {
        if ("patient".equals(role)) {
            btnAdd.setEnabled(false); // Patients typically can't add payments directly
            btnEdit.setEnabled(false); // Patients can't edit payments
            btnDelete.setEnabled(false); // Patients can't delete payments
        } else if ("doctor".equals(role)) {
            btnAdd.setEnabled(true);
            btnEdit.setEnabled(true);
            btnDelete.setEnabled(true);
        } else if ("admin".equals(role) || "staff".equals(role)) {
            btnAdd.setEnabled(true);
            btnEdit.setEnabled(true);
            btnDelete.setEnabled(true);
        }
        // All roles can view details
        btnView.setEnabled(true);
    }

    private void loadBillingIDs() {
        cmbBillingID.removeAllItems();
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT BillingID, CONCAT('Bill #', BillingID, ' - $', Amount) as BillInfo FROM billing";
            
            if ("patient".equals(role)) {
                query += " WHERE PatientID = (SELECT PatientID FROM Patient WHERE UserID = ?) AND Status = 'pending'";
            } else if ("doctor".equals(role)) {
                query += " WHERE PatientID IN (SELECT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?)) AND Status = 'pending'";
            } else if ("staff".equals(role)) {
                query += " WHERE Status = 'pending'";
            }
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                cmbBillingID.addItem(rs.getString("BillInfo"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading billing data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        model.setRowCount(0);
        Vector<String> columns = new Vector<>();
        columns.add("PaymentID");
        columns.add("BillingID");
        columns.add("Amount");
        columns.add("Method");
        columns.add("PaymentDate");
        columns.add("Status");
        columns.add("TransactionID");
        
        if ("admin".equals(role) || "staff".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            String query = "SELECT p.*, b.Amount as BillingAmount, b.Status as BillingStatus, " +
                          "pat.FullName as PatientName " +
                          "FROM payment p " +
                          "JOIN billing b ON p.BillingID = b.BillingID " +
                          "JOIN patient pat ON b.PatientID = pat.PatientID " +
                          "WHERE 1=1";
            
            if ("patient".equals(role)) {
                query += " AND b.PatientID = (SELECT PatientID FROM Patient WHERE UserID = ?)";
            } else if ("doctor".equals(role)) {
                query += " AND b.PatientID IN (SELECT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))";
            }
            
            query += " ORDER BY p.PaymentDate DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("PaymentID"));
                row.add(rs.getInt("BillingID"));
                row.add(rs.getDouble("Amount"));
                row.add(rs.getString("Method"));
                row.add(rs.getTimestamp("PaymentDate"));
                row.add(rs.getString("Status"));
                row.add(rs.getString("TransactionID"));
                
                if ("admin".equals(role) || "staff".equals(role)) {
                    row.add(rs.getString("PatientName"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddPaymentDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Add New Payment");
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Billing ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Billing ID:*"), gbc);
        gbc.gridx = 1;
        JComboBox<String> billingCombo = new JComboBox<>();
        loadBillingIDsForDialog(billingCombo);
        panel.add(billingCombo, gbc);

        // Amount
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Amount:*"), gbc);
        gbc.gridx = 1;
        JTextField txtAmount = new JTextField(15);
        panel.add(txtAmount, gbc);

        // Method
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Payment Method:*"), gbc);
        gbc.gridx = 1;
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{"cash", "card", "insurance", "online", "check"});
        panel.add(methodCombo, gbc);

        // Transaction ID (optional)
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Transaction ID:"), gbc);
        gbc.gridx = 1;
        JTextField txtTransactionID = new JTextField(15);
        panel.add(txtTransactionID, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        
        btnSave.addActionListener(e -> {
            if (validatePaymentInput(billingCombo, txtAmount, txtTransactionID)) {
                addPayment(
                    extractBillingID(billingCombo.getSelectedItem().toString()),
                    Double.parseDouble(txtAmount.getText()),
                    methodCombo.getSelectedItem().toString(),
                    txtTransactionID.getText().trim().isEmpty() ? null : txtTransactionID.getText().trim()
                );
                dialog.dispose();
            }
        });
        
        btnCancel.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditPaymentDialog(int selectedRow) {
        int paymentId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT * FROM payment WHERE PaymentID = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, paymentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog();
                dialog.setTitle("Edit Payment");
                dialog.setModal(true);
                dialog.setLayout(new BorderLayout());

                JPanel panel = new JPanel(new GridBagLayout());
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 5, 5, 5);
                gbc.fill = GridBagConstraints.HORIZONTAL;

                // Amount
                gbc.gridx = 0;
                gbc.gridy = 0;
                panel.add(new JLabel("Amount:*"), gbc);
                gbc.gridx = 1;
                JTextField txtAmount = new JTextField(String.valueOf(rs.getDouble("Amount")), 15);
                panel.add(txtAmount, gbc);

                // Method
                gbc.gridx = 0;
                gbc.gridy = 1;
                panel.add(new JLabel("Payment Method:*"), gbc);
                gbc.gridx = 1;
                JComboBox<String> methodCombo = new JComboBox<>(new String[]{"cash", "card", "insurance", "online", "check"});
                methodCombo.setSelectedItem(rs.getString("Method"));
                panel.add(methodCombo, gbc);

                // Status
                gbc.gridx = 0;
                gbc.gridy = 2;
                panel.add(new JLabel("Status:*"), gbc);
                gbc.gridx = 1;
                JComboBox<String> statusCombo = new JComboBox<>(new String[]{"successful", "failed", "pending"});
                statusCombo.setSelectedItem(rs.getString("Status"));
                panel.add(statusCombo, gbc);

                // Transaction ID
                gbc.gridx = 0;
                gbc.gridy = 3;
                panel.add(new JLabel("Transaction ID:"), gbc);
                gbc.gridx = 1;
                JTextField txtTransactionID = new JTextField(rs.getString("TransactionID"), 15);
                panel.add(txtTransactionID, gbc);

                // Buttons
                JPanel buttonPanel = new JPanel();
                JButton btnUpdate = new JButton("Update");
                JButton btnCancel = new JButton("Cancel");
                
                btnUpdate.addActionListener(e -> {
                    if (validateEditInput(txtAmount, txtTransactionID)) {
                        updatePayment(
                            paymentId,
                            Double.parseDouble(txtAmount.getText()),
                            methodCombo.getSelectedItem().toString(),
                            statusCombo.getSelectedItem().toString(),
                            txtTransactionID.getText().trim().isEmpty() ? null : txtTransactionID.getText().trim()
                        );
                        dialog.dispose();
                    }
                });
                
                btnCancel.addActionListener(e -> dialog.dispose());
                
                buttonPanel.add(btnUpdate);
                buttonPanel.add(btnCancel);

                dialog.add(panel, BorderLayout.CENTER);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                dialog.pack();
                dialog.setLocationRelativeTo(this);
                dialog.setVisible(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading payment details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addPayment(int billingId, double amount, String method, String transactionId) {
        try (Connection conn = DB.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            // Get billing amount
            String checkQuery = "SELECT Amount, PaidAmount FROM billing WHERE BillingID = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, billingId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                double billingAmount = rs.getDouble("Amount");
                double paidAmount = rs.getDouble("PaidAmount");
                double newPaidAmount = paidAmount + amount;
                
                // Check if payment exceeds billing amount
                if (newPaidAmount > billingAmount) {
                    JOptionPane.showMessageDialog(this, 
                        "Payment amount $" + amount + " exceeds remaining balance $" + (billingAmount - paidAmount), 
                        "Payment Error", JOptionPane.ERROR_MESSAGE);
                    conn.rollback();
                    conn.setAutoCommit(true);
                    return;
                }
                
                // Insert payment
                String paymentQuery = "INSERT INTO payment (BillingID, Amount, Method, PaymentDate, TransactionID, Status) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(paymentQuery);
                pstmt.setInt(1, billingId);
                pstmt.setDouble(2, amount);
                pstmt.setString(3, method);
                pstmt.setTimestamp(4, new Timestamp(new Date().getTime()));
                pstmt.setString(5, transactionId);
                pstmt.setString(6, "successful"); // Default status for new payments
                
                int paymentRows = pstmt.executeUpdate();
                
                if (paymentRows > 0) {
                    // Update billing paid amount
                    String billingQuery = "UPDATE billing SET PaidAmount = ? WHERE BillingID = ?";
                    PreparedStatement pstmt2 = conn.prepareStatement(billingQuery);
                    pstmt2.setDouble(1, newPaidAmount);
                    pstmt2.setInt(2, billingId);
                    pstmt2.executeUpdate();
                    
                    // Update billing status if fully paid
                    String statusQuery = "UPDATE billing SET Status = CASE WHEN ? >= Amount THEN 'paid' ELSE 'pending' END WHERE BillingID = ?";
                    PreparedStatement pstmt3 = conn.prepareStatement(statusQuery);
                    pstmt3.setDouble(1, newPaidAmount);
                    pstmt3.setInt(2, billingId);
                    pstmt3.executeUpdate();
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Payment added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                    loadBillingIDs(); // Refresh billing IDs
                } else {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Failed to add payment.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Billing record not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
            conn.setAutoCommit(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePayment(int paymentId, double amount, String method, String status, String transactionId) {
        try (Connection conn = DB.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            // Get current payment details
            String getQuery = "SELECT BillingID, Amount FROM payment WHERE PaymentID = ?";
            PreparedStatement getStmt = conn.prepareStatement(getQuery);
            getStmt.setInt(1, paymentId);
            ResultSet rs = getStmt.executeQuery();
            
            if (rs.next()) {
                int billingId = rs.getInt("BillingID");
                double oldAmount = rs.getDouble("Amount");
                
                // Update payment
                String query = "UPDATE payment SET Amount = ?, Method = ?, Status = ?, TransactionID = ? WHERE PaymentID = ?";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setDouble(1, amount);
                pstmt.setString(2, method);
                pstmt.setString(3, status);
                pstmt.setString(4, transactionId);
                pstmt.setInt(5, paymentId);
                
                int rows = pstmt.executeUpdate();
                
                if (rows > 0) {
                    // Update billing paid amount if amount changed
                    if (Math.abs(amount - oldAmount) > 0.01) {
                        String updateBillingQuery = "UPDATE billing b SET b.PaidAmount = " +
                            "(SELECT COALESCE(SUM(p.Amount), 0) FROM payment p WHERE p.BillingID = b.BillingID AND p.Status != 'failed') " +
                            "WHERE b.BillingID = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(updateBillingQuery);
                        pstmt2.setInt(1, billingId);
                        pstmt2.executeUpdate();
                        
                        // Update billing status
                        String statusQuery = "UPDATE billing b SET Status = " +
                            "CASE WHEN b.PaidAmount >= b.Amount THEN 'paid' " +
                            "WHEN b.PaidAmount > 0 THEN 'pending' " +
                            "ELSE 'pending' END " +
                            "WHERE b.BillingID = ?";
                        PreparedStatement pstmt3 = conn.prepareStatement(statusQuery);
                        pstmt3.setInt(1, billingId);
                        pstmt3.executeUpdate();
                    }
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Payment updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Failed to update payment.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            
            conn.setAutoCommit(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePayment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int paymentId = (int) model.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this payment?\nThis will adjust the billing amount accordingly.",
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                conn.setAutoCommit(false);
                
                // Get billing ID before deletion
                String getQuery = "SELECT BillingID FROM payment WHERE PaymentID = ?";
                PreparedStatement getStmt = conn.prepareStatement(getQuery);
                getStmt.setInt(1, paymentId);
                ResultSet rs = getStmt.executeQuery();
                
                if (rs.next()) {
                    int billingId = rs.getInt("BillingID");
                    
                    // Delete payment
                    String deleteQuery = "DELETE FROM payment WHERE PaymentID = ?";
                    PreparedStatement pstmt = conn.prepareStatement(deleteQuery);
                    pstmt.setInt(1, paymentId);
                    int rows = pstmt.executeUpdate();
                    
                    if (rows > 0) {
                        // Recalculate billing paid amount
                        String updateBillingQuery = "UPDATE billing b SET b.PaidAmount = " +
                            "(SELECT COALESCE(SUM(p.Amount), 0) FROM payment p WHERE p.BillingID = b.BillingID AND p.Status != 'failed') " +
                            "WHERE b.BillingID = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(updateBillingQuery);
                        pstmt2.setInt(1, billingId);
                        pstmt2.executeUpdate();
                        
                        // Update billing status
                        String statusQuery = "UPDATE billing b SET Status = " +
                            "CASE WHEN b.PaidAmount >= b.Amount THEN 'paid' " +
                            "WHEN b.PaidAmount > 0 THEN 'pending' " +
                            "ELSE 'pending' END " +
                            "WHERE b.BillingID = ?";
                        PreparedStatement pstmt3 = conn.prepareStatement(statusQuery);
                        pstmt3.setInt(1, billingId);
                        pstmt3.executeUpdate();
                        
                        conn.commit();
                        JOptionPane.showMessageDialog(this, "Payment deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadData();
                        loadBillingIDs(); // Refresh billing IDs
                    } else {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "Failed to delete payment.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                
                conn.setAutoCommit(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewPaymentDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment to view details.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int paymentId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT p.*, b.Amount as BillingAmount, b.PaidAmount, b.Status as BillingStatus, " +
                          "b.BillingDate, a.OrderNumber, pat.FullName as PatientName, " +
                          "doc.Name as DoctorName " +
                          "FROM payment p " +
                          "JOIN billing b ON p.BillingID = b.BillingID " +
                          "JOIN appointment a ON b.AppointmentID = a.AppointmentID " +
                          "JOIN patient pat ON b.PatientID = pat.PatientID " +
                          "JOIN doctor doc ON a.DoctorID = doc.DoctorID " +
                          "WHERE p.PaymentID = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, paymentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder details = new StringBuilder();
                details.append("Payment Details:\n");
                details.append("================\n");
                details.append("Payment ID: ").append(rs.getInt("PaymentID")).append("\n");
                details.append("Billing ID: ").append(rs.getInt("BillingID")).append("\n");
                details.append("Amount: $").append(String.format("%.2f", rs.getDouble("Amount"))).append("\n");
                details.append("Method: ").append(rs.getString("Method")).append("\n");
                details.append("Status: ").append(rs.getString("Status")).append("\n");
                details.append("Transaction ID: ").append(rs.getString("TransactionID")).append("\n");
                details.append("Payment Date: ").append(rs.getTimestamp("PaymentDate")).append("\n");
                details.append("\nBilling Details:\n");
                details.append("Total Amount: $").append(String.format("%.2f", rs.getDouble("BillingAmount"))).append("\n");
                details.append("Paid Amount: $").append(String.format("%.2f", rs.getDouble("PaidAmount"))).append("\n");
                details.append("Balance: $").append(String.format("%.2f", rs.getDouble("BillingAmount") - rs.getDouble("PaidAmount"))).append("\n");
                details.append("Billing Status: ").append(rs.getString("BillingStatus")).append("\n");
                details.append("Billing Date: ").append(rs.getDate("BillingDate")).append("\n");
                details.append("Appointment #: ").append(rs.getString("OrderNumber")).append("\n");
                details.append("\nPatient: ").append(rs.getString("PatientName")).append("\n");
                details.append("Doctor: ").append(rs.getString("DoctorName")).append("\n");
                
                JOptionPane.showMessageDialog(this, details.toString(), "Payment Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading payment details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBillingIDsForDialog(JComboBox<String> comboBox) {
        comboBox.removeAllItems();
        try (Connection conn = DB.getConnection()) {
            String query = "SELECT BillingID, CONCAT('Bill #', BillingID, ' - $', Amount, ' (Paid: $', PaidAmount, ')') as BillInfo FROM billing WHERE Status != 'paid'";
            
            if ("patient".equals(role)) {
                query += " AND PatientID = (SELECT PatientID FROM Patient WHERE UserID = ?)";
            } else if ("doctor".equals(role)) {
                query += " AND PatientID IN (SELECT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))";
            }
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                comboBox.addItem(rs.getString("BillInfo"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private boolean validatePaymentInput(JComboBox<String> billingCombo, JTextField txtAmount, JTextField txtTransactionID) {
        if (billingCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a billing ID.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        if (txtAmount.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private boolean validateEditInput(JTextField txtAmount, JTextField txtTransactionID) {
        if (txtAmount.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private int extractBillingID(String billInfo) {
        // Extract BillingID from "Bill #123 - $500.00 (Paid: $100.00)" format
        try {
            String[] parts = billInfo.split(" ");
            if (parts.length >= 2) {
                return Integer.parseInt(parts[1].substring(1)); // Remove '#' prefix
            }
        } catch (Exception e) {
            return -1;
        }
        return -1;
    }
}