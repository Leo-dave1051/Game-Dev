import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

public class CaptureStudioGrid {
    public static void main(String[] args) throws Exception {
        GamePanel.Assets assets = GamePanel.loadAssets();
        GamePanel panel = new GamePanel(assets);
        panel.setSize(960, 600);

        Field screenField = GamePanel.class.getDeclaredField("screen");
        screenField.setAccessible(true);
        Class<?> screenEnum = Class.forName("GamePanel$Screen");
        Object forgeryScreen = Enum.valueOf((Class<Enum>) screenEnum, "FORGERY");
        screenField.set(panel, forgeryScreen);

        GameWorld world = new GameWorld(4); // Stage 5 (Mondrian / Scream)
        Field worldField = GamePanel.class.getDeclaredField("world");
        worldField.setAccessible(true);
        worldField.set(panel, world);

        MuseumMap.Painting p = world.getMap().getPaintings().get(1); // New City (Mondrian)
        Field ptField = GamePanel.class.getDeclaredField("forgeryPainting");
        ptField.setAccessible(true);
        ptField.set(panel, p);

        BufferedImage orig = p.getOriginalImage();
        BufferedImage canvas = new BufferedImage(orig.getWidth(), orig.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = canvas.createGraphics();
        cg.setColor(new Color(242, 238, 228));
        cg.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        cg.dispose();
        Field canvasField = GamePanel.class.getDeclaredField("forgeryCanvas");
        canvasField.setAccessible(true);
        canvasField.set(panel, canvas);

        Field gridField = GamePanel.class.getDeclaredField("forgeryGridEnabled");
        gridField.setAccessible(true);
        gridField.set(panel, true);

        BufferedImage img = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        panel.paintComponent(g);
        g.dispose();

        File out = new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/studio_grid_preview.png");
        ImageIO.write(img, "png", out);
        System.out.println("Saved " + out.getAbsolutePath());
    }
}
