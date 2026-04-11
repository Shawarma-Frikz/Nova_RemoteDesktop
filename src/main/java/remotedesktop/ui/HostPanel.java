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
    private JButton stopBtn;
    private JButton copyIpBtn;
    private JSlider qualitySlider;

    public HostPanel() {
        setTitle("Host Session · " + Config.APP_NAME);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        startHosting();
    }

    private void buildUI() {
        JPanel root = new GradientPanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel header = UiTheme.createSurfacePanel(new BorderLayout(0, 8));
        header.setBorder(new EmptyBorder(18, 18, 18, 18));
        header.add(UiTheme.createTitle("Hosting session"), BorderLayout.NORTH);
        header.add(UiTheme.createSubtitle(
                "Share the IP address with the remote user and keep this window open while connected."),
                BorderLayout.CENTER);

        JPanel headerBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headerBadges.setOpaque(false);
        headerBadges.add(UiTheme.createBadge("Port " + Config.DEFAULT_PORT, UiTheme.ACCENT, new Color(22, 35, 55)));
        headerBadges.add(UiTheme.createBadge("Quality adjustable", UiTheme.WARNING, new Color(53, 44, 19)));
        header.add(headerBadges, BorderLayout.SOUTH);

        JPanel infoCard = UiTheme.createSurfacePanel(new GridBagLayout());
        infoCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        statusBadge = UiTheme.createBadge("Waiting for client", UiTheme.WARNING, new Color(53, 44, 19));
        ipValue = UiTheme.createValueLabel("Fetching local address...");
        portValue = UiTheme.createValueLabel(String.valueOf(Config.DEFAULT_PORT));
        fpsValue = UiTheme.createValueLabel("--");
        dataValue = UiTheme.createValueLabel("--");
        qualityValue = UiTheme.createBadge("50%", UiTheme.TEXT, new Color(43, 49, 67));

        addRow(infoCard, gc, 0, "Status", statusBadge);

        JPanel ipRow = new JPanel(new BorderLayout(8, 0));
        ipRow.setOpaque(false);
        ipRow.add(ipValue, BorderLayout.CENTER);
        copyIpBtn = UiTheme.createSecondaryButton("Copy IP");
        copyIpBtn.addActionListener(e -> copyIpToClipboard());
        ipRow.add(copyIpBtn, BorderLayout.EAST);
        addRow(infoCard, gc, 1, "Your IP", ipRow);

        addRow(infoCard, gc, 2, "Port", portValue);
        addRow(infoCard, gc, 3, "Frames", fpsValue);
        addRow(infoCard, gc, 4, "Data/frame", dataValue);

        JPanel qualityCard = UiTheme.createSurfacePanel(new BorderLayout(0, 10));
        qualityCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        qualityCard.add(UiTheme.createSectionLabel("Stream quality"), BorderLayout.NORTH);

        JPanel qualityHeader = new JPanel(new BorderLayout());
        qualityHeader.setOpaque(false);
        qualityHeader.add(UiTheme.createSubtitle(
                "Lower values reduce bandwidth while higher values preserve detail."), BorderLayout.CENTER);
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

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        stopBtn = UiTheme.createDangerButton("Stop session");
        stopBtn.setPreferredSize(new Dimension(180, 42));
        stopBtn.addActionListener(e -> stopHosting());
        actions.add(stopBtn);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.add(qualityCard, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(infoCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        add(root);

        updateLocalIp();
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
            GradientPaint paint = new GradientPaint(0, 0, UiTheme.BACKGROUND, 0, getHeight(), new Color(10, 13, 20));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(96, 165, 250, 18));
            g2.fillOval(getWidth() - 160, -40, 220, 220);
            g2.dispose();
        }
    }
}
