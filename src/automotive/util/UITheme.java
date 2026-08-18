package automotive.util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * UITheme - APU Automotive color palette.
 * White backgrounds, semantic button colors (green=proceed, red=cancel, blue=assign).
 */
public class UITheme {

    // ── Core palette ────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(0, 133, 65);     //green
    public static final Color PRIMARY_DARK   = new Color(0, 100, 48);     // Dark green
    public static final Color PRIMARY_LIGHT  = new Color(0, 170, 85);     // Light green
    public static final Color SECONDARY      = new Color(40, 40, 40);     // Dark sidebar
    public static final Color ACCENT         = new Color(255, 193, 7);    // Golden yellow
    public static final Color BLACK          = new Color(15, 15, 15);     // Near black
    public static final Color DARK_GREY      = new Color(40, 40, 40);     // Dark panel
    public static final Color BACKGROUND     = Color.WHITE;               // White background
    public static final Color PANEL_BG       = Color.WHITE;               // White panel
    public static final Color TEXT_LIGHT     = Color.WHITE;               // White text
    public static final Color TEXT_DARK      = new Color(20, 20, 20);     // Near black
    public static final Color TEXT_MUTED     = new Color(120, 120, 120);  // Muted grey

    // Semantic colours
    public static final Color SUCCESS        = new Color(0, 133, 65);     // Green - proceed/complete
    public static final Color DANGER         = new Color(200, 30, 30);    // Red   - cancel/delete
    public static final Color WARNING        = new Color(230, 150, 0);    // Amber
    public static final Color INFO           = new Color(30, 100, 200);   // Blue  - assign

    // Table
    public static final Color TABLE_HEADER   = new Color(30, 30, 30);
    public static final Color TABLE_ROW_ALT  = new Color(248, 248, 248);

    // Nav
    public static final Color NAV_BG         = new Color(30, 30, 30);
    public static final Color NAV_HOVER      = new Color(0, 133, 65);
    public static final Color NAV_SELECTED   = new Color(255, 193, 7);

    // ── Fonts ───────────────────────────────────────────────────────────
    public static final Font FONT_BRAND    = new Font("Trebuchet MS", Font.BOLD, 26);
    public static final Font FONT_TITLE    = new Font("Trebuchet MS", Font.BOLD, 20);
    public static final Font FONT_HEADING  = new Font("Trebuchet MS", Font.BOLD, 17);
    public static final Font FONT_SUBHEAD  = new Font("Trebuchet MS", Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font("Tahoma", Font.PLAIN, 15);
    public static final Font FONT_BODY_B   = new Font("Tahoma", Font.BOLD, 15);
    public static final Font FONT_SMALL    = new Font("Tahoma", Font.PLAIN, 12);
    public static final Font FONT_BUTTON   = new Font("Trebuchet MS", Font.BOLD, 15);
    public static final Font FONT_NAV      = new Font("Trebuchet MS", Font.BOLD, 14);
    public static final Font FONT_FORM     = new Font("Tahoma", Font.PLAIN, 16);
    public static final Font FONT_FORM_B   = new Font("Tahoma", Font.BOLD, 16);
    public static final Font FONT_STAT_VAL = new Font("Trebuchet MS", Font.BOLD, 30);
    public static final Font FONT_STAT_LBL = new Font("Tahoma", Font.PLAIN, 12);

    public static void applyGlobalFontSizes() {
        UIManager.put("Label.font", FONT_FORM);
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("TextField.font", FONT_FORM);
        UIManager.put("PasswordField.font", FONT_FORM);
        UIManager.put("TextArea.font", FONT_FORM);
        UIManager.put("ComboBox.font", FONT_FORM);
        UIManager.put("OptionPane.messageFont", FONT_FORM);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BODY_B);
    }

    // ── Button Factories ────────────────────────────────────────────────

    /** Green button - primary/submit/proceed */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, PRIMARY, TEXT_LIGHT);
        return btn;
    }

    /** Red button - cancel / delete */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, DANGER, TEXT_LIGHT);
        return btn;
    }

    /** Green button - proceed/complete steps */
    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, SUCCESS, TEXT_LIGHT);
        return btn;
    }

    /** Amber button - edit/warning actions */
    public static JButton createWarningButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, WARNING, TEXT_LIGHT);
        return btn;
    }

    /** Blue button - assign */
    public static JButton createInfoButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, INFO, TEXT_LIGHT);
        return btn;
    }

    private static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btn.setOpaque(true);
    }

    /** Styled text field */
    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_FORM);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 133, 65, 100), 2),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(260, 36));
        return tf;
    }

    /** Styled password field */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_FORM);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 133, 65, 100), 2),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        pf.setPreferredSize(new Dimension(260, 36));
        return pf;
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_FORM);
        comboBox.setPreferredSize(new Dimension(320, 38));
    }

    public static void styleDialogPanel(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                component.setFont(FONT_FORM_B);
            } else if (component instanceof JTextField || component instanceof JPasswordField || component instanceof JTextArea) {
                component.setFont(FONT_FORM);
            } else if (component instanceof JComboBox) {
                styleComboBox((JComboBox<?>) component);
            } else if (component instanceof AbstractButton) {
                component.setFont(FONT_BUTTON);
            }

            if (component instanceof Container) {
                styleDialogPanel((Container) component);
            }
        }
    }

    public static int showFormDialog(Component parent, JPanel form, String title) {
        styleDialogPanel(form);
        return JOptionPane.showConfirmDialog(parent, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }

    public static String showSelectionDialog(Component parent, String message, String title, String[] options, String selected) {
        if (options == null || options.length == 0) {
            return null;
        }
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JLabel label = new JLabel(message);
        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setSelectedItem(selected != null ? selected : options[0]);
        panel.add(label, BorderLayout.NORTH);
        panel.add(comboBox, BorderLayout.CENTER);
        styleDialogPanel(panel);

        int result = JOptionPane.showConfirmDialog(parent, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        Object value = comboBox.getSelectedItem();
        return value == null ? null : value.toString();
    }

    /** Section panel with green titled border */
    public static JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY, 2),
            title, TitledBorder.LEFT, TitledBorder.TOP,
            FONT_SUBHEAD, PRIMARY
        ));
        return panel;
    }

    /** Styled JTable */
    public static JTable createStyledTable(String[] columns, Object[][] data) {
        JTable table = new JTable(data, columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(PRIMARY_DARK); c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? PANEL_BG : TABLE_ROW_ALT);
                    c.setForeground(TEXT_DARK);
                }
                if (c instanceof JLabel)
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setBackground(PANEL_BG);
        table.setRowHeight(30);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(PRIMARY_DARK);
        table.setSelectionForeground(Color.WHITE);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        javax.swing.table.JTableHeader hdr = table.getTableHeader();
        hdr.setBackground(new Color(15, 15, 15));
        hdr.setForeground(new Color(255, 193, 7));
        hdr.setFont(new Font("Trebuchet MS", Font.BOLD, 13));
        hdr.setPreferredSize(new Dimension(0, 34));
        hdr.setReorderingAllowed(false);
        hdr.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.LEFT); }
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                lbl.setBackground(new Color(15, 15, 15));
                lbl.setForeground(new Color(255, 193, 7));
                lbl.setFont(new Font("Trebuchet MS", Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,0,1,new Color(50,50,50)),
                    BorderFactory.createEmptyBorder(0, 10, 0, 6)));
                return lbl;
            }
        });
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        return table;
    }

    /** Top header bar */
    public static JPanel createTopPanel(String title, JButton logoutBtn) {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BLACK);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));

        JPanel inner = new JPanel(new BorderLayout());
        inner.setBackground(new Color(0, 100, 48));
        inner.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel leftPanel = new JPanel(new GridLayout(2, 1, 0, 0));
        leftPanel.setBackground(new Color(0, 100, 48));

        JLabel apuTag = new JLabel("APU AUTOMOTIVE SERVICE CENTER");
        apuTag.setFont(new Font("Trebuchet MS", Font.BOLD, 10));
        apuTag.setForeground(new Color(255, 193, 7));

        JLabel titleLabel = new JLabel("\uD83D\uDD27 " + title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_LIGHT);

        leftPanel.add(apuTag);
        leftPanel.add(titleLabel);
        inner.add(leftPanel, BorderLayout.WEST);

        if (logoutBtn != null) {
            logoutBtn.setBackground(new Color(255, 193, 7));
            logoutBtn.setForeground(BLACK);
            logoutBtn.setFont(FONT_BUTTON);
            inner.add(logoutBtn, BorderLayout.EAST);
        }

        top.add(inner, BorderLayout.CENTER);

        JPanel stripe = new JPanel();
        stripe.setBackground(new Color(255, 193, 7));
        stripe.setPreferredSize(new Dimension(0, 4));
        top.add(stripe, BorderLayout.SOUTH);

        return top;
    }

    /** Bottom status bar - no date */
    public static JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BLACK);
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        JLabel statusLabel = new JLabel("APU Automotive Service Center  •  Asia Pacific University of Technology & Innovation");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(new Color(150, 150, 150));

        bottom.add(statusLabel, BorderLayout.EAST);
        return bottom;
    }

    public static JLabel colorLabel(String text, Color color, Font font) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(color);
        lbl.setFont(font);
        return lbl;
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(" " + text + " ", SwingConstants.CENTER);
        badge.setFont(new Font("Trebuchet MS", Font.BOLD, 11));
        badge.setForeground(fg);
        badge.setBackground(bg);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return badge;
    }
}
