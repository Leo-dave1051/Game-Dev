import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class VerifyStagePaintings {
    public static void main(String[] args) throws Exception {
        int cols = 4;
        int cellW = 240;
        int cellH = 175;
        // Collect all paintings from Levels 1..4 (Stages 2..5)
        java.util.List<String> names = new java.util.ArrayList<>();
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (int lvl = 1; lvl <= 4; lvl++) {
            MuseumLevel ml = MuseumLevel.get(lvl);
            for (String pn : ml.getPaintingNames()) {
                names.add(pn);
                labels.add("Stage " + (lvl + 1) + ": " + pn);
            }
        }
        int rows = (int) Math.ceil(names.size() / (double) cols);
        BufferedImage sheet = new BufferedImage(cols * cellW, rows * cellH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(22, 20, 28));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setFont(new Font("Monospaced", Font.BOLD, 11));

        for (int i = 0; i < names.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int x = col * cellW + 8;
            int y = row * cellH + 8;
            BufferedImage art = MasterpieceCatalog.getMasterpiece(names.get(i));
            g.setColor(new Color(180, 145, 70));
            g.drawRect(x - 1, y - 1, art.getWidth() + 1, art.getHeight() + 1);
            g.drawImage(art, x, y, null);
            g.setColor(new Color(245, 225, 165));
            g.drawString(labels.get(i), x, y + art.getHeight() + 16);
        }
        g.dispose();

        File out = new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/stage_paintings_preview.png");
        ImageIO.write(sheet, "png", out);
        System.out.println("Saved " + out.getAbsolutePath() + " (" + names.size() + " paintings)");
    }
}
