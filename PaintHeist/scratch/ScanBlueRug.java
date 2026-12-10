import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ScanBlueRug {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        int minX = 1000, maxX = 0, minY = 1000, maxY = 0;
        for (int y = 310; y <= 410; y++) {
            for (int x = 620; x <= 690; x++) {
                int rgb = sheet.getRGB(x, y);
                int r = (rgb >> 16) & 0xff, g = (rgb >> 8) & 0xff, b = rgb & 0xff;
                // Blue rug has blue tones: b > 65 and b > r + 10
                if (b > 65 && b > r + 5) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        System.out.printf("Blue rug detected from [%d, %d] to [%d, %d] (w=%d, h=%d)\n",
            minX, minY, maxX, maxY, maxX - minX + 1, maxY - minY + 1);

        // Also check border around it
        System.out.printf("Suggested slice: x=%d, y=%d, w=%d, h=%d\n",
            minX - 3, minY - 3, (maxX - minX + 1) + 6, (maxY - minY + 1) + 6);
    }
}
