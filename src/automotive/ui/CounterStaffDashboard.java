package automotive.ui;

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * CounterStaffDashboard - front-desk operations interface.
 * Register customers, manage appointments, collect payments, generate bills.
 */
public class CounterStaffDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    private static final String CARD_HOME     = "HOME";
    private static final String CARD_CUSTOMERS = "CUSTOMERS";
    private static final String CARD_APPTS    = "APPOINTMENTS";
    private static final String CARD_PAYMENTS = "PAYMENTS";
    private static final String CARD_COMPLAINTS = "COMPLAINTS";

    @SuppressWarnings("this-escape")
    public CounterStaffDashboard(User user) {
        this.currentUser = user;
        setTitle("Counter Staff Dashboard - " + user.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1050, 680);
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
        mainPanel.add(UITheme.createTopPanel("Counter Staff  |  " + currentUser.getFullName(), logoutBtn), BorderLayout.NORTH);
        mainPanel.add(buildNavPanel(), BorderLayout.WEST);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(buildHomePanel(),      CARD_HOME);
        contentPanel.add(buildCustomersPanel(), CARD_CUSTOMERS);
        contentPanel.add(buildApptsPanel(),     CARD_APPTS);
        contentPanel.add(buildPaymentsPanel(),  CARD_PAYMENTS);
        contentPanel.add(buildComplaintsPanel(),CARD_COMPLAINTS);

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
            {"🏠", "Home",           CARD_HOME},
            {"👤", "Customers",      CARD_CUSTOMERS},
            {"📅", "Appointments",   CARD_APPTS},
            {"💳", "Payments",       CARD_PAYMENTS},
            {"📋", "Complaints",     CARD_COMPLAINTS},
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

    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        JLabel lbl = new JLabel("Welcome, " + currentUser.getFullName() + "! Use the menu to manage operations.");
        lbl.setFont(UITheme.FONT_HEADING); lbl.setForeground(UITheme.PRIMARY);
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    // ── CUSTOMERS PANEL ───────────────────────────────────────────────────
    private JPanel buildCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Customer Management");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"User ID", "Full Name", "Username", "Phone", "Vehicle Plate", "Vehicle Model", "Loyalty Status", "Visits"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshCustomerTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn  = UITheme.createPrimaryButton("+ Register Customer");
        JButton editBtn = UITheme.createWarningButton("Edit Details");
        JButton deleteBtn = UITheme.createDangerButton("Delete Customer");
        addBtn.addActionListener(e  -> showAddCustomerDialog(model));
        editBtn.addActionListener(e -> showEditCustomerDialog(table, model));
        deleteBtn.addActionListener(e -> deleteSelectedCustomer(table, model));
        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(deleteBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCustomerTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (User u : FileHandler.getAllUsers()) {
            if ("CUSTOMER".equals(u.getRole())) {
                Customer c = (Customer) u;
                int visits = LoyaltyService.countVisits(c.getUserId());
                model.addRow(new Object[]{
                    c.getUserId(), c.getFullName(), c.getUsername(),
                    c.getPhoneNumber(), c.getVehiclePlate(), c.getVehicleModel(),
                    LoyaltyService.getLoyaltyBadge(c.getUserId()), visits
                });
            }
        }
    }

    private void showAddCustomerDialog(DefaultTableModel model) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JTextField fnField = UITheme.createTextField(15), unField = UITheme.createTextField(15);
        JPasswordField pwField = UITheme.createPasswordField(15);
        JTextField phField = UITheme.createTextField(15), plateField = UITheme.createTextField(15);
        JTextField vehicleField = UITheme.createTextField(15);
        form.add(new JLabel("Full Name:")); form.add(fnField);
        form.add(new JLabel("Username:")); form.add(unField);
        form.add(new JLabel("Password:")); form.add(pwField);
        form.add(new JLabel("Phone:")); form.add(phField);
        form.add(new JLabel("Vehicle Plate:")); form.add(plateField);
        form.add(new JLabel("Vehicle Model:")); form.add(vehicleField);

        int res = UITheme.showFormDialog(this, form, "Register Customer");
        if (res != JOptionPane.OK_OPTION) return;

        String fn = fnField.getText().trim(), un = unField.getText().trim();
        String pw = new String(pwField.getPassword()).trim(), ph = phField.getText().trim();
        String plate = plateField.getText().trim(), vehicle = vehicleField.getText().trim();

        if (!Validation.isNotEmpty(fn) || !Validation.isNotEmpty(un) || !Validation.isValidPhone(ph)) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        String pwErr = Validation.getPasswordError(pw);
        if (!pwErr.isEmpty()) {
            JOptionPane.showMessageDialog(this, pwErr + "\n\n" + Validation.getPasswordRequirements(), "Weak Password", JOptionPane.ERROR_MESSAGE); return;
        }
        if (FileHandler.usernameExists(un)) {
            JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        Customer c = new Customer(FileHandler.generateUserId("CUSTOMER"), un, pw, fn, ph, plate, vehicle);
        FileHandler.saveUser(c);
        refreshCustomerTable(model);
        JOptionPane.showMessageDialog(this, "Customer registered.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEditCustomerDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a customer."); return; }
        String userId = (String) model.getValueAt(row, 0);
        User found = null;
        for (User u : FileHandler.getAllUsers()) { if (u.getUserId().equals(userId)) { found = u; break; } }
        if (!(found instanceof Customer)) return;
        Customer cust = (Customer) found;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JTextField fnField    = UITheme.createTextField(15);
        JTextField phField    = UITheme.createTextField(15);
        JTextField plateField = UITheme.createTextField(15);
        JTextField vehicleField = UITheme.createTextField(15);
        fnField.setText(cust.getFullName()); phField.setText(cust.getPhoneNumber());
        plateField.setText(cust.getVehiclePlate()); vehicleField.setText(cust.getVehicleModel());
        form.add(new JLabel("Full Name:")); form.add(fnField);
        form.add(new JLabel("Phone:")); form.add(phField);
        form.add(new JLabel("Vehicle Plate:")); form.add(plateField);
        form.add(new JLabel("Vehicle Model:")); form.add(vehicleField);

        int res = UITheme.showFormDialog(this, form, "Edit Customer");
        if (res != JOptionPane.OK_OPTION) return;

        if (!Validation.isNotEmpty(fnField.getText()) || !Validation.isValidPhone(phField.getText())) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        cust.setFullName(fnField.getText().trim()); cust.setPhoneNumber(phField.getText().trim());
        cust.setVehiclePlate(plateField.getText().trim()); cust.setVehicleModel(vehicleField.getText().trim());
        FileHandler.updateUser(cust);
        refreshCustomerTable(model);
        JOptionPane.showMessageDialog(this, "Customer updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedCustomer(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) model.getValueAt(row, 0);
        String customerName = (String) model.getValueAt(row, 1);

        for (Appointment a : FileHandler.getAllAppointments()) {
            if (userId.equals(a.getCustomerId()) && !Appointment.STATUS_CANCELLED.equals(a.getStatus())) {
                JOptionPane.showMessageDialog(this,
                    "This customer has appointment records. Cancel or complete the related appointments before deleting.",
                    "Cannot Delete", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete customer " + customerName + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            FileHandler.deleteUser(userId);
            refreshCustomerTable(model);
            JOptionPane.showMessageDialog(this, "Customer deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── APPOINTMENTS PANEL ────────────────────────────────────────────────
    private JPanel buildApptsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Appointment Management");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Customer", "Technician", "Service", "Severity", "Date", "Time", "Duration", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshApptTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn    = UITheme.createPrimaryButton("+ New Appointment");
        JButton statusBtn = UITheme.createSuccessButton("Update Status");
        JButton assignBtn = UITheme.createInfoButton("Assign Technician");
        JButton refreshBtn = UITheme.createPrimaryButton("Refresh");

        addBtn.addActionListener(e    -> showCreateApptDialog(model));
        statusBtn.addActionListener(e -> updateApptStatus(table, model));
        assignBtn.addActionListener(e -> assignTech(table, model));
        refreshBtn.addActionListener(e -> refreshApptTable(model));

        btnPanel.add(addBtn); btnPanel.add(statusBtn); btnPanel.add(assignBtn); btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshApptTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getCustomerName(), a.getTechnicianName(),
                a.getServiceType(), a.getProblemSeverity(), a.getAppointmentDate(), a.getAppointmentTime(), a.getDurationHours() + " hour(s)", a.getStatus()
            });
        }
    }

    private void showCreateApptDialog(DefaultTableModel model) {
        List<User> customers = new ArrayList<>(), techs = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) {
            if ("CUSTOMER".equals(u.getRole())) customers.add(u);
            if ("TECHNICIAN".equals(u.getRole())) techs.add(u);
        }
        if (customers.isEmpty()) { JOptionPane.showMessageDialog(this, "No customers registered."); return; }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JComboBox<String> custBox = new JComboBox<>(), techBox = new JComboBox<>(), svcBox = new JComboBox<>();
        for (User c : customers) custBox.addItem(c.getFullName() + " (" + c.getUserId() + ")");
        techBox.addItem("-- Unassigned --");
        for (User t : techs) techBox.addItem(t.getFullName() + " (" + t.getUserId() + ")");
        List<Service> services = FileHandler.getAllServices();
        for (Service s : services) {
            svcBox.addItem(s.getServiceName() + " (" + s.getCategory() + ")");
        }

        JTextField dateField  = UITheme.createTextField(15);
        JTextField timeField  = UITheme.createTextField(15);
        JTextField plateField = UITheme.createTextField(15);
        JTextField vehField   = UITheme.createTextField(15);
        JComboBox<String> severityBox = new JComboBox<>(new String[]{Appointment.SEVERITY_MINOR, Appointment.SEVERITY_MAJOR});
        JTextField durationField = UITheme.createTextField(15);
        durationField.setEditable(false);
        severityBox.addActionListener(e -> updateDurationFromSeverity(severityBox, durationField));
        updateDurationFromSeverity(severityBox, durationField);
        dateField.setToolTipText("YYYY-MM-DD"); timeField.setToolTipText("HH:MM");

        form.add(new JLabel("Customer:")); form.add(custBox);
        form.add(new JLabel("Technician:")); form.add(techBox);
        form.add(new JLabel("Service:")); form.add(svcBox);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Time (HH:MM):")); form.add(timeField);
        form.add(new JLabel("Problem Severity:")); form.add(severityBox);
        form.add(new JLabel("Duration:")); form.add(durationField);
        form.add(new JLabel("Vehicle Plate:")); form.add(plateField);
        form.add(new JLabel("Vehicle Model:")); form.add(vehField);

        int res = UITheme.showFormDialog(this, form, "Create Appointment");
        if (res != JOptionPane.OK_OPTION) return;
        if (!Validation.isValidDate(dateField.getText()) || !Validation.isValidTime(timeField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid date or time format.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        if (!Validation.isValidPlate(plateField.getText()) || !Validation.isNotEmpty(vehField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid vehicle plate and vehicle model.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }

        int custIdx = custBox.getSelectedIndex();
        if (custIdx < 0 || custIdx >= customers.size()) {
            JOptionPane.showMessageDialog(this, "Please select a customer.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        User cust = customers.get(custIdx);
        String techId = "", techName = "Unassigned";
        int tIdx = techBox.getSelectedIndex();
        if (tIdx > 0 && !techs.isEmpty()) {
            int realIdx = tIdx - 1;
            if (realIdx >= 0 && realIdx < techs.size()) {
                User t = techs.get(realIdx);
                techId = t.getUserId();
                techName = t.getFullName();
            }
        }

        int svcIdx = svcBox.getSelectedIndex();
        Service svc = (!services.isEmpty() && svcIdx >= 0 && svcIdx < services.size()) ? services.get(svcIdx) : null;
        String svcName = svc != null ? svc.getServiceName() : "General Service";
        double cost    = svc != null ? svc.getPrice() : 0;

        String severity = (String) severityBox.getSelectedItem();
        int durationHours = getDurationHoursForSeverity(severity);
        if (Validation.isNotEmpty(techId) && !isTechnicianAvailable(techId, dateField.getText().trim(),
                timeField.getText().trim(), durationHours, null)) {
            JOptionPane.showMessageDialog(this,
                "Selected technician is not available for this time slot based on the selected duration.",
                "Technician Unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Appointment a = new Appointment(
            FileHandler.generateAppointmentId(), cust.getUserId(), cust.getFullName(),
            techId, techName, svcName, severity, durationHours, dateField.getText().trim(), timeField.getText().trim(),
            Appointment.STATUS_PENDING, plateField.getText().trim(), vehField.getText().trim(),
            "", cost
        );
        FileHandler.saveAppointment(a);
        refreshApptTable(model);
        JOptionPane.showMessageDialog(this, "Appointment created: " + a.getAppointmentId(), "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateApptStatus(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }
        String id = (String) model.getValueAt(row, 0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                String[] statuses = {Appointment.STATUS_PENDING, Appointment.STATUS_IN_PROGRESS,
                                     Appointment.STATUS_COMPLETED, Appointment.STATUS_CANCELLED};
                String chosen = UITheme.showSelectionDialog(this, "Select new status:",
                    "Update Status", statuses, a.getStatus());
                if (chosen != null) { a.setStatus(chosen); FileHandler.updateAppointment(a); refreshApptTable(model); }
                return;
            }
        }
    }

    private void assignTech(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }
        String id = (String) model.getValueAt(row, 0);
        List<User> techs = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) { if ("TECHNICIAN".equals(u.getRole())) techs.add(u); }
        if (techs.isEmpty()) { JOptionPane.showMessageDialog(this, "No technicians available."); return; }
        String[] names = techs.stream().map(t -> t.getFullName() + " (" + t.getUserId() + ")").toArray(String[]::new);
        String chosen = UITheme.showSelectionDialog(this, "Select technician:",
            "Assign Technician", names, names[0]);
        if (chosen == null) return;
        int idx = Arrays.asList(names).indexOf(chosen);
        if (idx < 0 || idx >= techs.size()) {
            JOptionPane.showMessageDialog(this, "Invalid technician selection.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        User tech = techs.get(idx);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                int durationHours = a.getDurationHours();
                if (!isTechnicianAvailable(tech.getUserId(), a.getAppointmentDate(), a.getAppointmentTime(),
                        durationHours, a.getAppointmentId())) {
                    JOptionPane.showMessageDialog(this,
                        "Selected technician is not available for this appointment time slot.",
                        "Technician Unavailable", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                a.setTechnicianId(tech.getUserId()); a.setTechnicianName(tech.getFullName());
                FileHandler.updateAppointment(a); refreshApptTable(model); return;
            }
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
        if (!Validation.isNotEmpty(technicianId)) {
            return true;
        }
        try {
            java.time.LocalTime requestedStart = java.time.LocalTime.parse(startTime);
            java.time.LocalTime requestedEnd = requestedStart.plusHours(durationHours);
            for (Appointment existing : FileHandler.getAllAppointments()) {
                if (ignoredAppointmentId != null && ignoredAppointmentId.equals(existing.getAppointmentId())) {
                    continue;
                }
                if (!technicianId.equals(existing.getTechnicianId())) {
                    continue;
                }
                if (!date.equals(existing.getAppointmentDate())) {
                    continue;
                }
                if (Appointment.STATUS_COMPLETED.equals(existing.getStatus())
                        || Appointment.STATUS_CANCELLED.equals(existing.getStatus())) {
                    continue;
                }
                java.time.LocalTime existingStart = java.time.LocalTime.parse(existing.getAppointmentTime());
                java.time.LocalTime existingEnd = existingStart.plusHours(existing.getDurationHours());
                boolean overlaps = requestedStart.isBefore(existingEnd) && requestedEnd.isAfter(existingStart);
                if (overlaps) {
                    return false;
                }
            }
            return true;
        } catch (java.time.format.DateTimeParseException ex) {
            return false;
        }
    }

    // ── PAYMENTS PANEL ────────────────────────────────────────────────────
    private JPanel buildPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Billing & Payments");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Payment ID", "Appt ID", "Customer", "Amount (RM)", "Date", "Method", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshPayTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton payBtn  = UITheme.createSuccessButton("Collect Payment");
        JButton rcpBtn  = UITheme.createPrimaryButton("View Receipt");
        JButton refBtn  = UITheme.createWarningButton("Refresh");
        payBtn.addActionListener(e -> collectPaymentDialog(model));
        rcpBtn.addActionListener(e -> viewReceiptDialog(table, model));
        refBtn.addActionListener(e -> refreshPayTable(model));
        btnPanel.add(payBtn); btnPanel.add(rcpBtn); btnPanel.add(refBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshPayTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Payment p : FileHandler.getAllPayments()) {
            model.addRow(new Object[]{
                p.getPaymentId(), p.getAppointmentId(), p.getCustomerName(),
                String.format("%.2f", p.getAmount()), p.getPaymentDate(),
                p.getPaymentMethod(), p.getStatus()
            });
        }
    }

    private void collectPaymentDialog(DefaultTableModel model) {
        // Build set of already-paid appointment IDs (HashSet for O(1) lookup)
        Set<String> paid = new HashSet<>();
        for (Payment p : FileHandler.getAllPayments()) {
            if (Payment.STATUS_PAID.equals(p.getStatus())) paid.add(p.getAppointmentId());
        }

        // Only show COMPLETED, unpaid appointments
        List<Appointment> eligible = new ArrayList<>();
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (Appointment.STATUS_COMPLETED.equals(a.getStatus())
                    && !paid.contains(a.getAppointmentId())) {
                eligible.add(a);
            }
        }
        if (eligible.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No unpaid completed appointments."); return;
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        JComboBox<String> apptBox = new JComboBox<>();
        for (Appointment a : eligible) {
            apptBox.addItem(a.getAppointmentId() + " - " + a.getCustomerName());
        }
        JTextField amtField = UITheme.createTextField(15);
        // Loyalty discount label shown live as appointment is selected
        JLabel loyaltyLabel = new JLabel(" ");
        loyaltyLabel.setFont(new Font("Tahoma", java.awt.Font.BOLD, 12));
        loyaltyLabel.setForeground(new java.awt.Color(0, 133, 65));

        JComboBox<String> methodBox = new JComboBox<>(
                new String[]{Payment.METHOD_CASH, Payment.METHOD_CARD, Payment.METHOD_ONLINE});

        // Helper to refresh amount + loyalty label when selection changes
        Runnable updateLoyalty = () -> {
            int idx = apptBox.getSelectedIndex();
            if (idx < 0 || idx >= eligible.size()) return;
            Appointment sel = eligible.get(idx);
            double orig = sel.getEstimatedCost();
            boolean isLoyal = LoyaltyService.isLoyal(sel.getCustomerId());
            double finalAmt = LoyaltyService.applyDiscount(orig, sel.getCustomerId());
            amtField.setText(String.format("%.2f", finalAmt));
            if (isLoyal) {
                double saved = LoyaltyService.getDiscountAmount(orig, sel.getCustomerId());
                loyaltyLabel.setText("⭐ Loyal! 20% off — saves RM " + String.format("%.2f", saved));
            } else {
                int visits = LoyaltyService.countVisits(sel.getCustomerId());
                int remaining = LoyaltyService.LOYALTY_THRESHOLD - visits;
                loyaltyLabel.setText("Regular (" + visits + "/" + LoyaltyService.LOYALTY_THRESHOLD
                        + " visits, " + remaining + " more for loyalty)");
                loyaltyLabel.setForeground(new java.awt.Color(120, 120, 120));
            }
        };

        apptBox.addActionListener(e -> updateLoyalty.run());
        // Trigger once for initial selection
        if (!eligible.isEmpty()) updateLoyalty.run();

        form.add(new JLabel("Appointment:"));    form.add(apptBox);
        form.add(new JLabel("Loyalty Status:")); form.add(loyaltyLabel);
        form.add(new JLabel("Amount (RM):"));    form.add(amtField);
        form.add(new JLabel("Method:"));         form.add(methodBox);

        int res = UITheme.showFormDialog(this, form, "Collect Payment");
        if (res != JOptionPane.OK_OPTION) return;
        if (!Validation.isPositiveNumber(amtField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }

        int selIdx = apptBox.getSelectedIndex();
        if (selIdx < 0 || selIdx >= eligible.size()) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        Appointment appt = eligible.get(selIdx);
        String customerId = appt.getCustomerId();

        // ── Loyalty: check BEFORE saving (isBecomingLoyalNow needs old count) ──
        boolean becomingLoyalNow = LoyaltyService.isBecomingLoyalNow(customerId);
        boolean wasAlreadyLoyal  = LoyaltyService.isLoyal(customerId);

        double originalAmt  = appt.getEstimatedCost();
        double discountAmt  = LoyaltyService.getDiscountAmount(originalAmt, customerId);
        double finalAmt     = Double.parseDouble(amtField.getText().trim());

        // Save payment
        Payment payment = new Payment(
            FileHandler.generatePaymentId(), appt.getAppointmentId(),
            customerId, appt.getCustomerName(), finalAmt,
            java.time.LocalDate.now().toString(),
            (String) methodBox.getSelectedItem(), Payment.STATUS_PAID
        );
        FileHandler.savePayment(payment);

        // ── Update customer loyalty status in users.txt ───────────────────
        for (User u : FileHandler.getAllUsers()) {
            if (u instanceof Customer && u.getUserId().equals(customerId)) {
                Customer c = (Customer) u;
                int newVisitCount = LoyaltyService.countVisits(customerId); // now includes this payment
                c.setVisitCount(newVisitCount);
                c.setLoyalCustomer(newVisitCount >= LoyaltyService.LOYALTY_THRESHOLD);
                FileHandler.updateUser(c);
                break;
            }
        }

        // Save receipt (with discount fields)
        Receipt rcpt = new Receipt(
            FileHandler.generateReceiptId(), payment.getPaymentId(),
            appt.getAppointmentId(), customerId, appt.getCustomerName(),
            appt.getServiceType(), appt.getTechnicianName(),
            finalAmt, originalAmt, discountAmt, wasAlreadyLoyal,
            payment.getPaymentMethod(), java.time.LocalDate.now().toString(),
            appt.getVehiclePlate()
        );
        FileHandler.saveReceipt(rcpt);
        refreshPayTable(model);

        // ── Show congratulations if newly loyal ───────────────────────────
        if (becomingLoyalNow) {
            JOptionPane.showMessageDialog(this,
                "🎉 Congratulations! " + appt.getCustomerName()
                + " is now a LOYAL CUSTOMER!\n"
                + "They will receive 20% discount on all future services.\n\n"
                + rcpt.getFormattedReceipt(),
                "Loyalty Achieved! 🌟", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, rcpt.getFormattedReceipt(),
                "Receipt", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewReceiptDialog(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a payment."); return; }
        String payId = (String) model.getValueAt(row, 0);
        for (Receipt r : FileHandler.getAllReceipts()) {
            if (r.getPaymentId().equals(payId)) {
                JTextArea area = new JTextArea(r.getFormattedReceipt());
                area.setFont(new Font("Monospaced", Font.PLAIN, 13)); area.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "No receipt found.");
    }

    // ── COMPLAINTS PANEL ──────────────────────────────────────────────────
    private JPanel buildComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Customer Complaints");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Feedback ID", "Customer", "Appt ID", "Rating", "Type", "Date", "Message"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Reusable loader — re-reads from disk every time
        Runnable loadComplaints = () -> {
            model.setRowCount(0);
            for (Feedback f : FileHandler.getAllFeedback()) {
                if (Feedback.TYPE_COMPLAINT.equals(f.getType())) {
                    String apptDisplay = (f.getAppointmentId() == null || f.getAppointmentId().isEmpty())
                            ? "-" : f.getAppointmentId();
                    model.addRow(new Object[]{
                        f.getFeedbackId(), f.getCustomerName(), apptDisplay,
                        f.getRating(), f.getType(), f.getFeedbackDate(),
                        f.getMessage().length() > 50 ? f.getMessage().substring(0, 50) + "..." : f.getMessage()
                    });
                }
            }
        };
        loadComplaints.run();

        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);

        JButton viewBtn    = UITheme.createPrimaryButton("👁 View Details");
        JButton addBtn     = UITheme.createSuccessButton("+ Record Complaint");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        viewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a complaint to view.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String fbId = (String) model.getValueAt(row, 0);
            for (Feedback f : FileHandler.getAllFeedback()) {
                if (f.getFeedbackId().equals(fbId)) {
                    showComplaintDetails(f);
                    return;
                }
            }
        });

        addBtn.addActionListener(e -> recordComplaintDialog(model, loadComplaints));
        refreshBtn.addActionListener(e -> loadComplaints.run());

        btnPanel.add(viewBtn); btnPanel.add(addBtn); btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    /** Shows full details of a complaint in a popup dialog. */
    private void showComplaintDetails(Feedback f) {
        String apptLine = (f.getAppointmentId() == null || f.getAppointmentId().isEmpty())
                ? "-" : f.getAppointmentId();

        JPanel detail = new JPanel(new GridLayout(0, 2, 8, 10));
        detail.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        detail.add(bold("Feedback ID:"));  detail.add(new JLabel(f.getFeedbackId()));
        detail.add(bold("Type:"));         detail.add(new JLabel(f.getType()));
        detail.add(bold("Customer:"));     detail.add(new JLabel(f.getCustomerName()));
        detail.add(bold("Appointment:"));  detail.add(new JLabel(apptLine));
        detail.add(bold("Date:"));         detail.add(new JLabel(f.getFeedbackDate()));
        detail.add(bold("Rating:"));
        JLabel starLbl = new JLabel("★".repeat(f.getRating()) + "☆".repeat(Math.max(0, 5 - f.getRating())));
        starLbl.setFont(new Font("Dialog", Font.BOLD, 20));
        starLbl.setForeground(new Color(255, 180, 0));
        detail.add(starLbl);

        JTextArea msgArea = new JTextArea(f.getMessage());
        msgArea.setLineWrap(true); msgArea.setWrapStyleWord(true);
        msgArea.setEditable(false); msgArea.setRows(5);
        msgArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.add(detail, BorderLayout.NORTH);
        wrapper.add(bold("Message:"), BorderLayout.CENTER);
        wrapper.add(new JScrollPane(msgArea), BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, wrapper,
                "Complaint Details — " + f.getFeedbackId(), JOptionPane.WARNING_MESSAGE);
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY != null ? UITheme.FONT_BODY.deriveFont(Font.BOLD)
                : new Font("Tahoma", Font.BOLD, 13));
        return lbl;
    }

    private void recordComplaintDialog(DefaultTableModel model, Runnable refresh) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        List<User> customers = new ArrayList<>();
        for (User u : FileHandler.getAllUsers()) { if ("CUSTOMER".equals(u.getRole())) customers.add(u); }
        if (customers.isEmpty()) { JOptionPane.showMessageDialog(this, "No customers found."); return; }

        JComboBox<String> custBox = new JComboBox<>();
        for (User c : customers) custBox.addItem(c.getFullName() + " (" + c.getUserId() + ")");
        JTextField apptField = UITheme.createTextField(15);
        JTextArea  msgArea   = new JTextArea(3, 15);
        JTextField ratingField = UITheme.createTextField(5);

        form.add(new JLabel("Customer:"));    form.add(custBox);
        form.add(new JLabel("Appt ID:"));     form.add(apptField);
        form.add(new JLabel("Complaint:"));   form.add(new JScrollPane(msgArea));
        form.add(new JLabel("Rating (1-5):")); form.add(ratingField);

        int res = UITheme.showFormDialog(this, form, "Record Complaint");
        if (res != JOptionPane.OK_OPTION) return;
        if (!Validation.isNotEmpty(msgArea.getText())) {
            JOptionPane.showMessageDialog(this, "Complaint message required.", "Error", JOptionPane.ERROR_MESSAGE); return;
        }
        int rating = 1;
        if (Validation.isValidRating(ratingField.getText())) rating = Integer.parseInt(ratingField.getText().trim());

        User cust = customers.get(custBox.getSelectedIndex());
        Feedback f = new Feedback(FileHandler.generateFeedbackId(), cust.getUserId(), cust.getFullName(),
            apptField.getText().trim(), msgArea.getText().trim(), rating,
            java.time.LocalDate.now().toString(), Feedback.TYPE_COMPLAINT);
        FileHandler.saveFeedback(f);
        refresh.run();
        JOptionPane.showMessageDialog(this, "Complaint recorded.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmLogout() {
        int opt = JOptionPane.showConfirmDialog(this, "Logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
    }
}
