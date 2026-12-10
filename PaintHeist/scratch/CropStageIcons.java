import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class CropStageIcons {
    public static void main(String[] args) throws Exception {
        String srcPath = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/.user_uploaded/media_1796099368856_588fcbcf.jpg";
        BufferedImage img = ImageIO.read(new File(srcPath));
        int w = img.getWidth();
        int h = img.getHeight();
        System.out.printf("Loaded %dx%d\n", w, h);

        // Find connected components of non-black pixels (r+g+b > 35)
        boolean[][] visited = new boolean[w][h];
        List<Rectangle> boxes = new ArrayList<>();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!visited[x][y] && !isBlack(img.getRGB(x, y))) {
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
                                    if (!isBlack(img.getRGB(nx, ny))) {
                                        visited[nx][ny] = true;
                                        q.add(new int[]{nx, ny});
                                    }
                                }
                            }
                        }
                    }
                    if (count > 2000) {
                        boxes.add(new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1));
                    }
                }
            }
        }

        // Sort top row (y < h/2) left-to-right, then bottom row left-to-right
        boxes.sort((a, b) -> {
            int rowA = a.y < h / 2 ? 0 : 1;
            int rowB = b.y < h / 2 ? 0 : 1;
            if (rowA != rowB) return Integer.compare(rowA, rowB);
            return Integer.compare(a.x, b.x);
        });

        File outDir = new File("assets/ui");
        if (!outDir.exists()) outDir.mkdirs();

        for (int i = 0; i < boxes.size(); i++) {
            Rectangle r = boxes.get(i);
            System.out.printf("Stage %d: x=%d, y=%d, w=%d, h=%d\n", i + 1, r.x, r.y, r.width, r.height);
            BufferedImage crop = new BufferedImage(r.width, r.height, BufferedImage.TYPE_INT_ARGB);
            for (int cy = 0; cy < r.height; cy++) {
                for (int cx = 0; cx < r.width; cx++) {
                    crop.setRGB(cx, cy, img.getRGB(r.x + cx, r.y + cy));
                }
            }
            // Flood-fill outer black corners to transparent
            boolean[][] bgVisited = new boolean[r.width][r.height];
            Queue<int[]> bq = new LinkedList<>();
            for (int cx = 0; cx < r.width; cx++) {
                enqueueIfBlack(crop, cx, 0, bq, bgVisited);
                enqueueIfBlack(crop, cx, r.height - 1, bq, bgVisited);
            }
            for (int cy = 0; cy < r.height; cy++) {
                enqueueIfBlack(crop, 0, cy, bq, bgVisited);
                enqueueIfBlack(crop, r.width - 1, cy, bq, bgVisited);
            }
            while (!bq.isEmpty()) {
                int[] p = bq.poll();
                int px = p[0], py = p[1];
                crop.setRGB(px, py, 0x00000000);
                int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
                for (int[] d : dirs) {
                    enqueueIfBlack(crop, px + d[0], py + d[1], bq, bgVisited);
                }
            }
            File out = new File(outDir, "stage_" + (i + 1) + ".png");
            ImageIO.write(crop, "png", out);
            System.out.println("  [SAVED] " + out.getPath());
        }
    }

    private static boolean isBlack(int rgb) {
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        return r < 18 && g < 18 && b < 18;
    }

    private static void enqueueIfBlack(BufferedImage img, int x, int y, Queue<int[]> q, boolean[][] vis) {
        if (x < 0 || x >= img.getWidth() || y < 0 || y >= img.getHeight() || vis[x][y]) return;
        if (isBlack(img.getRGB(x, y))) {
            vis[x][y] = true;
            q.add(new int[]{x, y});
        }
    }
}
