package remotedesktop.client;

import java.awt.*;
import java.awt.event.*;

public class InputCapture implements MouseListener, MouseMotionListener,
        MouseWheelListener, KeyListener {
    private final InputSender sender;
    private final ScreenViewer viewer;
    private volatile boolean active = false;

    public InputCapture(InputSender sender, ScreenViewer viewer) {
        this.sender = sender;
        this.viewer = viewer;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (!active)
            return;
        Point host = viewer.toHostCoordinates(e.getPoint());
        sender.sendMouseMove(host.x, host.y);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (!active)
            return;
        Point host = viewer.toHostCoordinates(e.getPoint());
        sender.sendMouseMove(host.x, host.y);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (!active)
            return;
        viewer.requestFocusInWindow();
        Point host = viewer.toHostCoordinates(e.getPoint());
        sender.sendMousePress(e.getButton(), host.x, host.y);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!active)
            return;
        Point host = viewer.toHostCoordinates(e.getPoint());
        sender.sendMouseRelease(e.getButton(), host.x, host.y);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (!active)
            return;
        sender.sendMouseWheel(e.getWheelRotation());
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!active)
            return;
        sender.sendKeyPress(e.getKeyCode());
        e.consume();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (!active)
            return;
        sender.sendKeyRelease(e.getKeyCode());
        e.consume();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
