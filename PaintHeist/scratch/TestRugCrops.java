import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class TestRugCrops {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        BufferedImage blue = sheet.getSubimage(640, 318, 54, 78);
        ImageIO.write(blue, "png", new File("scratch/test_blue_rug.png"));

        BufferedImage red = sheet.getSubimage(545, 318, 75, 78);
        ImageIO.write(red, "png", new File("scratch/test_red_rug.png"));
        System.out.println("Saved test rugs to scratch/");
    }
}
