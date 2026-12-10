import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class SearchSecurityTech {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        // Slice a vertical strip on the left side from y=380 to 650
        BufferedImage strip = sheet.getSubimage(10, 400, 300, 270);
        ImageIO.write(strip, "png", new File("scratch/security_strip.png"));
        System.out.println("Saved security_strip.png");
    }
}
