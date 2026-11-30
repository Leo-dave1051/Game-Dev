import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class CaptureOverhaulScreens {
    public static void main(String[] args) throws Exception {
        System.out.println("==========================================");
        System.out.println("  CAPTURING VISUAL ARTIFACTS FOR OVERHAUL ");
        System.out.println("==========================================");

        String artifactDir = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/";
        GamePanel.Assets assets = GamePanel.loadAssets();
        GamePanel panel = new GamePanel(assets);
        panel.setSize(960, 600);

        Field screenField = GamePanel.class.getDeclaredField("screen");
        screenField.setAccessible(true);
        Class<?> screenEnum = Class.forName("GamePanel$Screen");
        Object playingScreen = Enum.valueOf((Class<Enum>) screenEnum, "PLAYING");
        Object forgeryScreen = Enum.valueOf((Class<Enum>) screenEnum, "FORGERY");

        Field worldField = GamePanel.class.getDeclaredField("world");
        worldField.setAccessible(true);

        // 1. CAPTURE: gameplay_overhaul_overview.png
        GameWorld world0 = new GameWorld(0);
        worldField.set(panel, world0);
        screenField.set(panel, playingScreen);

        // Position player in Sculpture Atrium near marble statues and foliage
        Field px = GameWorld.class.getDeclaredField("playerX");
        px.setAccessible(true);
        Field py = GameWorld.class.getDeclaredField("playerY");
        py.setAccessible(true);
        px.set(world0, 480.0);
        py.set(world0, 360.0);

        // Run a few updates so guards have facing angles and vision cones active
        GameWorld.Input idleInput = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int i = 0; i < 20; i++) {
            world0.update(0.05, idleInput);
        }

        BufferedImage imgGameplay = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g1 = imgGameplay.createGraphics();
        panel.paintComponent(g1);
        g1.dispose();
        File f1 = new File(artifactDir + "gameplay_overhaul_overview.png");
        ImageIO.write(imgGameplay, "png", f1);
        System.out.println("  [SAVED] " + f1.getAbsolutePath());

        // 2. CAPTURE: camera_fuse_panel_preview.png
        // Move player right next to the interactive wall fuse panel at (944, 430)
        px.set(world0, 920.0);
        py.set(world0, 435.0);
        for (int i = 0; i < 15; i++) {
            world0.update(0.05, idleInput);
        }

        BufferedImage imgFuse = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imgFuse.createGraphics();
        panel.paintComponent(g2);
        g2.dispose();
        File f2 = new File(artifactDir + "camera_fuse_panel_preview.png");
        ImageIO.write(imgFuse, "png", f2);
        System.out.println("  [SAVED] " + f2.getAbsolutePath());

        // 3. CAPTURE: forgery_studio_new_tools.png
        screenField.set(panel, forgeryScreen);
        MuseumMap.Painting monaLisa = world0.getMap().getPaintings().get(0);

        Field ptField = GamePanel.class.getDeclaredField("forgeryPainting");
        ptField.setAccessible(true);
        ptField.set(panel, monaLisa);

        Field canvasField = GamePanel.class.getDeclaredField("forgeryCanvas");
        canvasField.setAccessible(true);
        BufferedImage orig = monaLisa.getOriginalImage();
        int cw = (orig != null) ? orig.getWidth() : 200;
        int ch = (orig != null) ? orig.getHeight() : 150;
        BufferedImage fakeCanvas = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = fakeCanvas.createGraphics();
        // Render a nice replica with gradient background and shape stamps
        if (orig != null) cg.drawImage(orig, 0, 0, null);
        cg.setColor(new Color(255, 215, 0, 40));
        cg.fillOval(30, 20, 50, 60);
        cg.dispose();
        canvasField.set(panel, fakeCanvas);

        Field toolField = GamePanel.class.getDeclaredField("forgeryTool");
        toolField.setAccessible(true);
        Class<?> toolEnum = Class.forName("GamePanel$StudioTool");
        toolField.set(panel, Enum.valueOf((Class<Enum>) toolEnum, "GRADIENT"));

        Field stepField = GamePanel.class.getDeclaredField("forgeryWorkflowStep");
        stepField.setAccessible(true);
        stepField.set(panel, 1);

        Field accField = GamePanel.class.getDeclaredField("forgeryAccuracyPreview");
        accField.setAccessible(true);
        accField.set(panel, 88);

        Field bkField = GamePanel.class.getDeclaredField("forgeryBreakdownPreview");
        bkField.setAccessible(true);
        bkField.set(panel, new ForgeryEvaluator.EvaluationBreakdown(88, 90, 85, 92, 82));

        BufferedImage imgStudio = new BufferedImage(960, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g3 = imgStudio.createGraphics();
        panel.paintComponent(g3);
        g3.dispose();
        File f3 = new File(artifactDir + "forgery_studio_new_tools.png");
        ImageIO.write(imgStudio, "png", f3);
        System.out.println("  [SAVED] " + f3.getAbsolutePath());

        System.out.println("\n>>> ALL OVERHAUL SCREENSHOTS CAPTURED SUCCESSFULLY! <<<");
    }
}
