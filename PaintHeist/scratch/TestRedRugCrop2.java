import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class TestRedRugCrop2 {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        BufferedImage red = sheet.getSubimage(555, 318, 65, 78);
        ImageIO.write(red, "png", new File("scratch/test_red_rug.png"));
    }
}
