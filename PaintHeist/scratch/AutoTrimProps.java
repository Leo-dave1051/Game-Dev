import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class AutoTrimProps {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        
        Rectangle[] rough = {
            new Rectangle(24, 62, 53, 76),    // 0: CABINET_VASE
            new Rectangle(178, 65, 54, 73),   // 1: CABINET_CROWN
            new Rectangle(98, 258, 38, 77),   // 2: STATUE_MARBLE
            new Rectangle(248, 280, 68, 55),  // 3: STATUE_LION
            new Rectangle(610, 75, 90, 56),   // 4: BENCH_RED
            new Rectangle(840, 275, 70, 65),  // 5: TABLE_DESK
            new Rectangle(195, 460, 48, 78),  // 6: WARDROBE_OAK
            new Rectangle(410, 255, 48, 82),  // 7: PLANT_FICUS
            new Rectangle(605, 255, 62, 82),  // 8: PLANT_URN
            new Rectangle(330, 475, 120, 58), // 9: ROPE_BARRIER
            new Rectangle(540, 460, 72, 78),  // 10: RUG_RED
            new Rectangle(624, 460, 56, 78),  // 11: RUG_BLUE
            new Rectangle(472, 850 > sheet.getHeight() ? 585 : 585, 32, 70), // 12: SECURITY_PANEL
            new Rectangle(22, 670 > sheet.getHeight() ? 670 : 610, 45, 42)    // 13: CAMERA_WALL
        };
        
        String[] names = {
            "CABINET_VASE", "CABINET_CROWN", "STATUE_MARBLE", "STATUE_LION",
            "BENCH_RED", "TABLE_DESK", "WARDROBE_OAK", "PLANT_FICUS", "PLANT_URN",
            "ROPE_BARRIER", "RUG_RED", "RUG_BLUE", "SECURITY_PANEL", "CAMERA_WALL"
        };
        
        for (int i = 0; i < rough.length; i++) {
            Rectangle r = rough[i];
            // clamp
            int rx = Math.max(0, Math.min(sheet.getWidth() - 1, r.x));
            int ry = Math.max(0, Math.min(sheet.getHeight() - 1, r.y));
            int rw = Math.min(sheet.getWidth() - rx, r.width);
            int rh = Math.min(sheet.getHeight() - ry, r.height);
            BufferedImage crop = sheet.getSubimage(rx, ry, rw, rh);
            File out = new File("scratch/prop_" + names[i] + ".png");
            ImageIO.write(crop, "png", out);
            System.out.printf("%-15s -> x=%3d, y=%3d, w=%2d, h=%2d\n", names[i], rx, ry, rw, rh);
        }
    }
}
