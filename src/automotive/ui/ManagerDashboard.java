package automotive.ui;

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * ManagerDashboard - full management interface.
 * Supports user management, appointments, services, payments, and reports.
 */
public class ManagerDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Content panel names
    private static final String CARD_HOME     = "HOME";
    private static final String CARD_USERS    = "USERS";
    private static final String CARD_SERVICES = "SERVICES";
    private static final String CARD_APPTS    = "APPOINTMENTS";
    private static final String CARD_PAYMENTS = "PAYMENTS";
    private static final String CARD_FEEDBACK = "FEEDBACK";
    private static final String CARD_REPORTS  = "REPORTS";

    @SuppressWarnings("this-escape")
    public ManagerDashboard(User user) {
        this.currentUser = user;
        setTitle("Manager Dashboard - " + user.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        initComponents();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmLogout();
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // ── Top bar ────────────────────────────────────────────────────
        JButton logoutBtn = UITheme.createWarningButton("Logout");
        logoutBtn.addActionListener(e -> confirmLogout());
        JPanel topPanel = UITheme.createTopPanel(
            "APU Automotive Service Center  —  Manager  |  " + currentUser.getFullName(), logoutBtn);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ── Left navigation ────────────────────────────────────────────
        JPanel navPanel = buildNavPanel();
        mainPanel.add(navPanel, BorderLayout.WEST);

        // ── Content area (CardLayout) ──────────────────────────────────
        cardLayout  = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        contentPanel.add(buildHomePanel(),     CARD_HOME);
        contentPanel.add(buildUsersPanel(),    CARD_USERS);
        contentPanel.add(buildServicesPanel(), CARD_SERVICES);
        contentPanel.add(buildApptsPanel(),    CARD_APPTS);
        contentPanel.add(buildPaymentsPanel(), CARD_PAYMENTS);
        contentPanel.add(buildFeedbackPanel(), CARD_FEEDBACK);
        contentPanel.add(buildReportsPanel(),  CARD_REPORTS);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(UITheme.createBottomPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
        cardLayout.show(contentPanel, CARD_HOME);
    }

    /** Builds the left navigation menu */
    private JPanel buildNavPanel() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(UITheme.SECONDARY);
        nav.setPreferredSize(new Dimension(200, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[][] items = {
            {"🏠", "Home",         CARD_HOME},
            {"👥", "Users",        CARD_USERS},
            {"🔧", "Services",     CARD_SERVICES},
            {"📅", "Appointments", CARD_APPTS},
            {"💳", "Payments",     CARD_PAYMENTS},
            {"💬", "Feedback",     CARD_FEEDBACK},
            {"📊", "Reports",      CARD_REPORTS},
        };

        for (String[] item : items) {
            JButton btn = createNavButton(item[0] + "  " + item[1]);
            final String card = item[2];
            btn.addActionListener(e -> cardLayout.show(contentPanel, card));
            nav.add(btn);
            nav.add(Box.createVerticalStrut(2));
        }
        return nav;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_NAV);
        btn.setForeground(UITheme.TEXT_LIGHT);
        btn.setBackground(UITheme.SECONDARY);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

    // ──────────────────── HOME PANEL ─────────────────────────────────────

    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // ── Welcome banner ────────────────────────────────────────────
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(15, 15, 15));
        banner.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JLabel welcome = new JLabel("APU AUTOMOTIVE SERVICE CENTER  —  Manager Overview");
        welcome.setFont(new Font("Trebuchet MS", Font.BOLD, 18));
        welcome.setForeground(new Color(200, 200, 200));

        JLabel subWelcome = new JLabel("Logged in as: " + currentUser.getFullName() + "  |  " + java.time.LocalDate.now());
        subWelcome.setFont(new Font("Tahoma", Font.PLAIN, 12));
        subWelcome.setForeground(new Color(160, 160, 160));

        banner.add(welcome,    BorderLayout.CENTER);
        banner.add(subWelcome, BorderLayout.SOUTH);

        // Dual stripe
        JPanel stripes = new JPanel(new GridLayout(2, 1));
        stripes.setPreferredSize(new Dimension(0, 6));
        JPanel ys = new JPanel(); ys.setBackground(new Color(200, 200, 200));
        JPanel gs = new JPanel(); gs.setBackground(new Color(60, 60, 60));
        stripes.add(ys); stripes.add(gs);
        banner.add(stripes, BorderLayout.NORTH);

        panel.add(banner, BorderLayout.NORTH);

        // ── Live stats row ────────────────────────────────────────────
        List<Appointment> appts = FileHandler.getAllAppointments();
        List<Payment>     pays  = FileHandler.getAllPayments();
        List<User>        users = FileHandler.getAllUsers();

        long pending   = appts.stream().filter(a -> Appointment.STATUS_PENDING.equals(a.getStatus())).count();
        long inProg    = appts.stream().filter(a -> Appointment.STATUS_IN_PROGRESS.equals(a.getStatus())).count();
        long completed = appts.stream().filter(a -> Appointment.STATUS_COMPLETED.equals(a.getStatus())).count();
        double revenue = pays.stream().filter(p -> Payment.STATUS_PAID.equals(p.getStatus()))
                            .mapToDouble(Payment::getAmount).sum();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setBackground(Color.WHITE);
        statsRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        statsRow.add(buildStatTile("📅", "Appointments", String.valueOf(appts.size()),
            "Total bookings in system", new Color(40, 40, 40), new Color(245, 245, 245)));
        statsRow.add(buildStatTile("⏳", "Pending",       String.valueOf(pending),
            "Awaiting technician assignment", new Color(80, 80, 80), new Color(235, 235, 235)));
        statsRow.add(buildStatTile("🔄", "In Progress",  String.valueOf(inProg),
            "Currently being serviced", new Color(100, 100, 100), new Color(230, 230, 230)));
        statsRow.add(buildStatTile("✅", "Completed",    String.valueOf(completed),
            "Jobs successfully finished", new Color(60, 60, 60), new Color(240, 240, 240)));

        // ── Feature description cards (bottom half) ───────────────────
        JPanel featureGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        featureGrid.setBackground(Color.WHITE);
        featureGrid.setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));

        featureGrid.add(buildFeatureCard("👥  User Management",
            "Register, edit and remove Managers, Staff, Technicians and Customers with role-based access control.",
            new Color(30, 30, 30), new Color(230, 230, 230)));

        featureGrid.add(buildFeatureCard("🔧  Service Pricing",
            "Set and update prices for all automotive services. Changes take effect immediately system-wide.",
            new Color(60, 60, 60), new Color(235, 235, 235)));

        featureGrid.add(buildFeatureCard("📅  Appointments",
            "Create new appointments, assign technicians and track status from Pending → In Progress → Completed.",
            new Color(90, 90, 90), new Color(240, 240, 240)));

        featureGrid.add(buildFeatureCard("💳  Payments & Receipts",
            "Collect payments via Cash, Card or Online. Auto-generate printable receipts upon payment confirmation.",
            new Color(50, 50, 50), new Color(245, 245, 245)));

        featureGrid.add(buildFeatureCard("💬  Customer Feedback",
            "View all submitted feedback and complaints. Star ratings (1–5) help measure service quality.",
            new Color(70, 70, 70), new Color(238, 238, 238)));

        featureGrid.add(buildFeatureCard("📊  Reports",
            "Generate Summary, Revenue and Appointment reports to analyse business performance over time.",
            new Color(80, 80, 80), new Color(235, 235, 235)));

        // Revenue banner
        JPanel revBanner = new JPanel(new BorderLayout());
        revBanner.setBackground(new Color(40, 40, 40));
        revBanner.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        JLabel revLabel = new JLabel("💰  TOTAL REVENUE COLLECTED:   RM " + String.format("%,.2f", revenue));
        revLabel.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
        revLabel.setForeground(new Color(220, 220, 220));
        JLabel userCountLabel = new JLabel("Total Users: " + users.size() + "   |   Technicians: " +
            users.stream().filter(u -> "TECHNICIAN".equals(u.getRole())).count() +
            "   |   Customers: " + users.stream().filter(u -> "CUSTOMER".equals(u.getRole())).count());
        userCountLabel.setFont(new Font("Tahoma", Font.PLAIN, 11));
        userCountLabel.setForeground(new Color(160, 160, 160));
        revBanner.add(revLabel, BorderLayout.CENTER);
        revBanner.add(userCountLabel, BorderLayout.SOUTH);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setBackground(Color.WHITE);
        centre.add(statsRow,    BorderLayout.NORTH);
        centre.add(featureGrid, BorderLayout.CENTER);
        centre.add(revBanner,   BorderLayout.SOUTH);

        panel.add(centre, BorderLayout.CENTER);
        return panel;
    }

    /** Big stat tile with icon, large number, label, description */
    private JPanel buildStatTile(String icon, String label, String value, String desc, Color textColor, Color bgColor) {
        JPanel tile = new JPanel(new BorderLayout(0, 4));
        tile.setBackground(bgColor);
        tile.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(textColor, 2),
            BorderFactory.createEmptyBorder(14, 16, 12, 16)
        ));

        JLabel iconNum = new JLabel(icon + "  " + value);
        iconNum.setFont(new Font("Trebuchet MS", Font.BOLD, 30));
        iconNum.setForeground(textColor);

        JLabel lblName = new JLabel(label);
        lblName.setFont(new Font("Trebuchet MS", Font.BOLD, 13));
        lblName.setForeground(textColor);

        JLabel descLbl = new JLabel("<html><i>" + desc + "</i></html>");
        descLbl.setFont(new Font("Tahoma", Font.PLAIN, 10));
        descLbl.setForeground(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 180));

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(lblName);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(descLbl);

        tile.add(iconNum,   BorderLayout.NORTH);
        tile.add(textStack, BorderLayout.CENTER);
        return tile;
    }

    /** Feature description card with color-coded heading and body */
    private JPanel buildFeatureCard(String title, String description, Color titleColor, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(titleColor, 2),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        // Left color bar
        JPanel bar = new JPanel();
        bar.setBackground(titleColor);
        bar.setPreferredSize(new Dimension(5, 0));

        JLabel titleLbl = new JLabel("<html><b>" + title + "</b></html>");
        titleLbl.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        titleLbl.setForeground(titleColor);

        JLabel descLbl = new JLabel("<html><p style='width:180px;font-size:11px;'>" + description + "</p></html>");
        descLbl.setFont(new Font("Tahoma", Font.PLAIN, 11));
        descLbl.setForeground(new Color(50, 50, 50));

        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setOpaque(false);
        content.add(titleLbl, BorderLayout.NORTH);
        content.add(descLbl,  BorderLayout.CENTER);

        card.add(bar,     BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setPreferredSize(new Dimension(220, 90));
        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(color);
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(UITheme.FONT_BODY);
        lblLabel.setForeground(UITheme.TEXT_MUTED);
        card.add(valLabel, BorderLayout.CENTER);
        card.add(lblLabel, BorderLayout.SOUTH);
        return card;
    }

    // ──────────────────── USERS PANEL ────────────────────────────────────

    private JPanel buildUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("User Management");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        // Table
        String[] cols = {"User ID", "Username", "Full Name", "Phone", "Role"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshUserTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);
        JScrollPane scroll = new JScrollPane(table);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn  = UITheme.createPrimaryButton("+ Add User");
        JButton editBtn = UITheme.createWarningButton("Edit");
        JButton delBtn  = UITheme.createDangerButton("Delete");

        addBtn.addActionListener(e -> showAddUserDialog(model));
        editBtn.addActionListener(e -> showEditUserDialog(table, model));
        delBtn.addActionListener(e -> deleteSelectedUser(table, model));

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);
        panel.add(scroll,   BorderLayout.CENTER);
        return panel;
    }

    private void refreshUserTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (User u : FileHandler.getAllUsers()) {
            model.addRow(new Object[]{ u.getUserId(), u.getUsername(),
                                       u.getFullName(), u.getPhoneNumber(), u.getRole() });
        }
    }

    private void showAddUserDialog(DefaultTableModel model) {
        // GridBagLayout so each row is natural height — hint doesn't stretch other rows
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 2, 4);
        g.anchor = GridBagConstraints.WEST;

        JTextField     fnField = UITheme.createTextField(20);
        JTextField     unField = UITheme.createTextField(20);
        JPasswordField pwField = UITheme.createPasswordField(20);
        JTextField     phField = UITheme.createTextField(20);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"MANAGER","COUNTER_STAFF","TECHNICIAN","CUSTOMER"});
        UITheme.styleComboBox(roleBox);
        roleBox.setMaximumRowCount(4);
        roleBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font("Tahoma", Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return lbl;
            }
        });

        Font labelFont = new Font("Tahoma", Font.BOLD, 13);
        Font hintFont  = new Font("Tahoma", Font.ITALIC, 10);
        Color hintColor = new Color(140, 140, 140);

        // Helper to add one label + field row
        int[] row = {0};
        java.util.function.BiConsumer<String, JComponent> addRow = (lbl, field) -> {
            g.gridx = 0; g.gridy = row[0]; g.weightx = 0; g.fill = GridBagConstraints.NONE;
            g.insets = new Insets(6, 4, 2, 8);
            JLabel l = new JLabel(lbl); l.setFont(labelFont);
            form.add(l, g);
            g.gridx = 1; g.weightx = 1.0; g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(6, 0, 2, 4);
            form.add(field, g);
            row[0]++;
        };

        addRow.accept("Full Name:", fnField);
        addRow.accept("Username:",  unField);
        addRow.accept("Password:",  pwField);

        // Hint row — tight under password, no label on left
        JLabel pwHint = new JLabel("<html><i>Min 8 chars &nbsp;·&nbsp; A–Z &nbsp;·&nbsp; a–z"
                + " &nbsp;·&nbsp; one of: ! @ # $</i></html>");
        pwHint.setFont(hintFont);
        pwHint.setForeground(hintColor);
        g.gridx = 1; g.gridy = row[0]++; g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 4, 4);
        form.add(pwHint, g);

        addRow.accept("Phone:",     phField);
        addRow.accept("Role:",      roleBox);

        int result = UITheme.showFormDialog(this, form, "Add New User");
        if (result != JOptionPane.OK_OPTION) return;

        String fn = fnField.getText().trim(), un = unField.getText().trim();
        String pw = new String(pwField.getPassword()).trim(), ph = phField.getText().trim();
        String role = (String) roleBox.getSelectedItem();

        if (!Validation.isNotEmpty(fn) || !Validation.isNotEmpty(un)) {
            JOptionPane.showMessageDialog(this, "Full name and username cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String pwError = Validation.getPasswordError(pw);
        if (!pwError.isEmpty()) {
            JOptionPane.showMessageDialog(this, pwError + "\n\n" + Validation.getPasswordRequirements(), "Weak Password", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!Validation.isValidPhone(ph)) {
            JOptionPane.showMessageDialog(this, "Invalid phone number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (FileHandler.usernameExists(un)) {
            JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Use role-specific ID: M001, S001, T001, C001
        String id = FileHandler.generateUserId(role);
        User user;
        switch (role) {
            case "MANAGER":      user = new Manager(id, un, pw, fn, ph); break;
            case "COUNTER_STAFF":user = new CounterStaff(id, un, pw, fn, ph); break;
            case "TECHNICIAN":   user = new Technician(id, un, pw, fn, ph); break;
            default:             user = new Customer(id, un, pw, fn, ph); break;
        }
        FileHandler.saveUser(user);
        refreshUserTable(model);
        JOptionPane.showMessageDialog(this, "User added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEditUserDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a user to edit."); return; }
        String userId = (String) model.getValueAt(row, 0);
        User found = null;
        for (User u : FileHandler.getAllUsers()) {
            if (u.getUserId().equals(userId)) { found = u; break; }
        }
        if (found == null) return;
        final User user = found;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JTextField fnField = UITheme.createTextField(15);
        JTextField phField = UITheme.createTextField(15);
        JPasswordField pwField = UITheme.createPasswordField(15);
        fnField.setText(user.getFullName());
        phField.setText(user.getPhoneNumber());
        pwField.setText(user.getPassword());

        form.add(new JLabel("Full Name:")); form.add(fnField);
        form.add(new JLabel("Phone:"));    form.add(phField);
        form.add(new JLabel("New Password:")); form.add(pwField);

        int result = UITheme.showFormDialog(this, form, "Edit User");
        if (result != JOptionPane.OK_OPTION) return;

        String fn = fnField.getText().trim(), ph = phField.getText().trim();
        String pw = new String(pwField.getPassword()).trim();

        if (!Validation.isNotEmpty(fn) || !Validation.isValidPhone(ph) || !Validation.isValidPassword(pw)) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        user.setFullName(fn);
        user.setPhoneNumber(ph);
        user.setPassword(pw);
        FileHandler.updateUser(user);
        refreshUserTable(model);
        JOptionPane.showMessageDialog(this, "User updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedUser(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a user to delete."); return; }
        String userId = (String) model.getValueAt(row, 0);
        if (userId.equals(currentUser.getUserId())) {
            JOptionPane.showMessageDialog(this, "Cannot delete your own account.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this user?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteUser(userId);
            refreshUserTable(model);
            JOptionPane.showMessageDialog(this, "User deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ──────────────────── SERVICES PANEL ─────────────────────────────────

    private JPanel buildServicesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Service Price Management");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Service ID", "Name", "Description", "Price (RM)", "Category"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshServiceTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn  = UITheme.createPrimaryButton("+ Add Service");
        JButton editBtn = UITheme.createWarningButton("Edit Price");
        JButton delBtn  = UITheme.createDangerButton("Delete");

        addBtn.addActionListener(e  -> showAddServiceDialog(model));
        editBtn.addActionListener(e -> showEditServiceDialog(table, model));
        delBtn.addActionListener(e  -> deleteSelectedService(table, model));

        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(delBtn);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshServiceTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Service s : FileHandler.getAllServices()) {
            model.addRow(new Object[]{ s.getServiceId(), s.getServiceName(),
                s.getDescription(), String.format("%.2f", s.getPrice()), s.getCategory() });
        }
    }

    private void showAddServiceDialog(DefaultTableModel model) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JTextField nameField = UITheme.createTextField(15);
        JTextField descField = UITheme.createTextField(15);
        JTextField priceField = UITheme.createTextField(15);
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Inspection", "Maintenance", "Repair", "General"});

        form.add(new JLabel("Service Name:")); form.add(nameField);
        form.add(new JLabel("Description:"));  form.add(descField);
        form.add(new JLabel("Price (RM):"));   form.add(priceField);
        form.add(new JLabel("Category:"));     form.add(catBox);

        int result = UITheme.showFormDialog(this, form, "Add Service");
        if (result != JOptionPane.OK_OPTION) return;

        if (!Validation.isNotEmpty(nameField.getText()) || !Validation.isPositiveNumber(priceField.getText())) {
            JOptionPane.showMessageDialog(this, "Name and valid price required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = FileHandler.generateServiceId();
        Service s = new Service(id, nameField.getText().trim(), descField.getText().trim(),
                                Double.parseDouble(priceField.getText().trim()),
                                (String) catBox.getSelectedItem());
        FileHandler.saveService(s);
        refreshServiceTable(model);
        JOptionPane.showMessageDialog(this, "Service added.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEditServiceDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a service to edit."); return; }
        String svcId = (String) model.getValueAt(row, 0);
        Service found = null;
        for (Service s : FileHandler.getAllServices()) {
            if (s.getServiceId().equals(svcId)) { found = s; break; }
        }
        if (found == null) return;
        final Service svc = found;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JTextField priceField = UITheme.createTextField(15);
        JTextField descField  = UITheme.createTextField(15);
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Inspection", "Maintenance", "Repair", "General"});
        priceField.setText(String.valueOf(svc.getPrice()));
        descField.setText(svc.getDescription());
        catBox.setSelectedItem(svc.getCategory());

        form.add(new JLabel("New Price (RM):")); form.add(priceField);
        form.add(new JLabel("Description:"));    form.add(descField);
        form.add(new JLabel("Category:"));       form.add(catBox);

        int result = UITheme.showFormDialog(this, form, "Edit Service");
        if (result != JOptionPane.OK_OPTION) return;

        if (!Validation.isPositiveNumber(priceField.getText())) {
            JOptionPane.showMessageDialog(this, "Enter a valid price.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        svc.setPrice(Double.parseDouble(priceField.getText().trim()));
        svc.setDescription(descField.getText().trim());
        svc.setCategory((String) catBox.getSelectedItem());
        FileHandler.updateService(svc);
        refreshServiceTable(model);
        JOptionPane.showMessageDialog(this, "Service updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedService(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a service to delete."); return; }
        String svcId = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this service?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteService(svcId);
            refreshServiceTable(model);
        }
    }

    // ──────────────────── APPOINTMENTS PANEL ─────────────────────────────

    private JPanel buildApptsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Appointment Management");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Customer", "Technician", "Service", "Severity", "Date", "Time", "Duration", "Status", "Cost (RM)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshApptTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn    = UITheme.createPrimaryButton("+ New Appointment");
        JButton statusBtn = UITheme.createSuccessButton("Update Status");
        JButton assignBtn = UITheme.createInfoButton("Assign Technician");
        JButton delBtn    = UITheme.createDangerButton("Cancel");
        JButton refreshBtn = UITheme.createPrimaryButton("Refresh");

        addBtn.addActionListener(e    -> showCreateAppointmentDialog(model));
        statusBtn.addActionListener(e -> updateAppointmentStatus(table, model));
        assignBtn.addActionListener(e -> assignTechnicianDialog(table, model));
        delBtn.addActionListener(e    -> cancelAppointment(table, model));
        refreshBtn.addActionListener(e -> refreshApptTable(model));

        btnPanel.add(addBtn); btnPanel.add(statusBtn); btnPanel.add(assignBtn);
        btnPanel.add(delBtn); btnPanel.add(refreshBtn);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshApptTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getCustomerName(), a.getTechnicianName(),
                a.getServiceType(), a.getProblemSeverity(), a.getAppointmentDate(), a.getAppointmentTime(),
                a.getDurationHours() + " hour(s)", a.getStatus(), String.format("%.2f", a.getEstimatedCost())
            });
        }
    }

    private void showCreateAppointmentDialog(DefaultTableModel model) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));

        // Customer selector
        List<User> customers = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) { if ("CUSTOMER".equals(u.getRole())) customers.add(u); }
        if (customers.isEmpty()) { JOptionPane.showMessageDialog(this, "No customers registered."); return; }
        JComboBox<String> custBox = new JComboBox<>();
        for (User c : customers) custBox.addItem(c.getFullName() + " (" + c.getUserId() + ")");

        // Technician selector
        List<User> techs = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) { if ("TECHNICIAN".equals(u.getRole())) techs.add(u); }
        JComboBox<String> techBox = new JComboBox<>();
        techBox.addItem("-- Unassigned --");
        for (User t : techs) techBox.addItem(t.getFullName() + " (" + t.getUserId() + ")");

        // Service selector
        List<Service> services = FileHandler.getAllServices();
        JComboBox<String> svcBox = new JComboBox<>();
        for (Service s : services) {
            svcBox.addItem(s.getServiceName() + " (" + s.getCategory() + ") - RM " + s.getPrice());
        }

        JTextField dateField = UITheme.createTextField(15);
        JTextField timeField = UITheme.createTextField(15);
        JTextField plateField = UITheme.createTextField(15);
        JTextField vehicleField = UITheme.createTextField(15);
        JComboBox<String> severityBox = new JComboBox<>(new String[]{Appointment.SEVERITY_MINOR, Appointment.SEVERITY_MAJOR});
        JTextField durationField = UITheme.createTextField(15);
        durationField.setEditable(false);
        severityBox.addActionListener(e -> updateDurationFromSeverity(severityBox, durationField));
        updateDurationFromSeverity(severityBox, durationField);
        dateField.setToolTipText("YYYY-MM-DD");
        timeField.setToolTipText("HH:MM");

        form.add(new JLabel("Customer:")); form.add(custBox);
        form.add(new JLabel("Technician:")); form.add(techBox);
        form.add(new JLabel("Service:")); form.add(svcBox);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Time (HH:MM):")); form.add(timeField);
        form.add(new JLabel("Problem Severity:")); form.add(severityBox);
        form.add(new JLabel("Duration:")); form.add(durationField);
        form.add(new JLabel("Vehicle Plate:")); form.add(plateField);
        form.add(new JLabel("Vehicle Model:")); form.add(vehicleField);

        int result = UITheme.showFormDialog(this, form, "Create Appointment");
        if (result != JOptionPane.OK_OPTION) return;

        if (!Validation.isValidDate(dateField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!Validation.isValidTime(timeField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid time. Use HH:MM.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }

        int custIdx = custBox.getSelectedIndex();
        if (custIdx < 0 || custIdx >= customers.size()) {
            JOptionPane.showMessageDialog(this, "Please select a customer.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        User cust = customers.get(custIdx);

        String techId = "", techName = "Unassigned";
        int techIdx = techBox.getSelectedIndex();
        if (techIdx > 0 && !techs.isEmpty()) {
            int realIdx = techIdx - 1;
            if (realIdx >= 0 && realIdx < techs.size()) {
                User tech = techs.get(realIdx);
                techId   = tech.getUserId();
                techName = tech.getFullName();
            }
        }

        int svcIdx = svcBox.getSelectedIndex();
        if (services.isEmpty() || svcIdx < 0 || svcIdx >= services.size()) {
            JOptionPane.showMessageDialog(this, "No services available. Please add a service first.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        Service svc = services.get(svcIdx);

        String id = FileHandler.generateAppointmentId();
        String severity = (String) severityBox.getSelectedItem();
        int durationHours = getDurationHoursForSeverity(severity);
        if (Validation.isNotEmpty(techId) && !isTechnicianAvailable(techId, dateField.getText().trim(),
                timeField.getText().trim(), durationHours, null)) {
            JOptionPane.showMessageDialog(this,
                "Selected technician is not available for this time slot based on the selected duration.",
                "Technician Unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Appointment appt = new Appointment(
            id, cust.getUserId(), cust.getFullName(),
            techId, techName, svc.getServiceName(),
            severity, durationHours, dateField.getText().trim(), timeField.getText().trim(),
            Appointment.STATUS_PENDING,
            plateField.getText().trim(), vehicleField.getText().trim(),
            "", svc.getPrice()
        );
        FileHandler.saveAppointment(appt);
        refreshApptTable(model);
        JOptionPane.showMessageDialog(this, "Appointment created: " + id, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateAppointmentStatus(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }
        String apptId = (String) model.getValueAt(row, 0);
        Appointment found = null;
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(apptId)) { found = a; break; }
        }
        if (found == null) return;
        final Appointment appt = found;

        String[] statuses = {Appointment.STATUS_PENDING, Appointment.STATUS_IN_PROGRESS,
                             Appointment.STATUS_COMPLETED, Appointment.STATUS_CANCELLED};
        String chosen = UITheme.showSelectionDialog(this, "Select new status:",
            "Update Status", statuses, appt.getStatus());
        if (chosen == null) return;
        appt.setStatus(chosen);
        FileHandler.updateAppointment(appt);
        refreshApptTable(model);
    }

    private void assignTechnicianDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }
        String apptId = (String) model.getValueAt(row, 0);
        Appointment found = null;
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(apptId)) { found = a; break; }
        }
        if (found == null) return;
        final Appointment appt = found;

        List<User> techs = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) { if ("TECHNICIAN".equals(u.getRole())) techs.add(u); }
        if (techs.isEmpty()) { JOptionPane.showMessageDialog(this, "No technicians available."); return; }

        String[] techNames = techs.stream().map(t -> t.getFullName() + " (" + t.getUserId() + ")").toArray(String[]::new);
        String chosen = UITheme.showSelectionDialog(this, "Select technician:",
            "Assign Technician", techNames, techNames[0]);
        if (chosen == null) return;

        int idx = Arrays.asList(techNames).indexOf(chosen);
        if (idx < 0 || idx >= techs.size()) {
            JOptionPane.showMessageDialog(this, "Invalid technician selection.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        User tech = techs.get(idx);
        int durationHours = appt.getDurationHours();
        if (!isTechnicianAvailable(tech.getUserId(), appt.getAppointmentDate(), appt.getAppointmentTime(),
                durationHours, appt.getAppointmentId())) {
            JOptionPane.showMessageDialog(this,
                "Selected technician is not available for this appointment time slot.",
                "Technician Unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }
        appt.setTechnicianId(tech.getUserId());
        appt.setTechnicianName(tech.getFullName());
        FileHandler.updateAppointment(appt);
        refreshApptTable(model);
        JOptionPane.showMessageDialog(this, "Technician assigned.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelAppointment(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }
        String apptId = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + apptId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (Appointment a : FileHandler.getAllAppointments()) {
                if (a.getAppointmentId().equals(apptId)) {
                    a.setStatus(Appointment.STATUS_CANCELLED);
                    FileHandler.updateAppointment(a);
                    break;
                }
            }
            refreshApptTable(model);
        }
    }

    private void updateDurationFromSeverity(JComboBox<String> severityBox, JTextField durationField) {
        String severity = severityBox.getSelectedItem() == null ? Appointment.SEVERITY_MINOR : severityBox.getSelectedItem().toString();
        durationField.setText(getDurationHoursForSeverity(severity) + " hour(s)");
    }

    private int getDurationHoursForSeverity(String severity) {
        return Appointment.SEVERITY_MAJOR.equals(severity) ? 3 : 1;
    }

    private boolean isTechnicianAvailable(String technicianId, String date, String startTime,
                                          int durationHours, String ignoredAppointmentId) {
        if (!Validation.isNotEmpty(technicianId)) return true;
        try {
            java.time.LocalTime requestedStart = java.time.LocalTime.parse(startTime);
            java.time.LocalTime requestedEnd = requestedStart.plusHours(durationHours);
            for (Appointment existing : FileHandler.getAllAppointments()) {
                if (ignoredAppointmentId != null && ignoredAppointmentId.equals(existing.getAppointmentId())) continue;
                if (!technicianId.equals(existing.getTechnicianId())) continue;
                if (!date.equals(existing.getAppointmentDate())) continue;
                if (Appointment.STATUS_COMPLETED.equals(existing.getStatus())
                        || Appointment.STATUS_CANCELLED.equals(existing.getStatus())) continue;

                java.time.LocalTime existingStart = java.time.LocalTime.parse(existing.getAppointmentTime());
                java.time.LocalTime existingEnd = existingStart.plusHours(existing.getDurationHours());
                boolean overlaps = requestedStart.isBefore(existingEnd) && requestedEnd.isAfter(existingStart);
                if (overlaps) return false;
            }
            return true;
        } catch (java.time.format.DateTimeParseException ex) {
            return false;
        }
    }

    // ──────────────────── PAYMENTS PANEL ─────────────────────────────────

    private JPanel buildPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Payment & Receipt Management");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Payment ID", "Appt ID", "Customer", "Amount (RM)", "Date", "Method", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshPaymentTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton payBtn     = UITheme.createSuccessButton("Collect Payment");
        JButton receiptBtn = UITheme.createPrimaryButton("View Receipt");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        payBtn.addActionListener(e     -> showCollectPaymentDialog(model));
        receiptBtn.addActionListener(e -> viewReceiptDialog(table, model));
        refreshBtn.addActionListener(e -> refreshPaymentTable(model));

        btnPanel.add(payBtn); btnPanel.add(receiptBtn); btnPanel.add(refreshBtn);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshPaymentTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Payment p : FileHandler.getAllPayments()) {
            model.addRow(new Object[]{
                p.getPaymentId(), p.getAppointmentId(), p.getCustomerName(),
                String.format("%.2f", p.getAmount()), p.getPaymentDate(),
                p.getPaymentMethod(), p.getStatus()
            });
        }
    }

    private void showCollectPaymentDialog(DefaultTableModel model) {
        // Only show completed and unpaid appointments
        List<Appointment> eligible = new ArrayList<>();
        Set<String> paidAppts = new HashSet<>();
        for (Payment p : FileHandler.getAllPayments()) {
            if (Payment.STATUS_PAID.equals(p.getStatus())) paidAppts.add(p.getAppointmentId());
        }
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (Appointment.STATUS_COMPLETED.equals(a.getStatus()) && !paidAppts.contains(a.getAppointmentId())) {
                eligible.add(a);
            }
        }
        if (eligible.isEmpty()) { JOptionPane.showMessageDialog(this, "No unpaid completed appointments."); return; }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JComboBox<String> apptBox = new JComboBox<>();
        for (Appointment a : eligible) apptBox.addItem(a.getAppointmentId() + " - " + a.getCustomerName());
        JTextField amountField = UITheme.createTextField(15);
        JLabel loyaltyLabel = new JLabel(" ");
        loyaltyLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
        JComboBox<String> methodBox = new JComboBox<>(new String[]{Payment.METHOD_CASH, Payment.METHOD_CARD, Payment.METHOD_ONLINE});

        Runnable updateLoyalty = () -> {
            int idx = apptBox.getSelectedIndex();
            if (idx < 0 || idx >= eligible.size()) return;
            Appointment selected = eligible.get(idx);
            double originalAmount = selected.getEstimatedCost();
            double finalAmount = LoyaltyService.applyDiscount(originalAmount, selected.getCustomerId());
            amountField.setText(String.format("%.2f", finalAmount));

            if (LoyaltyService.isLoyal(selected.getCustomerId())) {
                double saved = LoyaltyService.getDiscountAmount(originalAmount, selected.getCustomerId());
                loyaltyLabel.setForeground(new java.awt.Color(0, 133, 65));
                loyaltyLabel.setText("⭐ Loyal! 20% off — saves RM " + String.format("%.2f", saved));
            } else {
                int visits = LoyaltyService.countVisits(selected.getCustomerId());
                int remaining = LoyaltyService.LOYALTY_THRESHOLD - visits;
                loyaltyLabel.setForeground(new java.awt.Color(120, 120, 120));
                loyaltyLabel.setText("Regular (" + visits + "/" + LoyaltyService.LOYALTY_THRESHOLD
                        + " visits, " + remaining + " more for loyalty)");
            }
        };

        apptBox.addActionListener(e -> updateLoyalty.run());
        if (!eligible.isEmpty()) updateLoyalty.run();

        form.add(new JLabel("Appointment:")); form.add(apptBox);
        form.add(new JLabel("Loyalty Status:")); form.add(loyaltyLabel);
        form.add(new JLabel("Amount (RM):")); form.add(amountField);
        form.add(new JLabel("Payment Method:")); form.add(methodBox);

        int result = UITheme.showFormDialog(this, form, "Collect Payment");
        if (result != JOptionPane.OK_OPTION) return;
        if (!Validation.isPositiveNumber(amountField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }

        int idx = apptBox.getSelectedIndex();
        if (idx < 0 || idx >= eligible.size()) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        Appointment appt = eligible.get(idx);
        String customerId = appt.getCustomerId();
        boolean becomingLoyalNow = LoyaltyService.isBecomingLoyalNow(customerId);
        boolean wasAlreadyLoyal  = LoyaltyService.isLoyal(customerId);

        double originalAmount = appt.getEstimatedCost();
        double discountAmount = LoyaltyService.getDiscountAmount(originalAmount, customerId);
        double finalAmount = Double.parseDouble(amountField.getText().trim());

        String payId = FileHandler.generatePaymentId();
        Payment payment = new Payment(payId, appt.getAppointmentId(), customerId,
            appt.getCustomerName(), finalAmount,
            java.time.LocalDate.now().toString(), (String) methodBox.getSelectedItem(), Payment.STATUS_PAID);
        FileHandler.savePayment(payment);

        for (User u : FileHandler.getAllUsers()) {
            if (u instanceof Customer && u.getUserId().equals(customerId)) {
                Customer c = (Customer) u;
                int newVisitCount = LoyaltyService.countVisits(customerId);
                c.setVisitCount(newVisitCount);
                c.setLoyalCustomer(newVisitCount >= LoyaltyService.LOYALTY_THRESHOLD);
                FileHandler.updateUser(c);
                break;
            }
        }

        // Generate loyalty-aware receipt
        String rcpId = FileHandler.generateReceiptId();
        Receipt receipt = new Receipt(rcpId, payId, appt.getAppointmentId(), customerId,
            appt.getCustomerName(), appt.getServiceType(), appt.getTechnicianName(),
            finalAmount, originalAmount, discountAmount, wasAlreadyLoyal,
            payment.getPaymentMethod(), java.time.LocalDate.now().toString(),
            appt.getVehiclePlate());
        FileHandler.saveReceipt(receipt);

        refreshPaymentTable(model);
        if (becomingLoyalNow) {
            JOptionPane.showMessageDialog(this,
                "🎉 Congratulations! " + appt.getCustomerName()
                + " is now a LOYAL CUSTOMER!\n"
                + "They will receive 20% discount on all future services.\n\n"
                + receipt.getFormattedReceipt(),
                "Loyalty Achieved! 🌟", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, receipt.getFormattedReceipt(),
                "Receipt - " + rcpId, JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewReceiptDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a payment."); return; }
        String payId = (String) model.getValueAt(row, 0);
        for (Receipt r : FileHandler.getAllReceipts()) {
            if (r.getPaymentId().equals(payId)) {
                JTextArea area = new JTextArea(r.getFormattedReceipt());
                area.setFont(new Font("Monospaced", Font.PLAIN, 13));
                area.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "No receipt found for this payment.");
    }

    // ──────────────────── FEEDBACK PANEL ─────────────────────────────────

    private JPanel buildFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Customer Feedback & Complaints");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Feedback ID", "Customer", "Appt ID", "Rating", "Type", "Date", "Message"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Helper lambda to reload the table from disk
        Runnable loadTable = () -> {
            model.setRowCount(0);
            for (Feedback f : FileHandler.getAllFeedback()) {
                // Fix: show dash for general feedback (empty appointment ID)
                String apptDisplay = (f.getAppointmentId() == null || f.getAppointmentId().isEmpty())
                        ? "-" : f.getAppointmentId();
                model.addRow(new Object[]{
                    f.getFeedbackId(), f.getCustomerName(), apptDisplay,
                    "★".repeat(f.getRating()), f.getType(), f.getFeedbackDate(),
                    f.getMessage().length() > 40 ? f.getMessage().substring(0, 40) + "..." : f.getMessage()
                });
            }
        };
        loadTable.run();

        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);
        table.setRowHeight(38);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setCellRenderer(createStarRatingRenderer());

        // ── Button bar ────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);

        JButton viewBtn    = UITheme.createPrimaryButton("👁 View Details");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        viewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a feedback entry to view.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Fetch the actual Feedback object using ID in column 0
            String fbId = (String) model.getValueAt(row, 0);
            for (Feedback f : FileHandler.getAllFeedback()) {
                if (f.getFeedbackId().equals(fbId)) {
                    showFeedbackDetails(f);
                    return;
                }
            }
        });

        refreshBtn.addActionListener(e -> loadTable.run());

        btnPanel.add(viewBtn);
        btnPanel.add(refreshBtn);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Shows a full-detail popup for a single feedback entry.
     * Handles general feedback (no appointment) gracefully with a dash.
     */
    private void showFeedbackDetails(Feedback f) {
        String apptLine = (f.getAppointmentId() == null || f.getAppointmentId().isEmpty())
                ? "-  (General Feedback)" : f.getAppointmentId();
        String stars = "★".repeat(f.getRating()) + "☆".repeat(Math.max(0, 5 - f.getRating()));

        JPanel detail = new JPanel(new GridLayout(0, 2, 8, 10));
        detail.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        detail.add(makeLabel("Feedback ID:", true));  detail.add(makeLabel(f.getFeedbackId(), false));
        detail.add(makeLabel("Type:", true));          detail.add(makeLabel(f.getType(), false));
        detail.add(makeLabel("Customer:", true));      detail.add(makeLabel(f.getCustomerName(), false));
        detail.add(makeLabel("Appointment:", true));   detail.add(makeLabel(apptLine, false));
        detail.add(makeLabel("Date:", true));          detail.add(makeLabel(f.getFeedbackDate(), false));
        detail.add(makeLabel("Rating:", true));
        JLabel starLbl = new JLabel(stars);
        starLbl.setFont(new Font("Dialog", Font.BOLD, 20));
        starLbl.setForeground(UITheme.WARNING);
        detail.add(starLbl);

        JTextArea msgArea = new JTextArea(f.getMessage());
        msgArea.setLineWrap(true); msgArea.setWrapStyleWord(true);
        msgArea.setEditable(false); msgArea.setRows(5);
        msgArea.setFont(UITheme.FONT_BODY);
        msgArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.add(detail, BorderLayout.NORTH);
        wrapper.add(new JLabel("Message:"), BorderLayout.CENTER);
        wrapper.add(new JScrollPane(msgArea), BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, wrapper,
                "Feedback Details — " + f.getFeedbackId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private JLabel makeLabel(String text, boolean bold) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bold ? UITheme.FONT_BODY.deriveFont(Font.BOLD) : UITheme.FONT_BODY);
        return lbl;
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

    // ──────────────────── REPORTS PANEL ──────────────────────────────────

    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("System Reports");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        JTextArea reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setBackground(UITheme.PANEL_BG);

        JScrollPane scroll = new JScrollPane(reportArea);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton summaryBtn = UITheme.createPrimaryButton("Summary Report");
        JButton revenueBtn = UITheme.createSuccessButton("Revenue Report");
        JButton apptBtn    = UITheme.createWarningButton("Appointment Report");

        summaryBtn.addActionListener(e -> reportArea.setText(generateSummaryReport()));
        revenueBtn.addActionListener(e -> reportArea.setText(generateRevenueReport()));
        apptBtn.addActionListener(e    -> reportArea.setText(generateAppointmentReport()));

        JButton loyalBtn = UITheme.createInfoButton("⭐ Loyal Customers");
        loyalBtn.addActionListener(e -> reportArea.setText(generateLoyalCustomerReport()));

        btnPanel.add(summaryBtn); btnPanel.add(revenueBtn); btnPanel.add(apptBtn); btnPanel.add(loyalBtn);
        reportArea.setText(generateSummaryReport());

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private String generateSummaryReport() {
        List<User> users     = FileHandler.getAllUsers();
        List<Appointment> appts = FileHandler.getAllAppointments();
        List<Payment> pays   = FileHandler.getAllPayments();

        long managers = users.stream().filter(u -> "MANAGER".equals(u.getRole())).count();
        long staff    = users.stream().filter(u -> "COUNTER_STAFF".equals(u.getRole())).count();
        long techs    = users.stream().filter(u -> "TECHNICIAN".equals(u.getRole())).count();
        long custs    = users.stream().filter(u -> "CUSTOMER".equals(u.getRole())).count();
        long pending  = appts.stream().filter(a -> Appointment.STATUS_PENDING.equals(a.getStatus())).count();
        long inProg   = appts.stream().filter(a -> Appointment.STATUS_IN_PROGRESS.equals(a.getStatus())).count();
        long done     = appts.stream().filter(a -> Appointment.STATUS_COMPLETED.equals(a.getStatus())).count();
        double rev    = pays.stream().filter(p -> Payment.STATUS_PAID.equals(p.getStatus())).mapToDouble(Payment::getAmount).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("         AUTOMOTIVE SERVICE CENTER REPORT         \n");
        sb.append("         Generated: ").append(java.time.LocalDate.now()).append("\n");
        sb.append("==================================================\n\n");
        sb.append("USER SUMMARY\n");
        sb.append("  Managers     : ").append(managers).append("\n");
        sb.append("  Counter Staff: ").append(staff).append("\n");
        sb.append("  Technicians  : ").append(techs).append("\n");
        sb.append("  Customers    : ").append(custs).append("\n");
        sb.append("  Total        : ").append(users.size()).append("\n\n");
        sb.append("APPOINTMENT SUMMARY\n");
        sb.append("  Total        : ").append(appts.size()).append("\n");
        sb.append("  Pending      : ").append(pending).append("\n");
        sb.append("  In Progress  : ").append(inProg).append("\n");
        sb.append("  Completed    : ").append(done).append("\n\n");
        sb.append("FINANCIAL SUMMARY\n");
        sb.append("  Total Revenue: RM ").append(String.format("%.2f", rev)).append("\n");
        sb.append("==================================================\n");
        return sb.toString();
    }

    private String generateRevenueReport() {
        List<Payment> pays = FileHandler.getAllPayments();
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("             REVENUE REPORT                       \n");
        sb.append("==================================================\n\n");
        double total = 0;
        for (Payment p : pays) {
            if (Payment.STATUS_PAID.equals(p.getStatus())) {
                sb.append(p.getPaymentId()).append("  ").append(p.getCustomerName())
                  .append("  RM ").append(String.format("%.2f", p.getAmount()))
                  .append("  [").append(p.getPaymentDate()).append("]\n");
                total += p.getAmount();
            }
        }
        sb.append("--------------------------------------------------\n");
        sb.append("TOTAL REVENUE: RM ").append(String.format("%.2f", total)).append("\n");
        sb.append("==================================================\n");
        return sb.toString();
    }

    private String generateAppointmentReport() {
        List<Appointment> appts = FileHandler.getAllAppointments();
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("           APPOINTMENT REPORT                     \n");
        sb.append("==================================================\n\n");
        for (Appointment a : appts) {
            sb.append("ID: ").append(a.getAppointmentId())
              .append("  Customer: ").append(a.getCustomerName())
              .append("  Service: ").append(a.getServiceType())
              .append("  Date: ").append(a.getAppointmentDate())
              .append("  Status: ").append(a.getStatus()).append("\n");
        }
        sb.append("==================================================\n");
        return sb.toString();
    }

    /**
     * Generates a loyal customer report using LoyaltyService.
     *
     * OOP CONCEPT: MODULARITY + HashMap usage
     * All loyalty logic is delegated to LoyaltyService — ManagerDashboard
     * only formats the output. The HashMap from buildVisitCountMap() gives
     * O(1) per-customer lookup instead of scanning payments for every customer.
     */
    private String generateLoyalCustomerReport() {
        
        java.util.HashMap<String, Integer> visitMap = LoyaltyService.buildVisitCountMap();

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("          LOYAL CUSTOMER REPORT                   \n");
        sb.append("  Threshold: ").append(LoyaltyService.LOYALTY_THRESHOLD)
          .append(" visits | Discount: ").append((int) LoyaltyService.LOYALTY_DISCOUNT_PCT).append("%\n");
        sb.append("==================================================\n\n");

        sb.append(String.format("%-12s %-22s %-8s %-10s%n",
                "Customer ID", "Name", "Visits", "Status"));
        sb.append("--------------------------------------------------\n");

        int loyalCount = 0;
        for (User u : FileHandler.getAllUsers()) {
            if (!"CUSTOMER".equals(u.getRole())) continue;
            int visits = visitMap.getOrDefault(u.getUserId(), 0);
            String status = visits >= LoyaltyService.LOYALTY_THRESHOLD ? "⭐ LOYAL" : "Regular";
            if (visits >= LoyaltyService.LOYALTY_THRESHOLD) loyalCount++;
            sb.append(String.format("%-12s %-22s %-8d %-10s%n",
                    u.getUserId(), u.getFullName(), visits, status));
        }

        sb.append("\n==================================================\n");
        sb.append("Total Loyal Customers: ").append(loyalCount).append("\n");
        double totalDiscountGiven = 0;
        for (Receipt r : FileHandler.getAllReceipts()) {
            totalDiscountGiven += r.getDiscountAmount();
        }
        sb.append(String.format("Total Discount Given : RM %.2f%n", totalDiscountGiven));
        sb.append("==================================================\n");
        return sb.toString();
    }

    private void confirmLogout() {
        int opt = JOptionPane.showConfirmDialog(this, "Logout and return to login?", "Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
