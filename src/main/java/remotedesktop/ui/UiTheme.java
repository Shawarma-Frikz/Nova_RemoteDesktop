package remotedesktop.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public final class UiTheme {
    public static final Color BACKGROUND = new Color(14, 18, 28);
    public static final Color SURFACE = new Color(22, 27, 41);
    public static final Color SURFACE_ALT = new Color(30, 36, 54);
    public static final Color BORDER = new Color(50, 60, 84);
    public static final Color TEXT = new Color(240, 244, 252);
    public static final Color MUTED = new Color(166, 176, 194);
    public static final Color ACCENT = new Color(96, 165, 250);
    public static final Color ACCENT_HOVER = new Color(123, 182, 255);
    public static final Color SUCCESS = new Color(88, 214, 141);
    public static final Color WARNING = new Color(245, 196, 67);
    public static final Color ERROR = new Color(237, 108, 97);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private UiTheme() {
    }

    public static JPanel createSurfacePanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(createCardBorder());
        return panel;
    }

    public static JPanel createSurfacePanel() {
        return createSurfacePanel(new BorderLayout());
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16));
    }

    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createSubtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createKeyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_BOLD_FONT);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createBadge(String text, Color textColor, Color background) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(BODY_BOLD_FONT);
        label.setForeground(textColor);
        label.setOpaque(true);
        label.setBackground(background);
        label.setBorder(new EmptyBorder(6, 10, 6, 10));
        return label;
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, ACCENT, ACCENT_HOVER, TEXT);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, SURFACE_ALT, BORDER, TEXT);
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, ERROR, new Color(246, 132, 122), Color.WHITE);
    }

    private static JButton createButton(String text, Color base, Color hover, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? base.darker() : getModel().isRollover() ? hover : base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(BODY_BOLD_FONT);
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 18, 10, 18));
        return button;
    }
}