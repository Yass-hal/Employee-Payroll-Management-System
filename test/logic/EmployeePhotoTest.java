package logic;

import exceptions.ValidationException;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

public class EmployeePhotoTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void readsTheOriginalBytesOfAValidPhoto() throws Exception {
        Path photo = folder.newFile("photo.png").toPath();
        ImageIO.write(new BufferedImage(20, 30, BufferedImage.TYPE_INT_RGB), "png", photo.toFile());

        assertArrayEquals(Files.readAllBytes(photo), EmployeePhoto.read(photo));
    }

    @Test
    public void rejectsTextRenamedAsAPhoto() throws Exception {
        Path photo = folder.newFile("fake.png").toPath();
        Files.writeString(photo, "Photo filename only");

        assertThrows(ValidationException.class, () -> EmployeePhoto.read(photo));
    }

    @Test
    public void rejectsFilesLargerThanTheDatabaseColumn() throws Exception {
        Path photo = folder.newFile("large.png").toPath();
        Files.write(photo, new byte[65_536]);

        assertThrows(ValidationException.class, () -> EmployeePhoto.read(photo));
    }
}
