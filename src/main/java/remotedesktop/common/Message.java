package remotedesktop.common;

import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MessageType type;
    private final byte[] data;
    private final long timestamp;

    public Message(MessageType type, byte[] data) {
        this.type = type;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public Message(MessageType type) {
        this(type, new byte[0]);
    }

    public MessageType getType() { return type; }
    public byte[] getData() { return data; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "Message{type=" + type + ", dataSize=" + (data != null ? data.length : 0) + "}";
    }
}
