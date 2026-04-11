package remotedesktop.host;

import remotedesktop.common.*;

import java.io.*;
import java.net.*;

public class HostServer implements NetworkHandler {
    private ServerSocket serverSocket;
    private Socket clientSocket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private MessageListener listener;
    private volatile boolean connected = false;
    private final int port;
    private Thread listenerThread;

    public HostServer(int port) {
        this.port = port;
    }

    @Override
    public void connect() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("[Host] Server listening on port " + port);
        clientSocket = serverSocket.accept();
        clientSocket.setTcpNoDelay(true);
        clientSocket.setSendBufferSize(Config.BUFFER_SIZE);
        clientSocket.setReceiveBufferSize(Config.BUFFER_SIZE);

        // IMPORTANT: OOS must be created before OIS on both sides
        out = new ObjectOutputStream(new BufferedOutputStream(
            clientSocket.getOutputStream(), Config.BUFFER_SIZE));
        out.flush();
        in = new ObjectInputStream(new BufferedInputStream(
            clientSocket.getInputStream(), Config.BUFFER_SIZE));

        connected = true;
        System.out.println("[Host] Client connected: " + clientSocket.getInetAddress());
        startListenerThread();
    }

    private void startListenerThread() {
        listenerThread = new Thread(() -> {
            while (connected) {
                try {
                    Message msg = (Message) in.readObject();
                    if (listener != null) listener.onMessage(msg);
                } catch (EOFException | SocketException e) {
                    System.out.println("[Host] Client disconnected.");
                    disconnect();
                } catch (Exception e) {
                    if (connected) System.err.println("[Host] Listener error: " + e.getMessage());
                    disconnect();
                }
            }
        }, "Host-Listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    @Override
    public synchronized void send(Message message) throws IOException {
        if (!connected || out == null) return;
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
        try { if (out != null) out.close(); } catch (IOException ignored) {}
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        try { if (clientSocket != null) clientSocket.close(); } catch (IOException ignored) {}
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        System.out.println("[Host] Disconnected.");
    }

    @Override
    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean isConnected() { return connected; }

    public String getLocalAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "Unknown";
        }
    }
}
