 package com.panel;


import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

import com.db.DB;

public class AuditLogPanel extends JPanel {
    private int userId;
    private String role;
    private JTable table;
    private DefaultTableModel model;

    public AuditLogPanel(int userId, String role) {
        this.userId = userId;
        this.role = role;
        setLayout(new BorderLayout());
        model = new DefaultTableModel();
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[] { "LogID", "ActionType", "TableName", "Timestamp" });

        try (Connection conn = DB.getConnection()) {
            String query = "SELECT * FROM AuditLog";
            if (!"admin".equals(role)) {
                query += " WHERE UserID = ?";
            }
            PreparedStatement pstmt = conn.prepareStatement(query);
            if (!"admin".equals(role)) {
                pstmt.setInt(1, userId);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("LogID"));
                row.add(rs.getString("ActionType"));
                row.add(rs.getString("TableName"));
                row.add(rs.getTimestamp("Timestamp"));
                model.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}