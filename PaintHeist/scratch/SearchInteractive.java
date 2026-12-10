import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class SearchInteractive {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        // Slice strip from x=350 to 600, y=500 to 670
        BufferedImage strip = sheet.getSubimage(350, 500, 250, 170);
        ImageIO.write(strip, "png", new File("scratch/interactive_strip.png"));
        System.out.println("Saved interactive_strip.png");
    }
}
