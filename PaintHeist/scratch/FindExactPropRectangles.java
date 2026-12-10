import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class FindExactPropRectangles {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("assets/museum_props.png"));
        
        // Define candidate crop rects [x, y, w, h]
        // 1. CABINET_VASE: first display cabinet top-left
        // 2. CABINET_CROWN: 3rd or 5th display cabinet
        // 3. STATUE_MARBLE: 2nd statue
        // 4. STATUE_LION: 4th statue
        // 5. BENCH_RED: first museum bench
        // 6. TABLE_DESK: desk with lamp
        // 7. WARDROBE_OAK: dark wooden closet
        // 8. PLANT_FICUS: potted tall plant
        // 9. PLANT_URN: floral urn
        // 10. ROPE_BARRIER: brass rope barrier
        // 11. RUG_RED: red ornate carpet
        // 12. RUG_BLUE: blue royal carpet
        // 13. SECURITY_PANEL: keypad / junction box
        // 14. CAMERA_WALL: surveillance camera
        
        Rectangle[] rects = {
            new Rectangle(24, 62, 53, 76),    // CABINET_VASE
            new Rectangle(178, 65, 54, 73),   // CABINET_CROWN
            new Rectangle(98, 258, 38, 77),   // STATUE_MARBLE
            new Rectangle(248, 280, 68, 55),  // STATUE_LION
            new Rectangle(610, 75, 90, 56),   // BENCH_RED
            new Rectangle(840, 290, 70, 48),  // TABLE_DESK
            new Rectangle(195, 460, 48, 78),  // WARDROBE_OAK
            new Rectangle(410, 255, 48, 82),  // PLANT_FICUS
            new Rectangle(605, 255, 62, 82),  // PLANT_URN
            new Rectangle(330, 475, 120, 58), // ROPE_BARRIER
            new Rectangle(540, 460, 72, 78),  // RUG_RED
            new Rectangle(624, 460, 56, 78),  // RUG_BLUE
            new Rectangle(472, 850 > sheet.getHeight() ? 590 : 590, 32, 65), // SECURITY_PANEL
            new Rectangle(22, 670 > sheet.getHeight() ? 610 : 610, 45, 42)    // CAMERA_WALL
        };
        
        BufferedImage preview = new BufferedImage(sheet.getWidth(), sheet.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = preview.createGraphics();
        g.drawImage(sheet, 0, 0, null);
        g.setColor(Color.RED);
        for (int i = 0; i < rects.length; i++) {
            Rectangle r = rects[i];
            g.drawRect(r.x, r.y, r.width, r.height);
            g.drawString(String.valueOf(i), r.x + 2, r.y + 12);
        }
        g.dispose();
        ImageIO.write(preview, "png", new File("scratch/prop_rectangles_preview.png"));
        System.out.println("Saved scratch/prop_rectangles_preview.png");
    }
}
