import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.List;

public class CropAndMapUploadedSheet {
    public static void main(String[] args) throws Exception {
        String srcPath = "C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/.user_uploaded/media_1796094926772_91d2ec77.png";
        BufferedImage img = ImageIO.read(new File(srcPath));
        int w = img.getWidth();
        int h = img.getHeight();

        // Save the ready-to-use sprite sheet as assets/furniture_spritesheet.png
        ImageIO.write(img, "png", new File("assets/furniture_spritesheet.png"));
        ImageIO.write(img, "png", new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/furniture_spritesheet.png"));

        // Detect bounding boxes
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
                    if (count >= 25) {
                        boxes.add(new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1));
                    }
                }
            }
        }

        boxes.sort((a, b) -> {
            int rowA = a.y / 55;
            int rowB = b.y / 55;
            if (rowA != rowB) return Integer.compare(rowA, rowB);
            return Integer.compare(a.x, b.x);
        });

        // Clean names for all 56 sprites in order [00..55]
        String[] names = {
            "cabinet_vase",          // 00
            "cabinet_chalice",       // 01
            "cabinet_crown",         // 02
            "cabinet_tablet",        // 03
            "cabinet_necklace",      // 04
            "wardrobe_oak",          // 05
            "bookshelf_full",        // 06
            "drawer_wood",           // 07
            "cabinet_porcelain",     // 08
            "sofa_red_wide",         // 09
            "armchair_red",          // 10
            "bench_red",             // 11
            "table_rect",            // 12
            "table_round",           // 13
            "table_small",           // 14
            "chair_red",             // 15
            "stool_red",             // 16
            "rug_red",               // 17
            "table_desk",            // 18
            "desk_chair",            // 19
            "reception_desk",        // 20
            "cabinet_glass_wide",    // 21
            "statue_marble",         // 22
            "plant_topiary",         // 23
            "plant_ficus",           // 24
            "statue_pedestal",       // 25
            "crate_wood",            // 26
            "barrel_wood",           // 27
            "treasure_chest",        // 28
            "grandfather_clock",     // 29
            "wall_clock",            // 30
            "floor_lamp",            // 31
            "candelabra",            // 32
            "painting_landscape",    // 33
            "painting_portrait",     // 34
            "banner_red",            // 35
            "rope_barrier",          // 36
            "rope_post_single",      // 37
            "rope_barrier_alt",      // 38
            "plant_urn",             // 39
            "plant_flower_pot",      // 40
            "vase_porcelain",        // 41
            "bench_dark",            // 42
            "fire_extinguisher",     // 43
            "camera_wall",           // 44
            "alarm_beacon",          // 45
            "vault_safe",            // 46
            "filing_cabinet",        // 47
            "water_cooler",          // 48
            "trash_can",             // 49
            "luggage_cart",          // 50
            "chest_dark",            // 51
            "hand_truck",            // 52
            "utility_cart",          // 53
            "cover_folding_screen",  // 54
            "curtain_red"            // 55
        };

        File propsDir = new File("assets/props");
        if (!propsDir.exists()) propsDir.mkdirs();

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append(String.format("  \"image\": \"furniture_spritesheet.png\",\n  \"width\": %d,\n  \"height\": %d,\n  \"props\": {\n", w, h));

        for (int i = 0; i < Math.min(boxes.size(), names.length); i++) {
            Rectangle r = boxes.get(i);
            String id = names[i];
            BufferedImage crop = img.getSubimage(r.x, r.y, r.width, r.height);
            ImageIO.write(crop, "png", new File(propsDir, id + ".png"));

            // Also map statue_lion to statue_pedestal so all MuseumProps types use the new sheet
            if (id.equals("statue_pedestal")) {
                ImageIO.write(crop, "png", new File(propsDir, "statue_lion.png"));
            }

            json.append(String.format("    \"%s\": { \"x\": %d, \"y\": %d, \"w\": %d, \"h\": %d }",
                id, r.x, r.y, r.width, r.height));
            if (i < Math.min(boxes.size(), names.length) - 1) json.append(",");
            json.append("\n");
        }
        json.append("  }\n}\n");

        FileWriter fw = new FileWriter("assets/furniture_spritesheet.json");
        fw.write(json.toString());
        fw.close();

        FileWriter fw2 = new FileWriter("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/furniture_spritesheet.json");
        fw2.write(json.toString());
        fw2.close();

        System.out.println("Cropped " + Math.min(boxes.size(), names.length) + " sprites into assets/props/ and updated furniture_spritesheet.json!");
    }
}
