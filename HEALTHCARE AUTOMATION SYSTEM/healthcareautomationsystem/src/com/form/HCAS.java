package com.form;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class HCAS extends JFrame implements ActionListener {
    private static final String TITLE = "Healthcare Automation System";
    private static final Dimension FRAME_MIN_SIZE = new Dimension(1200, 800);
    
    // Modern Color Scheme
    private static final Color PRIMARY_COLOR = new Color(0, 123, 255);     // Healthcare Blue
    private static final Color SECONDARY_COLOR = new Color(40, 167, 69);   // Healthcare Green
    private static final Color ACCENT_COLOR = new Color(220, 53, 69);      // Alert Red
    private static final Color WARNING_COLOR = new Color(255, 193, 7);     // Warning Yellow
    private static final Color BG_COLOR = new Color(248, 249, 250);        // Light Gray
    private static final Color HEADER_BG = new Color(255, 255, 255);       // White
    private static final Color TAB_BG = new Color(233, 236, 239);          // Light Gray
    
    // Modern Fonts
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TAB = new Font("Segoe UI", Font.PLAIN, 13);
    
    private final JButton logoutBtn = new JButton("🚪 Logout");
    private final JButton exitBtn = new JButton("❌ Exit");
    private final JButton dashboardBtn = new JButton("📊 Dashboard");
    private final String role;
    private final int userid;
    private JTabbedPane tabs;

    public HCAS(int userid, String role) {
        this.userid = userid;
        this.role = role;
        setLookAndFeel();
        initFrame();
        buildModernHeader();
        buildModernTabs();
        finalizeLayout();
    }

    private void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
           
            // Customize TabbedPane
            UIManager.put("TabbedPane.background", TAB_BG);
            UIManager.put("TabbedPane.foreground", Color.BLACK);
            UIManager.put("TabbedPane.selected", PRIMARY_COLOR);
            UIManager.put("TabbedPane.borderHightlightColor", PRIMARY_COLOR);
            UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
           
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                // Use default
            }
        }
    }

    private void initFrame() {
        setTitle(TITLE + " - " + formatRole(role) + " Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(FRAME_MIN_SIZE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(BG_COLOR);
       
        // Set application icon
        try {
            // You can add your logo here
            // setIconImage(new ImageIcon("path/to/logo.png").getImage());
        } catch (Exception e) {
            // Use default icon
        }
    }

    private void buildModernHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));
        header.setBackground(HEADER_BG);
        header.setPreferredSize(new Dimension(getWidth(), 80));
        
        // Left side: Logo and Welcome
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(HEADER_BG);
       
        // Logo placeholder
        JLabel logoLabel = new JLabel("🏥 " + TITLE);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(PRIMARY_COLOR);
       
        JLabel welcomeLabel = new JLabel("Welcome, " + formatRole(role) + " (ID: " + userid + ")");
        welcomeLabel.setFont(FONT_SUBTITLE);
        welcomeLabel.setForeground(Color.DARK_GRAY);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(5, 20, 0, 0));
       
        leftPanel.add(logoLabel);
        leftPanel.add(welcomeLabel);
        
        // Right side: User info and buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(HEADER_BG);
       
        // Current date
        JLabel dateInfo = new JLabel(java.time.LocalDate.now().toString());
        dateInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateInfo.setForeground(Color.GRAY);
       
        // Style buttons
        styleButton(dashboardBtn, PRIMARY_COLOR);
        styleButton(logoutBtn, ACCENT_COLOR);
        styleButton(exitBtn, WARNING_COLOR);
       
        // Add action listeners
        dashboardBtn.addActionListener(this);
        logoutBtn.addActionListener(this);
        exitBtn.addActionListener(this);
       
        rightPanel.add(dateInfo);
        rightPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        rightPanel.add(dashboardBtn);
        rightPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        rightPanel.add(logoutBtn);
        rightPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        rightPanel.add(exitBtn);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BUTTON);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
       
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    private void buildModernTabs() {
        tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setFont(FONT_TAB);
        tabs.setBackground(TAB_BG);
        tabs.setForeground(Color.BLACK);
       
        // Add tab change listener
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected != null) {
                selected.revalidate();
                selected.repaint();
            }
        });
        
        // Build tabs based on role
        try {
            switch (role.toLowerCase()) {
                case "admin" -> buildAdminTabs();
                case "doctor" -> buildDoctorTabs();
                case "patient" -> buildPatientTabs();
                case "staff" -> buildStaffTabs();
                default -> throw new IllegalArgumentException("Invalid role: " + role);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading panels: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        // Style the tabs
        styleTabs();
        add(tabs, BorderLayout.CENTER);
    }

    private void styleTabs() {
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                highlight = PRIMARY_COLOR;
                lightHighlight = PRIMARY_COLOR.brighter();
                shadow = PRIMARY_COLOR.darker();
                darkShadow = PRIMARY_COLOR.darker();
                focus = PRIMARY_COLOR;
            }
            
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                            int x, int y, int w, int h, boolean isSelected) {
                if (isSelected) {
                    g.setColor(PRIMARY_COLOR);
                } else {
                    g.setColor(TAB_BG);
                }
                g.fillRect(x, y, w, h);
            }
            
            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                        int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? PRIMARY_COLOR : Color.LIGHT_GRAY);
                g.drawRect(x, y, w, h);
            }
        });
    }

    // ====================== ADMIN TABS ======================
    private void buildAdminTabs() throws Exception {
        addTabWithIcon("👤 User Management", new com.panel.UserPanel(userid, role));
        addTabWithIcon("👨‍⚕️ Doctor Management", new com.panel.DoctorPanel(userid, role));
        addTabWithIcon("👥 Patient Management", new com.panel.PatientPanel(userid, role));
        addTabWithIcon("📅 Appointments", new com.panel.AppointmentPanel(userid, role));
        addTabWithIcon("📋 Medical Records", new com.panel.MedicalRecordPanel(userid, role));
        addTabWithIcon("💊 Prescriptions", new com.panel.PrescriptionPanel(userid, role));
        addTabWithIcon("❤️ Vital Signs", new com.panel.VitalSignPanel(userid, role));
        addTabWithIcon("🧪 Lab Results", new com.panel.LabResultPanel(userid, role));
        addTabWithIcon("⚠️ Allergies", new com.panel.AllergyPanel(userid, role));
        addTabWithIcon("💊 Medications", new com.panel.MedicationPanel(userid, role));
        addTabWithIcon("⏰ Doctor Schedules", new com.panel.DoctorSchedulePanel(userid, role));
        addTabWithIcon("🧾 Billing Management", new com.panel.BillingPanel(userid, role));
        addTabWithIcon("💳 Payment Management", new com.panel.PaymentPanel(userid, role));
        addTabWithIcon("🛡️ Insurance Management", new com.panel.InsurancePanel(userid, role));
        addTabWithIcon("📊 Audit Logs", new com.panel.AuditLogPanel(userid, role));
    }

    // ====================== DOCTOR TABS ======================
    private void buildDoctorTabs() throws Exception {
        addTabWithIcon("👥 My Patients", new com.panel.PatientPanel(userid, role));
        addTabWithIcon("📅 My Appointments", new com.panel.AppointmentPanel(userid, role));
        addTabWithIcon("📋 Medical Records", new com.panel.MedicalRecordPanel(userid, role));
        addTabWithIcon("💊 Prescriptions", new com.panel.PrescriptionPanel(userid, role));
        addTabWithIcon("❤️ Vital Signs", new com.panel.VitalSignPanel(userid, role));
        addTabWithIcon("🧪 Lab Results", new com.panel.LabResultPanel(userid, role));
        addTabWithIcon("⏰ My Schedule", new com.panel.DoctorSchedulePanel(userid, role));
    }

    // ====================== PATIENT TABS ======================
    private void buildPatientTabs() throws Exception {
        addTabWithIcon("👤 My Profile", new com.panel.UserPanel(userid, role));
        addTabWithIcon("📅 My Appointments", new com.panel.AppointmentPanel(userid, role));
        addTabWithIcon("📋 My Medical Records", new com.panel.MedicalRecordPanel(userid, role));
        addTabWithIcon("❤️ My Vital Signs", new com.panel.VitalSignPanel(userid, role));
        addTabWithIcon("🧪 My Lab Results", new com.panel.LabResultPanel(userid, role));
        addTabWithIcon("⚠️ My Allergies", new com.panel.AllergyPanel(userid, role));
        addTabWithIcon("🧾 My Billing", new com.panel.BillingPanel(userid, role));
        addTabWithIcon("🛡️ My Insurance", new com.panel.InsurancePanel(userid, role));
    }

    // ====================== STAFF TABS ======================
    private void buildStaffTabs() throws Exception {
        addTabWithIcon("👥 Patient Management", new com.panel.PatientPanel(userid, role));
        addTabWithIcon("👨‍⚕️ Doctor Management", new com.panel.DoctorPanel(userid, role));
        addTabWithIcon("📅 Appointments", new com.panel.AppointmentPanel(userid, role));
        addTabWithIcon("🧾 Billing", new com.panel.BillingPanel(userid, role));
        addTabWithIcon("💳 Payments", new com.panel.PaymentPanel(userid, role));
        addTabWithIcon("🛡️ Insurance", new com.panel.InsurancePanel(userid, role));
    }

    private void addTabWithIcon(String title, JPanel panel) {
        tabs.addTab(title, panel);
       
        // Set tooltip
        int lastIndex = tabs.getTabCount() - 1;
        tabs.setToolTipTextAt(lastIndex, getTabTooltip(title));
    }

    private String getTabTooltip(String title) {
        return switch (title) {
            case "👤 User Management", "👤 My Profile" -> "Manage user accounts and profiles";
            case "👨‍⚕️ Doctor Management" -> "Manage doctor information and assignments";
            case "👥 Patient Management", "👥 My Patients" -> "Manage patient information and records";
            case "📅 Appointments", "📅 My Appointments" -> "Schedule and manage appointments";
            case "📋 Medical Records", "📋 My Medical Records" -> "View and manage medical records";
            case "💊 Prescriptions" -> "Create and manage prescriptions";
            case "❤️ Vital Signs", "❤️ My Vital Signs" -> "Record and view vital signs";
            case "🧪 Lab Results", "🧪 My Lab Results" -> "View laboratory test results";
            case "⚠️ Allergies", "⚠️ My Allergies" -> "Record and manage allergy information";
            case "💊 Medications" -> "Manage medication inventory";
            case "⏰ Doctor Schedules", "⏰ My Schedule" -> "Manage doctor availability and schedules";
            case "🧾 Billing Management", "🧾 My Billing", "🧾 Billing" -> "Manage billing and invoices";
            case "💳 Payment Management", "💳 Payments" -> "Process and track payments";
            case "🛡️ Insurance Management", "🛡️ My Insurance", "🛡️ Insurance" -> "Manage insurance information";
            case "📊 Audit Logs" -> "View system audit logs and activities";
            default -> title + " management";
        };
    }

    private void finalizeLayout() {
        // Add status bar
        add(createStatusBar(), BorderLayout.SOUTH);
       
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        statusBar.setBackground(Color.WHITE);
       
        JLabel statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(Color.DARK_GRAY);
       
        JLabel versionLabel = new JLabel("Healthcare Automation System v3.0");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versionLabel.setForeground(Color.GRAY);
       
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(versionLabel, BorderLayout.EAST);
       
        return statusBar;
    }

    private String formatRole(String role) {
        return switch (role.toLowerCase()) {
            case "admin" -> "Administrator";
            case "doctor" -> "Doctor";
            case "patient" -> "Patient";
            case "staff" -> "Staff";
            default -> role;
        };
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            showDashboard();
        } else if (e.getSource() == logoutBtn) {
            performLogout();
        } else if (e.getSource() == exitBtn) {
            performExit();
        }
    }

    private void showDashboard() {
        // Remove all tabs and show welcome panel
        if (tabs.getTabCount() > 0) {
            tabs.removeAll();
            showWelcomePanel();
        }
    }

    private void showWelcomePanel() {
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel welcomeLabel = new JLabel(
            "<html><center>" +
            "<h1 style='color: " + toHex(PRIMARY_COLOR) + "; font-size: 36px; margin-bottom: 20px;'>🏥 Welcome to HCAS</h1>" +
            "<h2 style='color: black; font-size: 28px; margin-bottom: 30px;'>" + formatRole(role) + " Dashboard</h2>" +
            "<div style='margin: 40px 0;'>" +
            "<div style='background: #f8f9fa; padding: 25px; border-radius: 10px; border-left: 5px solid " + toHex(PRIMARY_COLOR) + ";'>" +
            "<p style='font-size: 18px; color: black; margin: 10px 0;'>" +
            "<b>👤 User ID:</b> " + userid + "</p>" +
            "<p style='font-size: 18px; color: black; margin: 10px 0;'>" +
            "<b>🎯 Role:</b> " + role.toUpperCase() + "</p>" +
            "</div>" +
            "<p style='font-size: 16px; color: #666; margin-top: 30px; line-height: 1.6;'>" +
            "Select a tab from above to access different features of the Healthcare Automation System." +
            "</p>" +
            "</div>" +
            "</center></html>",
            SwingConstants.CENTER
        );
        
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        tabs.addTab("Dashboard", welcomePanel);
        tabs.setSelectedIndex(0);
    }

    private String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "<html><div style='text-align: center;'>" +
            "<b>Logout Confirmation</b><br><br>" +
            "Are you sure you want to logout?<br>" +
            "You will be returned to the login screen." +
            "</div></html>",
            "Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
       
        if (choice == JOptionPane.YES_OPTION) {
            // Create new login form
            SwingUtilities.invokeLater(() -> {
                new LoginForm();
            });
            // Close current HCAS window
            dispose();
        }
    }

    private void performExit() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "<html><div style='text-align: center;'>" +
            "<b>Exit Confirmation</b><br><br>" +
            "Are you sure you want to exit the application?<br>" +
            "Any unsaved changes will be lost." +
            "</div></html>",
            "Exit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
       
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}