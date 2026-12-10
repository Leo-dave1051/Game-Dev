import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

public class CaptureLevelSelect {
    public static void main(String[] args) throws Exception {
        GamePanel.Assets assets = GamePanel.loadAssets();
        GamePanel panel = new GamePanel(assets);
        panel.setSize(960, 600);

        Field screenField = GamePanel.class.getDeclaredField("screen");
        screenField.setAccessible(true);
        Class<?> screenEnum = Class.forName("GamePanel$Screen");
        Object levelSelect = Enum.valueOf((Class<Enum>) screenEnum, "LEVEL_SELECT");
        screenField.set(panel, levelSelect);

        BufferedImage img = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        panel.paintComponent(g);
        g.dispose();

        File out = new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/level_select_improved.png");
        ImageIO.write(img, "png", out);
        System.out.println("Saved " + out.getAbsolutePath());
    }
}
