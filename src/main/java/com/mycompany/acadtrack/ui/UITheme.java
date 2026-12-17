package com.mycompany.acadtrack.ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared modern design system, custom Swing components, and layout helpers for AcadTrack.
 */
public final class UITheme {

    // Palette
    public static final Color BG_APP         = new Color(243, 246, 251);
    public static final Color BG_SURFACE     = Color.WHITE;
    public static final Color BG_SUBTLE      = new Color(248, 250, 252);
    public static final Color BG_HOVER       = new Color(241, 245, 249);
    public static final Color BORDER         = new Color(226, 232, 240);
    public static final Color BORDER_STRONG  = new Color(203, 213, 225);

    public static final Color PRIMARY        = new Color(37, 99, 235);
    public static final Color PRIMARY_HOVER  = new Color(29, 78, 216);
    public static final Color PRIMARY_LIGHT  = new Color(239, 246, 255);
    public static final Color PRIMARY_DARK   = new Color(30, 64, 175);

    public static final Color SUCCESS        = new Color(16, 185, 129);
    public static final Color SUCCESS_HOVER  = new Color(5, 150, 105);
    public static final Color SUCCESS_LIGHT  = new Color(236, 253, 245);
    public static final Color SUCCESS_TEXT   = new Color(4, 120, 87);

    public static final Color DANGER         = new Color(239, 68, 68);
    public static final Color DANGER_HOVER   = new Color(220, 38, 38);
    public static final Color DANGER_LIGHT   = new Color(254, 242, 242);
    public static final Color DANGER_TEXT    = new Color(185, 28, 28);

    public static final Color WARNING_LIGHT  = new Color(255, 251, 235);
    public static final Color WARNING_TEXT   = new Color(180, 83, 9);

    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(51, 65, 85);
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);

    public static final Color ROW_STRIPE     = new Color(248, 250, 252);
    public static final Color ROW_SELECTION  = new Color(219, 234, 254);

    // Typography
    public static final String FONT_FAMILY = "Trebuchet MS";
    public static final Font FONT_DISPLAY    = new Font(FONT_FAMILY, Font.BOLD, 30);
    public static final Font FONT_TITLE      = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE   = new Font(FONT_FAMILY, Font.PLAIN, 15);
    public static final Font FONT_SECTION    = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_LABEL      = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY       = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD  = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BUTTON     = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_TABLE_HDR  = new Font(FONT_FAMILY, Font.BOLD, 13);

    private UITheme() {}

    public static void initDefaults() {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG_APP);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_TABLE_HDR);
        UIManager.put("OptionPane.background", BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        UIManager.put("ToolTip.background", TEXT_PRIMARY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", new Font(FONT_FAMILY, Font.PLAIN, 13));
        UIManager.put("ComboBox.font", FONT_BODY);
    }

    public enum ButtonVariant {
        PRIMARY,
        SECONDARY,
        SUCCESS,
        DANGER,
        NAV,
        NAV_ACTIVE,
        SIDEBAR,
        SIDEBAR_ACTIVE
    }

    /**
     * Rounded, hover-responsive button compatible with standard Swing ActionListeners.
     */
    public static class ModernButton extends JButton {
        private ButtonVariant variant;
        private boolean hovered = false;
        private int radius = 10;

        public ModernButton(String text, ButtonVariant variant) {
            super(text);
            this.variant = variant;
            setFont(FONT_BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 8, 16));
            applyColors();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setVariant(ButtonVariant variant) {
            this.variant = variant;
            applyColors();
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        private void applyColors() {
            switch (variant) {
                case PRIMARY:
                case SUCCESS:
                case DANGER:
                    setForeground(Color.WHITE);
                    break;
                case NAV_ACTIVE:
                case SIDEBAR_ACTIVE:
                    setForeground(PRIMARY_DARK);
                    break;
                case NAV:
                case SIDEBAR:
                case SECONDARY:
                default:
                    setForeground(TEXT_SECONDARY);
                    break;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            Color border = null;

            switch (variant) {
                case PRIMARY:
                    fill = !isEnabled() ? new Color(147, 197, 253)
                            : hovered ? PRIMARY_HOVER : PRIMARY;
                    break;
                case SUCCESS:
                    fill = !isEnabled() ? new Color(167, 243, 208)
                            : hovered ? SUCCESS_HOVER : SUCCESS;
                    break;
                case DANGER:
                    fill = !isEnabled() ? new Color(252, 165, 165)
                            : hovered ? DANGER_HOVER : DANGER;
                    break;
                case NAV_ACTIVE:
                case SIDEBAR_ACTIVE:
                    fill = PRIMARY_LIGHT;
                    border = new Color(191, 219, 254);
                    break;
                case NAV:
                    fill = hovered ? BG_HOVER : BG_SURFACE;
                    break;
                case SIDEBAR:
                    fill = hovered ? BG_HOVER : BG_SURFACE;
                    border = BORDER;
                    break;
                case SECONDARY:
                default:
                    fill = hovered ? BG_HOVER : BG_SUBTLE;
                    border = BORDER_STRONG;
                    break;
            }

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(fill);
            g2.fill(round);

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(round);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Rounded card container with subtle border.
     */
    public static class RoundedPanel extends JPanel {
        private int radius = 16;
        private Color fillColor = BG_SURFACE;
        private Color borderColor = BORDER;

        public RoundedPanel() {
            setOpaque(false);
        }

        public RoundedPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(fillColor);
            g2.fill(round);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Crisp vector graduation cap badge rendered with Java2D.
     */
    public static class BrandLogo extends JComponent {
        private final int boxSize;

        public BrandLogo(int size) {
            this.boxSize = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int s = Math.min(getWidth(), getHeight());
            int arc = Math.max(10, s / 3);

            GradientPaint gp = new GradientPaint(0, 0, PRIMARY, s, s, PRIMARY_DARK);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Float(0, 0, s, s, arc, arc));

            // Graduation cap icon in white
            float cx = s / 2f;
            float cy = s / 2f;
            float w = s * 0.62f;
            float h = s * 0.26f;

            Path2D capTop = new Path2D.Float();
            capTop.moveTo(cx, cy - h * 0.9f);
            capTop.lineTo(cx + w / 2f, cy - h * 0.1f);
            capTop.lineTo(cx, cy + h * 0.7f);
            capTop.lineTo(cx - w / 2f, cy - h * 0.1f);
            capTop.closePath();

            g2.setColor(Color.WHITE);
            g2.fill(capTop);

            // Cap base
            Path2D capBase = new Path2D.Float();
            capBase.moveTo(cx - w * 0.28f, cy + h * 0.25f);
            capBase.lineTo(cx - w * 0.28f, cy + h * 1.0f);
            capBase.quadTo(cx, cy + h * 1.35f, cx + w * 0.28f, cy + h * 1.0f);
            capBase.lineTo(cx + w * 0.28f, cy + h * 0.25f);
            capBase.lineTo(cx, cy + h * 0.85f);
            capBase.closePath();
            g2.fill(capBase);

            // Tassel
            g2.setStroke(new BasicStroke(Math.max(1.5f, s * 0.045f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(Math.round(cx + w * 0.42f), Math.round(cy - h * 0.02f),
                        Math.round(cx + w * 0.42f), Math.round(cy + h * 0.95f));

            g2.dispose();
        }
    }

    public static void configureFrame(JFrame frame, String title, int width, int height, int closeOp) {
        frame.setTitle(title);
        frame.setSize(width, height);
        frame.setDefaultCloseOperation(closeOp);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_APP);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY);
        applyInputBorder(field, false);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.isEditable()) {
                    applyInputBorder(field, true);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                applyInputBorder(field, false);
            }
        });
    }

    public static void styleReadOnlyField(JTextField field) {
        styleTextField(field);
        field.setEditable(false);
        field.setBackground(BG_SUBTLE);
        field.setForeground(TEXT_SECONDARY);
    }

    private static void applyInputBorder(JComponent comp, boolean focused) {
        Border line = BorderFactory.createLineBorder(focused ? PRIMARY : BORDER_STRONG, focused ? 2 : 1, true);
        int pad = focused ? 7 : 8;
        comp.setBorder(BorderFactory.createCompoundBorder(line, new EmptyBorder(pad, 10, pad, 10)));
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(FONT_BODY);
        box.setForeground(TEXT_PRIMARY);
        box.setBackground(Color.WHITE);
    }

    public static void styleCheckBox(JCheckBox box) {
        box.setFont(FONT_BODY);
        box.setForeground(TEXT_PRIMARY);
        box.setOpaque(false);
        box.setFocusPainted(false);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    /**
     * Styles a JTable and its enclosing JScrollPane with modern row height, zebra striping,
     * styled header, and semantic status text colors.
     */
    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ROW_SELECTION);
        table.setSelectionForeground(PRIMARY_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HDR);
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_SUBTLE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setBackground(BG_SUBTLE);
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(FONT_TABLE_HDR);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 12, 0, 12)));
                return lbl;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                c.setFont(FONT_BODY);

                if (isSelected) {
                    c.setBackground(ROW_SELECTION);
                    c.setForeground(PRIMARY_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_STRIPE);
                    c.setForeground(TEXT_PRIMARY);

                    if (value != null) {
                        String text = value.toString().trim();
                        if ("PASSED".equalsIgnoreCase(text) || "Present".equalsIgnoreCase(text)
                                || "President's List".equalsIgnoreCase(text) || "Dean's List".equalsIgnoreCase(text)) {
                            c.setForeground(SUCCESS_TEXT);
                            c.setFont(FONT_BODY_BOLD);
                        } else if ("FAILED".equalsIgnoreCase(text) || "Absent".equalsIgnoreCase(text)) {
                            c.setForeground(DANGER_TEXT);
                            c.setFont(FONT_BODY_BOLD);
                        } else if ("PENDING".equalsIgnoreCase(text) || "Excused".equalsIgnoreCase(text)) {
                            c.setForeground(WARNING_TEXT);
                            c.setFont(FONT_BODY_BOLD);
                        }
                    }
                }
                return c;
            }
        });

        if (scrollPane != null) {
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        }
    }

    /**
     * Creates a clean top bar for portal screens.
     */
    public static JPanel createTopBar(String portalLabel, String badgeText, JComponent centerNav, JButton rightAction) {
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(BG_SURFACE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(12, 24, 12, 24)));

        // Left: Brand + Portal Title + Badge
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(new BrandLogo(36));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("AcadTrack");
        brand.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        brand.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel(portalLabel);
        sub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        sub.setForeground(TEXT_SECONDARY);
        titles.add(brand);
        titles.add(sub);
        left.add(titles);

        if (badgeText != null && !badgeText.isEmpty()) {
            JLabel badge = new JLabel(badgeText);
            badge.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            badge.setForeground(PRIMARY_DARK);
            badge.setBackground(PRIMARY_LIGHT);
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
                    new EmptyBorder(4, 10, 4, 10)));
            left.add(badge);
        }

        topBar.add(left, BorderLayout.WEST);

        if (centerNav != null) {
            JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
            centerWrap.setOpaque(false);
            centerWrap.add(centerNav);
            topBar.add(centerWrap, BorderLayout.CENTER);
        }

        if (rightAction != null) {
            JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
            rightWrap.setOpaque(false);
            rightAction.setPreferredSize(new Dimension(118, 38));
            rightWrap.add(rightAction);
            topBar.add(rightWrap, BorderLayout.EAST);
        }

        return topBar;
    }

    /**
     * Builds the shared Faculty Portal top navigation bar with Attendance, Students, Grades, and Sign Out.
     */
    public static JPanel createFacultyTopBar(
            String subjectBadge,
            ModernButton btnAttendance,
            ModernButton btnStudents,
            ModernButton btnGrades,
            ModernButton btnSignOut) {

        JPanel navGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        navGroup.setOpaque(false);

        Dimension navSize = new Dimension(130, 38);
        btnAttendance.setPreferredSize(navSize);
        btnStudents.setPreferredSize(navSize);
        btnGrades.setPreferredSize(navSize);

        navGroup.add(btnAttendance);
        navGroup.add(btnStudents);
        navGroup.add(btnGrades);

        String badge = (subjectBadge == null || subjectBadge.trim().isEmpty())
                ? "Faculty"
                : "Subject: " + subjectBadge;
        return createTopBar("Faculty Portal", badge, navGroup, btnSignOut);
    }

    /**
     * Creates a full-width sidebar button with consistent sizing and alignment.
     */
    public static ModernButton createSidebarButton(String text, ButtonVariant variant, int width) {
        ModernButton btn = new ModernButton(text, variant);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(width, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    /**
     * Binds Enter key on a JTextField to click a target button.
     */
    public static void bindEnterToButton(JTextField field, JButton button) {
        field.addActionListener(e -> button.doClick());
    }
}
