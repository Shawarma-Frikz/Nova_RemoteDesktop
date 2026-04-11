package remotedesktop.client;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class ImageDecoder {

    public BufferedImage decode(byte[] data) {
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, data.length - 8);
            return ImageIO.read(bais);
        } catch (IOException e) {
            System.err.println("[Client] Failed to decode frame: " + e.getMessage());
            return null;
        }
    }

    public int[] extractDimensions(byte[] data) {
        if (data.length < 8)
            return new int[] { 1920, 1080 };
        int width = ((data[0] & 0xFF) << 24) | ((data[1] & 0xFF) << 16) |
                ((data[2] & 0xFF) << 8) | (data[3] & 0xFF);
        int height = ((data[4] & 0xFF) << 24) | ((data[5] & 0xFF) << 16) |
                ((data[6] & 0xFF) << 8) | (data[7] & 0xFF);
        return new int[] { width, height };
    }
}
