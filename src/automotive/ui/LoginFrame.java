package automotive.ui;

// OOP CONCEPT: PACKAGE
// User interface classes are grouped inside the automotive.ui package.

import automotive.model.*;
import automotive.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * LoginFrame - APU Automotive Service Center login portal.
 * White background, original APU logo colors.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;
    private JButton        registerButton;

    @SuppressWarnings("this-escape")
    public LoginFrame() {
        setTitle("APU Automotive Service Center");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    // ─── APU Logo - original colours: blue globe, green landmasses, gold rings
    private JPanel buildApuLogoPanel(int size) {
        return new JPanel() {
            { setOpaque(false); setPreferredSize(new Dimension(size, size)); }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);

                int cx = getWidth() / 2, cy = getHeight() / 2;
                int r  = (int)(size * 0.38);

                // Globe: deep blue → royal blue gradient
                RadialGradientPaint globePaint = new RadialGradientPaint(
                    new Point2D.Float(cx - r / 4f, cy - r / 4f), r * 1.1f,
                    new float[]{0f, 0.6f, 1f},
                    new Color[]{new Color(70, 130, 200), new Color(30, 60, 150), new Color(15, 30, 100)}
                );
                g2.setPaint(globePaint);
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);

                // Green landmass patches
                g2.setColor(new Color(34, 139, 60));
                g2.fillOval(cx + r/8, cy - r/3, r/2, r/3);
                g2.fillOval(cx - r/2, cy - r/4, r/3, r/2);
                g2.fillOval(cx - r*3/4, cy, r/4, r/3);

                // Globe highlight
                g2.setPaint(new GradientPaint(cx - r/2, cy - r/2,
                    new Color(255,255,255,90), cx, cy, new Color(255,255,255,0)));
                g2.fillOval(cx - r*3/4, cy - r*3/4, r, r);

                // Globe border - golden
                g2.setColor(new Color(255, 193, 7, 180));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);

                // Golden orbital rings
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(255, 193, 7));

                AffineTransform saved = g2.getTransform();
                g2.rotate(Math.toRadians(-40), cx, cy);
                g2.drawOval(cx - (int)(r*1.25), cy - (int)(r*0.38),
                            (int)(r*2.5), (int)(r*0.75));
                g2.setTransform(saved);

                g2.rotate(Math.toRadians(40), cx, cy);
                g2.drawOval(cx - (int)(r*1.25), cy - (int)(r*0.38),
                            (int)(r*2.5), (int)(r*0.75));
                g2.setTransform(saved);

                g2.dispose();
            }
        };
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(Color.WHITE);

        // ── HEADER ─────────────────────────────────────────────────────────
        JPanel headerBlock = new JPanel(new BorderLayout());
        headerBlock.setBackground(new Color(15, 15, 15));

        JPanel innerHeader = new JPanel(new BorderLayout(16, 0));
        innerHeader.setBackground(new Color(15, 15, 15));
        innerHeader.setBorder(BorderFactory.createEmptyBorder(22, 28, 16, 28));

        JPanel logoPanel = buildApuLogoPanel(110);
        innerHeader.add(logoPanel, BorderLayout.WEST);

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JLabel apuBig = new JLabel("APU");
        apuBig.setFont(new Font("Trebuchet MS", Font.BOLD, 52));
        apuBig.setForeground(new Color(255, 193, 7));
        apuBig.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dots = new JLabel("OBJECT ORIENTED DEVELOPMENT WITH JAVA");
        dots.setFont(new Font("Trebuchet MS", Font.BOLD, 12));
        dots.setForeground(Color.WHITE);
        dots.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("GROUP-57");
        tagline.setFont(new Font("Trebuchet MS", Font.PLAIN, 10));
        tagline.setForeground(new Color(160, 160, 160));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel yellowLine = new JPanel();
        yellowLine.setBackground(new Color(255, 193, 7));
        yellowLine.setMaximumSize(new Dimension(340, 3));
        yellowLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        yellowLine.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JLabel svcLabel = new JLabel("AUTOMOTIVE SERVICE CENTER");
        svcLabel.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
        svcLabel.setForeground(new Color(0, 200, 100));
        svcLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(apuBig);
        brand.add(dots);
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(6));
        brand.add(yellowLine);
        brand.add(svcLabel);

        innerHeader.add(brand, BorderLayout.CENTER);
        headerBlock.add(innerHeader, BorderLayout.CENTER);

        // Dual stripe: yellow + green
        JPanel stripes = new JPanel(new GridLayout(2, 1));
        stripes.setPreferredSize(new Dimension(0, 8));
        JPanel yellowStripe = new JPanel(); yellowStripe.setBackground(new Color(255, 193, 7));
        JPanel greenStripe  = new JPanel(); greenStripe.setBackground(new Color(0, 133, 65));
        stripes.add(yellowStripe);
        stripes.add(greenStripe);
        headerBlock.add(stripes, BorderLayout.SOUTH);

        // ── FORM ─────────────────────────────────────────────────────────────
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(Color.WHITE);
        formWrapper.add(buildFormCard(), new GridBagConstraints());

        // ── FOOTER ───────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(15, 15, 15));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));

        JLabel footLeft = new JLabel("© APU Automotive Service Center");
        footLeft.setFont(new Font("Tahoma", Font.PLAIN, 10));
        footLeft.setForeground(new Color(100, 100, 100));

        JLabel footRight = new JLabel("APU ASC");
        footRight.setFont(new Font("Tahoma", Font.PLAIN, 10));
        footRight.setForeground(new Color(255, 193, 7));

        footer.add(footLeft,  BorderLayout.WEST);
        footer.add(footRight, BorderLayout.EAST);

        rootPanel.add(headerBlock, BorderLayout.NORTH);
        rootPanel.add(formWrapper, BorderLayout.CENTER);
        rootPanel.add(footer,      BorderLayout.SOUTH);
        setContentPane(rootPanel);
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 133, 65, 80), 1),
            BorderFactory.createEmptyBorder(28, 36, 22, 36)
        ));
        card.setPreferredSize(new Dimension(460, 310));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 0);

        // Heading
        JPanel headRow = new JPanel(new BorderLayout(8, 0));
        headRow.setBackground(Color.WHITE);

        JPanel greenBar = new JPanel();
        greenBar.setBackground(new Color(0, 133, 65));
        greenBar.setPreferredSize(new Dimension(5, 38));

        JLabel heading = new JLabel("  SIGN IN");
        heading.setFont(new Font("Trebuchet MS", Font.BOLD, 26));
        heading.setForeground(new Color(0, 100, 48));

        headRow.add(greenBar, BorderLayout.WEST);
        headRow.add(heading,  BorderLayout.CENTER);

        JLabel subHeading = new JLabel("Access your role-based dashboard");
        subHeading.setFont(new Font("Tahoma", Font.PLAIN, 12));
        subHeading.setForeground(new Color(100, 120, 100));

        JLabel userLbl = new JLabel("USERNAME");
        userLbl.setFont(new Font("Trebuchet MS", Font.BOLD, 11));
        userLbl.setForeground(new Color(0, 100, 48));

        usernameField = new JTextField(22);
        usernameField.setFont(new Font("Tahoma", Font.PLAIN, 15));
        usernameField.setPreferredSize(new Dimension(388, 42));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 133, 65, 120), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JLabel passLbl = new JLabel("PASSWORD");
        passLbl.setFont(new Font("Trebuchet MS", Font.BOLD, 11));
        passLbl.setForeground(new Color(0, 100, 48));

        passwordField = new JPasswordField(22);
        passwordField.setFont(new Font("Tahoma", Font.PLAIN, 15));
        passwordField.setPreferredSize(new Dimension(388, 42));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 133, 65, 120), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        loginButton = new JButton("LOGIN") {
            @Override protected void paintComponent(Graphics g2d) {
                Graphics2D g2 = (Graphics2D) g2d.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g2d);
            }
        };
        loginButton.setBackground(new Color(0, 133, 65));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Trebuchet MS", Font.BOLD, 17));
        loginButton.setContentAreaFilled(false);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(388, 48));
        loginButton.setOpaque(false);

        registerButton = new JButton("New customer? Register here \u2192");
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setFont(new Font("Tahoma", Font.PLAIN, 12));
        registerButton.setForeground(new Color(0, 133, 65));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        int row = 0;
        g.gridx = 0; g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        card.add(headRow, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 16, 0);
        card.add(subHeading, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        card.add(userLbl, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 14, 0);
        card.add(usernameField, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        card.add(passLbl, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 20, 0);
        card.add(passwordField, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0);
        card.add(loginButton, g);
        g.gridy = row++;  g.insets = new Insets(0, 0, 0, 0);
        card.add(registerButton, g);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> openRegister());
        passwordField.addActionListener(e -> handleLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        loginButton.addMouseListener(new MouseAdapter() {
            Color normal = new Color(0, 133, 65);
            Color hover  = new Color(0, 100, 48);
            @Override
            public void mouseEntered(MouseEvent e) { loginButton.setBackground(hover);  loginButton.repaint(); }
            @Override
            public void mouseExited(MouseEvent e)  { loginButton.setBackground(normal); loginButton.repaint(); }
        });

        return card;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        if (!Validation.isNotEmpty(username)) { showErr("Please enter your username."); return; }
        if (!Validation.isNotEmpty(password)) { showErr("Please enter your password."); return; }

        User user = FileHandler.findUserByCredentials(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password.\nPlease check your credentials and try again.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        openDashboard(user);
        dispose();
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Error", JOptionPane.WARNING_MESSAGE);
    }

    private void openDashboard(User user) {
        switch (user.getRole()) {
            case "MANAGER":       new ManagerDashboard(user).setVisible(true);      break;
            case "COUNTER_STAFF": new CounterStaffDashboard(user).setVisible(true); break;
            case "TECHNICIAN":    new TechnicianDashboard(user).setVisible(true);   break;
            case "CUSTOMER":      new CustomerDashboard(user).setVisible(true);     break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role. Contact administrator.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegister() {
        new RegisterFrame(this).setVisible(true);
        setVisible(false);
    }
}
