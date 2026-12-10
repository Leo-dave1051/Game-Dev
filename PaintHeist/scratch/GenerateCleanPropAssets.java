import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class GenerateCleanPropAssets {
    public static void main(String[] args) throws Exception {
        File dir = new File("assets/props");
        if (!dir.exists()) dir.mkdirs();

        System.out.println("Generating clean dedicated pixel-art PNG prop sprites...");

        save(generateWardrobeOak(), new File(dir, "wardrobe_oak.png"));
        save(generateCabinetCrown(), new File(dir, "cabinet_crown.png"));
        save(generateCabinetVase(), new File(dir, "cabinet_vase.png"));
        save(generateStatueMarble(), new File(dir, "statue_marble.png"));
        save(generateStatueLion(), new File(dir, "statue_lion.png"));
        save(generateBenchRed(), new File(dir, "bench_red.png"));
        save(generateTableDesk(), new File(dir, "table_desk.png"));
        save(generatePlantFicus(), new File(dir, "plant_ficus.png"));
        save(generateSecurityPanel(), new File(dir, "security_panel.png"));
        save(generateRugRed(), new File(dir, "rug_red.png"));
        save(generateRugBlue(), new File(dir, "rug_blue.png"));
        save(generateRopeBarrier(), new File(dir, "rope_barrier.png"));
        save(generateCameraWall(), new File(dir, "camera_wall.png"));

        System.out.println("All dedicated PNG props successfully generated!");
    }

    private static void save(BufferedImage img, File file) throws Exception {
        ImageIO.write(img, "png", file);
        System.out.printf("  [SAVED] %-22s (%dx%d px)\n", file.getName(), img.getWidth(), img.getHeight());
    }

    // 1. WARDROBE OAK (Museum Archival Cabinet / Full Hiding Spot)
    private static BufferedImage generateWardrobeOak() {
        int w = 48, h = 72;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        // Colors
        Color cOutline = new Color(38, 22, 14);
        Color cDark = new Color(68, 40, 24);
        Color cMid = new Color(110, 68, 40);
        Color cLight = new Color(152, 98, 58);
        Color cHighlight = new Color(194, 134, 82);
        Color cBrass = new Color(225, 185, 75);
        Color cBrassDark = new Color(145, 110, 35);

        // Base Drop Shadow
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(4, h - 8, w - 8, 8);

        // Plinth / Feet
        g.setColor(cDark);
        g.fillRect(6, h - 10, 8, 6);
        g.fillRect(w - 14, h - 10, 8, 6);
        g.setColor(cBrass);
        g.fillRect(6, h - 6, 8, 2);
        g.fillRect(w - 14, h - 6, 8, 2);

        // Main Cabinet Body
        g.setColor(cOutline);
        g.fillRect(4, 8, w - 8, h - 16);
        g.setColor(cMid);
        g.fillRect(6, 10, w - 12, h - 18);

        // Top Carved Cornice / Crown
        g.setColor(cOutline);
        g.fillRect(2, 4, w - 4, 8);
        g.setColor(cLight);
        g.fillRect(4, 5, w - 8, 4);
        g.setColor(cHighlight);
        g.drawLine(4, 5, w - 5, 5);

        // Dual Doors with Inset Paneling
        int doorW = (w - 16) / 2;
        // Left Door Panel
        g.setColor(cDark);
        g.fillRect(8, 14, doorW, 22);
        g.fillRect(8, 40, doorW, 18);
        g.setColor(cLight);
        g.drawRect(8, 14, doorW, 22);
        g.drawRect(8, 40, doorW, 18);

        // Right Door Panel
        int rX = 8 + doorW + 2;
        g.setColor(cDark);
        g.fillRect(rX, 14, doorW, 22);
        g.fillRect(rX, 40, doorW, 18);
        g.setColor(cLight);
        g.drawRect(rX, 14, doorW, 22);
        g.drawRect(rX, 40, doorW, 18);

        // Center seam
        g.setColor(cOutline);
        g.drawLine(w / 2, 10, w / 2, h - 9);

        // Brass Handles & Keyhole
        g.setColor(cBrassDark);
        g.fillRect(w / 2 - 4, 34, 2, 6);
        g.fillRect(w / 2 + 2, 34, 2, 6);
        g.setColor(cBrass);
        g.fillRect(w / 2 - 3, 35, 2, 4);
        g.fillRect(w / 2 + 3, 35, 2, 4);
        g.setColor(cOutline);
        g.fillRect(w / 2 - 1, 38, 2, 3); // keyhole

        g.dispose();
        return img;
    }

    // 2. CABINET CROWN (Royal Relic Display Vitrine)
    private static BufferedImage generateCabinetCrown() {
        int w = 80, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Mahogany Base plinth
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(6, h - 10, w - 12, 10);

        Color cWoodDark = new Color(55, 30, 20);
        Color cWoodMid = new Color(105, 58, 35);
        Color cWoodLight = new Color(160, 95, 55);
        Color cGold = new Color(235, 195, 80);

        // Wooden base
        g.setColor(cWoodDark);
        g.fillRect(6, h - 16, w - 12, 14);
        g.setColor(cWoodMid);
        g.fillRect(8, h - 14, w - 16, 10);
        g.setColor(cWoodLight);
        g.drawLine(8, h - 14, w - 9, h - 14);

        // Brass corner brackets & plaque
        g.setColor(cGold);
        g.fillRect(w / 2 - 10, h - 10, 20, 5);
        g.setColor(new Color(80, 50, 15));
        g.fillRect(w / 2 - 8, h - 9, 16, 3); // plaque engraving text

        // Velvet Cushion
        g.setColor(new Color(110, 15, 30));
        g.fillRoundRect(16, h - 22, w - 32, 8, 4, 4);
        g.setColor(new Color(175, 35, 55));
        g.fillRoundRect(18, h - 21, w - 36, 4, 3, 3);

        // Royal Golden Crown on Cushion
        int crownX = w / 2 - 14;
        int crownY = h - 33;
        g.setColor(new Color(150, 105, 15));
        g.fillRect(crownX, crownY + 8, 28, 4); // base band
        g.setColor(new Color(255, 215, 50));
        g.fillRect(crownX + 1, crownY + 8, 26, 3);

        // Crown peaks
        int[] peakX = {crownX, crownX + 4, crownX + 8, crownX + 13, crownX + 14, crownX + 15, crownX + 20, crownX + 24, crownX + 28};
        int[] peakY = {crownY + 8, crownY + 2, crownY + 5, crownY + 1, crownY, crownY + 1, crownY + 5, crownY + 2, crownY + 8};
        g.setColor(new Color(255, 225, 80));
        g.fillPolygon(peakX, peakY, peakX.length);

        // Crown jewels
        g.setColor(new Color(230, 40, 60)); // Ruby center
        g.fillOval(crownX + 13, crownY + 3, 3, 3);
        g.setColor(new Color(40, 180, 220)); // Sapphire left
        g.fillOval(crownX + 5, crownY + 4, 2, 2);
        g.setColor(new Color(50, 210, 90)); // Emerald right
        g.fillOval(crownX + 21, crownY + 4, 2, 2);

        // Glass Cover
        g.setColor(new Color(180, 220, 245, 95));
        g.fillRect(10, 4, w - 20, h - 20);
        g.setColor(new Color(220, 240, 255, 180));
        g.drawRect(10, 4, w - 20, h - 20);

        // Diagonal glass glare / reflection
        g.setColor(new Color(255, 255, 255, 120));
        g.drawLine(14, 8, 26, 8);
        g.drawLine(14, 9, 32, 9);
        g.drawLine(w - 24, 8, w - 16, 8);

        g.dispose();
        return img;
    }

    // 3. CABINET VASE (Ancient Antiquities Vitrine)
    private static BufferedImage generateCabinetVase() {
        int w = 44, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Drop shadow
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 8, w - 8, 8);

        // Wood plinth
        Color cWoodDark = new Color(55, 30, 20);
        Color cWoodMid = new Color(110, 65, 38);
        g.setColor(cWoodDark);
        g.fillRect(6, h - 16, w - 12, 14);
        g.setColor(cWoodMid);
        g.fillRect(8, h - 14, w - 16, 10);

        // Velvet pad
        g.setColor(new Color(30, 50, 90));
        g.fillRect(12, h - 18, w - 24, 4);

        // Terracotta Greek Urn / Amphora
        int vx = w / 2;
        int vy = h - 28;
        g.setColor(new Color(185, 95, 45)); // terracotta base
        g.fillOval(vx - 7, vy - 6, 14, 16);
        g.fillRect(vx - 4, vy - 10, 8, 6);
        g.fillRect(vx - 5, vy - 12, 10, 3); // lip
        g.setColor(new Color(235, 145, 85)); // highlight
        g.drawLine(vx - 3, vy - 6, vx - 3, vy + 4);
        // Handles
        g.setColor(new Color(135, 65, 30));
        g.drawArc(vx - 9, vy - 9, 6, 8, 90, 180);
        g.drawArc(vx + 3, vy - 9, 6, 8, 270, 180);
        // Greek decorative band
        g.setColor(new Color(40, 20, 10));
        g.drawLine(vx - 6, vy, vx + 5, vy);

        // Glass Vitrine
        g.setColor(new Color(180, 220, 245, 90));
        g.fillRect(8, 4, w - 16, h - 20);
        g.setColor(new Color(220, 240, 255, 170));
        g.drawRect(8, 4, w - 16, h - 20);
        // Glare line
        g.setColor(new Color(255, 255, 255, 130));
        g.drawLine(12, 8, 20, 8);

        g.dispose();
        return img;
    }

    // 4. STATUE MARBLE (Classical Sculpture on Stone Plinth)
    private static BufferedImage generateStatueMarble() {
        int w = 38, h = 72;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Drop shadow
        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(4, h - 8, w - 8, 8);

        // Marble Plinth / Pedestal (Multi-tiered)
        Color cPlinthBase = new Color(90, 92, 100);
        Color cPlinthMid = new Color(145, 148, 158);
        Color cPlinthLight = new Color(205, 208, 218);
        Color cMarble = new Color(230, 232, 238);
        Color cShadow = new Color(130, 132, 142);

        // Bottom step
        g.setColor(cPlinthBase);
        g.fillRect(6, h - 14, w - 12, 12);
        g.setColor(cPlinthMid);
        g.fillRect(8, h - 13, w - 16, 10);
        g.setColor(cPlinthLight);
        g.drawLine(8, h - 13, w - 9, h - 13);

        // Middle column of plinth
        g.setColor(cPlinthMid);
        g.fillRect(10, h - 28, w - 20, 15);
        g.setColor(cPlinthLight);
        g.drawLine(10, h - 28, 10, h - 14);

        // Plinth top capital
        g.setColor(cPlinthBase);
        g.fillRect(8, h - 32, w - 16, 5);
        g.setColor(cPlinthLight);
        g.fillRect(9, h - 32, w - 18, 2);

        // Classical Torso / Bust Sculpture
        int bx = w / 2;
        int by = h - 34;

        // Base draped cloth
        g.setColor(cShadow);
        g.fillRect(bx - 7, by - 4, 14, 5);
        g.setColor(cMarble);
        g.fillRect(bx - 6, by - 4, 12, 3);

        // Torso
        g.setColor(cShadow);
        g.fillRoundRect(bx - 7, by - 22, 14, 18, 5, 5);
        g.setColor(cMarble);
        g.fillRoundRect(bx - 6, by - 22, 11, 16, 4, 4);

        // Head / Face
        g.setColor(cShadow);
        g.fillOval(bx - 5, by - 33, 10, 12);
        g.setColor(cMarble);
        g.fillOval(bx - 5, by - 33, 9, 11);

        // Classic curled hair & laurel wreath
        g.setColor(cShadow);
        g.fillArc(bx - 6, by - 35, 12, 8, 0, 180);
        g.setColor(new Color(110, 140, 100)); // subtle laurel wreath
        g.drawArc(bx - 5, by - 31, 10, 4, 0, 180);

        g.dispose();
        return img;
    }

    // 5. STATUE LION (Imperial Guardian Lion on Plinth)
    private static BufferedImage generateStatueLion() {
        int w = 68, h = 54;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Shadow
        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(4, h - 10, w - 8, 10);

        // Stone Base
        Color cStoneDark = new Color(85, 88, 95);
        Color cStoneMid = new Color(135, 138, 148);
        Color cStoneLight = new Color(185, 190, 200);

        // Pedestal base step
        g.setColor(cStoneDark);
        g.fillRect(6, h - 14, w - 12, 12);
        g.setColor(cStoneMid);
        g.fillRect(8, h - 13, w - 16, 9);
        g.setColor(cStoneLight);
        g.drawLine(8, h - 13, w - 9, h - 13);

        // Carved Lion Body
        Color cLionOutline = new Color(75, 78, 85);
        Color cLionDark = new Color(110, 114, 124);
        Color cLionMid = new Color(155, 160, 172);
        Color cLionLight = new Color(195, 200, 212);
        Color cLionHighlight = new Color(225, 230, 240);

        // Hindquarters & arched back
        g.setColor(cLionOutline);
        g.fillRoundRect(10, h - 34, 30, 22, 8, 8);
        g.setColor(cLionDark);
        g.fillRoundRect(12, h - 33, 26, 19, 7, 7);
        g.setColor(cLionMid);
        g.fillRoundRect(14, h - 32, 22, 16, 6, 6);
        g.setColor(cLionLight);
        g.drawArc(14, h - 32, 18, 14, 90, 140); // muscular back highlight

        // Forelegs & Broad Chest
        g.setColor(cLionOutline);
        g.fillRoundRect(34, h - 36, 20, 24, 6, 6);
        g.setColor(cLionDark);
        g.fillRoundRect(36, h - 35, 16, 21, 5, 5);
        g.setColor(cLionMid);
        g.fillRoundRect(38, h - 34, 12, 18, 4, 4);

        // Sculpted front paws resting on pedestal edge
        g.setColor(cLionLight);
        g.fillRoundRect(36, h - 17, 8, 5, 2, 2);
        g.fillRoundRect(46, h - 17, 8, 5, 2, 2);
        g.setColor(cLionOutline);
        g.drawLine(39, h - 16, 39, h - 13);
        g.drawLine(49, h - 16, 49, h - 13);

        // Full Majestic Lion Mane (layered radial arcs)
        g.setColor(cLionOutline);
        g.fillOval(34, h - 48, 26, 26);
        g.setColor(cLionDark);
        g.fillOval(36, h - 47, 22, 22);
        g.setColor(cLionMid);
        g.fillOval(38, h - 45, 18, 18);
        // Mane tufts / locks
        g.setColor(cLionLight);
        g.drawArc(35, h - 47, 10, 10, 90, 180);
        g.drawArc(49, h - 47, 10, 10, 270, 180);
        g.drawArc(42, h - 48, 12, 10, 0, 180);

        // Lion Face & Muzzle
        g.setColor(cLionLight);
        g.fillOval(44, h - 42, 14, 13);
        g.setColor(cLionHighlight);
        g.fillOval(48, h - 40, 9, 8); // snout
        // Nose & Eyes
        g.setColor(cLionOutline);
        g.fillRect(54, h - 38, 3, 2); // nose
        g.fillRect(49, h - 41, 2, 2); // eye
        // Ears
        g.setColor(cLionMid);
        g.fillOval(39, h - 48, 5, 5);
        g.fillOval(51, h - 48, 5, 5);

        // Tail curled along flank
        g.setColor(cLionOutline);
        g.drawArc(8, h - 32, 14, 18, 90, 180);
        g.setColor(cLionLight);
        g.fillOval(8, h - 22, 4, 4); // tail tuft

        g.dispose();
        return img;
    }

    // 6. BENCH RED (Velvet Museum Settee)
    private static BufferedImage generateBenchRed() {
        int w = 68, h = 34;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Shadow
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 8, w - 8, 8);

        Color cWoodDark = new Color(55, 30, 20);
        Color cWoodMid = new Color(110, 65, 38);
        Color cVelvetDark = new Color(85, 15, 28);
        Color cVelvetMid = new Color(150, 25, 45);
        Color cVelvetLight = new Color(195, 45, 68);
        Color cGold = new Color(225, 185, 75);

        // Turned Wooden Legs
        g.setColor(cWoodDark);
        g.fillRect(8, h - 12, 4, 10);
        g.fillRect(20, h - 10, 4, 8);
        g.fillRect(w - 24, h - 10, 4, 8);
        g.fillRect(w - 12, h - 12, 4, 10);

        // Cross stretcher rail
        g.setColor(cWoodMid);
        g.fillRect(8, h - 8, w - 16, 2);

        // Wooden frame apron
        g.setColor(cWoodDark);
        g.fillRect(6, h - 18, w - 12, 8);
        g.setColor(cWoodMid);
        g.fillRect(7, h - 17, w - 14, 6);

        // Plush Tufted Velvet Cushion
        g.setColor(cVelvetDark);
        g.fillRoundRect(4, 4, w - 8, 16, 6, 6);
        g.setColor(cVelvetMid);
        g.fillRoundRect(6, 5, w - 12, 13, 5, 5);
        g.setColor(cVelvetLight);
        g.fillRoundRect(8, 6, w - 16, 4, 3, 3);

        // Tufted buttons & gold studs
        g.setColor(cGold);
        for (int x = 14; x < w - 12; x += 13) {
            g.fillRect(x, 11, 2, 2);
        }

        g.dispose();
        return img;
    }

    // 7. TABLE DESK (Curator Executive Desk)
    private static BufferedImage generateTableDesk() {
        int w = 64, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Shadow
        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(4, h - 8, w - 8, 8);

        Color cDark = new Color(50, 28, 18);
        Color cMid = new Color(98, 56, 32);
        Color cLight = new Color(145, 86, 48);
        Color cBevel = new Color(185, 115, 65);
        Color cLeather = new Color(40, 55, 45);

        // Pedestal legs
        g.setColor(cDark);
        g.fillRect(6, h - 18, 14, 16);
        g.fillRect(w - 20, h - 18, 14, 16);
        // Brass handles on drawers
        g.setColor(new Color(225, 185, 75));
        g.fillRect(11, h - 13, 4, 2);
        g.fillRect(11, h - 7, 4, 2);
        g.fillRect(w - 15, h - 13, 4, 2);
        g.fillRect(w - 15, h - 7, 4, 2);

        // Desk top surface
        g.setColor(cDark);
        g.fillRect(2, 6, w - 4, 22);
        g.setColor(cMid);
        g.fillRect(4, 7, w - 8, 19);
        g.setColor(cBevel);
        g.drawLine(4, 7, w - 5, 7);

        // Green leather writing inlay
        g.setColor(cLeather);
        g.fillRect(16, 10, w - 32, 13);
        g.setColor(new Color(210, 175, 70));
        g.drawRect(17, 11, w - 34, 11);

        // Brass banker's desk lamp
        g.setColor(new Color(180, 140, 40));
        g.fillRect(8, 9, 3, 8);
        g.setColor(new Color(35, 110, 55)); // Emerald glass lamp shade
        g.fillRect(5, 7, 9, 4);
        g.setColor(new Color(90, 220, 120));
        g.drawLine(6, 8, 11, 8);

        // Open book / ledger
        g.setColor(new Color(240, 235, 220));
        g.fillRect(w - 22, 11, 10, 7);
        g.setColor(new Color(120, 110, 100));
        g.drawLine(w - 17, 11, w - 17, 17); // book fold

        g.dispose();
        return img;
    }

    // 8. PLANT FICUS (Potted Museum Ficus in Decorative Urn)
    private static BufferedImage generatePlantFicus() {
        int w = 40, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Shadow
        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(6, h - 8, w - 12, 8);

        // Elegant Classical Ceramic Planter Urn
        Color cUrnDark = new Color(130, 125, 118);
        Color cUrnMid = new Color(190, 185, 176);
        Color cUrnLight = new Color(238, 234, 228);

        int potTopY = h - 26;
        g.setColor(cUrnDark);
        g.fillPolygon(new int[]{10, 30, 26, 14}, new int[]{potTopY, potTopY, h - 4, h - 4}, 4);
        g.setColor(cUrnMid);
        g.fillPolygon(new int[]{12, 28, 24, 16}, new int[]{potTopY + 2, potTopY + 2, h - 5, h - 5}, 4);
        // Pot rim
        g.setColor(cUrnLight);
        g.fillRoundRect(8, potTopY - 3, 24, 5, 2, 2);
        // Soil
        g.setColor(new Color(50, 32, 22));
        g.fillOval(10, potTopY - 2, 20, 4);

        // Woody stems
        g.setColor(new Color(75, 48, 30));
        g.drawLine(20, potTopY, 14, 26);
        g.drawLine(20, potTopY, 26, 24);
        g.drawLine(20, potTopY, 20, 16);

        // Lush Green Leaf Clusters
        Color cLeafDark = new Color(20, 65, 32);
        Color cLeafMid = new Color(42, 118, 58);
        Color cLeafLight = new Color(75, 175, 92);
        Color cLeafHighlight = new Color(125, 225, 145);

        // Layer 1: Dark background leaves
        g.setColor(cLeafDark);
        g.fillOval(6, 18, 16, 14);
        g.fillOval(18, 14, 16, 15);
        g.fillOval(12, 6, 16, 16);

        // Layer 2: Mid green foliage
        g.setColor(cLeafMid);
        g.fillOval(8, 20, 13, 11);
        g.fillOval(20, 16, 13, 12);
        g.fillOval(14, 8, 13, 13);
        g.fillOval(14, 28, 12, 10);

        // Layer 3: Highlights & vibrant leaf tips
        g.setColor(cLeafLight);
        g.fillOval(10, 21, 8, 7);
        g.fillOval(22, 17, 8, 7);
        g.fillOval(16, 9, 8, 8);
        g.setColor(cLeafHighlight);
        g.fillOval(12, 22, 4, 3);
        g.fillOval(24, 18, 4, 3);
        g.fillOval(18, 10, 4, 4);

        g.dispose();
        return img;
    }

    // 9. SECURITY PANEL (Wall Fuse / Keypad Station)
    private static BufferedImage generateSecurityPanel() {
        int w = 28, h = 42;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Drop shadow
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRoundRect(2, 4, w - 4, h - 4, 4, 4);

        // Metal Enclosure
        Color cCaseDark = new Color(45, 48, 56);
        Color cCaseMid = new Color(85, 90, 102);
        Color cCaseLight = new Color(140, 148, 165);

        g.setColor(cCaseDark);
        g.fillRoundRect(2, 2, w - 4, h - 6, 4, 4);
        g.setColor(cCaseMid);
        g.fillRoundRect(4, 4, w - 8, h - 10, 3, 3);
        g.setColor(cCaseLight);
        g.drawRoundRect(4, 4, w - 8, h - 10, 3, 3);

        // Display Screen / Status readout
        g.setColor(new Color(15, 25, 20));
        g.fillRect(7, 8, 14, 8);
        g.setColor(new Color(40, 225, 120)); // glowing green readout
        g.fillRect(8, 10, 8, 2);
        g.fillRect(8, 13, 11, 1);

        // Status indicator LED
        g.setColor(new Color(50, 255, 130));
        g.fillOval(w - 10, 10, 4, 4);

        // Numeric Keypad
        g.setColor(new Color(30, 32, 38));
        g.fillRect(7, 19, 14, 10);
        g.setColor(new Color(180, 185, 195));
        for (int ky = 20; ky <= 26; ky += 3) {
            for (int kx = 8; kx <= 18; kx += 4) {
                g.fillRect(kx, ky, 2, 2);
            }
        }

        // Emergency power toggle switch / lever
        g.setColor(new Color(220, 50, 40)); // Red switch
        g.fillRect(10, 31, 8, 4);
        g.setColor(new Color(255, 215, 40)); // Hazard indicator
        g.fillRect(13, 32, 2, 2);

        g.dispose();
        return img;
    }

    // 10. RUG RED (Classical Persian Floor Runner)
    private static BufferedImage generateRugRed() {
        int w = 80, h = 110;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        Color cRubyDark = new Color(75, 16, 26);
        Color cRubyField = new Color(125, 24, 38);
        Color cGold = new Color(215, 165, 75);
        Color cGoldLight = new Color(245, 205, 115);
        Color cNavyAcc = new Color(25, 38, 65);

        // Drop shadow / edge soft outline
        g.setColor(new Color(0, 0, 0, 55));
        g.fillRect(2, 2, w - 4, h - 4);

        // Fringe at top and bottom
        g.setColor(new Color(225, 218, 195));
        for (int x = 6; x < w - 6; x += 3) {
            g.drawLine(x, 2, x, 5);
            g.drawLine(x, h - 5, x, h - 2);
        }

        // Main rug field
        g.setColor(cRubyDark);
        g.fillRect(4, 5, w - 8, h - 10);
        g.setColor(cRubyField);
        g.fillRect(8, 9, w - 16, h - 18);

        // Ornate Golden Borders
        g.setColor(cGold);
        g.drawRect(8, 9, w - 17, h - 19);
        g.drawRect(12, 13, w - 25, h - 27);

        // Navy accent inner band
        g.setColor(cNavyAcc);
        g.fillRect(10, 11, w - 20, 2);
        g.fillRect(10, h - 13, w - 20, 2);
        g.fillRect(10, 11, 2, h - 22);
        g.fillRect(w - 12, 11, 2, h - 22);

        // Corner Palmettes
        g.setColor(cGoldLight);
        int[] cx = {14, w - 15, 14, w - 15};
        int[] cy = {15, 15, h - 16, h - 16};
        for (int i = 0; i < 4; i++) {
            g.fillRect(cx[i] - 2, cy[i] - 2, 5, 5);
        }

        // Central Medallion
        int mx = w / 2;
        int my = h / 2;
        g.setColor(cNavyAcc);
        g.fillOval(mx - 14, my - 18, 28, 36);
        g.setColor(cGold);
        g.drawOval(mx - 14, my - 18, 28, 36);
        g.fillPolygon(new int[]{mx, mx + 10, mx, mx - 10}, new int[]{my - 14, my, my + 14, my}, 4);
        g.setColor(cGoldLight);
        g.fillOval(mx - 4, my - 5, 8, 10);

        g.dispose();
        return img;
    }

    // 11. RUG BLUE (Sapphire Museum Gallery Runner)
    private static BufferedImage generateRugBlue() {
        int w = 110, h = 80;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        Color cNavyDark = new Color(20, 32, 52);
        Color cNavyField = new Color(38, 62, 98);
        Color cGold = new Color(215, 165, 75);
        Color cGoldLight = new Color(245, 205, 115);
        Color cWineAcc = new Color(85, 20, 32);

        // Edge shadow
        g.setColor(new Color(0, 0, 0, 55));
        g.fillRect(2, 2, w - 4, h - 4);

        // Fringe at left and right
        g.setColor(new Color(225, 218, 195));
        for (int y = 6; y < h - 6; y += 3) {
            g.drawLine(2, y, 5, y);
            g.drawLine(w - 5, y, w - 2, y);
        }

        // Main field
        g.setColor(cNavyDark);
        g.fillRect(5, 4, w - 10, h - 8);
        g.setColor(cNavyField);
        g.fillRect(9, 8, w - 18, h - 16);

        // Double Gold Borders
        g.setColor(cGold);
        g.drawRect(9, 8, w - 19, h - 17);
        g.drawRect(13, 12, w - 27, h - 25);

        // Wine accent band
        g.setColor(cWineAcc);
        g.fillRect(11, 10, w - 22, 2);
        g.fillRect(11, h - 12, w - 22, 2);
        g.fillRect(11, 10, 2, h - 20);
        g.fillRect(w - 13, 10, 2, h - 20);

        // Center Sunburst Medallion
        int mx = w / 2;
        int my = h / 2;
        g.setColor(cWineAcc);
        g.fillOval(mx - 20, my - 14, 40, 28);
        g.setColor(cGold);
        g.drawOval(mx - 20, my - 14, 40, 28);
        g.fillPolygon(new int[]{mx, mx + 16, mx, mx - 16}, new int[]{my - 10, my, my + 10, my}, 4);
        g.setColor(cGoldLight);
        g.fillOval(mx - 6, my - 4, 12, 8);

        g.dispose();
        return img;
    }

    // 12. ROPE BARRIER (Velvet Museum Stanchion)
    private static BufferedImage generateRopeBarrier() {
        int w = 120, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Drop shadow for posts
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(6, h - 8, 20, 8);
        g.fillOval(w - 26, h - 8, 20, 8);

        Color cBrassDark = new Color(135, 95, 25);
        Color cBrassMid = new Color(205, 160, 55);
        Color cBrassLight = new Color(255, 225, 95);

        // Left Post Base & Stem
        g.setColor(cBrassDark);
        g.fillOval(8, h - 10, 16, 6);
        g.setColor(cBrassMid);
        g.fillOval(9, h - 10, 14, 5);
        g.fillRect(14, 12, 4, h - 22);
        g.setColor(cBrassLight);
        g.drawLine(15, 12, 15, h - 10);
        // Top spherical finial
        g.setColor(cBrassMid);
        g.fillOval(12, 6, 8, 8);
        g.setColor(cBrassLight);
        g.fillOval(13, 7, 4, 4);

        // Right Post Base & Stem
        g.setColor(cBrassDark);
        g.fillOval(w - 24, h - 10, 16, 6);
        g.setColor(cBrassMid);
        g.fillOval(w - 23, h - 10, 14, 5);
        g.fillRect(w - 18, 12, 4, h - 22);
        g.setColor(cBrassLight);
        g.drawLine(w - 17, 12, w - 17, h - 10);
        // Top spherical finial
        g.setColor(cBrassMid);
        g.fillOval(w - 20, 6, 8, 8);
        g.setColor(cBrassLight);
        g.fillOval(w - 19, 7, 4, 4);

        // Sagging Red Velvet Rope between posts
        Color cRopeDark = new Color(95, 15, 25);
        Color cRopeMid = new Color(175, 30, 48);
        Color cRopeLight = new Color(225, 55, 75);

        for (int x = 16; x <= w - 16; x++) {
            double t = (double)(x - 16) / (w - 32);
            double sag = Math.sin(t * Math.PI) * 16.0;
            int ry = (int) Math.round(16 + sag);

            g.setColor(cRopeDark);
            g.fillRect(x, ry - 1, 1, 6);
            g.setColor(cRopeMid);
            g.fillRect(x, ry, 1, 4);
            g.setColor(cRopeLight);
            g.fillRect(x, ry, 1, 2);
        }

        // Brass hooks at ends
        g.setColor(cBrassLight);
        g.fillRect(15, 15, 3, 3);
        g.fillRect(w - 18, 15, 3, 3);

        g.dispose();
        return img;
    }

    // 13. CAMERA WALL (Security Dome Camera)
    private static BufferedImage generateCameraWall() {
        int w = 32, h = 32;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        // Shadow
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval(4, h - 8, w - 8, 8);

        // Mounting Bracket
        g.setColor(new Color(60, 65, 75));
        g.fillRoundRect(6, 4, w - 12, 8, 3, 3);
        g.setColor(new Color(110, 118, 135));
        g.drawRoundRect(6, 4, w - 12, 8, 3, 3);

        // Dark Tinted Glass Dome
        g.setColor(new Color(25, 28, 35));
        g.fillOval(7, 10, 18, 16);
        g.setColor(new Color(55, 62, 78));
        g.drawOval(7, 10, 18, 16);

        // Camera Lens & Glare
        g.setColor(new Color(10, 12, 16));
        g.fillOval(11, 14, 10, 9);
        g.setColor(new Color(120, 160, 210, 140));
        g.fillOval(12, 15, 4, 3);

        // Red Optical Tracking LED
        g.setColor(new Color(255, 40, 40));
        g.fillOval(20, 17, 3, 3);

        g.dispose();
        return img;
    }
}
