package remotedesktop.ui;

import remotedesktop.client.Client;
import remotedesktop.client.ScreenViewer;
import remotedesktop.common.Config;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ClientPanel extends JFrame {
    private Client client;
    private ScreenViewer viewer;
    private JLabel statusBadge;
    private JLabel fpsBadge;
    private JButton disconnectBtn;
    private final String hostAddress;
    private final String sessionPin;

    public ClientPanel(String hostAddress, String sessionPin) {
        this.hostAddress = hostAddress;
        this.sessionPin = sessionPin;
        setTitle("Client Viewport · " + hostAddress + " · " + Config.APP_NAME + " v" + Config.VERSION);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 680));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleDisconnect();
            }
        });
        buildUI();
        pack();
        setLocationRelativeTo(null);
        connectToHost();
    }

    private void buildUI() {
        JPanel root = new GradientPanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel topBar = UiTheme.createSurfacePanel(new BorderLayout(12, 0));
        topBar.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel hostInfo = new JPanel();
        hostInfo.setOpaque(false);
        hostInfo.setLayout(new BoxLayout(hostInfo, BoxLayout.Y_AXIS));
        hostInfo.add(UiTheme.createSubtitle("Remote target"));
        hostInfo.add(Box.createVerticalStrut(3));
        hostInfo.add(UiTheme.createSectionLabel(hostAddress));
        hostInfo.add(Box.createVerticalStrut(3));
        hostInfo.add(UiTheme.createSubtitle("Session PIN: " + sessionPin));

        statusBadge = UiTheme.createBadge("Connecting", UiTheme.WARNING, new Color(53, 44, 19));
        fpsBadge = UiTheme.createBadge("FPS --", UiTheme.SUCCESS, new Color(27, 46, 34));

        disconnectBtn = UiTheme.createDangerButton("Disconnect");
        disconnectBtn.addActionListener(e -> handleDisconnect());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(statusBadge);
        actions.add(fpsBadge);
        actions.add(disconnectBtn);

        topBar.add(hostInfo, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        viewer = new ScreenViewer();
        JPanel viewerShell = UiTheme.createSurfacePanel(new BorderLayout());
        viewerShell.setBorder(new EmptyBorder(12, 12, 12, 12));
        viewerShell.add(viewer, BorderLayout.CENTER);

        JPanel sidePanel = UiTheme.createSurfacePanel(new BorderLayout(0, 12));
        sidePanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        sidePanel.add(UiTheme.createSectionLabel("Control guide"), BorderLayout.NORTH);

        JPanel tips = new JPanel();
        tips.setOpaque(false);
        tips.setLayout(new BoxLayout(tips, BoxLayout.Y_AXIS));
        tips.add(UiTheme.createSubtitle("- Click viewer to capture keyboard/mouse."));
        tips.add(Box.createVerticalStrut(8));
        tips.add(UiTheme.createSubtitle("- Press Esc to release focus quickly."));
        tips.add(Box.createVerticalStrut(8));
        tips.add(UiTheme.createSubtitle("- Disconnect before closing this window."));
        tips.add(Box.createVerticalStrut(12));
        tips.add(UiTheme.createBadge("Realtime stream", UiTheme.ACCENT, new Color(22, 35, 55)));
        tips.add(Box.createVerticalStrut(8));
        tips.add(UiTheme.createBadge("PIN authenticated", UiTheme.SUCCESS, new Color(27, 46, 34)));
        sidePanel.add(tips, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, viewerShell, sidePanel);
        split.setOpaque(false);
        split.setBorder(null);
        split.setResizeWeight(0.78);
        split.setDividerSize(9);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel hint = UiTheme.createSubtitle("Remote input is active only while this client window is connected.");
        footer.add(hint, BorderLayout.WEST);

        root.add(topBar, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        add(root);
    }

    private void connectToHost() {
        client = new Client(hostAddress, sessionPin, viewer);
        client.connect(new Client.ClientStatusListener() {
            @Override
            public void onConnected() {
                SwingUtilities.invokeLater(() -> updateStatus("Connected", UiTheme.SUCCESS, new Color(27, 46, 34)));
            }

            @Override
            public void onDisconnected() {
                SwingUtilities.invokeLater(() -> {
                    updateStatus("Disconnected", UiTheme.WARNING, new Color(53, 44, 19));
                    disconnectBtn.setText("Close");
                });
            }

            @Override
            public void onError(String message) {
                SwingUtilities.invokeLater(() -> {
                    updateStatus("Error", UiTheme.ERROR, new Color(58, 28, 28));
                    JOptionPane.showMessageDialog(ClientPanel.this,
                            "Connection failed:\n" + message,
                            "Connection Error", JOptionPane.ERROR_MESSAGE);
                    dispose();
                });
            }

            @Override
            public void onFrameReceived(int fps) {
                SwingUtilities.invokeLater(() -> fpsBadge.setText("FPS " + fps));
            }
        });
    }

    private void updateStatus(String text, Color foreground, Color background) {
        statusBadge.setText(text);
        statusBadge.setForeground(foreground);
        statusBadge.setBackground(background);
    }

    private void handleDisconnect() {
        if (client != null && client.isConnected()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Disconnect from the remote host?", "Confirm Disconnect",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        if (client != null) {
            client.disconnect();
        }
        dispose();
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
            GradientPaint paint = new GradientPaint(0, 0, new Color(11, 16, 24), getWidth(), getHeight(), new Color(6, 10, 17));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(88, 214, 141, 18));
            g2.fillOval(-110, -80, 280, 280);
            g2.setColor(new Color(96, 165, 250, 12));
            g2.fillOval(getWidth() - 180, getHeight() - 180, 240, 240);
            g2.dispose();
        }
    }
}
