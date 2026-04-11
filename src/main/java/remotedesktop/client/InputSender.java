package remotedesktop.client;

import remotedesktop.common.*;

import java.io.IOException;

public class InputSender {
    private final ClientConnection connection;

    public InputSender(ClientConnection connection) {
        this.connection = connection;
    }

    public void sendMouseMove(int x, int y) {
        send(new Message(MessageType.MOUSE_MOVE, InputData.mouseMove(x, y)));
    }

    public void sendMousePress(int button, int x, int y) {
        send(new Message(MessageType.MOUSE_PRESS, InputData.mouseButton(button, x, y)));
    }

    public void sendMouseRelease(int button, int x, int y) {
        send(new Message(MessageType.MOUSE_RELEASE, InputData.mouseButton(button, x, y)));
    }

    public void sendMouseWheel(int amount) {
        send(new Message(MessageType.MOUSE_WHEEL, InputData.wheel(amount)));
    }

    public void sendKeyPress(int keyCode) {
        send(new Message(MessageType.KEY_PRESS, InputData.key(keyCode)));
    }

    public void sendKeyRelease(int keyCode) {
        send(new Message(MessageType.KEY_RELEASE, InputData.key(keyCode)));
    }

    public void sendDisconnect() {
        send(new Message(MessageType.DISCONNECT));
    }

    private void send(Message msg) {
        try {
            connection.send(msg);
        } catch (IOException e) {
            System.err.println("[InputSender] Failed to send: " + e.getMessage());
        }
    }
}
