import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class FindSectionLayout {
    public static void main(String[] args) throws Exception {
        BufferedImage img = ImageIO.read(new File("assets/museum_props.png"));
        int w = img.getWidth();
        int h = img.getHeight();
        System.out.println("Dimensions: " + w + "x" + h);
        
        // Scan horizontal slices every 20 pixels to locate sections
        for (int y = 0; y < h; y += 40) {
            int nonBlack = 0;
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                if (r > 30 || g > 30 || b > 35) nonBlack++;
            }
            if (nonBlack > 50) {
                System.out.printf("Row y=%3d: %4d non-dark pixels\n", y, nonBlack);
            }
        }
    }
}
