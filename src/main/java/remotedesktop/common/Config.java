package remotedesktop.common;

public class Config {
    public static final int DEFAULT_PORT = 5900;
    public static final int FRAME_RATE = 15;
    public static final int CAPTURE_DELAY_MS = 1000 / FRAME_RATE;
    public static final float COMPRESSION_QUALITY = 0.5f;
    public static final int BUFFER_SIZE = 131072; // 128KB
    public static final int CONNECTION_TIMEOUT = 10000; // 10s
    public static final int HANDSHAKE_TIMEOUT_MS = 5000;
    public static final int SESSION_PIN_LENGTH = 6;
    public static final String APP_NAME = "Nova Remote Desktop";
    public static final String VERSION = "2.0";
}
