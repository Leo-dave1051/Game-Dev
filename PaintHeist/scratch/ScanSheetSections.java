import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;

public class ScanSheetSections {
    public static void main(String[] args) throws Exception {
        BufferedImage img = ImageIO.read(new File("assets/museum_props.png"));
        int w = img.getWidth();
        int h = img.getHeight();
        System.out.printf("Image size: %dx%d\n", w, h);

        // Find bright border pixels or box boundaries
        // The boxes have rounded borders with a bluish/gray tint: e.g. RGB around (50, 50, 70) to (100, 100, 140)
        // Background inside boxes is very dark: around (12, 10, 18) to (25, 20, 32)
        // The labels have white text: RGB > 180
        
        // Let's print out rows where white text labels occur:
        for (int y = 0; y < h; y += 5) {
            int whiteCount = 0;
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                if (r > 190 && g > 190 && b > 200) {
                    whiteCount++;
                }
            }
            if (whiteCount > 30) {
                System.out.printf("Row y=%d has %d white label pixels\n", y, whiteCount);
            }
        }
    }
}
