package remotedesktop.host;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ScreenCapture {
    private final Robot robot;
    private final Rectangle screenBounds;

    public ScreenCapture() throws AWTException {
        this.robot = new Robot();
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        this.screenBounds = gd.getDefaultConfiguration().getBounds();
    }

    public BufferedImage captureScreen() {
        return robot.createScreenCapture(screenBounds);
    }

    public int getScreenWidth() { return screenBounds.width; }
    public int getScreenHeight() { return screenBounds.height; }
    public Dimension getScreenSize() {
        return new Dimension(screenBounds.width, screenBounds.height);
    }
}
