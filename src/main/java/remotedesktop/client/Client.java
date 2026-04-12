package remotedesktop.client;

import remotedesktop.common.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

public class Client {
    private final ClientConnection connection;
    private final ImageDecoder decoder;
    private final ScreenViewer viewer;
    private final InputSender inputSender;
    private final InputCapture inputCapture;
    private final CountDownLatch handshakeLatch = new CountDownLatch(1);
    private volatile boolean handshakeAccepted = false;
    private ClientStatusListener statusListener;

    public interface ClientStatusListener {
        void onConnected();

        void onDisconnected();

        void onError(String message);

        void onFrameReceived(int fps);
    }

    public Client(String hostAddress, String sessionPin, ScreenViewer viewer) {
        this.viewer = viewer;
        this.connection = new ClientConnection(hostAddress, Config.DEFAULT_PORT, sessionPin);
        this.decoder = new ImageDecoder();
        this.inputSender = new InputSender(connection);
        this.inputCapture = new InputCapture(inputSender, viewer);
    }

    public void connect(ClientStatusListener listener) {
        this.statusListener = listener;

        new Thread(() -> {
            try {
                connection.setMessageListener(this::handleMessage);
                connection.connect();

                if (!handshakeLatch.await(Config.HANDSHAKE_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                    if (statusListener != null)
                        statusListener.onError("Handshake timed out. Please retry.");
                    disconnect();
                }

            } catch (IOException e) {
                if (statusListener != null)
                    statusListener.onError("Cannot connect: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                if (statusListener != null)
                    statusListener.onError("Connection interrupted.");
                disconnect();
            }
        }, "Client-Connector").start();
    }

    private void handleMessage(Message msg) {
        switch (msg.getType()) {
            case CONNECT_ACCEPT:
                handshakeAccepted = true;
                SwingUtilities.invokeLater(() -> {
                    viewer.addMouseListener(inputCapture);
                    viewer.addMouseMotionListener(inputCapture);
                    viewer.addMouseWheelListener(inputCapture);
                    viewer.addKeyListener(inputCapture);
                    inputCapture.setActive(true);
                    viewer.requestFocusInWindow();
                    if (statusListener != null)
                        statusListener.onConnected();
                });
                handshakeLatch.countDown();
                break;

            case CONNECT_REJECT:
                String reason = new String(msg.getData(), StandardCharsets.UTF_8);
                handshakeLatch.countDown();
                if (statusListener != null)
                    statusListener.onError(reason.isBlank() ? "Connection rejected by host." : reason);
                disconnect();
                break;

            case SCREEN_FRAME:
                if (!handshakeAccepted)
                    break;
                int[] dims = decoder.extractDimensions(msg.getData());
                viewer.setHostResolution(dims[0], dims[1]);
                BufferedImage frame = decoder.decode(msg.getData());
                viewer.updateFrame(frame);
                if (statusListener != null)
                    statusListener.onFrameReceived(viewer.getDisplayFps());
                break;

            case DISCONNECT:
                handshakeLatch.countDown();
                disconnect();
                if (statusListener != null)
                    statusListener.onDisconnected();
                break;

            case PONG:
                System.out.println("[Client] Pong received.");
                break;

            default:
                break;
        }
    }

    public void disconnect() {
        handshakeAccepted = false;
        inputCapture.setActive(false);
        viewer.removeMouseListener(inputCapture);
        viewer.removeMouseMotionListener(inputCapture);
        viewer.removeMouseWheelListener(inputCapture);
        viewer.removeKeyListener(inputCapture);
        inputSender.sendDisconnect();
        connection.disconnect();
        handshakeLatch.countDown();
    }

    public boolean isConnected() {
        return connection.isConnected();
    }
}
