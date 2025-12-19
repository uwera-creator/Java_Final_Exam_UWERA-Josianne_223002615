package com.panel;

import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.db.DB;

public class InsurancePanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtProviderName, txtPolicyNumber, txtDeductible, txtCoverageStart, txtCoverageEnd;
    private JTextArea txtNotes;
    private JComboBox<String> cmbPatient;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnViewDetails, btnVerifyCoverage;
    private boolean isEditMode = false;
    private int currentEditInsuranceId = -1;
    private DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");

    public InsurancePanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        initializeUI();
        loadData();
        applyRoleBasedAccess();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Form panel for adding/editing insurance records
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // Table for displaying insurance records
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
            BorderFactory.createTitledBorder("Insurance Information"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        formPanel.setPreferredSize(new java.awt.Dimension(450, 550));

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
            loadPatients();
            formPanel.add(cmbPatient, gbc);
        }

        // Provider Name
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblProvider = new JLabel("Provider Name *:");
        lblProvider.setForeground(Color.BLACK);
        formPanel.add(lblProvider, gbc);
        gbc.gridx = 1;
        txtProviderName = new JTextField(20);
        txtProviderName.setForeground(Color.BLACK);
        txtProviderName.setBackground(Color.WHITE);
        txtProviderName.setToolTipText("e.g., Blue Cross, Aetna, UnitedHealthcare, etc.");
        formPanel.add(txtProviderName, gbc);

        // Policy Number
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPolicy = new JLabel("Policy Number *:");
        lblPolicy.setForeground(Color.BLACK);
        formPanel.add(lblPolicy, gbc);
        gbc.gridx = 1;
        txtPolicyNumber = new JTextField(20);
        txtPolicyNumber.setForeground(Color.BLACK);
        txtPolicyNumber.setBackground(Color.WHITE);
        formPanel.add(txtPolicyNumber, gbc);

        // Deductible
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblDeductible = new JLabel("Deductible:");
        lblDeductible.setForeground(Color.BLACK);
        formPanel.add(lblDeductible, gbc);
        gbc.gridx = 1;
        txtDeductible = new JTextField(20);
        txtDeductible.setForeground(Color.BLACK);
        txtDeductible.setBackground(Color.WHITE);
        txtDeductible.setText("0.00");
        txtDeductible.setToolTipText("Annual deductible amount");
        formPanel.add(txtDeductible, gbc);

        // Coverage Start Date
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblCoverageStart = new JLabel("Coverage Start *:");
        lblCoverageStart.setForeground(Color.BLACK);
        formPanel.add(lblCoverageStart, gbc);
        gbc.gridx = 1;
        txtCoverageStart = new JTextField(20);
        txtCoverageStart.setForeground(Color.BLACK);
        txtCoverageStart.setBackground(Color.WHITE);
        txtCoverageStart.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtCoverageStart.setToolTipText("Format: YYYY-MM-DD");
        formPanel.add(txtCoverageStart, gbc);

        // Coverage End Date
        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lblCoverageEnd = new JLabel("Coverage End:");
        lblCoverageEnd.setForeground(Color.BLACK);
        formPanel.add(lblCoverageEnd, gbc);
        gbc.gridx = 1;
        txtCoverageEnd = new JTextField(20);
        txtCoverageEnd.setForeground(Color.BLACK);
        txtCoverageEnd.setBackground(Color.WHITE);
        txtCoverageEnd.setToolTipText("Format: YYYY-MM-DD (Leave empty if ongoing)");
        formPanel.add(txtCoverageEnd, gbc);

        // Notes
        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lblNotes = new JLabel("Notes:");
        lblNotes.setForeground(Color.BLACK);
        formPanel.add(lblNotes, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        txtNotes = new JTextArea(3, 20);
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
            BorderFactory.createTitledBorder("Insurance Records"),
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
                loadSelectedInsuranceData();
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

        btnAdd = new JButton("Add Insurance");
        btnEdit = new JButton("Edit Insurance");
        btnDelete = new JButton("Delete Insurance");
        btnRefresh = new JButton("Refresh");
        btnViewDetails = new JButton("View Details");
        btnVerifyCoverage = new JButton("Verify Coverage");

        // Style buttons with black text
        styleButton(btnAdd, new Color(46, 204, 113));     // Green
        styleButton(btnEdit, new Color(52, 152, 219));    // Blue
        styleButton(btnDelete, new Color(231, 76, 60));   // Red
        styleButton(btnRefresh, new Color(149, 165, 166)); // Gray
        styleButton(btnViewDetails, new Color(155, 89, 182)); // Purple
        styleButton(btnVerifyCoverage, new Color(241, 196, 15)); // Yellow

        // Add action listeners
        btnAdd.addActionListener(e -> addInsurance());
        btnEdit.addActionListener(e -> toggleEditMode());
        btnDelete.addActionListener(e -> deleteInsurance());
        btnRefresh.addActionListener(e -> loadData());
        btnViewDetails.addActionListener(e -> viewInsuranceDetails());
        btnVerifyCoverage.addActionListener(e -> verifyCoverage());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnVerifyCoverage);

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
                btnVerifyCoverage.setEnabled(true);
                break;
                
            case "staff":
                // Can add and edit, but not delete
                btnAdd.setEnabled(true);
                btnEdit.setEnabled(true);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(true);
                btnVerifyCoverage.setEnabled(true);
                break;
                
            case "doctor":
                // Can view insurance details for their patients
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(true);
                btnVerifyCoverage.setEnabled(true);
                break;
                
            case "patient":
                // Can only view own insurance and verify coverage
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(true);
                btnVerifyCoverage.setEnabled(true);
                break;
                
            default:
                btnAdd.setEnabled(false);
                btnEdit.setEnabled(false);
                btnDelete.setEnabled(false);
                btnViewDetails.setEnabled(false);
                btnVerifyCoverage.setEnabled(false);
                break;
        }
    }

    private void loadData() {
        model.setRowCount(0);
        
        // Set column headers based on role
        Vector<String> columns = new Vector<>();
        columns.add("Insurance ID");
        columns.add("Provider Name");
        columns.add("Policy Number");
        columns.add("Deductible");
        columns.add("Coverage Period");
        columns.add("Status");
        
        if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
            columns.add("Patient Name");
        }
        
        model.setColumnIdentifiers(columns);

        try (Connection conn = DB.getConnection()) {
            StringBuilder query = new StringBuilder(
                "SELECT i.*, p.FullName as PatientName " +
                "FROM insurance i " +
                "JOIN patient p ON i.PatientID = p.PatientID " +
                "WHERE 1=1"
            );
            
            // Role-based filtering
            if ("patient".equals(role)) {
                query.append(" AND i.PatientID = (SELECT PatientID FROM patient WHERE UserID = ?)");
            } else if ("doctor".equals(role)) {
                query.append(" AND i.PatientID IN (SELECT DISTINCT PatientID FROM appointment WHERE DoctorID = (SELECT DoctorID FROM doctor WHERE UserID = ?))");
            }
            
            query.append(" ORDER BY i.CoverageStartDate DESC");
            
            PreparedStatement pstmt = conn.prepareStatement(query.toString());
            
            if ("patient".equals(role) || "doctor".equals(role)) {
                pstmt.setInt(1, userId);
            }
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("InsuranceID"));
                row.add(rs.getString("ProviderName"));
                row.add(rs.getString("PolicyNumber"));
                
                // Format deductible
                double deductible = rs.getDouble("Deductible");
                row.add(currencyFormat.format(deductible));
                
                // Format coverage period
                String startDate = new SimpleDateFormat("MM/dd/yyyy").format(rs.getDate("CoverageStartDate"));
                String endDate = rs.getDate("CoverageEndDate") != null ? 
                    new SimpleDateFormat("MM/dd/yyyy").format(rs.getDate("CoverageEndDate")) : "Ongoing";
                row.add(startDate + " to " + endDate);
                
                // Status with color coding
                String status = getCoverageStatus(rs.getDate("CoverageStartDate"), rs.getDate("CoverageEndDate"));
                row.add(status);
                
                if ("admin".equals(role) || "staff".equals(role) || "doctor".equals(role)) {
                    row.add(rs.getString("PatientName"));
                }
                
                model.addRow(row);
            }
        } catch (Exception ex) {
            showError("Error loading insurance records: " + ex.getMessage());
        }
        
        clearForm();
        resetEditMode();
    }

    private String getCoverageStatus(Date startDate, Date endDate) {
        Date today = new Date();
        
        if (today.before(startDate)) {
            return "🟡 Future";
        } else if (endDate == null || today.before(endDate)) {
            return "🟢 Active";
        } else {
            return "🔴 Expired";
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

    private void addInsurance() {
        if (!validateForm()) return;

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO insurance (PatientID, ProviderName, PolicyNumber, CoverageStartDate, CoverageEndDate, Deductible, Notes) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setInt(1, getSelectedPatientId());
            pstmt.setString(2, txtProviderName.getText().trim());
            pstmt.setString(3, txtPolicyNumber.getText().trim());
            pstmt.setString(4, txtCoverageStart.getText().trim());
            
            String coverageEnd = txtCoverageEnd.getText().trim();
            if (!coverageEnd.isEmpty()) {
                pstmt.setString(5, coverageEnd);
            } else {
                pstmt.setNull(5, java.sql.Types.DATE);
            }
            
            pstmt.setDouble(6, Double.parseDouble(txtDeductible.getText().trim()));
            
            String notes = txtNotes.getText().trim();
            if (!notes.isEmpty()) {
                pstmt.setString(7, notes);
            } else {
                pstmt.setNull(7, java.sql.Types.VARCHAR);
            }
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("create", "insurance", "Added insurance: " + txtProviderName.getText());
                
                showSuccess("Insurance record added successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error adding insurance record: " + ex.getMessage());
        }
    }

    private void toggleEditMode() {
        if (!isEditMode) {
            // Enter edit mode
            if (table.getSelectedRow() == -1) {
                showWarning("Please select an insurance record to edit.");
                return;
            }
            
            isEditMode = true;
            currentEditInsuranceId = (int) model.getValueAt(table.getSelectedRow(), 0);
            btnEdit.setText("Save Changes");
            btnEdit.setBackground(new Color(46, 204, 113)); // Green for save
            btnAdd.setEnabled(false);
            btnDelete.setEnabled(false);
            btnViewDetails.setEnabled(false);
            btnVerifyCoverage.setEnabled(false);
            
        } else {
            // Save changes
            if (validateForm()) {
                updateInsurance();
            }
        }
    }

    private void updateInsurance() {
        try (Connection conn = DB.getConnection()) {
            String sql = "UPDATE insurance SET ProviderName = ?, PolicyNumber = ?, CoverageStartDate = ?, CoverageEndDate = ?, Deductible = ?, Notes = ? WHERE InsuranceID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtProviderName.getText().trim());
            pstmt.setString(2, txtPolicyNumber.getText().trim());
            pstmt.setString(3, txtCoverageStart.getText().trim());
            
            String coverageEnd = txtCoverageEnd.getText().trim();
            if (!coverageEnd.isEmpty()) {
                pstmt.setString(4, coverageEnd);
            } else {
                pstmt.setNull(4, java.sql.Types.DATE);
            }
            
            pstmt.setDouble(5, Double.parseDouble(txtDeductible.getText().trim()));
            
            String notes = txtNotes.getText().trim();
            if (!notes.isEmpty()) {
                pstmt.setString(6, notes);
            } else {
                pstmt.setNull(6, java.sql.Types.VARCHAR);
            }
            
            pstmt.setInt(7, currentEditInsuranceId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Log the action
                logUserAction("update", "insurance", "Updated insurance ID: " + currentEditInsuranceId);
                
                showSuccess("Insurance record updated successfully!");
                loadData();
            }
            
        } catch (Exception ex) {
            showError("Error updating insurance record: " + ex.getMessage());
        }
    }

    private void deleteInsurance() {
        if (!"admin".equals(role)) {
            showWarning("Only administrators can delete insurance records.");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an insurance record to delete.");
            return;
        }

        int insuranceId = (int) model.getValueAt(selectedRow, 0);
        String providerName = model.getValueAt(selectedRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Warning: This action cannot be undone!</b><br><br>" +
            "Are you sure you want to delete insurance record:<br>" +
            "ID: <b>" + insuranceId + "</b><br>" +
            "Provider: <b>" + providerName + "</b></html>",
            "Confirm Insurance Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.getConnection()) {
                String sql = "DELETE FROM insurance WHERE InsuranceID = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, insuranceId);
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    // Log the action
                    logUserAction("delete", "insurance", "Deleted insurance ID: " + insuranceId);
                    
                    showSuccess("Insurance record deleted successfully!");
                    loadData();
                }
                
            } catch (Exception ex) {
                showError("Error deleting insurance record: " + ex.getMessage());
            }
        }
    }

    private void viewInsuranceDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an insurance record to view details.");
            return;
        }

        int insuranceId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT i.*, p.FullName as PatientName " +
                        "FROM insurance i " +
                        "JOIN patient p ON i.PatientID = p.PatientID " +
                        "WHERE i.InsuranceID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, insuranceId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String status = getCoverageStatus(rs.getDate("CoverageStartDate"), rs.getDate("CoverageEndDate"));
                String endDate = rs.getDate("CoverageEndDate") != null ? 
                    new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("CoverageEndDate")) : "Not specified";
                
                String details = "<html><b>Insurance Details</b><br><br>" +
                    "<b>Insurance ID:</b> " + rs.getInt("InsuranceID") + "<br>" +
                    "<b>Patient:</b> " + rs.getString("PatientName") + "<br>" +
                    "<b>Provider Name:</b> " + rs.getString("ProviderName") + "<br>" +
                    "<b>Policy Number:</b> " + rs.getString("PolicyNumber") + "<br>" +
                    "<b>Deductible:</b> " + currencyFormat.format(rs.getDouble("Deductible")) + "<br>" +
                    "<b>Coverage Start:</b> " + new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("CoverageStartDate")) + "<br>" +
                    "<b>Coverage End:</b> " + endDate + "<br>" +
                    "<b>Status:</b> " + status + "<br>" +
                    "<b>Notes:</b> " + (rs.getString("Notes") != null ? rs.getString("Notes") : "N/A") + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, details, "Insurance Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error loading insurance details: " + ex.getMessage());
        }
    }

    private void verifyCoverage() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an insurance record to verify coverage.");
            return;
        }

        int insuranceId = (int) model.getValueAt(selectedRow, 0);
        String providerName = model.getValueAt(selectedRow, 1).toString();
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT CoverageStartDate, CoverageEndDate FROM insurance WHERE InsuranceID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, insuranceId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Date startDate = rs.getDate("CoverageStartDate");
                Date endDate = rs.getDate("CoverageEndDate");
                Date today = new Date();
                
                String status;
                if (today.before(startDate)) {
                    status = "🟡 Future Coverage - Policy starts on " + new SimpleDateFormat("MM/dd/yyyy").format(startDate);
                } else if (endDate == null || today.before(endDate)) {
                    status = "🟢 Active Coverage - Policy is currently active";
                    if (endDate != null) {
                        status += " until " + new SimpleDateFormat("MM/dd/yyyy").format(endDate);
                    } else {
                        status += " (no end date specified)";
                    }
                } else {
                    status = "🔴 Expired Coverage - Policy ended on " + new SimpleDateFormat("MM/dd/yyyy").format(endDate);
                }
                
                String verification = "<html><b>Coverage Verification</b><br><br>" +
                    "<b>Provider:</b> " + providerName + "<br>" +
                    "<b>Verification Date:</b> " + new SimpleDateFormat("MM/dd/yyyy").format(today) + "<br>" +
                    "<b>Status:</b> " + status + "<br>" +
                    "</html>";
                
                JOptionPane.showMessageDialog(this, verification, "Coverage Verification", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error verifying coverage: " + ex.getMessage());
        }
    }

    private void loadSelectedInsuranceData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int insuranceId = (int) model.getValueAt(selectedRow, 0);
        
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT * FROM insurance WHERE InsuranceID = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, insuranceId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                txtProviderName.setText(rs.getString("ProviderName"));
                txtPolicyNumber.setText(rs.getString("PolicyNumber"));
                txtDeductible.setText(String.valueOf(rs.getDouble("Deductible")));
                txtCoverageStart.setText(new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("CoverageStartDate")));
                
                if (rs.getDate("CoverageEndDate") != null) {
                    txtCoverageEnd.setText(new SimpleDateFormat("yyyy-MM-dd").format(rs.getDate("CoverageEndDate")));
                } else {
                    txtCoverageEnd.setText("");
                }
                
                txtNotes.setText(rs.getString("Notes") != null ? rs.getString("Notes") : "");
            }
        } catch (Exception ex) {
            showError("Error loading insurance data: " + ex.getMessage());
        }
    }

    private boolean validateForm() {
        if (txtProviderName.getText().trim().isEmpty()) {
            showWarning("Provider Name is required.");
            txtProviderName.requestFocus();
            return false;
        }

        if (txtPolicyNumber.getText().trim().isEmpty()) {
            showWarning("Policy Number is required.");
            txtPolicyNumber.requestFocus();
            return false;
        }

        // Validate deductible
        if (!txtDeductible.getText().trim().isEmpty()) {
            try {
                double deductible = Double.parseDouble(txtDeductible.getText().trim());
                if (deductible < 0) {
                    showWarning("Deductible cannot be negative.");
                    txtDeductible.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                showWarning("Please enter a valid deductible amount.");
                txtDeductible.requestFocus();
                return false;
            }
        }

        // Validate coverage start date format
        if (!txtCoverageStart.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Coverage Start Date in YYYY-MM-DD format.");
            txtCoverageStart.requestFocus();
            return false;
        }

        // Validate coverage end date format if provided
        if (!txtCoverageEnd.getText().trim().isEmpty() && !txtCoverageEnd.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            showWarning("Please enter Coverage End Date in YYYY-MM-DD format.");
            txtCoverageEnd.requestFocus();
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
        txtProviderName.setText("");
        txtPolicyNumber.setText("");
        txtDeductible.setText("0.00");
        txtCoverageStart.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        txtCoverageEnd.setText("");
        txtNotes.setText("");
        table.clearSelection();
        resetEditMode();
    }

    private void resetEditMode() {
        isEditMode = false;
        currentEditInsuranceId = -1;
        btnEdit.setText("Edit Insurance");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnAdd.setEnabled(true);
        btnDelete.setEnabled("admin".equals(role));
        btnViewDetails.setEnabled(true);
        btnVerifyCoverage.setEnabled(true);
    }

    private void logUserAction(String actionType, String tableName, String details) {
        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO auditlog (UserID, ActionType, TableName, RecordID, Details, Timestamp) VALUES (?, ?, ?, ?, ?, NOW())";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, actionType);
            pstmt.setString(3, tableName);
            pstmt.setInt(4, currentEditInsuranceId);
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