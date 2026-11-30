import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class TestPaintingTools {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  TESTING PAINTING STUDIO OVERHAUL TOOLS  ");
        System.out.println("==========================================");

        GamePanel panel = new GamePanel();

        MuseumMap map = new MuseumMap(MuseumLevel.get(0));
        MuseumMap.Painting testPainting = map.getPaintings().get(0);

        panel.initTestForgerySession(testPainting);
        BufferedImage canvas = panel.getForgeryCanvas();
        if (canvas == null) {
            throw new AssertionError("Canvas failed to initialize!");
        }

        // Test 1: 3-Step Guided Workflow
        panel.setForgeryWorkflowStep(1);
        if (panel.getForgeryWorkflowStep() != 1) {
            throw new AssertionError("Step 1 failed to activate!");
        }
        panel.setForgeryWorkflowStep(2);
        if (panel.getForgeryWorkflowStep() != 2) {
            throw new AssertionError("Step 2 failed to activate!");
        }
        panel.setForgeryWorkflowStep(3);
        if (panel.getForgeryWorkflowStep() != 3) {
            throw new AssertionError("Step 3 failed to activate!");
        }
        System.out.println("  [PASS] 3-Step Workflow selection working (Step 1, 2, 3).");

        // Test 2: Auto-Gradient Tool (Vertical, Horizontal, Diagonal)
        Color skyBlue = new Color(50, 120, 220);
        Color grassGreen = new Color(30, 180, 50);

        panel.applyAutoGradient(skyBlue, grassGreen, GamePanel.GradientDirection.VERTICAL);
        canvas = panel.getForgeryCanvas();

        Color topPixel = new Color(canvas.getRGB(canvas.getWidth() / 2, 0), true);
        Color bottomPixel = new Color(canvas.getRGB(canvas.getWidth() / 2, canvas.getHeight() - 1), true);

        // Top should be close to skyBlue, bottom close to grassGreen
        if (Math.abs(topPixel.getRed() - skyBlue.getRed()) > 10 || Math.abs(topPixel.getBlue() - skyBlue.getBlue()) > 10) {
            throw new AssertionError("Top pixel does not match start color! Found: " + topPixel);
        }
        if (Math.abs(bottomPixel.getGreen() - grassGreen.getGreen()) > 10) {
            throw new AssertionError("Bottom pixel does not match end color! Found: " + bottomPixel);
        }
        System.out.println("  [PASS] Auto-Gradient generated smoothly across vertical axis.");

        // Test 3: Shape Tool (Rectangle & Circle)
        panel.stampShape(GamePanel.ShapeType.RECTANGLE, new Rectangle(10, 10, 20, 15), Color.YELLOW, true);
        Color rectCenter = new Color(panel.getForgeryCanvas().getRGB(20, 17), true);
        if (rectCenter.getRed() < 240 || rectCenter.getGreen() < 240 || rectCenter.getBlue() > 30) {
            throw new AssertionError("Stamped rectangle center color mismatch: " + rectCenter);
        }
        System.out.println("  [PASS] Shape Tool (Rectangle) stamped correctly.");

        panel.stampShape(GamePanel.ShapeType.CIRCLE, new Rectangle(40, 40, 16, 16), Color.MAGENTA, true);
        Color circleCenter = new Color(panel.getForgeryCanvas().getRGB(48, 48), true);
        if (circleCenter.getRed() < 240 || circleCenter.getBlue() < 240) {
            throw new AssertionError("Stamped circle center color mismatch: " + circleCenter);
        }
        System.out.println("  [PASS] Shape Tool (Circle) stamped correctly.");

        // Test 4: Eyedropper Tool
        Color expected = new Color(testPainting.getOriginalImage().getRGB(10, 10), false);
        Color sampled = panel.sampleColorFromReference(10, 10);
        if (sampled.getRGB() != expected.getRGB()) {
            throw new AssertionError("Eyedropper failed to sample pixel at (10, 10)! Sampled: " + sampled + " Expected: " + expected);
        }
        System.out.println("  [PASS] Eyedropper accurately sampled color from reference painting.");

        System.out.println("\n>>> ALL PAINTING STUDIO OVERHAUL TESTS PASSED! <<<");
    }
}
