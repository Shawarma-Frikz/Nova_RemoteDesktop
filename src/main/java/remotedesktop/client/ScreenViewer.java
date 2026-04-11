package remotedesktop.client;

import remotedesktop.ui.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

public class ScreenViewer extends JPanel {
    private volatile BufferedImage currentFrame;
    private Dimension hostResolution = new Dimension(1920, 1080);
    private int framesReceived = 0;
    private int displayFps = 0;
    private long fpsTimer = System.currentTimeMillis();

    public ScreenViewer() {
        setBackground(UiTheme.BACKGROUND);
        setPreferredSize(new Dimension(1280, 720));
        setFocusable(true);
        setDoubleBuffered(true);
    }

    public void updateFrame(BufferedImage frame) {
        if (frame == null) {
            return;
        }
        this.currentFrame = frame;

        framesReceived++;
        long now = System.currentTimeMillis();
        if (now - fpsTimer >= 1000) {
            displayFps = framesReceived;
            framesReceived = 0;
            fpsTimer = now;
        }

        SwingUtilities.invokeLater(this::repaint);
    }

    public void setHostResolution(int width, int height) {
        this.hostResolution = new Dimension(Math.max(1, width), Math.max(1, height));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        GradientPaint background = new GradientPaint(0, 0, UiTheme.BACKGROUND, 0, getHeight(), new Color(9, 12, 18));
        g2d.setPaint(background);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(new Color(255, 255, 255, 8));
        for (int x = 0; x < getWidth(); x += 24) {
            g2d.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += 24) {
            g2d.drawLine(0, y, getWidth(), y);
        }

        Rectangle renderBounds = getRenderBounds();

        if (currentFrame != null) {
            g2d.setColor(new Color(0, 0, 0, 110));
            g2d.fillRoundRect(renderBounds.x - 8, renderBounds.y - 8, renderBounds.width + 16, renderBounds.height + 16, 18, 18);

            Shape clip = new RoundRectangle2D.Float(renderBounds.x, renderBounds.y, renderBounds.width, renderBounds.height, 16, 16);
            g2d.setClip(clip);
            g2d.drawImage(currentFrame, renderBounds.x, renderBounds.y, renderBounds.width, renderBounds.height, null);
            g2d.setClip(null);

            g2d.setColor(new Color(255, 255, 255, 42));
            g2d.drawRoundRect(renderBounds.x, renderBounds.y, renderBounds.width, renderBounds.height, 16, 16);

            paintOverlayBadge(g2d, "LIVE", UiTheme.SUCCESS, 16, 16);
            paintOverlayBadge(g2d, displayFps + " FPS", UiTheme.ACCENT, getWidth() - 120, 16);
            paintOverlayBadge(g2d, hostResolution.width + " x " + hostResolution.height, UiTheme.MUTED, 16, getHeight() - 44);
        } else {
            paintEmptyState(g2d);
        }

        g2d.dispose();
    }

    private void paintOverlayBadge(Graphics2D g2d, String text, Color color, int x, int y) {
        Font font = new Font("Segoe UI", Font.BOLD, 12);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int width = fm.stringWidth(text) + 20;
        int height = 24;
        x = Math.max(16, Math.min(x, getWidth() - width - 16));
        y = Math.max(16, Math.min(y, getHeight() - height - 16));
        g2d.setColor(new Color(18, 22, 34, 220));
        g2d.fillRoundRect(x, y, width, height, 12, 12);
        g2d.setColor(color);
        g2d.drawRoundRect(x, y, width, height, 12, 12);
        g2d.setColor(UiTheme.TEXT);
        g2d.drawString(text, x + 10, y + 16);
    }

    private void paintEmptyState(Graphics2D g2d) {
        int cardWidth = Math.min(420, getWidth() - 40);
        int cardHeight = 170;
        int cardX = (getWidth() - cardWidth) / 2;
        int cardY = (getHeight() - cardHeight) / 2;

        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.fillRoundRect(cardX - 10, cardY - 10, cardWidth + 20, cardHeight + 20, 22, 22);

        g2d.setColor(UiTheme.SURFACE);
        g2d.fillRoundRect(cardX, cardY, cardWidth, cardHeight, 20, 20);
        g2d.setColor(UiTheme.BORDER);
        g2d.drawRoundRect(cardX, cardY, cardWidth, cardHeight, 20, 20);

        g2d.setColor(UiTheme.TEXT);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 21));
        String title = "Waiting for host stream";
        FontMetrics titleMetrics = g2d.getFontMetrics();
        g2d.drawString(title, cardX + (cardWidth - titleMetrics.stringWidth(title)) / 2, cardY + 66);

        g2d.setColor(UiTheme.MUTED);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        String message = "Once the host accepts the connection, frames will appear here.";
        FontMetrics messageMetrics = g2d.getFontMetrics();
        g2d.drawString(message, cardX + (cardWidth - messageMetrics.stringWidth(message)) / 2, cardY + 98);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String hint = "Click to send input when the session is live";
        FontMetrics hintMetrics = g2d.getFontMetrics();
        g2d.drawString(hint, cardX + (cardWidth - hintMetrics.stringWidth(hint)) / 2, cardY + 128);
    }

    private Rectangle getRenderBounds() {
        int padding = 20;
        int availableWidth = Math.max(1, getWidth() - padding * 2);
        int availableHeight = Math.max(1, getHeight() - padding * 2);

        double scaleX = (double) availableWidth / hostResolution.width;
        double scaleY = (double) availableHeight / hostResolution.height;
        double scale = Math.min(scaleX, scaleY);

        int drawW = Math.max(1, (int) (hostResolution.width * scale));
        int drawH = Math.max(1, (int) (hostResolution.height * scale));
        int drawX = (getWidth() - drawW) / 2;
        int drawY = (getHeight() - drawH) / 2;
        return new Rectangle(drawX, drawY, drawW, drawH);
    }

    public Point toHostCoordinates(Point viewerPoint) {
        Rectangle renderBounds = getRenderBounds();
        if (!renderBounds.contains(viewerPoint)) {
            return new Point(hostResolution.width / 2, hostResolution.height / 2);
        }

        double scaleX = (double) renderBounds.width / hostResolution.width;
        double scaleY = (double) renderBounds.height / hostResolution.height;
        double scale = Math.min(scaleX, scaleY);

        int hostX = (int) ((viewerPoint.x - renderBounds.x) / scale);
        int hostY = (int) ((viewerPoint.y - renderBounds.y) / scale);

        hostX = Math.max(0, Math.min(hostResolution.width - 1, hostX));
        hostY = Math.max(0, Math.min(hostResolution.height - 1, hostY));

        return new Point(hostX, hostY);
    }

    public int getDisplayFps() {
        return displayFps;
    }
}
