package automotive.ui;

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * TechnicianDashboard - workshop operations.
 * View assigned jobs, update status, add service notes and spare parts.
 */
public class TechnicianDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    private static final String CARD_HOME     = "HOME";
    private static final String CARD_ASSIGNED = "ASSIGNED";
    private static final String CARD_HISTORY  = "HISTORY";

    @SuppressWarnings("this-escape")
    public TechnicianDashboard(User user) {
        this.currentUser = user;
        setTitle("Technician Dashboard - " + user.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(950, 650);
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
        mainPanel.add(UITheme.createTopPanel("Technician Dashboard  |  " + currentUser.getFullName(), logoutBtn), BorderLayout.NORTH);
        mainPanel.add(buildNavPanel(), BorderLayout.WEST);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(buildHomePanel(),     CARD_HOME);
        contentPanel.add(buildAssignedPanel(), CARD_ASSIGNED);
        contentPanel.add(buildHistoryPanel(),  CARD_HISTORY);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(UITheme.createBottomPanel(), BorderLayout.SOUTH);
        setContentPane(mainPanel);
        cardLayout.show(contentPanel, CARD_ASSIGNED);
    }

    private JPanel buildNavPanel() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(UITheme.SECONDARY);
        nav.setPreferredSize(new Dimension(200, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        String[][] items = {
            {"🏠", "Home",            CARD_HOME},
            {"🔧", "My Jobs",         CARD_ASSIGNED},
            {"📋", "Job History",     CARD_HISTORY},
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

        // Count my jobs
        List<Appointment> myJobs = getMyAppointments();
        long pending  = myJobs.stream().filter(a -> Appointment.STATUS_PENDING.equals(a.getStatus())).count();
        long inProg   = myJobs.stream().filter(a -> Appointment.STATUS_IN_PROGRESS.equals(a.getStatus())).count();
        long done     = myJobs.stream().filter(a -> Appointment.STATUS_COMPLETED.equals(a.getStatus())).count();

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.add(buildStatCard("⏳ Pending",     String.valueOf(pending), UITheme.WARNING));
        statsPanel.add(buildStatCard("🔄 In Progress", String.valueOf(inProg),  UITheme.ACCENT));
        statsPanel.add(buildStatCard("✅ Completed",   String.valueOf(done),    UITheme.SUCCESS));

        JLabel lbl = new JLabel("Welcome, " + currentUser.getFullName() + "!");
        lbl.setFont(UITheme.FONT_HEADING); lbl.setForeground(UITheme.PRIMARY);
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setPreferredSize(new Dimension(180, 80));
        JLabel valLbl = new JLabel(value); valLbl.setFont(new Font("Segoe UI", Font.BOLD, 24)); valLbl.setForeground(color);
        JLabel lblLbl = new JLabel(label); lblLbl.setFont(UITheme.FONT_BODY); lblLbl.setForeground(UITheme.TEXT_MUTED);
        card.add(valLbl, BorderLayout.CENTER); card.add(lblLbl, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildAssignedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("My Assigned Jobs");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Customer", "Vehicle", "Plate", "Service", "Severity", "Duration", "Date", "Status", "Notes"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshAssignedTable(model);
        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton statusBtn  = UITheme.createSuccessButton("Update Status");
        JButton notesBtn   = UITheme.createPrimaryButton("Add / View Notes");
        JButton severityBtn = UITheme.createInfoButton("Set Severity / Duration");
        JButton partsBtn   = UITheme.createSuccessButton("Add Spare Parts");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        statusBtn.addActionListener(e  -> updateJobStatus(table, model));
        notesBtn.addActionListener(e   -> addNotesToJob(table, model));
        severityBtn.addActionListener(e -> setProblemSeverity(table, model));
        partsBtn.addActionListener(e   -> addSpareParts(table, model));
        refreshBtn.addActionListener(e -> refreshAssignedTable(model));

        btnPanel.add(statusBtn); btnPanel.add(notesBtn); btnPanel.add(severityBtn); btnPanel.add(partsBtn); btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private List<Appointment> getMyAppointments() {
        List<Appointment> myJobs = new ArrayList<>();
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (currentUser.getUserId().equals(a.getTechnicianId())) myJobs.add(a);
        }
        return myJobs;
    }

    private void refreshAssignedTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : getMyAppointments()) {
            // Show PENDING and IN_PROGRESS — exclude only COMPLETED and CANCELLED
            if (Appointment.STATUS_COMPLETED.equals(a.getStatus())
                    || Appointment.STATUS_CANCELLED.equals(a.getStatus())) {
                continue;
            }
            // Show a short preview in the table; full notes via "Add / View Notes"
            String notesPreview = (a.getNotes() == null || a.getNotes().trim().isEmpty())
                    ? "-"
                    : (a.getNotes().length() > 35 ? a.getNotes().substring(0, 35) + "..." : a.getNotes());
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getCustomerName(), a.getVehicleModel(),
                a.getVehiclePlate(), a.getServiceType(), a.getProblemSeverity(),
                a.getDurationHours() + " hour(s)", a.getAppointmentDate(),
                a.getStatus(), notesPreview
            });
        }
    }

    private void updateJobStatus(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a job."); return; }
        String id = (String) model.getValueAt(row, 0);
        String[] opts = {Appointment.STATUS_PENDING, Appointment.STATUS_IN_PROGRESS, Appointment.STATUS_COMPLETED};
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                String chosen = UITheme.showSelectionDialog(this, "Select new status:",
                    "Update Status", opts, a.getStatus());
                if (chosen != null) { a.setStatus(chosen); FileHandler.updateAppointment(a); refreshAssignedTable(model); }
                return;
            }
        }
    }

    private void addNotesToJob(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a job first."); return; }
        String id = (String) model.getValueAt(row, 0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                String currentNotes = a.getNotes() == null ? "" : a.getNotes();

                JPanel form = new JPanel(new BorderLayout(0, 8));
                form.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

                // Header info
                JLabel infoLbl = new JLabel(
                    "<html><b>Job:</b> " + a.getAppointmentId()
                    + "  &nbsp; <b>Customer:</b> " + a.getCustomerName()
                    + "  &nbsp; <b>Service:</b> " + a.getServiceType() + "</html>");
                infoLbl.setFont(UITheme.FONT_BODY);

                JTextArea area = new JTextArea(currentNotes, 7, 30);
                area.setLineWrap(true); area.setWrapStyleWord(true);
                area.setFont(UITheme.FONT_BODY);
                area.setBorder(BorderFactory.createLineBorder(new Color(190, 200, 220)));

                JLabel hint = new JLabel("Edit or add notes below, then click OK to save:");
                hint.setFont(UITheme.FONT_BODY);
                hint.setForeground(new Color(100, 100, 100));

                form.add(infoLbl, BorderLayout.NORTH);
                form.add(hint, BorderLayout.CENTER);
                form.add(new JScrollPane(area), BorderLayout.SOUTH);

                int res = JOptionPane.showConfirmDialog(this, form,
                    "Add / View Notes — " + id, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (res == JOptionPane.OK_OPTION) {
                    String saved = area.getText().trim();
                    a.setNotes(saved);
                    FileHandler.updateAppointment(a);
                    // Update only the Notes cell — row stays visible, selection stays
                    String preview = saved.isEmpty() ? "-"
                            : (saved.length() > 35 ? saved.substring(0, 35) + "..." : saved);
                    model.setValueAt(preview, row, 9);
                    JOptionPane.showMessageDialog(this, "Notes saved.", "Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
        }
    }

    private void setProblemSeverity(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a job first."); return; }
        String id = (String) model.getValueAt(row, 0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                String[] options = {Appointment.SEVERITY_MINOR, Appointment.SEVERITY_MAJOR};
                String chosen = UITheme.showSelectionDialog(this,
                    "Select problem severity after inspection:",
                    "Set Severity / Duration", options,
                    Appointment.SEVERITY_MAJOR.equals(a.getProblemSeverity()) ? Appointment.SEVERITY_MAJOR : Appointment.SEVERITY_MINOR);
                if (chosen == null) return;
                a.setProblemSeverity(chosen);
                a.setDurationHours(Appointment.SEVERITY_MAJOR.equals(chosen) ? 3 : 1);
                FileHandler.updateAppointment(a);
                refreshAssignedTable(model);
                JOptionPane.showMessageDialog(this,
                    "Severity saved. Duration is now " + a.getDurationHours() + " hour(s).",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Job not found.");
    }

    private void addSpareParts(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a job."); return; }
        String id = (String) model.getValueAt(row, 0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                JTextField partField = UITheme.createTextField(20);
                int res = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Spare parts used:", partField}, "Add Spare Parts", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION && Validation.isNotEmpty(partField.getText())) {
                    // Guard null — a.getNotes() can be null if never set
                    String existing = (a.getNotes() == null || a.getNotes().trim().isEmpty())
                            ? "" : a.getNotes().trim();
                    String newEntry = "Parts: " + partField.getText().trim();
                    String combined = existing.isEmpty() ? newEntry : existing + "\n" + newEntry;
                    a.setNotes(combined);
                    FileHandler.updateAppointment(a);
                    // Update only the Notes cell — row stays visible, selection stays
                    String preview = combined.length() > 35
                            ? combined.substring(0, 35) + "..." : combined;
                    model.setValueAt(preview, row, 9);
                    JOptionPane.showMessageDialog(this, "Spare parts recorded.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }
        }
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel heading = new JLabel("Completed Job History");
        heading.setFont(UITheme.FONT_HEADING); heading.setForeground(UITheme.PRIMARY);
        panel.add(heading, BorderLayout.NORTH);

        String[] cols = {"Appt ID", "Customer", "Vehicle", "Service", "Severity", "Duration", "Date", "Notes"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshHistoryTable(model);

        JTable table = UITheme.createStyledTable(cols, new Object[0][0]);
        table.setForeground(java.awt.Color.BLACK);
        table.setModel(model);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setBackground(Color.WHITE);
        JButton viewNotesBtn = UITheme.createPrimaryButton("View Notes");
        JButton refreshBtn = UITheme.createWarningButton("Refresh");

        viewNotesBtn.addActionListener(e -> viewHistoryNotes(table, model));
        refreshBtn.addActionListener(e -> refreshHistoryTable(model));

        btnPanel.add(viewNotesBtn);
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshHistoryTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : getMyAppointments()) {
            if (Appointment.STATUS_COMPLETED.equals(a.getStatus())) {
                String notes = a.getNotes() == null || a.getNotes().trim().isEmpty()
                        ? "-"
                        : (a.getNotes().length() > 40 ? a.getNotes().substring(0, 40) + "..." : a.getNotes());
                model.addRow(new Object[]{
                    a.getAppointmentId(), a.getCustomerName(), a.getVehicleModel(),
                    a.getServiceType(), a.getProblemSeverity(), a.getDurationHours() + " hour(s)", a.getAppointmentDate(), notes
                });
            }
        }
    }

    private void viewHistoryNotes(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a completed job first.");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        for (Appointment a : FileHandler.getAllAppointments()) {
            if (a.getAppointmentId().equals(id)) {
                String notes = (a.getNotes() == null || a.getNotes().trim().isEmpty())
                        ? "No notes recorded for this job."
                        : a.getNotes();

                JTextArea area = new JTextArea(notes, 8, 35);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                area.setEditable(false);
                area.setFont(UITheme.FONT_BODY);

                JPanel details = new JPanel(new BorderLayout(0, 8));
                details.add(new JLabel("<html><b>Job:</b> " + a.getAppointmentId()
                        + " &nbsp; <b>Customer:</b> " + a.getCustomerName()
                        + " &nbsp; <b>Service:</b> " + a.getServiceType()
                        + " &nbsp; <b>Severity:</b> " + a.getProblemSeverity()
                        + " &nbsp; <b>Duration:</b> " + a.getDurationHours() + " hour(s)</html>"), BorderLayout.NORTH);
                details.add(new JScrollPane(area), BorderLayout.CENTER);

                JOptionPane.showMessageDialog(this, details,
                        "History Notes — " + a.getAppointmentId(), JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Job not found.");
    }

    private void confirmLogout() {
        int opt = JOptionPane.showConfirmDialog(this, "Logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
    }
}
