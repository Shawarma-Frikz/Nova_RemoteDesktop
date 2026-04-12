package remotedesktop.ui;

import remotedesktop.common.Config;
import remotedesktop.host.Host;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.net.InetAddress;

public class HostPanel extends JFrame {
    private Host host;
    private JLabel statusBadge;
    private JLabel ipValue;
    private JLabel portValue;
    private JLabel fpsValue;
    private JLabel dataValue;
    private JLabel qualityValue;
    private JLabel pinValue;
    private JButton stopBtn;
    private JButton copyIpBtn;
    private JSlider qualitySlider;

    public HostPanel() {
        setTitle("Host Control Deck · " + Config.APP_NAME + " v" + Config.VERSION);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);
        buildUI();
        pack();
        setMinimumSize(new Dimension(860, 620));
        setLocationRelativeTo(null);
        startHosting();
    }

    private void buildUI() {
        JPanel root = new GradientPanel(new BorderLayout(0, 18));
        root.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel hero = UiTheme.createSurfacePanel(new BorderLayout(0, 10));
        hero.setBorder(new EmptyBorder(20, 20, 20, 20));

        statusBadge = UiTheme.createBadge("Waiting for client", UiTheme.WARNING, new Color(53, 44, 19));
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(UiTheme.createTitle("Host Control Deck"), BorderLayout.WEST);
        topRow.add(statusBadge, BorderLayout.EAST);

        JPanel heroBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        heroBadges.setOpaque(false);
        heroBadges.add(UiTheme.createBadge("v" + Config.VERSION, UiTheme.TEXT, new Color(43, 49, 67)));
        heroBadges.add(UiTheme.createBadge("Port " + Config.DEFAULT_PORT, UiTheme.ACCENT, new Color(22, 35, 55)));
        heroBadges.add(UiTheme.createBadge("PIN protected", UiTheme.SUCCESS, new Color(27, 46, 34)));

        hero.add(topRow, BorderLayout.NORTH);
        hero.add(UiTheme.createSubtitle("Share IP and Session PIN with your client to start secure remote control."), BorderLayout.CENTER);
        hero.add(heroBadges, BorderLayout.SOUTH);

        JPanel leftCard = UiTheme.createSurfacePanel(new BorderLayout(0, 14));
        leftCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        leftCard.add(UiTheme.createSectionLabel("Session access"), BorderLayout.NORTH);

        JPanel leftGrid = new JPanel(new GridBagLayout());
        leftGrid.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        ipValue = UiTheme.createValueLabel("Fetching local address...");
        portValue = UiTheme.createValueLabel(String.valueOf(Config.DEFAULT_PORT));
        pinValue = UiTheme.createValueLabel("Generating...");

        JPanel ipRow = new JPanel(new BorderLayout(8, 0));
        ipRow.setOpaque(false);
        ipRow.add(ipValue, BorderLayout.CENTER);
        copyIpBtn = UiTheme.createSecondaryButton("Copy");
        copyIpBtn.setPreferredSize(new Dimension(84, 34));
        copyIpBtn.addActionListener(e -> copyIpToClipboard());
        ipRow.add(copyIpBtn, BorderLayout.EAST);

        addRow(leftGrid, gc, 0, "Host IP", ipRow);
        addRow(leftGrid, gc, 1, "Port", portValue);
        addRow(leftGrid, gc, 2, "Session PIN", pinValue);
        leftCard.add(leftGrid, BorderLayout.CENTER);

        JPanel rightCard = UiTheme.createSurfacePanel(new BorderLayout(0, 14));
        rightCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        rightCard.add(UiTheme.createSectionLabel("Streaming telemetry"), BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        statsRow.setOpaque(false);
        fpsValue = UiTheme.createValueLabel("--");
        dataValue = UiTheme.createValueLabel("--");
        statsRow.add(createMetricTile("Live FPS", fpsValue));
        statsRow.add(createMetricTile("Data per frame", dataValue));

        JPanel qualityCard = new JPanel(new BorderLayout(0, 8));
        qualityCard.setOpaque(false);
        qualityValue = UiTheme.createBadge("50%", UiTheme.TEXT, new Color(43, 49, 67));
        JPanel qualityHeader = new JPanel(new BorderLayout());
        qualityHeader.setOpaque(false);
        qualityHeader.add(UiTheme.createSubtitle("Quality profile"), BorderLayout.WEST);
        qualityHeader.add(qualityValue, BorderLayout.EAST);

        qualitySlider = new JSlider(1, 10, 5);
        qualitySlider.setOpaque(false);
        qualitySlider.setForeground(UiTheme.TEXT);
        qualitySlider.setPaintTicks(true);
        qualitySlider.setPaintLabels(true);
        qualitySlider.setMajorTickSpacing(3);
        qualitySlider.setMinorTickSpacing(1);
        qualitySlider.addChangeListener(e -> {
            float quality = qualitySlider.getValue() / 10.0f;
            qualityValue.setText((qualitySlider.getValue() * 10) + "%");
            if (host != null) {
                host.setCompressionQuality(quality);
            }
        });

        qualityCard.add(qualityHeader, BorderLayout.NORTH);
        qualityCard.add(qualitySlider, BorderLayout.CENTER);

        JPanel rightContent = new JPanel(new BorderLayout(0, 12));
        rightContent.setOpaque(false);
        rightContent.add(statsRow, BorderLayout.NORTH);
        rightContent.add(qualityCard, BorderLayout.CENTER);
        rightCard.add(rightContent, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setOpaque(false);
        center.add(leftCard);
        center.add(rightCard);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(UiTheme.createSubtitle("Tip: keep this window open while connected. You can adjust quality at any time."), BorderLayout.WEST);
        stopBtn = UiTheme.createDangerButton("Stop session");
        stopBtn.setPreferredSize(new Dimension(200, 42));
        stopBtn.addActionListener(e -> stopHosting());
        footer.add(stopBtn, BorderLayout.EAST);

        root.add(hero, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        add(root);

        updateLocalIp();
    }

    private JPanel createMetricTile(String title, JLabel value) {
        JPanel tile = UiTheme.createSurfacePanel(new BorderLayout(0, 8));
        tile.setBorder(new EmptyBorder(12, 12, 12, 12));
        value.setFont(UiTheme.TITLE_FONT.deriveFont(24f));
        tile.add(UiTheme.createSubtitle(title), BorderLayout.NORTH);
        tile.add(value, BorderLayout.CENTER);
        return tile;
    }

    private void addRow(JPanel card, GridBagConstraints gc, int row, String labelText, Component valueComponent) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        card.add(UiTheme.createKeyLabel(labelText), gc);

        gc.gridx = 1;
        gc.weightx = 1;
        card.add(valueComponent, gc);
    }

    private void updateLocalIp() {
        new Thread(() -> {
            try {
                String ip = InetAddress.getLocalHost().getHostAddress();
                SwingUtilities.invokeLater(() -> ipValue.setText(ip));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> ipValue.setText("Unavailable"));
            }
        }, "Host-IP-Resolver").start();
    }

    private void copyIpToClipboard() {
        String ip = ipValue.getText();
        if (ip == null || ip.isBlank() || ip.startsWith("Fetching") || ip.equals("Unavailable")) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(ip), null);
        copyIpBtn.setText("Copied");
        Timer timer = new Timer(1200, e -> copyIpBtn.setText("Copy IP"));
        timer.setRepeats(false);
        timer.start();
    }

    private void startHosting() {
        try {
            host = new Host();
            pinValue.setText(host.getSessionPin());
            host.start(new Host.HostStatusListener() {
                @Override
                public void onClientConnected(String address) {
                    SwingUtilities.invokeLater(() -> updateStatus("Connected", UiTheme.SUCCESS, new Color(27, 46, 34)));
                }

                @Override
                public void onClientDisconnected() {
                    SwingUtilities.invokeLater(() -> {
                        updateStatus("Client disconnected", UiTheme.WARNING, new Color(53, 44, 19));
                        stopBtn.setText("Close");
                    });
                }

                @Override
                public void onError(String message) {
                    SwingUtilities.invokeLater(() -> {
                        updateStatus("Error", UiTheme.ERROR, new Color(58, 28, 28));
                        JOptionPane.showMessageDialog(HostPanel.this, message, "Host Error",
                                JOptionPane.ERROR_MESSAGE);
                    });
                }

                @Override
                public void onFrameSent(int frameSize, int fps) {
                    SwingUtilities.invokeLater(() -> {
                        fpsValue.setText(fps + " fps");
                        dataValue.setText(String.format("%.1f KB", frameSize / 1024.0));
                    });
                }
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to start host: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus(String text, Color foreground, Color background) {
        statusBadge.setText(text);
        statusBadge.setForeground(foreground);
        statusBadge.setBackground(background);
    }

    private void stopHosting() {
        if (host != null) {
            host.stop();
        }
        dispose();
    }

    @Override
    public void dispose() {
        if (host != null) {
            host.stop();
        }
        super.dispose();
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
            GradientPaint paint = new GradientPaint(0, 0, new Color(12, 16, 24), getWidth(), getHeight(), new Color(7, 11, 18));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(96, 165, 250, 20));
            g2.fillOval(getWidth() - 220, -70, 280, 280);
            g2.setColor(new Color(88, 214, 141, 14));
            g2.fillOval(-100, getHeight() - 220, 300, 300);
            g2.dispose();
        }
    }
}
