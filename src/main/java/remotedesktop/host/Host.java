package remotedesktop.host;

import remotedesktop.common.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class Host {
    private final ScreenCapture screenCapture;
    private final ImageCompressor compressor;
    private final InputSimulator inputSimulator;
    private final HostServer server;
    private Thread captureThread;
    private volatile boolean running = false;
    private volatile boolean sessionAccepted = false;
    private final String sessionPin;
    private HostStatusListener statusListener;

    public interface HostStatusListener {
        void onClientConnected(String address);
        void onClientDisconnected();
        void onError(String message);
        void onFrameSent(int frameSize, int fps);
    }

    public Host() throws AWTException {
        this.screenCapture = new ScreenCapture();
        this.compressor = new ImageCompressor(Config.COMPRESSION_QUALITY);
        this.inputSimulator = new InputSimulator();
        this.server = new HostServer(Config.DEFAULT_PORT);
        this.sessionPin = generateSessionPin();
    }

    private String generateSessionPin() {
        SecureRandom random = new SecureRandom();
        int max = (int) Math.pow(10, Config.SESSION_PIN_LENGTH);
        int value = random.nextInt(max);
        return String.format("%0" + Config.SESSION_PIN_LENGTH + "d", value);
    }

    public void start(HostStatusListener listener) {
        this.statusListener = listener;
        this.sessionAccepted = false;

        new Thread(() -> {
            try {
                server.setMessageListener(this::handleMessage);
                server.connect();
            } catch (IOException e) {
                if (statusListener != null)
                    statusListener.onError("Connection error: " + e.getMessage());
            }
        }, "Host-Connector").start();
    }

    private void startScreenStreaming() {
        running = true;
        long[] fpsTracker = {0, System.currentTimeMillis()};

        captureThread = new Thread(() -> {
            while (running && server.isConnected()) {
                try {
                    long start = System.currentTimeMillis();

                    BufferedImage frame = screenCapture.captureScreen();
                    byte[] compressed = compressor.compress(frame);

                    // Prepend screen dimensions (4 bytes each)
                    byte[] withDims = prependDimensions(compressed,
                        screenCapture.getScreenWidth(), screenCapture.getScreenHeight());

                    server.send(new Message(MessageType.SCREEN_FRAME, withDims));

                    // FPS tracking
                    fpsTracker[0]++;
                    long now = System.currentTimeMillis();
                    if (now - fpsTracker[1] >= 1000) {
                        int fps = (int) fpsTracker[0];
                        if (statusListener != null)
                            statusListener.onFrameSent(compressed.length, fps);
                        fpsTracker[0] = 0;
                        fpsTracker[1] = now;
                    }

                    long elapsed = System.currentTimeMillis() - start;
                    long sleep = Config.CAPTURE_DELAY_MS - elapsed;
                    if (sleep > 0) Thread.sleep(sleep);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (IOException e) {
                    if (running) System.err.println("[Host] Send error: " + e.getMessage());
                    break;
                } catch (Exception e) {
                    if (running) System.err.println("[Host] Capture error: " + e.getMessage());
                }
            }

            if (statusListener != null) statusListener.onClientDisconnected();
        }, "Host-Capture");
        captureThread.setDaemon(true);
        captureThread.start();
    }

    private byte[] prependDimensions(byte[] imageData, int width, int height) {
        byte[] result = new byte[8 + imageData.length];
        ByteBuffer.wrap(result).putInt(width).putInt(height);
        System.arraycopy(imageData, 0, result, 8, imageData.length);
        return result;
    }

    private void handleMessage(Message msg) {
        InputData input;
        switch (msg.getType()) {
            case CONNECT_REQUEST:
                if (sessionAccepted)
                    break;

                String payload = new String(msg.getData(), StandardCharsets.UTF_8);
                String[] parts = payload.split("\\n", 2);
                String version = parts.length > 0 ? parts[0].trim() : "";
                String pin = parts.length > 1 ? parts[1].trim() : "";

                if (!Config.VERSION.equals(version)) {
                    try {
                        server.send(new Message(MessageType.CONNECT_REJECT,
                                ("Version mismatch: host " + Config.VERSION + ", client " + version)
                                        .getBytes(StandardCharsets.UTF_8)));
                    } catch (IOException ignored) {
                    }
                    stop();
                    break;
                }

                if (!sessionPin.equals(pin)) {
                    try {
                        server.send(new Message(MessageType.CONNECT_REJECT,
                                "Invalid session PIN. Ask host for the current PIN."
                                        .getBytes(StandardCharsets.UTF_8)));
                    } catch (IOException ignored) {
                    }
                    stop();
                    break;
                }

                sessionAccepted = true;
                try {
                    server.send(new Message(MessageType.CONNECT_ACCEPT,
                            Config.APP_NAME.getBytes(StandardCharsets.UTF_8)));
                } catch (IOException e) {
                    if (statusListener != null)
                        statusListener.onError("Failed to accept client: " + e.getMessage());
                    stop();
                    break;
                }

                if (statusListener != null)
                    statusListener.onClientConnected(server.getLocalAddress());

                startScreenStreaming();
                break;
            case MOUSE_MOVE:
                input = InputData.deserialize(msg.getData());
                inputSimulator.moveMouse(input.x, input.y);
                break;
            case MOUSE_PRESS:
                input = InputData.deserialize(msg.getData());
                inputSimulator.moveMouse(input.x, input.y);
                inputSimulator.pressMouseButton(input.button);
                break;
            case MOUSE_RELEASE:
                input = InputData.deserialize(msg.getData());
                inputSimulator.releaseMouseButton(input.button);
                break;
            case MOUSE_WHEEL:
                input = InputData.deserialize(msg.getData());
                inputSimulator.scrollMouse(input.wheelAmount);
                break;
            case KEY_PRESS:
                input = InputData.deserialize(msg.getData());
                inputSimulator.pressKey(input.keyCode);
                break;
            case KEY_RELEASE:
                input = InputData.deserialize(msg.getData());
                inputSimulator.releaseKey(input.keyCode);
                break;
            case DISCONNECT:
                stop();
                break;
            case PING:
                try { server.send(new Message(MessageType.PONG)); }
                catch (IOException ignored) {}
                break;
            default:
                break;
        }
    }

    public void setCompressionQuality(float quality) {
        compressor.setQuality(quality);
    }

    public void stop() {
        running = false;
        sessionAccepted = false;
        server.disconnect();
        if (captureThread != null) captureThread.interrupt();
    }

    public boolean isRunning() { return running; }
    public String getLocalAddress() { return server.getLocalAddress(); }
    public int getPort() { return Config.DEFAULT_PORT; }
    public String getSessionPin() { return sessionPin; }
}
