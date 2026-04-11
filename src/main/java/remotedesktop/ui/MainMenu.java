package remotedesktop.ui;

import remotedesktop.common.Config;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle(Config.APP_NAME + " v" + Config.VERSION);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel root = new GradientPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel shell = new JPanel(new BorderLayout(0, 18));
        shell.setOpaque(false);

        JPanel hero = UiTheme.createSurfacePanel(new BorderLayout(0, 14));
        hero.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = UiTheme.createTitle(Config.APP_NAME);
        JLabel subtitle = UiTheme.createSubtitle(
                "A cleaner local-network remote desktop with a version-checked connection flow.");
        JLabel author = UiTheme.createSubtitle("Made by Idris Foudhaili");

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        heroText.add(title);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(subtitle);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(author);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        badges.setOpaque(false);
        badges.add(UiTheme.createBadge("Local network", UiTheme.SUCCESS, new Color(27, 46, 34)));
        badges.add(UiTheme.createBadge("Secure handshake", UiTheme.ACCENT, new Color(22, 35, 55)));
        badges.add(UiTheme.createBadge("Idris Foudhaili", UiTheme.MUTED, new Color(31, 37, 50)));

        hero.add(heroText, BorderLayout.NORTH);
        hero.add(badges, BorderLayout.CENTER);

        JPanel actions = UiTheme.createSurfacePanel();
        actions.setLayout(new GridLayout(2, 1, 0, 14));

        JButton hostBtn = UiTheme.createPrimaryButton("Host a session");
        hostBtn.setPreferredSize(new Dimension(340, 68));
        hostBtn.addActionListener(e -> openHostPanel());

        JButton connectBtn = UiTheme.createSecondaryButton("Connect to a host");
        connectBtn.setPreferredSize(new Dimension(340, 68));
        connectBtn.addActionListener(e -> openConnectDialog());

        actions.add(hostBtn);
        actions.add(connectBtn);

        JLabel footer = UiTheme.createSubtitle(
            "Use two windows on the same machine for local testing, or connect over your LAN/VPN when both PCs can reach each other.");
        footer.setHorizontalAlignment(SwingConstants.CENTER);

        shell.add(hero, BorderLayout.NORTH);
        shell.add(actions, BorderLayout.CENTER);
        shell.add(footer, BorderLayout.SOUTH);
        root.add(shell, BorderLayout.CENTER);
        add(root);

        getRootPane().setDefaultButton(connectBtn);
    }

    private void openHostPanel() {
        HostPanel panel = new HostPanel();
        panel.setVisible(true);
    }

    private void openConnectDialog() {
        String ip = JOptionPane.showInputDialog(this,
                "Enter the host's IP address:",
                "Connect to Remote Host",
                JOptionPane.QUESTION_MESSAGE);
        if (ip != null && !ip.trim().isEmpty()) {
            ClientPanel panel = new ClientPanel(ip.trim());
            panel.setVisible(true);
        }
    }

    private static final class GradientPanel extends JPanel {
        private GradientPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint paint = new GradientPaint(0, 0, UiTheme.BACKGROUND, 0, getHeight(), new Color(10, 13, 20));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(96, 165, 250, 20));
            g2.fillOval(getWidth() - 210, -60, 280, 280);
            g2.setColor(new Color(88, 214, 141, 14));
            g2.fillOval(-80, getHeight() - 160, 240, 240);
            g2.dispose();
        }
    }
}
