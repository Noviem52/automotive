package automotive.ui;

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * CustomerDashboard - self-service portal for vehicle owners.
 * Book appointments, track status, view receipts, submit feedback.
 */
public class CustomerDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    private static final String CARD_HOME     = "HOME";
    private static final String CARD_APPTS    = "APPOINTMENTS";
    private static final String CARD_RECEIPTS = "RECEIPTS";
    private static final String CARD_FEEDBACK = "FEEDBACK";

    @SuppressWarnings("this-escape")
    public CustomerDashboard(User user) {
        this.currentUser = user;
        setTitle("Customer Portal - " + user.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(950, 640);
        setLocationRelativeTo(null);
        initComponents();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) { confirmLogout(); }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JButton logoutBtn = UITheme.createWarningButton("Logout");
        logoutBtn.addActionListener(e -> confirmLogout());
        mainPanel.add(UITheme.createTopPanel("Customer Portal  |  " + currentUser.getFullName(), logoutBtn), BorderLayout.NORTH);
        mainPanel.add(buildNavPanel(), BorderLayout.WEST);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(buildHomePanel(),     CARD_HOME);
        contentPanel.add(buildApptsPanel(),    CARD_APPTS);
        contentPanel.add(buildReceiptsPanel(), CARD_RECEIPTS);
        contentPanel.add(buildFeedbackPanel(), CARD_FEEDBACK);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(UITheme.createBottomPanel(), BorderLayout.SOUTH);
        setContentPane(mainPanel);
        cardLayout.show(contentPanel, CARD_HOME);
    }

    private JPanel buildNavPanel() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(UITheme.SECONDARY);
        nav.setPreferredSize(new Dimension(200, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        String[][] items = {
            {"🏠", "Home",          CARD_HOME},
            {"📅", "My Appointments",CARD_APPTS},
            {"🧾", "My Receipts",   CARD_RECEIPTS},
            {"⭐", "Feedback",      CARD_FEEDBACK},
        };
        for (String[] item : items) {
            JButton btn = createNavBtn(item[0] + "  " + item[1]);
            final String card = item[2];
            btn.addActionListener(e -> cardLayout.show(contentPanel, card));
            nav.add(btn); nav.add(Box.createVerticalStrut(2));
        }
        return nav;
    }

    private JButton createNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_NAV); btn.setForeground(UITheme.TEXT_LIGHT);
        btn.setBackground(UITheme.SECONDARY); btn.setBorderPainted(false);
        btn.setFocusPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 10));
        btn.setMaximumSize(new Dimension(200, 45));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(UITheme.PRIMARY); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(UITheme.SECONDARY); }
        });
        return btn;
    }

    // ── HOME PANEL ────────────────────────────────────────────────────────
    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        List<Appointment> myAppts = getMyAppointments();
        long pending  = myAppts.stream().filter(a -> Appointment.STATUS_PENDING.equals(a.getStatus())).count();
        long inProg   = myAppts.stream().filter(a -> Appointment.STATUS_IN_PROGRESS.equals(a.getStatus())).count();
        long done     = myAppts.stream().filter(a -> Appointment.STATUS_COMPLETED.equals(a.getStatus())).count();

        JLabel greeting = new JLabel("Welcome back, " + currentUser.getFullName() + "!");
        greeting.setFont(UITheme.FONT_TITLE); greeting.setForeground(UITheme.PRIMARY);

        // Show vehicle info if available
        String vehicleInfo = "";
        if (currentUser instanceof Customer) {
            Customer c = (Customer) currentUser;
            vehicleInfo = c.getVehiclePlate() + "  |  " + c.getVehicleModel();
        }
        JLabel vehicleLbl = new JLabel("🚗  " + vehicleInfo);
        vehicleLbl.setFont(UITheme.FONT_BODY); vehicleLbl.setForeground(UITheme.TEXT_MUTED);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.add(buildStatCard("📅 Total Appts",  String.valueOf(myAppts.size()), UITheme.PRIMARY));
        statsPanel.add(buildStatCard("⏳ Pending",      String.valueOf(pending),        UITheme.WARNING));
        statsPanel.add(buildStatCard("🔄 In Progress",  String.valueOf(inProg),         UITheme.ACCENT));
        statsPanel.add(buildStatCard("✅ Completed",    String.valueOf(done),            UITheme.SUCCESS));

        // ── Loyalty banner ────────────────────────────────────────────────
        JPanel loyaltyBanner = buildLoyaltyBanner();

        JPanel topInfo = new JPanel(new GridLayout(2, 1, 5, 5));
        topInfo.setBackground(Color.WHITE);
        topInfo.add(greeting); topInfo.add(vehicleLbl);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(statsPanel,    BorderLayout.NORTH);
        centerPanel.add(loyaltyBanner, BorderLayout.CENTER);

        panel.add(topInfo,     BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Builds a coloured loyalty status banner for the customer home screen.
     * Green card for loyal customers, grey progress bar style for others.
     */
    private JPanel buildLoyaltyBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        int visits    = LoyaltyService.countVisits(currentUser.getUserId());
        boolean loyal = LoyaltyService.isLoyal(currentUser.getUserId());

        if (loyal) {
            banner.setBackground(new java.awt.Color(0, 133, 65));
            banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0, 100, 48), 2),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
            JLabel icon = new JLabel("⭐");
            icon.setFont(new Font("Dialog", Font.PLAIN, 32));
            JPanel text = new JPanel(new GridLayout(2, 1));
            text.setOpaque(false);
            JLabel title = new JLabel("LOYAL CUSTOMER  — 20% discount on every visit!");
            title.setFont(new Font("Trebuchet MS", Font.BOLD, 15));
            title.setForeground(Color.WHITE);
            JLabel sub = new JLabel("You have completed " + visits + " services with us. Thank you! ❤");
            sub.setFont(new Font("Tahoma", Font.PLAIN, 12));
            sub.setForeground(new java.awt.Color(200, 255, 200));
            text.add(title); text.add(sub);
            banner.add(icon, BorderLayout.WEST);
            banner.add(text, BorderLayout.CENTER);
        } else {
            banner.setBackground(new java.awt.Color(245, 245, 245));
            banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
            int remaining = LoyaltyService.LOYALTY_THRESHOLD - visits;
            JLabel icon = new JLabel("🔓");
            icon.setFont(new Font("Dialog", Font.PLAIN, 28));
            JPanel text = new JPanel(new GridLayout(2, 1));
            text.setOpaque(false);
            JLabel title = new JLabel("Loyalty Progress: " + visits + " / "
                    + LoyaltyService.LOYALTY_THRESHOLD + " visits");
            title.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
            title.setForeground(new java.awt.Color(60, 60, 60));
            JLabel sub = new JLabel(remaining + " more visit(s) to unlock 20% lifetime discount!");
            sub.setFont(new Font("Tahoma", Font.PLAIN, 12));
            sub.setForeground(new java.awt.Color(100, 100, 100));
            text.add(title); text.add(sub);
            banner.add(icon, BorderLayout.WEST);
            banner.add(text, BorderLayout.CENTER);
        }
        return banner;
    }

    private JPanel buildStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setPreferredSize(new Dimension(170, 80));
        JLabel valLbl = new JLabel(value); valLbl.setFont(new Font("Segoe UI", Font.BOLD, 24)); valLbl.setForeground(color);
        JLabel lblLbl = new JLabel(label); lblLbl.setFont(UITheme.FONT_BODY); lblLbl.setForeground(UITheme.TEXT_MUTED);
        card.add(valLbl, BorderLayout.CENTER); card.add(lblLbl, BorderLayout.SOUTH);
        return card;
    }

    // ── APPOINTMENTS PANEL ────────────────────────────────────────────────
    private JPanel buildApptsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("My Appointments");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Service", "Technician", "Severity", "Duration", "Date", "Time", "Status", "Cost (RM)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshMyApptTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton bookBtn   = UITheme.createPrimaryButton("+ Book Appointment");
        JButton cancelBtn = UITheme.createDangerButton("Cancel Appointment");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        bookBtn.addActionListener(e   -> showBookAppointmentDialog(model));
        cancelBtn.addActionListener(e -> cancelMyAppointment(table, model));
        refreshBtn.addActionListener(e -> refreshMyApptTable(model));

        btnPanel.add(bookBtn); btnPanel.add(cancelBtn); btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private List<Appointment> getMyAppointments() {
        List<Appointment> mine = new ArrayList<>();
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (currentUser.getUserId().equals(a.getCustomerId())) mine.add(a);
        }
        return mine;
    }

    private void refreshMyApptTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : getMyAppointments()) {
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getServiceType(), a.getTechnicianName(),
                a.getProblemSeverity(), a.getDurationHours() + " hour(s)",
                a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus(),
                String.format("%.2f", a.getEstimatedCost())
            });
        }
    }

    private void showBookAppointmentDialog(DefaultTableModel model) {
        List<Service> services = FileHandler.getAllServices();
        if (services.isEmpty()) { JOptionPane.showMessageDialog(this, "No services available. Contact staff."); return; }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JComboBox<String> svcBox = new JComboBox<>();
        for (Service s : services) svcBox.addItem(s.getServiceName() + " - RM " + String.format("%.2f", s.getPrice()));
        JTextField dateField = UITheme.createTextField(15);
        JTextField timeField = UITheme.createTextField(15);
        JTextField plateField = UITheme.createTextField(15);
        JTextField vehicleField = UITheme.createTextField(15);
        dateField.setToolTipText("YYYY-MM-DD"); timeField.setToolTipText("HH:MM");

        // Pre-fill vehicle info
        if (currentUser instanceof Customer) {
            Customer c = (Customer) currentUser;
            plateField.setText(c.getVehiclePlate());
            vehicleField.setText(c.getVehicleModel());
        }

        form.add(new JLabel("Service:")); form.add(svcBox);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Time (HH:MM):")); form.add(timeField);
        form.add(new JLabel("Vehicle Plate:")); form.add(plateField);
        form.add(new JLabel("Vehicle Model:")); form.add(vehicleField);

        int res = UITheme.showFormDialog(this, form, "Book Appointment");
        if (res != JOptionPane.OK_OPTION) return;

        if (!Validation.isValidDate(dateField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!Validation.isValidTime(timeField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid time. Use HH:MM.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }

        int svcIdx = svcBox.getSelectedIndex();
        if (services.isEmpty() || svcIdx < 0 || svcIdx >= services.size()) {
            JOptionPane.showMessageDialog(this, "No services available. Please contact staff.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        Service svc = services.get(svcIdx);
        Appointment appt = new Appointment(
            FileHandler.generateAppointmentId(),
            currentUser.getUserId(), currentUser.getFullName(),
            "", "Unassigned", svc.getServiceName(),
            dateField.getText().trim(), timeField.getText().trim(),
            Appointment.STATUS_PENDING,
            plateField.getText().trim(), vehicleField.getText().trim(),
            "", svc.getPrice()
        );
        FileHandler.saveAppointment(appt);
        refreshMyApptTable(model);
        JOptionPane.showMessageDialog(this,
            "Appointment booked!\nID: " + appt.getAppointmentId() +
            "\nStaff will assign a technician shortly.",
            "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelMyAppointment(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment to cancel."); return; }
        String apptId = (String) model.getValueAt(row, 0);
        String status = (String) model.getValueAt(row, 7);
        if (Appointment.STATUS_COMPLETED.equals(status) || Appointment.STATUS_CANCELLED.equals(status)) {
            JOptionPane.showMessageDialog(this, "Cannot cancel a " + status + " appointment.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + apptId + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (Appointment a : FileHandler.getAllAppointments()) {
                if (a.getAppointmentId().equals(apptId)) {
                    a.setStatus(Appointment.STATUS_CANCELLED);
                    FileHandler.updateAppointment(a);
                    break;
                }
            }
            refreshMyApptTable(model);
            JOptionPane.showMessageDialog(this, "Appointment cancelled.", "Done", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── RECEIPTS PANEL ────────────────────────────────────────────────────
    private JPanel buildReceiptsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("My Receipts & Payment History");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Receipt ID", "Appt ID", "Service", "Amount (RM)", "Date", "Method"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Receipt r : FileHandler.getAllReceipts()) {
            if (currentUser.getUserId().equals(r.getCustomerId())) {
                model.addRow(new Object[]{
                    r.getReceiptId(), r.getAppointmentId(), r.getServiceType(),
                    String.format("%.2f", r.getAmount()), r.getReceiptDate(), r.getPaymentMethod()
                });
            }
        }
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton viewBtn = UITheme.createPrimaryButton("View Receipt");
        viewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a receipt."); return; }
            String rcpId = (String) model.getValueAt(row, 0);
            for (Receipt r : FileHandler.getAllReceipts()) {
                if (r.getReceiptId().equals(rcpId)) {
                    JTextArea area = new JTextArea(r.getFormattedReceipt());
                    area.setFont(new Font("Monospaced", Font.PLAIN, 13)); area.setEditable(false);
                    JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }
        });
        btnPanel.add(viewBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ── FEEDBACK PANEL ────────────────────────────────────────────────────
    private JPanel buildFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Submit Feedback");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        // Feedback history table
        String[] cols = {"Feedback ID", "Appt ID", "Rating", "Type", "Date", "Message"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Feedback f : FileHandler.getAllFeedback()) {
            if (currentUser.getUserId().equals(f.getCustomerId())) {
                tableModel.addRow(new Object[]{
                    f.getFeedbackId(), f.getAppointmentId(),
                    "★".repeat(f.getRating()), f.getType(), f.getFeedbackDate(),
                    f.getMessage().length() > 50 ? f.getMessage().substring(0, 50) + "..." : f.getMessage()
                });
            }
        }
        JTable histTable = UITheme.createStyledTable(cols, new Object[0][0]);
        histTable.setModel(tableModel);
        histTable.setRowHeight(38);
        histTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        histTable.getColumnModel().getColumn(2).setCellRenderer(createStarRatingRenderer());

        // Feedback form
        JPanel formPanel = UITheme.createSectionPanel("Submit New Feedback");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8); gbc.fill = GridBagConstraints.HORIZONTAL;

        List<Appointment> completed = new ArrayList<>();
        for (Appointment a : getMyAppointments()) {
            if (Appointment.STATUS_COMPLETED.equals(a.getStatus())) completed.add(a);
        }

        JComboBox<String> apptBox = new JComboBox<>();
        apptBox.addItem("-- General Feedback --");
        for (Appointment a : completed) apptBox.addItem(a.getAppointmentId() + " - " + a.getServiceType());

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"FEEDBACK", "COMPLAINT"});
        JComboBox<String> ratingBox = new JComboBox<>(new String[]{"1 ★", "2 ★★", "3 ★★★", "4 ★★★★", "5 ★★★★★"});
        ratingBox.setSelectedIndex(4);
        ratingBox.setFont(new Font("Dialog", Font.BOLD, 18));
        ratingBox.setPreferredSize(new Dimension(220, 38));
        ratingBox.setMaximumRowCount(5);
        ratingBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(new Font("Dialog", Font.BOLD, 18));
                label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return label;
            }
        });

        JTextArea msgArea = new JTextArea(4, 20);
        msgArea.setLineWrap(true); msgArea.setWrapStyleWord(true);
        msgArea.setBorder(BorderFactory.createLineBorder(new Color(190, 200, 220)));

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Appointment:"), gbc);
        gbc.gridx = 1; formPanel.add(apptBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; formPanel.add(typeBox, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Rating:"), gbc);
        gbc.gridx = 1; formPanel.add(ratingBox, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Message:"), gbc);
        gbc.gridx = 1; formPanel.add(new JScrollPane(msgArea), gbc);

        JButton submitBtn = UITheme.createPrimaryButton("Submit Feedback");
        JButton viewBtn = UITheme.createInfoButton("View Feedback");
        JPanel feedbackBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        feedbackBtnPanel.setBackground(Color.WHITE);
        feedbackBtnPanel.add(submitBtn);
        feedbackBtnPanel.add(viewBtn);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(feedbackBtnPanel, gbc);

        viewBtn.addActionListener(e -> viewSelectedFeedback(histTable, tableModel));

        submitBtn.addActionListener(e -> {
            if (!Validation.isNotEmpty(msgArea.getText())) {
                JOptionPane.showMessageDialog(this, "Please enter a message.", "Error", JOptionPane.WARNING_MESSAGE); return;
            }
            String apptId = "";
            int aIdx = apptBox.getSelectedIndex();
            if (aIdx > 0 && !completed.isEmpty()) {
                int realIdx = aIdx - 1;
                if (realIdx >= 0 && realIdx < completed.size()) {
                    apptId = completed.get(realIdx).getAppointmentId();
                }
            }
            int rating = ratingBox.getSelectedIndex() + 1;

            Feedback f = new Feedback(FileHandler.generateFeedbackId(),
                currentUser.getUserId(), currentUser.getFullName(),
                apptId, msgArea.getText().trim(), rating,
                java.time.LocalDate.now().toString(), (String) typeBox.getSelectedItem());
            FileHandler.saveFeedback(f);
            tableModel.addRow(new Object[]{
                f.getFeedbackId(), f.getAppointmentId(), "★".repeat(rating),
                f.getType(), f.getFeedbackDate(), f.getMessage()
            });
            msgArea.setText("");
            JOptionPane.showMessageDialog(this, "Thank you for your feedback!", "Submitted", JOptionPane.INFORMATION_MESSAGE);
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(histTable), formPanel);
        split.setDividerLocation(250);
        split.setBackground(Color.WHITE);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void viewSelectedFeedback(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a feedback record to view.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String feedbackId = (String) model.getValueAt(row, 0);
        for (Feedback f : FileHandler.getAllFeedback()) {
            if (f.getFeedbackId().equals(feedbackId) && currentUser.getUserId().equals(f.getCustomerId())) {
                JTextArea area = new JTextArea(f.getMessage(), 8, 35);
                area.setEditable(false);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);

                JPanel detail = new JPanel(new BorderLayout(8, 8));
                JLabel info = new JLabel("Feedback ID: " + f.getFeedbackId()
                        + " | Appointment: " + (f.getAppointmentId().isEmpty() ? "General" : f.getAppointmentId())
                        + " | Rating: " + f.getRating() + "/5 | Type: " + f.getType());
                detail.add(info, BorderLayout.NORTH);
                detail.add(new JScrollPane(area), BorderLayout.CENTER);

                JOptionPane.showMessageDialog(this, detail, "Feedback Details", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Feedback record not found.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    private javax.swing.table.DefaultTableCellRenderer createStarRatingRenderer() {
        return new javax.swing.table.DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setFont(new Font("Dialog", Font.BOLD, 22));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground(isSelected ? Color.WHITE : UITheme.WARNING);
                return label;
            }
        };
    }

    private void confirmLogout() {
        int opt = JOptionPane.showConfirmDialog(this, "Logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
    }
}
