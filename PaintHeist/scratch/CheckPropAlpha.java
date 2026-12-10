import java.awt.Color;
import java.awt.image.BufferedImage;

public class CheckPropAlpha {
    public static void main(String[] args) {
        MuseumProps.loadAssets();
        for (MuseumProps.PropType pt : MuseumProps.PropType.values()) {
            BufferedImage img = MuseumProps.getSprite(pt);
            int rgb = img.getRGB(0, 0);
            int alpha = (rgb >> 24) & 0xff;
            int r = (rgb >> 16) & 0xff;
            int g = (rgb >> 8) & 0xff;
            int b = rgb & 0xff;
            System.out.printf("%-16s (0,0): alpha=%d rgb=(%d,%d,%d) hex=#%06X\n", pt, alpha, r, g, b, rgb & 0xffffff);
        }
    }
}
