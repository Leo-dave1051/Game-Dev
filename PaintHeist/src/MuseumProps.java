import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

public final class MuseumProps {
    // OOP CONCEPT: ENCAPSULATION
    // Sprite maps and asset-loading helpers are private static implementation details.
    // === Prop Types and Sprite Maps ===

    public enum PropType {
        CABINET_VASE,
        CABINET_CROWN,
        CABINET_CHALICE,
        CABINET_TABLET,
        CABINET_NECKLACE,
        CABINET_GLASS_WIDE,
        STATUE_MARBLE,
        STATUE_LION,
        BENCH_RED,
        SOFA_RED_WIDE,
        TABLE_DESK,
        WARDROBE_OAK,
        PLANT_FICUS,
        PLANT_URN,
        ROPE_BARRIER,
        RUG_RED,
        RUG_BLUE,
        SECURITY_PANEL,
        CAMERA_WALL
    }

    private static BufferedImage propsSheet;
    // DSA CONCEPT: HASHMAP/ENUMMAP
    // EnumMap stores and quickly retrieves sprite data using prop types as keys.
    private static final Map<PropType, BufferedImage> SPRITE_CACHE = new EnumMap<>(PropType.class);
    private static final Map<PropType, Rectangle> RECT_MAP = new EnumMap<>(PropType.class);
    private static final Map<PropType, String> FILE_MAP = new EnumMap<>(PropType.class);

    static {
        // Dedicated clean PNG asset mappings
        FILE_MAP.put(PropType.CABINET_VASE,       "cabinet_vase.png");
        FILE_MAP.put(PropType.CABINET_CROWN,      "cabinet_crown.png");
        FILE_MAP.put(PropType.CABINET_CHALICE,    "cabinet_chalice.png");
        FILE_MAP.put(PropType.CABINET_TABLET,     "cabinet_tablet.png");
        FILE_MAP.put(PropType.CABINET_NECKLACE,   "cabinet_necklace.png");
        FILE_MAP.put(PropType.CABINET_GLASS_WIDE, "cabinet_glass_wide.png");
        FILE_MAP.put(PropType.STATUE_MARBLE,      "statue_marble.png");
        FILE_MAP.put(PropType.STATUE_LION,        "statue_lion.png");
        FILE_MAP.put(PropType.BENCH_RED,          "bench_red.png");
        FILE_MAP.put(PropType.SOFA_RED_WIDE,      "sofa_red_wide.png");
        FILE_MAP.put(PropType.TABLE_DESK,         "table_desk.png");
        FILE_MAP.put(PropType.WARDROBE_OAK,       "wardrobe_oak.png");
        FILE_MAP.put(PropType.PLANT_FICUS,        "plant_ficus.png");
        FILE_MAP.put(PropType.PLANT_URN,          "plant_urn.png");
        FILE_MAP.put(PropType.ROPE_BARRIER,       "rope_barrier.png");
        FILE_MAP.put(PropType.RUG_RED,            "rug_red.png");
        FILE_MAP.put(PropType.RUG_BLUE,           "rug_blue.png");
        FILE_MAP.put(PropType.SECURITY_PANEL,     "security_panel.png");
        FILE_MAP.put(PropType.CAMERA_WALL,        "camera_wall.png");

        // Pixel coordinates fallback for assets/museum_props.png (1024x682)
        RECT_MAP.put(PropType.CABINET_VASE,    new Rectangle(25, 48, 48, 68));
        RECT_MAP.put(PropType.CABINET_CROWN,   new Rectangle(366, 52, 92, 64));
        RECT_MAP.put(PropType.STATUE_MARBLE,   new Rectangle(102, 160, 38, 95));
        RECT_MAP.put(PropType.STATUE_LION,     new Rectangle(245, 180, 70, 75));
        RECT_MAP.put(PropType.BENCH_RED,       new Rectangle(610, 54, 85, 62));
        RECT_MAP.put(PropType.TABLE_DESK,      new Rectangle(848, 180, 64, 75));
        RECT_MAP.put(PropType.WARDROBE_OAK,    new Rectangle(190, 322, 45, 72));
        RECT_MAP.put(PropType.PLANT_FICUS,     new Rectangle(412, 150, 43, 105));
        RECT_MAP.put(PropType.PLANT_URN,       new Rectangle(615, 155, 57, 100));
        RECT_MAP.put(PropType.ROPE_BARRIER,    new Rectangle(325, 330, 140, 60));
        RECT_MAP.put(PropType.RUG_RED,         new Rectangle(555, 318, 65, 78));
        RECT_MAP.put(PropType.RUG_BLUE,        new Rectangle(640, 318, 54, 78));
        RECT_MAP.put(PropType.SECURITY_PANEL,  new Rectangle(480, 578, 38, 77));
        RECT_MAP.put(PropType.CAMERA_WALL,     new Rectangle(40, 440, 36, 40));
    }

    private static BufferedImage loadImageAsset(String relativePath) {
        try (InputStream resource = MuseumProps.class.getResourceAsStream("/" + relativePath)) {
            if (resource != null) {
                BufferedImage img = ImageIO.read(resource);
                if (img != null) return img;
            }
        } catch (Exception ignored) {
        }

        File file = findAssetFrom(new File("").getAbsoluteFile().toPath(), relativePath);
        if (file == null) {
            try {
                Path classLocation = Paths.get(MuseumProps.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
                if (!Files.isDirectory(classLocation)) {
                    classLocation = classLocation.getParent();
                }
                file = findAssetFrom(classLocation, relativePath);
            } catch (Exception ignored) {
            }
        }
        if (file != null && file.isFile()) {
            try {
                return ImageIO.read(file);
            } catch (Exception e) {
                System.err.println("Warning: Unable to load " + file.getPath() + ": " + e.getMessage());
            }
        }
        return null;
    }

    private static File findAssetFrom(Path startDir, String relativePath) {
        for (Path current = startDir; current != null; current = current.getParent()) {
            File direct = current.resolve(relativePath).toFile();
            if (direct.isFile()) return direct;
            File nested = current.resolve("PaintHeist").resolve(relativePath).toFile();
            if (nested.isFile()) return nested;
        }
        return null;
    }

    public static synchronized void loadAssets() {
        if (!SPRITE_CACHE.isEmpty()) return;

        // 1. First priority: Load dedicated clean PNG sprites from assets/props/
        for (PropType type : PropType.values()) {
            String filename = FILE_MAP.get(type);
            if (filename != null) {
                BufferedImage img = loadImageAsset("assets/props/" + filename);
                if (img != null) {
                    SPRITE_CACHE.put(type, img);
                }
            }
        }

        // === Transparent Pixel Processing ===
        // Linked-list queue traversal removes connected dark edge pixels using breadth-first flood fill.
        // 2. Fallback: Slicing from props sheet for any missing sprites
        if (propsSheet == null) {
            propsSheet = loadImageAsset("assets/museum_props.png");
        }

        for (Map.Entry<PropType, Rectangle> entry : RECT_MAP.entrySet()) {
            PropType type = entry.getKey();
            if (SPRITE_CACHE.containsKey(type)) continue;

            Rectangle r = entry.getValue();
            if (propsSheet != null && r.x + r.width <= propsSheet.getWidth() && r.y + r.height <= propsSheet.getHeight()) {
                BufferedImage sub = propsSheet.getSubimage(r.x, r.y, r.width, r.height);
                SPRITE_CACHE.put(type, makeTransparent(sub));
            } else {
                // Fallback procedural placeholder
                BufferedImage fallback = new BufferedImage(Math.max(1, r.width), Math.max(1, r.height), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = fallback.createGraphics();
                g.setColor(new Color(110, 85, 60));
                g.fillRect(0, 0, r.width, r.height);
                g.setColor(new Color(255, 215, 100));
                g.drawRect(0, 0, r.width - 1, r.height - 1);
                g.dispose();
                SPRITE_CACHE.put(type, fallback);
            }
        }
    }

    // === Image Transparency with Flood Fill ===
    // DSA CONCEPT: LINKEDLIST AND QUEUE
    // A LinkedList implements Queue for breadth-first flood-fill traversal of edge pixels.
    private static BufferedImage makeTransparent(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage dest = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        boolean[][] visited = new boolean[w][h];
        java.util.Queue<int[]> queue = new java.util.LinkedList<>();

        // Enqueue perimeter pixels
        for (int x = 0; x < w; x++) {
            checkAndEnqueue(src, x, 0, queue, visited);
            checkAndEnqueue(src, x, h - 1, queue, visited);
        }
        for (int y = 0; y < h; y++) {
            checkAndEnqueue(src, 0, y, queue, visited);
            checkAndEnqueue(src, w - 1, y, queue, visited);
        }

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                dest.setRGB(x, y, src.getRGB(x, y));
            }
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] pt = queue.poll();
            int cx = pt[0];
            int cy = pt[1];
            dest.setRGB(cx, cy, 0x00000000);

            for (int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];
                if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[nx][ny]) {
                    visited[nx][ny] = true;
                    if (isDarkBackground(src.getRGB(nx, ny))) {
                        queue.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return dest;
    }

    private static void checkAndEnqueue(BufferedImage img, int x, int y, java.util.Queue<int[]> q, boolean[][] visited) {
        if (!visited[x][y]) {
            visited[x][y] = true;
            if (isDarkBackground(img.getRGB(x, y))) {
                q.add(new int[]{x, y});
            }
        }
    }

    private static boolean isDarkBackground(int rgb) {
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        return r <= 32 && g <= 32 && b <= 42;
    }

    public static BufferedImage getSprite(PropType type) {
        if (propsSheet == null || !SPRITE_CACHE.containsKey(type)) {
            loadAssets();
        }
        return SPRITE_CACHE.get(type);
    }

    public static void drawShadow(Graphics2D g, int centerX, int bottomY, int radiusX, int radiusY) {
        Color oldColor = g.getColor();
        g.setColor(new Color(0, 0, 0, 95));
        g.fillOval(centerX - radiusX, bottomY - radiusY / 2, radiusX * 2, radiusY);
        g.setColor(oldColor);
    }

    public static void drawDropShadow(Graphics2D g, int x, int y, int w, int h, float alpha) {
        int a = Math.max(0, Math.min(255, (int)(alpha * 255)));
        Color oldColor = g.getColor();
        g.setColor(new Color(0, 0, 0, a));
        int shadowH = Math.max(8, (int)(h * 0.35));
        g.fillOval(x + 2, y + h - shadowH / 2, Math.max(4, w - 4), shadowH);
        g.setColor(oldColor);
    }

    public static void drawProp(Graphics2D g, PropType type, int x, int y) {
        BufferedImage sprite = getSprite(type);
        if (sprite != null) {
            g.drawImage(sprite, x, y, null);
        }
    }

    public static boolean drawProp(Graphics2D g, PropType type, int x, int y, int width, int height) {
        BufferedImage sprite = getSprite(type);
        if (sprite != null) {
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            if (type == PropType.RUG_RED || type == PropType.RUG_BLUE) {
                g.drawImage(sprite, x, y, width, height, null);
            } else {
                double scale = Math.min((double) width / sprite.getWidth(), (double) height / sprite.getHeight());
                if (scale > 1.15) {
                    scale = 1.15;
                }
                int drawW = Math.max(1, (int) Math.round(sprite.getWidth() * scale));
                int drawH = Math.max(1, (int) Math.round(sprite.getHeight() * scale));
                int drawX = x + (width - drawW) / 2;
                int drawY = y + height - drawH;
                g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            }

            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
            return true;
        }
        return false;
    }
}
