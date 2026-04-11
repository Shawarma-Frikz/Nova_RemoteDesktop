package remotedesktop.common;

public enum MessageType {
    SCREEN_FRAME,
    MOUSE_MOVE,
    MOUSE_PRESS,
    MOUSE_RELEASE,
    MOUSE_WHEEL,
    KEY_PRESS,
    KEY_RELEASE,
    CONNECT_REQUEST,
    CONNECT_ACCEPT,
    CONNECT_REJECT,
    DISCONNECT,
    PING,
    PONG
}
