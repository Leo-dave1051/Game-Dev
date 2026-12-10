import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class ExtractUploadedSprites {
    public static void main(String[] args) throws Exception {
        String srcPath = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/.user_uploaded/media_1796094926772_91d2ec77.png";
        BufferedImage img = ImageIO.read(new File(srcPath));
        int w = img.getWidth();
        int h = img.getHeight();

        // Save copy to assets/furniture_spritesheet.png
        ImageIO.write(img, "png", new File("assets/furniture_spritesheet.png"));

        // Find connected components of pixels with alpha > 10 (with 1-pixel dilation bridge to keep nearby parts like lamp/desk together if any)
        boolean[][] visited = new boolean[w][h];
        List<Rectangle> boxes = new ArrayList<>();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int a = (img.getRGB(x, y) >> 24) & 0xff;
                if (a > 10 && !visited[x][y]) {
                    int minX = x, maxX = x, minY = y, maxY = y;
                    Queue<int[]> q = new LinkedList<>();
                    q.add(new int[]{x, y});
                    visited[x][y] = true;
                    int count = 0;
                    while (!q.isEmpty()) {
                        int[] p = q.poll();
                        int px = p[0], py = p[1];
                        count++;
                        if (px < minX) minX = px;
                        if (px > maxX) maxX = px;
                        if (py < minY) minY = py;
                        if (py > maxY) maxY = py;

                        for (int dy = -2; dy <= 2; dy++) {
                            for (int dx = -2; dx <= 2; dx++) {
                                int nx = px + dx, ny = py + dy;
                                if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[nx][ny]) {
                                    int na = (img.getRGB(nx, ny) >> 24) & 0xff;
                                    if (na > 10) {
                                        visited[nx][ny] = true;
                                        q.add(new int[]{nx, ny});
                                    }
                                }
                            }
                        }
                    }
                    if (count >= 25) { // ignore tiny stray speckles
                        boxes.add(new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1));
                    }
                }
            }
        }

        // Sort boxes by row (bucketed by 40px) then by x
        boxes.sort((a, b) -> {
            int rowA = a.y / 55;
            int rowB = b.y / 55;
            if (rowA != rowB) return Integer.compare(rowA, rowB);
            return Integer.compare(a.x, b.x);
        });

        System.out.println("Found " + boxes.size() + " sprites:");
        BufferedImage preview = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = preview.createGraphics();
        g.setColor(new Color(40, 40, 48));
        g.fillRect(0, 0, w, h);
        g.drawImage(img, 0, 0, null);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));

        for (int i = 0; i < boxes.size(); i++) {
            Rectangle r = boxes.get(i);
            System.out.printf("  [%02d] x=%3d, y=%3d, w=%3d, h=%3d\n", i, r.x, r.y, r.width, r.height);
            g.setColor(Color.GREEN);
            g.drawRect(r.x, r.y, r.width, r.height);
            g.setColor(Color.YELLOW);
            g.drawString(String.valueOf(i), r.x + 2, r.y + 12);
        }
        g.dispose();

        File previewFile = new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/uploaded_sheet_boxes.png");
        ImageIO.write(preview, "png", previewFile);
        System.out.println("Saved preview: " + previewFile.getAbsolutePath());
    }
}
