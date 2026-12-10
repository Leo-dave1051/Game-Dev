import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class CheckRugBbox {
    public static void main(String[] args) throws Exception {
        BufferedImage img = ImageIO.read(new File("scratch/transparent_props/RUG_BLUE.png"));
        int minX = img.getWidth(), maxX = 0, minY = img.getHeight(), maxY = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int alpha = (img.getRGB(x, y) >> 24) & 0xff;
                if (alpha > 10) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        System.out.printf("RUG_BLUE transparent size=%dx%d, non-alpha bbox=[%d, %d, %d, %d] (w=%d, h=%d)\n",
            img.getWidth(), img.getHeight(), minX, minY, maxX, maxY, maxX - minX + 1, maxY - minY + 1);

        // Also check original slice from props sheet
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        BufferedImage slice = sheet.getSubimage(625, 325, 55, 70);
        // Let's inspect the RGB on column 0, 1, 2 of slice
        for (int x = 0; x < 5; x++) {
            int rgb = slice.getRGB(x, 10);
            int r = (rgb >> 16) & 0xff, g = (rgb >> 8) & 0xff, b = rgb & 0xff;
            System.out.printf("x=%d, y=10: rgb=(%d, %d, %d)\n", x, r, g, b);
        }
    }
}
