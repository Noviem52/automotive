package automotive.ui;

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;


/**
 * RegisterFrame - allows new customers to create an account.
 * Features inline red validation messages under each field.
 */
public class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private JFrame parentFrame;
    private JTextField     fullNameField, usernameField, phoneField, plateField, vehicleField;
    private JPasswordField passwordField, confirmPassField;
    private JComboBox<String> roleCombo;

    // Inline error labels
    private JLabel fullNameError, usernameError, passwordError, confirmError;
    private JLabel phoneError, plateError, vehicleError;

    @SuppressWarnings("this-escape")
    public RegisterFrame(JFrame parent) {
        this.parentFrame = parent;
        setTitle("Register - Automotive Service Center");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 680);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (parentFrame != null) parentFrame.setVisible(true);
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // ── Header ───────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(new Color(0, 133, 65));
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("Create New Account");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        header.add(title);

        // ── Form ─────────────────────────────────────────────────────────
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 5, 0, 5);

        int row = 0;

        // Role
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        formPanel.add(makeLabel("Register As:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        roleCombo = new JComboBox<>(new String[]{"CUSTOMER"});
        roleCombo.setFont(UITheme.FONT_BODY);
        formPanel.add(roleCombo, gbc);
        row++;

        // Full Name
        row = addFieldRow(formPanel, gbc, row, "Full Name:", fullNameField = UITheme.createTextField(18), null);
        fullNameError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, fullNameError);

        // Username
        row = addFieldRow(formPanel, gbc, row, "Username:", usernameField = UITheme.createTextField(18), null);
        usernameError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, usernameError);

        // Password
        row = addFieldRow(formPanel, gbc, row, "Password:", passwordField = UITheme.createPasswordField(18),
                "<html>Min 8 chars &nbsp;·&nbsp; uppercase (A–Z) &nbsp;·&nbsp; lowercase (a–z)<br>"
                + "Must include at least one symbol: &nbsp;<b>! &nbsp;@ &nbsp;# &nbsp;$</b></html>");
        passwordError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, passwordError);

        // Confirm Password
        row = addFieldRow(formPanel, gbc, row, "Confirm Password:", confirmPassField = UITheme.createPasswordField(18), null);
        confirmError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, confirmError);

        // Phone
        row = addFieldRow(formPanel, gbc, row, "Phone Number:", phoneField = UITheme.createTextField(18), "e.g. 0123456789  (10-11 digits, numbers only)");
        phoneError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, phoneError);

        // Vehicle Plate
        row = addFieldRow(formPanel, gbc, row, "Vehicle Plate:", plateField = UITheme.createTextField(18), "e.g. WXX 1234");
        plateError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, plateError);

        // Vehicle Model
        row = addFieldRow(formPanel, gbc, row, "Vehicle Model:", vehicleField = UITheme.createTextField(18), "e.g. Toyota Vios 2020");
        vehicleError = makeErrorLabel();
        addErrorRow(formPanel, gbc, row++, vehicleError);

        // Buttons
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 5, 5, 5);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton registerBtn = makeButton("Register", new Color(0, 133, 65), Color.WHITE);
        JButton cancelBtn   = makeButton("Cancel",   new Color(200, 30, 30), Color.WHITE);

        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);
        formPanel.add(btnPanel, gbc);

        JScrollPane scroll = new JScrollPane(formPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scroll, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // ── Live validation listeners ─────────────────────────────────────
        addPhoneLiveValidation();
        addPasswordLiveValidation();

        // ── Button actions ────────────────────────────────────────────────
        registerBtn.addActionListener(e -> handleRegister());
        cancelBtn.addActionListener(e -> {
            dispose();
            parentFrame.setVisible(true);
        });
    }

    /** Adds a label + field row. Returns next row index. */
    private int addFieldRow(JPanel panel, GridBagConstraints gbc, int row,
                            String labelText, JComponent field, String hint) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 5, 0, 5);
        panel.add(makeLabel(labelText), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(field, gbc);

        if (hint != null) {
            row++;
            JLabel hintLbl = new JLabel(hint);
            hintLbl.setFont(new Font("Tahoma", Font.PLAIN, 10));
            hintLbl.setForeground(new Color(130, 130, 130));
            gbc.gridx = 1; gbc.gridy = row; gbc.insets = new Insets(1, 5, 0, 5);
            panel.add(hintLbl, gbc);
        }
        return row + 1;
    }

    /** Adds an inline error label spanning both columns. */
    private void addErrorRow(JPanel panel, GridBagConstraints gbc, int row, JLabel errorLbl) {
        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 1.0;
        gbc.insets = new Insets(1, 5, 2, 5);
        panel.add(errorLbl, gbc);
    }

    private JLabel makeErrorLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Tahoma", Font.BOLD, 11));
        lbl.setForeground(new Color(200, 30, 30));
        return lbl;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY);
        return l;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(UITheme.FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 36));
        return btn;
    }

    // ── Live phone validation: checks for letters and length ──────────────
    private void addPhoneLiveValidation() {
        phoneField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e)  { validatePhone(); }
            @Override
            public void removeUpdate(DocumentEvent e)  { validatePhone(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validatePhone(); }
        });
    }

    private void validatePhone() {
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            phoneError.setText(" ");
            return;
        }
        // Check for any letters
        if (phone.matches(".*[a-zA-Z].*")) {
            phoneError.setText("\u26A0 Phone number cannot contain letters.");
            return;
        }
        // Check for invalid characters (only digits and dashes allowed)
        if (phone.matches(".*[^0-9\\-\\s].*")) {
            phoneError.setText("\u26A0 Phone number can only contain digits.");
            return;
        }
        // Check digit count (9-11 digits)
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 9) {
            phoneError.setText("\u26A0 Phone number must be at least 9 digits.");
            return;
        }
        if (digitsOnly.length() > 11) {
            phoneError.setText("\u26A0 Phone number must not exceed 11 digits.");
            return;
        }
        if (!digitsOnly.startsWith("01")) {
            phoneError.setText("\u26A0 Malaysian phone numbers must start with 01.");
            return;
        }
        phoneError.setText(" ");
    }

    // ── Live password match validation ────────────────────────────────────
    private void addPasswordLiveValidation() {
        DocumentListener pwListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e)  { validatePasswordMatch(); }
            @Override
            public void removeUpdate(DocumentEvent e)  { validatePasswordMatch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validatePasswordMatch(); }
        };
        passwordField.getDocument().addDocumentListener(pwListener);
        confirmPassField.getDocument().addDocumentListener(pwListener);
    }

    private void validatePasswordMatch() {
        String pw = new String(passwordField.getPassword());
        String cf = new String(confirmPassField.getPassword());
        if (pw.isEmpty() && cf.isEmpty()) { confirmError.setText(" "); passwordError.setText(" "); return; }
        String err = Validation.getPasswordError(pw);
        if (!err.isEmpty()) {
            passwordError.setText(err);
        } else {
            passwordError.setText(" ");
        }
        if (!cf.isEmpty() && !pw.equals(cf)) {
            confirmError.setText("\u26A0 Passwords do not match.");
        } else {
            confirmError.setText(" ");
        }
    }

    // ── Final validation on submit ────────────────────────────────────────
    private boolean validateAll() {
        boolean ok = true;

        String fullName = fullNameField.getText().trim();
        if (fullName.isEmpty()) {
            fullNameError.setText("\u26A0 Full name cannot be empty."); ok = false;
        } else { fullNameError.setText(" "); }

        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            usernameError.setText("\u26A0 Username cannot be empty."); ok = false;
        } else if (FileHandler.usernameExists(username)) {
            usernameError.setText("\u26A0 Username already taken. Choose another."); ok = false;
        } else { usernameError.setText(" "); }

        String password = new String(passwordField.getPassword());
        String pwErr = Validation.getPasswordError(password);
        if (!pwErr.isEmpty()) {
            passwordError.setText(pwErr); ok = false;
        } else { passwordError.setText(" "); }

        String confirm = new String(confirmPassField.getPassword());
        if (!password.equals(confirm)) {
            confirmError.setText("\u26A0 Passwords do not match."); ok = false;
        } else { confirmError.setText(" "); }

        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            phoneError.setText("\u26A0 Phone number cannot be empty."); ok = false;
        } else if (phone.matches(".*[a-zA-Z].*")) {
            phoneError.setText("\u26A0 Phone number cannot contain letters."); ok = false;
        } else if (!Validation.isValidPhone(phone)) {
            String digits = phone.replaceAll("[^0-9]", "");
            if (digits.length() < 9)
                phoneError.setText("\u26A0 Phone number must be at least 9 digits.");
            else if (digits.length() > 11)
                phoneError.setText("\u26A0 Phone number must not exceed 11 digits.");
            else
                phoneError.setText("\u26A0 Use format: 01X-XXXXXXXX (Malaysian number).");
            ok = false;
        } else { phoneError.setText(" "); }

        String plate = plateField.getText().trim();
        if (plate.isEmpty()) {
            plateError.setText("\u26A0 Vehicle plate cannot be empty."); ok = false;
        } else { plateError.setText(" "); }

        String vehicle = vehicleField.getText().trim();
        if (vehicle.isEmpty()) {
            vehicleError.setText("\u26A0 Vehicle model cannot be empty."); ok = false;
        } else { vehicleError.setText(" "); }

        return ok;
    }

    private void handleRegister() {
        if (!validateAll()) return;

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String phone    = phoneField.getText().trim();
        String plate    = plateField.getText().trim();
        String vehicle  = vehicleField.getText().trim();

        String userId = FileHandler.generateUserId("CUSTOMER");
        Customer customer = new Customer(userId, username, password, fullName, phone, plate, vehicle);
        FileHandler.saveUser(customer);

        JOptionPane.showMessageDialog(this,
            "Account created successfully!\nYou can now login with username: " + username,
            "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        parentFrame.setVisible(true);
    }
}
