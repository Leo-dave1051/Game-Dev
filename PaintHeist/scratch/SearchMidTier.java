import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class SearchMidTier {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        // Slice strip from x=0 to 1024, y=280 to 450
        BufferedImage strip = sheet.getSubimage(0, 280, 1024, 150);
        ImageIO.write(strip, "png", new File("scratch/midtier_strip.png"));
        System.out.println("Saved midtier_strip.png");
    }
}
