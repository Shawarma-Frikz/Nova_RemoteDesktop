package remotedesktop.common;

import java.io.*;

public class InputData implements Serializable {
    private static final long serialVersionUID = 1L;

    public int x, y, button, keyCode, wheelAmount;

    public InputData() {}

    public static byte[] mouseMove(int x, int y) {
        InputData d = new InputData();
        d.x = x; d.y = y;
        return serialize(d);
    }

    public static byte[] mouseButton(int button, int x, int y) {
        InputData d = new InputData();
        d.button = button; d.x = x; d.y = y;
        return serialize(d);
    }

    public static byte[] key(int keyCode) {
        InputData d = new InputData();
        d.keyCode = keyCode;
        return serialize(d);
    }

    public static byte[] wheel(int amount) {
        InputData d = new InputData();
        d.wheelAmount = amount;
        return serialize(d);
    }

    public static byte[] serialize(InputData d) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(d);
            oos.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    public static InputData deserialize(byte[] data) {
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(data);
            ObjectInputStream ois = new ObjectInputStream(bais);
            return (InputData) ois.readObject();
        } catch (Exception e) {
            return new InputData();
        }
    }
}
