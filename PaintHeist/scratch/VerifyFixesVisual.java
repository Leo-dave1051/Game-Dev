import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

public class VerifyFixesVisual {
    public static void main(String[] args) throws Exception {
        String artifactDir = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/";
        GamePanel.Assets assets = GamePanel.loadAssets();
        GamePanel panel = new GamePanel(assets);
        panel.setSize(960, 600);

        Field screenField = GamePanel.class.getDeclaredField("screen");
        screenField.setAccessible(true);
        Class<?> screenEnum = Class.forName("GamePanel$Screen");
        Object playingScreen = Enum.valueOf((Class<Enum>) screenEnum, "PLAYING");
        Field worldField = GamePanel.class.getDeclaredField("world");
        worldField.setAccessible(true);

        // Level 0
        GameWorld world0 = new GameWorld(0);
        worldField.set(panel, world0);
        screenField.set(panel, playingScreen);
        GameWorld.Input idle = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int i = 0; i < 20; i++) world0.update(0.05, idle);
        BufferedImage img0 = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g0 = img0.createGraphics();
        panel.paintComponent(g0);
        g0.dispose();
        ImageIO.write(img0, "png", new File(artifactDir + "verify_level0_fixed.png"));

        // Level 1 (Grand Museum center hall + West doorway laser)
        GameWorld world1 = new GameWorld(1);
        worldField.set(panel, world1);
        Field px = GameWorld.class.getDeclaredField("playerX");
        px.setAccessible(true);
        Field py = GameWorld.class.getDeclaredField("playerY");
        py.setAccessible(true);
        px.set(world1, 700.0);
        py.set(world1, 660.0);
        for (int i = 0; i < 20; i++) world1.update(0.05, idle);
        BufferedImage img1 = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g1 = img1.createGraphics();
        panel.paintComponent(g1);
        g1.dispose();
        ImageIO.write(img1, "png", new File(artifactDir + "verify_level1_fixed.png"));

        System.out.println("Saved verify_level0_fixed.png and verify_level1_fixed.png");
    }
}
