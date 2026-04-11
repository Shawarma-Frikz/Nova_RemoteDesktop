package remotedesktop.host;

import java.awt.*;
import java.awt.event.InputEvent;

public class InputSimulator {
    private final Robot robot;

    public InputSimulator() throws AWTException {
        this.robot = new Robot();
        this.robot.setAutoDelay(0);
        this.robot.setAutoWaitForIdle(false);
    }

    public void moveMouse(int x, int y) {
        robot.mouseMove(x, y);
    }

    public void pressMouseButton(int button) {
        robot.mousePress(getMask(button));
    }

    public void releaseMouseButton(int button) {
        robot.mouseRelease(getMask(button));
    }

    public void scrollMouse(int amount) {
        robot.mouseWheel(amount);
    }

    public void pressKey(int keyCode) {
        try { robot.keyPress(keyCode); }
        catch (IllegalArgumentException ignored) {}
    }

    public void releaseKey(int keyCode) {
        try { robot.keyRelease(keyCode); }
        catch (IllegalArgumentException ignored) {}
    }

    private int getMask(int button) {
        switch (button) {
            case 1: return InputEvent.BUTTON1_DOWN_MASK;
            case 2: return InputEvent.BUTTON2_DOWN_MASK;
            case 3: return InputEvent.BUTTON3_DOWN_MASK;
            default: return InputEvent.BUTTON1_DOWN_MASK;
        }
    }
}
