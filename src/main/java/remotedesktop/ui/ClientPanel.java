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

    public ClientPanel(String hostAddress) {
        this.hostAddress = hostAddress;
        setTitle("Remote View · " + hostAddress + " · " + Config.APP_NAME);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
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

        JPanel toolbar = UiTheme.createSurfacePanel(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel hostInfo = new JPanel();
        hostInfo.setOpaque(false);
        hostInfo.setLayout(new BoxLayout(hostInfo, BoxLayout.Y_AXIS));
        hostInfo.add(UiTheme.createSubtitle("Connected host"));
        hostInfo.add(Box.createVerticalStrut(4));
        hostInfo.add(UiTheme.createSectionLabel(hostAddress));

        statusBadge = UiTheme.createBadge("Connecting", UiTheme.WARNING, new Color(53, 44, 19));
        fpsBadge = UiTheme.createBadge("FPS --", UiTheme.SUCCESS, new Color(27, 46, 34));

        disconnectBtn = UiTheme.createDangerButton("Disconnect");
        disconnectBtn.addActionListener(e -> handleDisconnect());

        JPanel metrics = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        metrics.setOpaque(false);
        metrics.add(statusBadge);
        metrics.add(fpsBadge);
        metrics.add(disconnectBtn);

        toolbar.add(hostInfo, BorderLayout.WEST);
        toolbar.add(metrics, BorderLayout.EAST);

        viewer = new ScreenViewer();
        JPanel viewerCard = UiTheme.createSurfacePanel(new BorderLayout());
        viewerCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        viewerCard.add(viewer, BorderLayout.CENTER);

        JLabel hint = UiTheme.createSubtitle("Click the viewer to capture input. Press Esc to release focus.");
        hint.setHorizontalAlignment(SwingConstants.CENTER);

        root.add(toolbar, BorderLayout.NORTH);
        root.add(viewerCard, BorderLayout.CENTER);
        root.add(hint, BorderLayout.SOUTH);
        add(root);
    }

    private void connectToHost() {
        client = new Client(hostAddress, viewer);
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
            GradientPaint paint = new GradientPaint(0, 0, UiTheme.BACKGROUND, 0, getHeight(), new Color(9, 12, 18));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(88, 214, 141, 16));
            g2.fillOval(-90, -40, 220, 220);
            g2.dispose();
        }
    }
}
