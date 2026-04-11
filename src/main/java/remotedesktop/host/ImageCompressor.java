package remotedesktop.host;

import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

public class ImageCompressor {
    private float quality;
    private ImageWriter jpegWriter;
    private ImageWriteParam writeParam;

    public ImageCompressor(float quality) {
        this.quality = quality;
        initWriter();
    }

    private void initWriter() {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (writers.hasNext()) {
            jpegWriter = writers.next();
            writeParam = jpegWriter.getDefaultWriteParam();
            writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            writeParam.setCompressionQuality(quality);
        }
    }

    public byte[] compress(BufferedImage image) throws IOException {
        // Convert to RGB if needed (JPEG doesn't support alpha)
        if (image.getType() != BufferedImage.TYPE_INT_RGB) {
            BufferedImage rgb = new BufferedImage(
                image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
            rgb.getGraphics().drawImage(image, 0, 0, null);
            image = rgb;
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        jpegWriter.setOutput(new MemoryCacheImageOutputStream(baos));
        jpegWriter.write(null, new IIOImage(image, null, null), writeParam);
        return baos.toByteArray();
    }

    public void setQuality(float quality) {
        this.quality = Math.max(0.1f, Math.min(1.0f, quality));
        writeParam.setCompressionQuality(this.quality);
    }

    public float getQuality() { return quality; }
}
