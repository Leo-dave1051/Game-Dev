import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class FindRugBoundaries {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        // Look between x=610 and 695, y=320 and 400
        // Find where the blue rug actually begins and ends
        for (int x = 618; x <= 635; x++) {
            int rgb = sheet.getRGB(x, 350);
            int r = (rgb >> 16) & 0xff, g = (rgb >> 8) & 0xff, b = rgb & 0xff;
            System.out.printf("x=%d, y=350: rgb=(%d, %d, %d)\n", x, r, g, b);
        }
        System.out.println("--- Right side ---");
        for (int x = 675; x <= 690; x++) {
            int rgb = sheet.getRGB(x, 350);
            int r = (rgb >> 16) & 0xff, g = (rgb >> 8) & 0xff, b = rgb & 0xff;
            System.out.printf("x=%d, y=350: rgb=(%d, %d, %d)\n", x, r, g, b);
        }
    }
}
