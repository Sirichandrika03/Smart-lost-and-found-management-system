package com.lostfound.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * UITheme defines design tokens, color palette, custom component builders,
 * and styling conventions for the Smart Lost and Found System.
 */
public class UITheme {

    // Color Palette
    public static final Color COLOR_PRIMARY = new Color(37, 99, 235);       // Royal Blue #2563EB
    public static final Color COLOR_PRIMARY_DARK = new Color(29, 78, 216);  // Deep Blue #1D4ED8
    public static final Color COLOR_SECONDARY = new Color(15, 23, 42);      // Slate Navy #0F172A
    public static final Color COLOR_SIDEBAR = new Color(30, 41, 59);        // Slate #1E293B
    public static final Color COLOR_BG = new Color(248, 250, 252);          // Light Gray #F8FAFC
    public static final Color COLOR_CARD_BG = Color.WHITE;                  // Card White #FFFFFF
    public static final Color COLOR_BORDER = new Color(226, 232, 240);       // Light Border #E2E8F0
    public static final Color COLOR_TEXT_MAIN = new Color(15, 23, 42);      // Deep Slate
    public static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);  // Slate Gray
    public static final Color COLOR_SUCCESS = new Color(16, 185, 129);      // Emerald #10B981
    public static final Color COLOR_WARNING = new Color(245, 158, 11);      // Amber #F59E0B
    public static final Color COLOR_DANGER = new Color(239, 68, 68);        // Rose Red #EF4444
    public static final Color COLOR_PURPLE = new Color(139, 92, 246);       // Violet #8B5CF6

    // Standard Categories
    public static final String[] CATEGORIES = {
        "All Categories",
        "Electronics",
        "Bags & Wallets",
        "Documents & IDs",
        "Keys",
        "Books & Study Material",
        "Clothing & Wearables",
        "Jewelry & Watches",
        "Bottles & Containers",
        "Other"
    };

    public static final String[] FORM_CATEGORIES = {
        "Electronics",
        "Bags & Wallets",
        "Documents & IDs",
        "Keys",
        "Books & Study Material",
        "Clothing & Wearables",
        "Jewelry & Watches",
        "Bottles & Containers",
        "Other"
    };

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    /**
     * Creates a styled modern card panel.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(COLOR_CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
        ));
        return panel;
    }

    /**
     * Creates a styled primary button.
     */
    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, COLOR_PRIMARY, Color.WHITE, COLOR_PRIMARY_DARK);
    }

    /**
     * Creates a styled danger button (e.g. for delete).
     */
    public static JButton createDangerButton(String text) {
        return createStyledButton(text, COLOR_DANGER, Color.WHITE, new Color(220, 38, 38));
    }

    /**
     * Creates a styled success button.
     */
    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, COLOR_SUCCESS, Color.WHITE, new Color(5, 150, 105));
    }

    /**
     * Creates a styled secondary/outline button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(COLOR_TEXT_MAIN);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    public static JButton createStyledButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(hoverBg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(hoverBg);
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Styles standard JTextField.
     */
    public static void styleTextField(JTextField tf) {
        tf.setFont(FONT_REGULAR);
        tf.setBackground(Color.WHITE);
        tf.setForeground(COLOR_TEXT_MAIN);
        tf.setCaretColor(COLOR_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    /**
     * Styles standard JComboBox.
     */
    public static void styleComboBox(JComboBox<?> cb) {
        cb.setFont(FONT_REGULAR);
        cb.setBackground(Color.WHITE);
        cb.setForeground(COLOR_TEXT_MAIN);
        cb.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
    }

    /**
     * Styles modern JTable with custom header, row height, and alternating colors.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(COLOR_TEXT_MAIN);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(COLOR_SIDEBAR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);

        // Status badge renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                if (!isSelected) {
                    if (row % 2 == 1) {
                        c.setBackground(new Color(248, 250, 252));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }

                // Color code status column
                if (value != null) {
                    String str = value.toString();
                    if ("Lost".equalsIgnoreCase(str)) {
                        c.setForeground(COLOR_DANGER);
                    } else if ("Found".equalsIgnoreCase(str)) {
                        c.setForeground(COLOR_PRIMARY);
                    } else if ("Matched".equalsIgnoreCase(str)) {
                        c.setForeground(COLOR_PURPLE);
                    } else if ("Returned".equalsIgnoreCase(str)) {
                        c.setForeground(COLOR_SUCCESS);
                    } else if (!isSelected) {
                        c.setForeground(COLOR_TEXT_MAIN);
                    }
                }
                return c;
            }
        });
    }

    /**
     * Wraps a component inside a clean scroll pane.
     */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /**
     * Creates a KPI summary metric card.
     */
    public static JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = createCardPanel();
        card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(COLOR_TEXT_MUTED);

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblVal.setForeground(accentColor);

        card.add(lblTitle);
        card.add(javax.swing.Box.createVerticalStrut(4));
        card.add(lblVal);

        return card;
    }
}

