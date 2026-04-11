package remotedesktop.common;

@FunctionalInterface
public interface MessageListener {
    void onMessage(Message message);
}
