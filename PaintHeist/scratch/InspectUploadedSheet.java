import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class InspectUploadedSheet {
    public static void main(String[] args) throws Exception {
        String path = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/.user_uploaded/media_1796094926772_91d2ec77.png";
        BufferedImage img = ImageIO.read(new File(path));
        int w = img.getWidth();
        int h = img.getHeight();
        System.out.printf("Dimensions: %dx%d, hasAlpha: %b\n", w, h, img.getColorModel().hasAlpha());
        int corner = img.getRGB(0, 0);
        System.out.printf("Top-left pixel ARGB: 0x%08X (a=%d, r=%d, g=%d, b=%d)\n",
            corner, (corner >> 24) & 0xff, (corner >> 16) & 0xff, (corner >> 8) & 0xff, corner & 0xff);
        int transparentCount = 0;
        int whiteCount = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = img.getRGB(x, y);
                int a = (argb >> 24) & 0xff;
                int r = (argb >> 16) & 0xff;
                int g = (argb >> 8) & 0xff;
                int b = argb & 0xff;
                if (a == 0) transparentCount++;
                else if (r > 245 && g > 245 && b > 245) whiteCount++;
            }
        }
        System.out.printf("Transparent pixels: %d, Near-white pixels: %d, Total: %d\n", transparentCount, whiteCount, w * h);
    }
}
