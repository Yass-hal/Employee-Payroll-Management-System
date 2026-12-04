package logic;

import exceptions.ValidationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class EmployeePhoto {
    private static final int MAX_BYTES = 65_535;
    private static final int MAX_DIMENSION = 4_096;

    private EmployeePhoto() {}

    public static byte[] read(Path path) throws IOException {
        if (!Files.isRegularFile(path)) {
            throw new ValidationException("Choose a photo file.");
        }
        byte[] photo;
        try (InputStream file = Files.newInputStream(path)) {
            photo = file.readNBytes(MAX_BYTES + 1);
        }
        if (photo.length > MAX_BYTES) {
            throw new ValidationException("Choose a photo no larger than 65,535 bytes.");
        }
        try (MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(photo))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new ValidationException("Choose a JPEG, PNG, or GIF photo.");
            }
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG")
                        && !format.equalsIgnoreCase("GIF")) {
                    throw new ValidationException("Choose a JPEG, PNG, or GIF photo.");
                }
                reader.setInput(input);
                if (reader.getWidth(0) > MAX_DIMENSION || reader.getHeight(0) > MAX_DIMENSION) {
                    throw new ValidationException("Choose a photo up to 4096 pixels wide and tall.");
                }
                reader.read(0);
            } finally {
                reader.dispose();
            }
        }
        return photo;
    }
}
