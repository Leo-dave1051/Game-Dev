import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedList;
import java.util.Queue;
import javax.imageio.ImageIO;

public class TestPropTransparency {
    public static BufferedImage makeTransparent(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage dest = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        boolean[][] visited = new boolean[w][h];
        Queue<int[]> queue = new LinkedList<>();

        // Seed with all border pixels
        for (int x = 0; x < w; x++) {
            checkAndEnqueue(src, x, 0, queue, visited);
            checkAndEnqueue(src, x, h - 1, queue, visited);
        }
        for (int y = 0; y < h; y++) {
            checkAndEnqueue(src, 0, y, queue, visited);
            checkAndEnqueue(src, w - 1, y, queue, visited);
        }

        // Copy source to dest
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                dest.setRGB(x, y, src.getRGB(x, y));
            }
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        int cleared = 0;
        while (!queue.isEmpty()) {
            int[] pt = queue.poll();
            int cx = pt[0];
            int cy = pt[1];
            dest.setRGB(cx, cy, 0x00000000); // Transparent
            cleared++;

            for (int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];
                if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[nx][ny]) {
                    visited[nx][ny] = true;
                    if (isBackground(src.getRGB(nx, ny))) {
                        queue.add(new int[]{nx, ny});
                    }
                }
            }
        }
        System.out.printf("Cleared %d / %d pixels (%.1f%%)\n", cleared, w * h, 100.0 * cleared / (w * h));
        return dest;
    }

    private static void checkAndEnqueue(BufferedImage img, int x, int y, Queue<int[]> q, boolean[][] visited) {
        if (!visited[x][y]) {
            visited[x][y] = true;
            if (isBackground(img.getRGB(x, y))) {
                q.add(new int[]{x, y});
            }
        }
    }

    private static boolean isBackground(int rgb) {
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        // Background on the sheet is dark navy/purple/black (r <= 32, g <= 32, b <= 42)
        return r <= 32 && g <= 32 && b <= 42;
    }

    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        MuseumProps.loadAssets();

        File outDir = new File("scratch/transparent_props");
        outDir.mkdirs();

        for (MuseumProps.PropType pt : MuseumProps.PropType.values()) {
            BufferedImage orig = MuseumProps.getSprite(pt);
            System.out.print("Processing " + pt + "... ");
            BufferedImage trans = makeTransparent(orig);
            ImageIO.write(trans, "png", new File(outDir, pt.name() + ".png"));
        }
        System.out.println("Transparent props saved to scratch/transparent_props/");
    }
}
