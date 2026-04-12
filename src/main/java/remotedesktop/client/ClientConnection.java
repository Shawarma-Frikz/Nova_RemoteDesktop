package remotedesktop.client;

import remotedesktop.common.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClientConnection implements NetworkHandler {
    private final String hostAddress;
    private final int port;
    private final String sessionPin;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private MessageListener listener;
    private volatile boolean connected = false;
    private Thread listenerThread;

    public ClientConnection(String hostAddress, int port, String sessionPin) {
        this.hostAddress = hostAddress;
        this.port = port;
        this.sessionPin = sessionPin == null ? "" : sessionPin.trim();
    }

    @Override
    public void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(hostAddress, port), Config.CONNECTION_TIMEOUT);
        socket.setTcpNoDelay(true);
        socket.setSendBufferSize(Config.BUFFER_SIZE);
        socket.setReceiveBufferSize(Config.BUFFER_SIZE);

        out = new ObjectOutputStream(new BufferedOutputStream(
                socket.getOutputStream(), Config.BUFFER_SIZE));
        out.flush();
        in = new ObjectInputStream(new BufferedInputStream(
                socket.getInputStream(), Config.BUFFER_SIZE));

        connected = true;
        String payload = Config.VERSION + "\n" + sessionPin;
        send(new Message(MessageType.CONNECT_REQUEST,
            payload.getBytes(StandardCharsets.UTF_8)));
        System.out.println("[Client] Connected to " + hostAddress + ":" + port);
        startListenerThread();
    }

    private void startListenerThread() {
        listenerThread = new Thread(() -> {
            while (connected) {
                try {
                    Message msg = (Message) in.readObject();
                    if (listener != null)
                        listener.onMessage(msg);
                } catch (EOFException | SocketException e) {
                    System.out.println("[Client] Host disconnected.");
                    disconnect();
                } catch (Exception e) {
                    if (connected)
                        System.err.println("[Client] Listener error: " + e.getMessage());
                    disconnect();
                }
            }
        }, "Client-Listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    @Override
    public synchronized void send(Message message) throws IOException {
        if (!connected || out == null)
            return;
        try {
            out.writeObject(message);
            out.flush();
            out.reset();
        } catch (IOException e) {
            disconnect();
            throw e;
        }
    }

    @Override
    public void disconnect() {
        connected = false;
        try {
            if (out != null)
                out.close();
        } catch (IOException ignored) {
        }
        try {
            if (in != null)
                in.close();
        } catch (IOException ignored) {
        }
        try {
            if (socket != null)
                socket.close();
        } catch (IOException ignored) {
        }
        System.out.println("[Client] Disconnected.");
    }

    @Override
    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean isConnected() {
        return connected;
    }
}
