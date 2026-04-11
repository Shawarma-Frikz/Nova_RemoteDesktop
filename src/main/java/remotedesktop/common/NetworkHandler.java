package remotedesktop.common;

import java.io.IOException;

public interface NetworkHandler {
    void connect() throws IOException;
    void disconnect();
    void send(Message message) throws IOException;
    void setMessageListener(MessageListener listener);
    boolean isConnected();
}
