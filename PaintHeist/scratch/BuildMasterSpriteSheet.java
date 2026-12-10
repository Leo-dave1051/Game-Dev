import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.List;

public class BuildMasterSpriteSheet {

    static class PropEntry {
        String id;
        String category;
        BufferedImage image;
        int x, y, w, h;

        PropEntry(String id, String category, BufferedImage image) {
            this.id = id;
            this.category = category;
            this.image = image;
            this.w = image.getWidth();
            this.h = image.getHeight();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=================================================");
        System.out.println("  BUILDING MASTER FURNITURE SPRITE SHEET (PNG)   ");
        System.out.println("=================================================");

        List<PropEntry> props = new ArrayList<>();

        // Category 1: Display Cabinets
        props.add(new PropEntry("cabinet_vase", "display_cabinets", createCabinetVase()));
        props.add(new PropEntry("cabinet_chalice", "display_cabinets", createCabinetChalice()));
        props.add(new PropEntry("cabinet_crown_small", "display_cabinets", createCabinetCrownSmall()));
        props.add(new PropEntry("cabinet_sword", "display_cabinets", createCabinetSword()));
        props.add(new PropEntry("cabinet_crown", "display_cabinets", createCabinetCrown()));
        props.add(new PropEntry("vitrine_armor", "display_cabinets", createVitrineArmor()));

        // Category 2: Museum Benches
        props.add(new PropEntry("bench_red", "benches", createBenchRed()));
        props.add(new PropEntry("bench_backless", "benches", createBenchBackless()));
        props.add(new PropEntry("bench_stool", "benches", createBenchStool()));
        props.add(new PropEntry("sofa_wide", "benches", createSofaWide()));

        // Category 3: Statues & Pedestals
        props.add(new PropEntry("statue_bust", "statues", createStatueBust()));
        props.add(new PropEntry("statue_marble", "statues", createStatueMarble()));
        props.add(new PropEntry("statue_swirl", "statues", createStatueSwirl()));
        props.add(new PropEntry("statue_lion", "statues", createStatueLion()));
        props.add(new PropEntry("column_pedestal", "statues", createColumnPedestal()));

        // Category 4: Plants & Greenery
        props.add(new PropEntry("plant_ficus", "plants", createPlantFicus()));
        props.add(new PropEntry("plant_boxwood", "plants", createPlantBoxwood()));
        props.add(new PropEntry("plant_low_hedge", "plants", createPlantLowHedge()));
        props.add(new PropEntry("plant_urn", "plants", createPlantUrn()));

        // Category 5: Tables & Desks
        props.add(new PropEntry("table_coffee", "tables", createTableCoffee()));
        props.add(new PropEntry("table_round", "tables", createTableRound()));
        props.add(new PropEntry("table_desk", "tables", createTableDesk()));
        props.add(new PropEntry("display_podium", "tables", createDisplayPodium()));

        // Category 6: Bookshelves & Storage
        props.add(new PropEntry("bookshelf_full", "storage", createBookshelf(true)));
        props.add(new PropEntry("bookshelf_partial", "storage", createBookshelf(false)));
        props.add(new PropEntry("wardrobe_oak", "storage", createWardrobeOak()));
        props.add(new PropEntry("filing_cabinet", "storage", createFilingCabinet()));

        // Category 7: Rope Barriers & Rugs
        props.add(new PropEntry("rope_barrier", "barriers", createRopeBarrier()));
        props.add(new PropEntry("rope_post_single", "barriers", createRopePostSingle()));
        props.add(new PropEntry("rug_red", "rugs", createRugRed()));
        props.add(new PropEntry("rug_blue", "rugs", createRugBlue()));
        props.add(new PropEntry("rug_square_ornate", "rugs", createRugSquareOrnate()));

        // Category 8: Doors & Entrances
        props.add(new PropEntry("door_double", "doors", createDoorDouble()));
        props.add(new PropEntry("door_single", "doors", createDoorSingle()));
        props.add(new PropEntry("door_stone_arch", "doors", createDoorStoneArch()));

        // Category 9: Security, Tech & System
        props.add(new PropEntry("camera_wall", "security", createCameraWall()));
        props.add(new PropEntry("camera_dome", "security", createCameraDome()));
        props.add(new PropEntry("crt_terminal", "security", createCrtTerminal()));
        props.add(new PropEntry("security_console", "security", createSecurityConsole()));
        props.add(new PropEntry("security_panel", "security", createSecurityPanel()));
        props.add(new PropEntry("vault_safe", "security", createVaultSafe()));

        // Category 10: Interactive Objects & Switches
        props.add(new PropEntry("switch_lever", "interactive", createSwitchLever()));
        props.add(new PropEntry("switch_alarm_pull", "interactive", createSwitchAlarmPull()));

        // Category 11: Lighting
        props.add(new PropEntry("chandelier", "lighting", createChandelier()));
        props.add(new PropEntry("wall_sconce", "lighting", createWallSconce()));
        props.add(new PropEntry("floor_lamp", "lighting", createFloorLamp()));

        // Category 12: Decorative Furniture
        props.add(new PropEntry("table_lamp_side", "decorative", createSideTableLamp()));
        props.add(new PropEntry("grandfather_clock", "decorative", createGrandfatherClock()));
        props.add(new PropEntry("nightstand_vase", "decorative", createNightstandVase()));
        props.add(new PropEntry("candelabra", "decorative", createCandelabra()));

        // Category 13: Vending & Utility
        props.add(new PropEntry("vending_machine", "utility", createVendingMachine()));
        props.add(new PropEntry("water_cooler", "utility", createWaterCooler()));
        props.add(new PropEntry("trash_can", "utility", createTrashCan()));

        // Category 14: Cover Objects
        props.add(new PropEntry("cover_panel_tall", "cover", createCoverPanelTall()));
        props.add(new PropEntry("cover_barricade_low", "cover", createCoverBarricadeLow()));
        props.add(new PropEntry("cover_folding_screen", "cover", createCoverFoldingScreen()));

        // Category 15: Other Props & Miscellaneous
        props.add(new PropEntry("fire_extinguisher", "props", createFireExtinguisher()));
        props.add(new PropEntry("wet_floor_sign", "props", createWetFloorSign()));
        props.add(new PropEntry("info_placard", "props", createInfoPlacard()));
        props.add(new PropEntry("luggage_cart", "props", createLuggageCart()));
        props.add(new PropEntry("treasure_chest", "props", createTreasureChest()));

        System.out.printf("Total Props Created: %d\n", props.size());

        // --- PACK SPRITES INTO A MASTER SHEET ---
        // Max sheet width: 1024 px. Padding: 8 px between sprites.
        int sheetWidth = 1024;
        int padding = 8;
        int curX = padding;
        int curY = padding;
        int rowHeight = 0;

        for (PropEntry p : props) {
            if (curX + p.w + padding > sheetWidth) {
                curX = padding;
                curY += rowHeight + padding;
                rowHeight = 0;
            }
            p.x = curX;
            p.y = curY;
            curX += p.w + padding;
            rowHeight = Math.max(rowHeight, p.h);
        }
        int sheetHeight = curY + rowHeight + padding;

        System.out.printf("Packed Sheet Dimensions: %d x %d px\n", sheetWidth, sheetHeight);

        BufferedImage masterSheet = new BufferedImage(sheetWidth, sheetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = masterSheet.createGraphics();

        // Render each prop onto master sheet with true alpha
        for (PropEntry p : props) {
            g.drawImage(p.image, p.x, p.y, null);
        }
        g.dispose();

        // Save master sprite sheet
        File outFile = new File("assets/furniture_spritesheet.png");
        ImageIO.write(masterSheet, "png", outFile);
        System.out.println("  [SAVED] " + outFile.getAbsolutePath());

        // Save to artifact directory too for UI inspection
        File artifactFile = new File("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/furniture_spritesheet.png");
        ImageIO.write(masterSheet, "png", artifactFile);
        System.out.println("  [SAVED] " + artifactFile.getAbsolutePath());

        // Also save each individual prop into assets/props/
        File propsDir = new File("assets/props");
        if (!propsDir.exists()) propsDir.mkdirs();
        for (PropEntry p : props) {
            File pf = new File(propsDir, p.id + ".png");
            ImageIO.write(p.image, "png", pf);
        }
        System.out.println("  [SAVED] All individual props saved to assets/props/");

        // Generate JSON atlas metadata
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append(String.format("  \"image\": \"furniture_spritesheet.png\",\n  \"width\": %d,\n  \"height\": %d,\n  \"props\": {\n", sheetWidth, sheetHeight));
        for (int i = 0; i < props.size(); i++) {
            PropEntry p = props.get(i);
            json.append(String.format("    \"%s\": { \"category\": \"%s\", \"x\": %d, \"y\": %d, \"w\": %d, \"h\": %d }",
                p.id, p.category, p.x, p.y, p.w, p.h));
            if (i < props.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append("  }\n}\n");

        FileWriter fw = new FileWriter("assets/furniture_spritesheet.json");
        fw.write(json.toString());
        fw.close();
        System.out.println("  [SAVED] assets/furniture_spritesheet.json");

        FileWriter fw2 = new FileWriter("C:/Users/leoma/.gemini/antigravity/brain/e657628e-01d8-4e7d-8438-fca8145ca14a/furniture_spritesheet.json");
        fw2.write(json.toString());
        fw2.close();
        System.out.println("  [SAVED] artifact furniture_spritesheet.json");

        System.out.println("=================================================");
        System.out.println("  MASTER SPRITE SHEET GENERATION COMPLETE!       ");
        System.out.println("=================================================");
    }

    // ==========================================
    //  PIXEL ART FACTORY METHODS
    // ==========================================

    private static BufferedImage createCabinetVase() {
        int w = 44, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Base
        g.setColor(new Color(42, 26, 18));
        g.fillRect(3, 34, w - 6, h - 34);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(5, 36, w - 10, h - 38);
        g.setColor(new Color(165, 108, 65));
        g.fillRect(5, 36, w - 10, 3);
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w / 2 - 2, 44, 4, 3);
        // Glass Case
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(5, 4, w - 10, 30);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(5, 4, w - 10, 30);
        g.drawLine(8, 6, 8, 30);
        // Ancient Ceramic Vase inside
        g.setColor(new Color(195, 160, 120));
        g.fillOval(w / 2 - 6, 16, 12, 14);
        g.fillRect(w / 2 - 3, 11, 6, 6);
        g.setColor(new Color(140, 100, 65));
        g.drawOval(w / 2 - 6, 16, 12, 14);
        g.drawLine(w / 2 - 4, 21, w / 2 + 4, 21);
        g.dispose();
        return img;
    }

    private static BufferedImage createCabinetChalice() {
        int w = 44, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        g.setColor(new Color(42, 26, 18));
        g.fillRect(3, 34, w - 6, h - 34);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(5, 36, w - 10, h - 38);
        g.setColor(new Color(165, 108, 65));
        g.fillRect(5, 36, w - 10, 3);
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w / 2 - 2, 44, 4, 3);
        // Glass Case
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(5, 4, w - 10, 30);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(5, 4, w - 10, 30);
        g.drawLine(8, 6, 8, 30);
        // Silver/Gold Chalice inside
        g.setColor(new Color(230, 215, 160));
        g.fillArc(w / 2 - 7, 12, 14, 12, 180, 180);
        g.fillRect(w / 2 - 2, 22, 4, 6);
        g.fillRect(w / 2 - 5, 27, 10, 3);
        g.setColor(new Color(175, 145, 80));
        g.drawArc(w / 2 - 7, 12, 14, 12, 180, 180);
        g.dispose();
        return img;
    }

    private static BufferedImage createCabinetCrownSmall() {
        int w = 44, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        g.setColor(new Color(42, 26, 18));
        g.fillRect(3, 34, w - 6, h - 34);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(5, 36, w - 10, h - 38);
        g.setColor(new Color(165, 108, 65));
        g.fillRect(5, 36, w - 10, 3);
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w / 2 - 2, 44, 4, 3);
        // Glass
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(5, 4, w - 10, 30);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(5, 4, w - 10, 30);
        g.drawLine(8, 6, 8, 30);
        // Small Jeweled Crown on velvet cushion
        g.setColor(new Color(140, 25, 40));
        g.fillRoundRect(w / 2 - 8, 25, 16, 6, 4, 4);
        g.setColor(new Color(255, 215, 60));
        int[] cx = {w/2-6, w/2-6, w/2-3, w/2, w/2+3, w/2+6, w/2+6};
        int[] cy = {25, 17, 21, 15, 21, 17, 25};
        g.fillPolygon(cx, cy, 7);
        g.setColor(new Color(220, 40, 40));
        g.fillRect(w/2 - 1, 19, 2, 2);
        g.dispose();
        return img;
    }

    private static BufferedImage createCabinetSword() {
        int w = 80, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Wooden base
        g.setColor(new Color(42, 26, 18));
        g.fillRect(4, 28, w - 8, h - 28);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(6, 30, w - 12, h - 32);
        g.setColor(new Color(165, 108, 65));
        g.fillRect(6, 30, w - 12, 3);
        // Glass
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(6, 6, w - 12, 22);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(6, 6, w - 12, 22);
        g.drawLine(10, 8, 10, 25);
        // Ancient Broadsword on mounts
        g.setColor(new Color(195, 40, 40));
        g.fillRect(w/2 - 28, 23, 56, 4);
        // Blade
        g.setColor(new Color(210, 225, 240));
        g.fillRect(28, 16, 36, 4);
        int[] tipX = {64, 70, 64};
        int[] tipY = {15, 18, 21};
        g.fillPolygon(tipX, tipY, 3);
        // Crossguard & Hilt
        g.setColor(new Color(225, 185, 75));
        g.fillRect(25, 13, 3, 10);
        g.setColor(new Color(130, 80, 40));
        g.fillRect(17, 16, 8, 4);
        g.setColor(new Color(225, 185, 75));
        g.fillOval(14, 15, 5, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createCabinetCrown() {
        int w = 80, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        g.setColor(new Color(42, 26, 18));
        g.fillRect(4, 28, w - 8, h - 28);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(6, 30, w - 12, h - 32);
        g.setColor(new Color(165, 108, 65));
        g.fillRect(6, 30, w - 12, 3);
        // Brass handles
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w/2 - 3, 38, 6, 3);
        // Glass
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(6, 6, w - 12, 22);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(6, 6, w - 12, 22);
        g.drawLine(10, 8, 10, 25);
        // Royal Velvet Pillow
        g.setColor(new Color(145, 25, 45));
        g.fillRoundRect(w / 2 - 14, 22, 28, 6, 4, 4);
        // Imperial Gold Crown
        g.setColor(new Color(255, 215, 60));
        int[] cx = {w/2-11, w/2-11, w/2-6, w/2, w/2+6, w/2+11, w/2+11};
        int[] cy = {22, 13, 17, 10, 17, 13, 22};
        g.fillPolygon(cx, cy, 7);
        g.setColor(new Color(195, 155, 30));
        g.drawPolygon(cx, cy, 7);
        // Jewels
        g.setColor(new Color(225, 45, 45));
        g.fillRect(w/2 - 1, 14, 3, 3);
        g.setColor(new Color(45, 145, 245));
        g.fillRect(w/2 - 7, 17, 2, 2);
        g.fillRect(w/2 + 5, 17, 2, 2);
        g.dispose();
        return img;
    }

    private static BufferedImage createVitrineArmor() {
        int w = 48, h = 80;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Plinth
        g.setColor(new Color(42, 26, 18));
        g.fillRect(4, 58, w - 8, h - 58);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(6, 60, w - 12, h - 62);
        // Glass Case
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(6, 6, w - 12, 52);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(6, 6, w - 12, 52);
        g.drawLine(9, 8, 9, 54);
        // Ancient Armor Figurine inside
        g.setColor(new Color(210, 215, 225));
        // Helmet
        g.fillOval(w/2 - 5, 14, 10, 11);
        g.setColor(new Color(225, 185, 60));
        g.fillRect(w/2 - 2, 10, 4, 4); // plume
        // Cuirass
        g.setColor(new Color(190, 195, 205));
        g.fillRect(w/2 - 7, 25, 14, 18);
        g.setColor(new Color(150, 155, 165));
        g.drawRect(w/2 - 7, 25, 14, 18);
        // Greaves
        g.fillRect(w/2 - 6, 43, 5, 13);
        g.fillRect(w/2 + 1, 43, 5, 13);
        g.dispose();
        return img;
    }

    private static BufferedImage createBenchRed() {
        int w = 68, h = 34;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Wooden frame
        Color cWood = new Color(75, 42, 28);
        Color cWoodLight = new Color(135, 82, 52);
        Color cVelvetDark = new Color(115, 25, 38);
        Color cVelvetMid = new Color(165, 38, 55);
        Color cVelvetLight = new Color(205, 58, 78);

        // Legs
        g.setColor(cWood);
        g.fillRect(6, 18, 5, h - 18);
        g.fillRect(w - 11, 18, 5, h - 18);
        g.fillRect(20, 24, 4, h - 24);
        g.fillRect(w - 24, 24, 4, h - 24);

        // Wooden Back Frame
        g.setColor(cWood);
        g.fillRect(6, 4, w - 12, 14);
        g.setColor(cWoodLight);
        g.fillRect(8, 6, w - 16, 2);

        // Velvet Back Rest
        g.setColor(cVelvetDark);
        g.fillRect(10, 7, w - 20, 10);
        g.setColor(cVelvetMid);
        g.fillRect(12, 8, w - 24, 8);
        g.setColor(cVelvetLight);
        g.drawLine(12, 8, w - 13, 8);

        // Velvet Seat Cushion
        g.setColor(cVelvetDark);
        g.fillRoundRect(5, 16, w - 10, 10, 4, 4);
        g.setColor(cVelvetMid);
        g.fillRoundRect(7, 17, w - 14, 8, 3, 3);
        g.setColor(cVelvetLight);
        g.drawLine(8, 17, w - 9, 17);
        // Tufting stitches
        g.setColor(cVelvetDark);
        for (int x = 16; x < w - 16; x += 12) {
            g.fillRect(x, 20, 2, 2);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createBenchBackless() {
        int w = 64, h = 32;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(75, 42, 28);
        Color cVelvetDark = new Color(115, 25, 38);
        Color cVelvetMid = new Color(165, 38, 55);
        Color cVelvetLight = new Color(205, 58, 78);
        // Legs
        g.setColor(cWood);
        g.fillRect(6, 16, 5, h - 16);
        g.fillRect(w - 11, 16, 5, h - 16);
        g.fillRect(8, 22, w - 16, 3);
        // Cushion
        g.setColor(cVelvetDark);
        g.fillRoundRect(5, 10, w - 10, 12, 4, 4);
        g.setColor(cVelvetMid);
        g.fillRoundRect(7, 11, w - 14, 10, 3, 3);
        g.setColor(cVelvetLight);
        g.drawLine(8, 11, w - 9, 11);
        g.dispose();
        return img;
    }

    private static BufferedImage createBenchStool() {
        int w = 36, h = 32;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 5, w - 6, 5);
        Color cWood = new Color(75, 42, 28);
        Color cVelvetDark = new Color(115, 25, 38);
        Color cVelvetMid = new Color(165, 38, 55);
        Color cVelvetLight = new Color(205, 58, 78);
        // Legs
        g.setColor(cWood);
        g.fillRect(5, 15, 4, h - 15);
        g.fillRect(w - 9, 15, 4, h - 15);
        // Cushion
        g.setColor(cVelvetDark);
        g.fillRoundRect(4, 9, w - 8, 12, 4, 4);
        g.setColor(cVelvetMid);
        g.fillRoundRect(6, 10, w - 12, 10, 3, 3);
        g.setColor(cVelvetLight);
        g.drawLine(7, 10, w - 8, 10);
        g.dispose();
        return img;
    }

    private static BufferedImage createSofaWide() {
        int w = 80, h = 40;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(68, 38, 24);
        Color cVelvetDark = new Color(115, 25, 38);
        Color cVelvetMid = new Color(165, 38, 55);
        Color cVelvetLight = new Color(205, 58, 78);
        // Feet
        g.setColor(cWood);
        g.fillRect(6, h - 8, 6, 6);
        g.fillRect(w - 12, h - 8, 6, 6);
        // Back
        g.setColor(cVelvetDark);
        g.fillRoundRect(4, 4, w - 8, 22, 6, 6);
        g.setColor(cVelvetMid);
        g.fillRoundRect(6, 6, w - 12, 18, 4, 4);
        // Armrests
        g.setColor(cVelvetDark);
        g.fillRoundRect(4, 14, 12, 18, 4, 4);
        g.fillRoundRect(w - 16, 14, 12, 18, 4, 4);
        g.setColor(cVelvetMid);
        g.fillRoundRect(5, 15, 10, 16, 3, 3);
        g.fillRoundRect(w - 15, 15, 10, 16, 3, 3);
        // Seat
        g.setColor(cVelvetDark);
        g.fillRoundRect(14, 18, w - 28, 14, 4, 4);
        g.setColor(cVelvetMid);
        g.fillRoundRect(16, 19, w - 32, 12, 3, 3);
        g.setColor(cVelvetLight);
        g.drawLine(17, 19, w - 18, 19);
        g.dispose();
        return img;
    }

    private static BufferedImage createStatueBust() {
        int w = 36, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Stone Pedestal
        g.setColor(new Color(110, 105, 95));
        g.fillRect(6, 32, w - 12, h - 32);
        g.setColor(new Color(175, 170, 160));
        g.fillRect(8, 34, w - 16, h - 36);
        g.setColor(new Color(220, 215, 205));
        g.fillRect(6, 32, w - 12, 3);
        // Classical Bust
        g.setColor(new Color(235, 230, 220));
        g.fillOval(w/2 - 6, 8, 12, 14); // head
        g.setColor(new Color(190, 180, 170));
        g.fillRect(w/2 - 3, 20, 6, 5); // neck
        g.fillRoundRect(w/2 - 10, 24, 20, 9, 4, 4); // shoulders/drapery
        g.setColor(new Color(150, 140, 130));
        g.drawLine(w/2 - 8, 27, w/2 + 8, 27);
        g.dispose();
        return img;
    }

    private static BufferedImage createStatueMarble() {
        int w = 38, h = 72;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 7, w - 6, 7);
        // Pedestal
        g.setColor(new Color(110, 105, 95));
        g.fillRect(5, 52, w - 10, h - 52);
        g.setColor(new Color(185, 180, 170));
        g.fillRect(7, 54, w - 14, h - 56);
        g.setColor(new Color(225, 220, 210));
        g.fillRect(5, 52, w - 10, 3);
        // Standing Classical Figure
        g.setColor(new Color(240, 235, 225));
        // Head
        g.fillOval(w / 2 - 5, 8, 10, 12);
        // Torso
        g.fillRect(w / 2 - 6, 20, 12, 18);
        // Classical Drapery / Toga
        g.setColor(new Color(215, 210, 200));
        g.fillPolygon(new int[]{w/2 - 7, w/2 + 8, w/2 + 5, w/2 - 9}, new int[]{32, 28, 52, 52}, 4);
        g.setColor(new Color(170, 165, 155));
        g.drawLine(w/2 - 4, 32, w/2 + 2, 52);
        g.drawLine(w/2, 30, w/2 + 5, 50);
        g.dispose();
        return img;
    }

    private static BufferedImage createStatueSwirl() {
        int w = 38, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Base
        g.setColor(new Color(110, 105, 95));
        g.fillRect(6, 48, w - 12, h - 48);
        g.setColor(new Color(185, 180, 170));
        g.fillRect(8, 50, w - 16, h - 52);
        // Abstract Swirl / Flame Sculpture
        g.setColor(new Color(240, 235, 225));
        int[] sx = {w/2, w/2 + 10, w/2 + 6, w/2 - 8, w/2 + 4, w/2 - 2};
        int[] sy = {8, 20, 34, 42, 48, 48};
        g.fillPolygon(sx, sy, 6);
        g.setColor(new Color(180, 175, 165));
        g.drawPolygon(sx, sy, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createStatueLion() {
        int w = 68, h = 54;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 7, w - 8, 7);
        // Pedestal
        g.setColor(new Color(110, 105, 95));
        g.fillRect(4, 36, w - 8, h - 36);
        g.setColor(new Color(185, 180, 170));
        g.fillRect(6, 38, w - 12, h - 40);
        g.setColor(new Color(225, 220, 210));
        g.fillRect(4, 36, w - 8, 3);
        // Guardian Lion (Recumbent / Resting Pose)
        g.setColor(new Color(230, 225, 215));
        // Head & Mane
        g.fillOval(12, 10, 20, 20);
        g.setColor(new Color(240, 235, 225));
        g.fillOval(8, 14, 12, 12); // muzzle
        // Body
        g.setColor(new Color(220, 215, 205));
        g.fillRoundRect(22, 18, 36, 18, 6, 6);
        // Forepaws
        g.fillRect(10, 31, 16, 6);
        // Tail
        g.setColor(new Color(180, 175, 165));
        g.drawArc(50, 14, 14, 16, 270, 180);
        g.dispose();
        return img;
    }

    private static BufferedImage createColumnPedestal() {
        int w = 32, h = 60;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Capital (Top)
        g.setColor(new Color(225, 220, 210));
        g.fillRect(4, 6, w - 8, 6);
        // Shaft (Fluted Column)
        g.setColor(new Color(180, 175, 165));
        g.fillRect(7, 12, w - 14, h - 22);
        g.setColor(new Color(235, 230, 225));
        for (int x = 9; x <= w - 11; x += 4) {
            g.drawLine(x, 12, x, h - 11);
        }
        // Base (Bottom)
        g.setColor(new Color(210, 205, 195));
        g.fillRect(4, h - 10, w - 8, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createPlantFicus() {
        int w = 40, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Ceramic Pot
        g.setColor(new Color(225, 220, 215));
        g.fillPolygon(new int[]{8, w - 8, w - 11, 11}, new int[]{42, 42, h - 5, h - 5}, 4);
        g.setColor(new Color(180, 175, 170));
        g.drawPolygon(new int[]{8, w - 8, w - 11, 11}, new int[]{42, 42, h - 5, h - 5}, 4);
        g.setColor(new Color(85, 52, 34));
        g.fillOval(8, 40, w - 16, 6); // Soil
        // Stem
        g.setColor(new Color(90, 65, 40));
        g.fillRect(w/2 - 2, 20, 4, 22);
        // Lush Foliage
        Color cDark = new Color(25, 75, 35);
        Color cMid = new Color(45, 125, 55);
        Color cLight = new Color(75, 175, 85);
        g.setColor(cDark);
        g.fillOval(w/2 - 16, 4, 32, 28);
        g.fillOval(w/2 - 12, 14, 24, 22);
        g.setColor(cMid);
        g.fillOval(w/2 - 14, 6, 28, 22);
        g.fillOval(w/2 - 8, 16, 18, 16);
        g.setColor(cLight);
        g.fillOval(w/2 - 9, 8, 18, 14);
        g.dispose();
        return img;
    }

    private static BufferedImage createPlantBoxwood() {
        int w = 48, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Square Stone Planter
        g.setColor(new Color(125, 120, 115));
        g.fillRect(6, 26, w - 12, h - 26);
        g.setColor(new Color(190, 185, 180));
        g.fillRect(8, 28, w - 16, h - 30);
        // Sphere Bush
        g.setColor(new Color(25, 75, 35));
        g.fillOval(7, 4, 34, 28);
        g.setColor(new Color(45, 125, 55));
        g.fillOval(9, 6, 30, 24);
        g.setColor(new Color(75, 175, 85));
        g.fillOval(13, 8, 20, 16);
        g.dispose();
        return img;
    }

    private static BufferedImage createPlantLowHedge() {
        int w = 56, h = 36;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 5, w - 8, 5);
        // Trough
        g.setColor(new Color(125, 120, 115));
        g.fillRect(4, 20, w - 8, h - 20);
        g.setColor(new Color(185, 180, 175));
        g.fillRect(6, 22, w - 12, h - 24);
        // Hedge
        g.setColor(new Color(25, 75, 35));
        g.fillRoundRect(5, 4, w - 10, 20, 8, 8);
        g.setColor(new Color(45, 125, 55));
        g.fillRoundRect(7, 6, w - 14, 16, 6, 6);
        g.setColor(new Color(85, 185, 95));
        for (int x = 10; x < w - 10; x += 8) {
            g.fillOval(x, 8, 5, 5);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createPlantUrn() {
        int w = 40, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Ornate Classical Urn
        g.setColor(new Color(230, 225, 215));
        g.fillOval(8, 34, w - 16, 24);
        g.fillRect(12, 54, w - 24, h - 54);
        g.fillRect(8, h - 6, w - 16, 4);
        g.setColor(new Color(175, 170, 160));
        g.drawOval(8, 34, w - 16, 24);
        // Arching Fern Fronds
        Color cMid = new Color(45, 125, 55);
        Color cLight = new Color(75, 175, 85);
        g.setColor(cMid);
        g.fillArc(w/2 - 18, 6, 36, 34, 45, 90);
        g.fillArc(w/2 - 16, 8, 32, 30, 135, 90);
        g.setColor(cLight);
        g.fillOval(w/2 - 12, 10, 24, 20);
        g.dispose();
        return img;
    }

    private static BufferedImage createTableCoffee() {
        int w = 56, h = 36;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(75, 45, 28);
        Color cWoodMid = new Color(115, 72, 45);
        Color cWoodLight = new Color(160, 105, 65);
        // Legs
        g.setColor(cWood);
        g.fillRect(6, 16, 4, h - 16);
        g.fillRect(w - 10, 16, 4, h - 16);
        g.fillRect(16, 20, 3, h - 20);
        g.fillRect(w - 19, 20, 3, h - 20);
        // Tabletop
        g.setColor(cWood);
        g.fillRect(4, 10, w - 8, 8);
        g.setColor(cWoodMid);
        g.fillRect(5, 11, w - 10, 6);
        g.setColor(cWoodLight);
        g.drawLine(5, 11, w - 6, 11);
        g.dispose();
        return img;
    }

    private static BufferedImage createTableRound() {
        int w = 44, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(75, 45, 28);
        Color cWoodMid = new Color(115, 72, 45);
        Color cWoodLight = new Color(160, 105, 65);
        // Central Pedestal Base
        g.setColor(cWood);
        g.fillRect(w/2 - 3, 20, 6, h - 24);
        g.fillRect(w/2 - 8, h - 8, 16, 4);
        // Round Top
        g.setColor(cWood);
        g.fillOval(4, 8, w - 8, 18);
        g.setColor(cWoodMid);
        g.fillOval(6, 9, w - 12, 15);
        g.setColor(cWoodLight);
        g.drawArc(6, 9, w - 12, 15, 45, 180);
        g.dispose();
        return img;
    }

    private static BufferedImage createTableDesk() {
        int w = 64, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(68, 38, 24);
        Color cWoodMid = new Color(110, 65, 38);
        Color cWoodLight = new Color(155, 95, 55);
        // Pedestals / Drawers
        g.setColor(cWood);
        g.fillRect(6, 14, 14, h - 16);
        g.fillRect(w - 20, 14, 14, h - 16);
        g.setColor(cWoodMid);
        g.fillRect(8, 16, 10, 8);
        g.fillRect(8, 26, 10, 8);
        g.fillRect(w - 18, 16, 10, 8);
        g.fillRect(w - 18, 26, 10, 8);
        // Brass Drawer Knobs
        g.setColor(new Color(225, 185, 75));
        g.fillRect(12, 19, 2, 2);
        g.fillRect(12, 29, 2, 2);
        g.fillRect(w - 14, 19, 2, 2);
        g.fillRect(w - 14, 29, 2, 2);
        // Desk Top
        g.setColor(cWood);
        g.fillRect(4, 8, w - 8, 8);
        g.setColor(cWoodMid);
        g.fillRect(5, 9, w - 10, 6);
        g.setColor(cWoodLight);
        g.drawLine(5, 9, w - 6, 9);
        // Desk Lamp on top
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w - 16, 2, 2, 7);
        g.setColor(new Color(255, 230, 120));
        g.fillPolygon(new int[]{w - 19, w - 11, w - 13, w - 17}, new int[]{2, 2, 6, 6}, 4);
        // Paper documents
        g.setColor(new Color(235, 230, 220));
        g.fillRect(14, 6, 8, 5);
        g.fillRect(24, 7, 7, 5);
        g.dispose();
        return img;
    }

    private static BufferedImage createDisplayPodium() {
        int w = 52, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Base
        g.setColor(new Color(42, 26, 18));
        g.fillRect(4, 34, w - 8, h - 34);
        g.setColor(new Color(110, 68, 42));
        g.fillRect(6, 36, w - 12, h - 38);
        // Glass Case
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(6, 6, w - 12, 30);
        g.setColor(new Color(200, 230, 255, 160));
        g.drawRect(6, 6, w - 12, 30);
        // Open Manuscript inside
        g.setColor(new Color(235, 225, 205));
        g.fillRect(w/2 - 10, 20, 20, 10);
        g.setColor(new Color(120, 80, 50));
        g.drawLine(w/2, 20, w/2, 30);
        g.dispose();
        return img;
    }

    private static BufferedImage createBookshelf(boolean full) {
        int w = 56, h = 72;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(55, 30, 18);
        Color cWoodMid = new Color(95, 55, 32);
        // Carved frame
        g.setColor(cWood);
        g.fillRect(4, 4, w - 8, h - 8);
        g.setColor(cWoodMid);
        g.fillRect(7, 7, w - 14, h - 14);
        // Shelves
        g.setColor(cWood);
        int[] shelfY = {22, 38, 54};
        for (int sy : shelfY) {
            g.fillRect(6, sy, w - 12, 4);
        }
        // Books
        Color[] bookColors = {
            new Color(185, 45, 45), new Color(45, 115, 185), new Color(45, 145, 65),
            new Color(215, 175, 55), new Color(135, 65, 145), new Color(165, 105, 65)
        };
        int bookIdx = 0;
        int maxRows = full ? 3 : 2;
        int[] startY = {8, 24, 40};
        for (int r = 0; r < maxRows; r++) {
            int bx = 9;
            while (bx < w - 12) {
                int bw = 3 + (bx % 3);
                g.setColor(bookColors[bookIdx % bookColors.length]);
                g.fillRect(bx, startY[r] + (bx % 2), bw, 14 - (bx % 2));
                bx += bw + 1;
                bookIdx++;
            }
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createWardrobeOak() {
        int w = 48, h = 72;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 7, w - 8, 7);
        Color cOutline = new Color(38, 22, 14);
        Color cDark = new Color(68, 40, 24);
        Color cMid = new Color(110, 68, 40);
        Color cLight = new Color(152, 98, 58);
        Color cHighlight = new Color(194, 134, 82);
        Color cBrass = new Color(225, 185, 75);
        // Feet
        g.setColor(cDark);
        g.fillRect(6, h - 10, 8, 6);
        g.fillRect(w - 14, h - 10, 8, 6);
        // Body
        g.setColor(cOutline);
        g.fillRect(4, 8, w - 8, h - 16);
        g.setColor(cMid);
        g.fillRect(6, 10, w - 12, h - 18);
        // Cornice
        g.setColor(cOutline);
        g.fillRect(2, 4, w - 4, 8);
        g.setColor(cLight);
        g.fillRect(4, 5, w - 8, 4);
        g.setColor(cHighlight);
        g.drawLine(4, 5, w - 5, 5);
        // Doors
        int doorW = (w - 16) / 2;
        g.setColor(cDark);
        g.fillRect(8, 14, doorW, 22);
        g.fillRect(8, 40, doorW, 18);
        g.fillRect(8 + doorW + 2, 14, doorW, 22);
        g.fillRect(8 + doorW + 2, 40, doorW, 18);
        g.setColor(cBrass);
        g.fillRect(w/2 - 3, 34, 2, 6);
        g.fillRect(w/2 + 2, 34, 2, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createFilingCabinet() {
        int w = 36, h = 60;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        Color cMetalDark = new Color(75, 80, 88);
        Color cMetalMid = new Color(120, 128, 138);
        Color cMetalLight = new Color(165, 172, 182);
        g.setColor(cMetalDark);
        g.fillRect(4, 6, w - 8, h - 10);
        g.setColor(cMetalMid);
        g.fillRect(6, 8, w - 12, h - 14);
        // 3 Drawers
        int dh = (h - 20) / 3;
        for (int i = 0; i < 3; i++) {
            int dy = 10 + i * (dh + 2);
            g.setColor(cMetalDark);
            g.drawRect(7, dy, w - 14, dh);
            g.setColor(cMetalLight);
            g.fillRect(w/2 - 4, dy + dh/2 - 1, 8, 3); // handle
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createRopeBarrier() {
        int w = 110, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cBrass = new Color(225, 185, 75);
        Color cVelvet = new Color(175, 25, 45);
        // Left post
        g.setColor(new Color(0, 0, 0, 65));
        g.fillOval(4, h - 6, 16, 6);
        g.setColor(cBrass);
        g.fillRect(10, 8, 4, h - 14);
        g.fillOval(8, 4, 8, 8); // Finial
        g.fillRect(6, h - 8, 12, 4); // Base
        // Right post
        g.setColor(new Color(0, 0, 0, 65));
        g.fillOval(w - 20, h - 6, 16, 6);
        g.setColor(cBrass);
        g.fillRect(w - 14, 8, 4, h - 14);
        g.fillOval(w - 16, 4, 8, 8);
        g.fillRect(w - 18, h - 8, 12, 4);
        // Swag Velvet Rope
        g.setColor(cVelvet);
        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Catinary arc
        int steps = 24;
        for (int i = 0; i < steps; i++) {
            double t1 = (double) i / steps;
            double t2 = (double) (i + 1) / steps;
            int x1 = 12 + (int)(t1 * (w - 24));
            int y1 = 12 + (int)(Math.sin(t1 * Math.PI) * 16);
            int x2 = 12 + (int)(t2 * (w - 24));
            int y2 = 12 + (int)(Math.sin(t2 * Math.PI) * 16);
            g.drawLine(x1, y1, x2, y2);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createRopePostSingle() {
        int w = 20, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cBrass = new Color(225, 185, 75);
        g.setColor(new Color(0, 0, 0, 65));
        g.fillOval(2, h - 6, 16, 6);
        g.setColor(cBrass);
        g.fillRect(8, 8, 4, h - 14);
        g.fillOval(6, 4, 8, 8);
        g.fillRect(4, h - 8, 12, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createRugRed() {
        int w = 80, h = 110;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(95, 20, 32));
        g.fillRect(2, 2, w - 4, h - 4);
        g.setColor(new Color(155, 35, 52));
        g.fillRect(6, 6, w - 12, h - 12);
        g.setColor(new Color(225, 185, 85));
        g.drawRect(8, 8, w - 16, h - 16);
        g.drawRect(12, 12, w - 24, h - 24);
        // Center medallion
        g.setColor(new Color(225, 185, 85));
        int[] mx = {w/2, w/2 + 14, w/2, w/2 - 14};
        int[] my = {h/2 - 18, h/2, h/2 + 18, h/2};
        g.fillPolygon(mx, my, 4);
        g.setColor(new Color(45, 65, 115));
        g.fillPolygon(new int[]{w/2, w/2+8, w/2, w/2-8}, new int[]{h/2-10, h/2, h/2+10, h/2}, 4);
        // Fringe
        g.setColor(new Color(235, 225, 205));
        for (int y = 4; y < h - 4; y += 4) {
            g.drawLine(0, y, 2, y);
            g.drawLine(w - 2, y, w - 1, y);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createRugBlue() {
        int w = 110, h = 80;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(22, 38, 75));
        g.fillRect(2, 2, w - 4, h - 4);
        g.setColor(new Color(35, 65, 125));
        g.fillRect(6, 6, w - 12, h - 12);
        g.setColor(new Color(225, 185, 85));
        g.drawRect(8, 8, w - 16, h - 16);
        g.drawRect(12, 12, w - 24, h - 24);
        // Medallion
        g.setColor(new Color(225, 185, 85));
        int[] mx = {w/2, w/2 + 18, w/2, w/2 - 18};
        int[] my = {h/2 - 12, h/2, h/2 + 12, h/2};
        g.fillPolygon(mx, my, 4);
        g.setColor(new Color(135, 25, 45));
        g.fillPolygon(new int[]{w/2, w/2+10, w/2, w/2-10}, new int[]{h/2-6, h/2, h/2+6, h/2}, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createRugSquareOrnate() {
        int w = 96, h = 96;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(95, 20, 32));
        g.fillRect(2, 2, w - 4, h - 4);
        g.setColor(new Color(155, 35, 52));
        g.fillRect(6, 6, w - 12, h - 12);
        g.setColor(new Color(225, 185, 85));
        g.drawRect(8, 8, w - 16, h - 16);
        g.drawRect(14, 14, w - 28, h - 28);
        g.fillOval(w/2 - 14, h/2 - 14, 28, 28);
        g.setColor(new Color(35, 65, 125));
        g.fillOval(w/2 - 8, h/2 - 8, 16, 16);
        g.dispose();
        return img;
    }

    private static BufferedImage createDoorDouble() {
        int w = 64, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cWoodDark = new Color(55, 32, 18);
        Color cWoodMid = new Color(110, 68, 38);
        Color cWoodLight = new Color(160, 102, 60);
        // Frame
        g.setColor(cWoodDark);
        g.fillRect(2, 2, w - 4, h - 2);
        // Left Door
        g.setColor(cWoodMid);
        g.fillRect(5, 5, 25, h - 6);
        g.setColor(cWoodLight);
        g.drawRect(8, 10, 19, 22);
        g.drawRect(8, 38, 19, 22);
        // Right Door
        g.setColor(cWoodMid);
        g.fillRect(34, 5, 25, h - 6);
        g.setColor(cWoodLight);
        g.drawRect(37, 10, 19, 22);
        g.drawRect(37, 38, 19, 22);
        // Brass Knobs
        g.setColor(new Color(225, 185, 75));
        g.fillOval(26, 36, 3, 3);
        g.fillOval(35, 36, 3, 3);
        g.dispose();
        return img;
    }

    private static BufferedImage createDoorSingle() {
        int w = 40, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cWoodDark = new Color(55, 32, 18);
        Color cWoodMid = new Color(110, 68, 38);
        Color cWoodLight = new Color(160, 102, 60);
        g.setColor(cWoodDark);
        g.fillRect(2, 2, w - 4, h - 2);
        g.setColor(cWoodMid);
        g.fillRect(5, 5, w - 10, h - 6);
        g.setColor(cWoodLight);
        g.drawRect(8, 10, w - 16, 22);
        g.drawRect(8, 38, w - 16, 22);
        g.setColor(new Color(225, 185, 75));
        g.fillOval(w - 11, 36, 4, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createDoorStoneArch() {
        int w = 80, h = 88;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cStoneDark = new Color(90, 85, 80);
        Color cStoneMid = new Color(145, 140, 135);
        Color cStoneLight = new Color(195, 190, 185);
        // Keystone Arch
        g.setColor(cStoneDark);
        g.fillArc(6, 4, w - 12, 60, 0, 180);
        g.fillRect(6, 34, 16, h - 34);
        g.fillRect(w - 22, 34, 16, h - 34);
        g.setColor(cStoneMid);
        g.fillRect(8, 36, 12, h - 38);
        g.fillRect(w - 20, 36, 12, h - 38);
        // Red carpet runner through portal
        g.setColor(new Color(145, 25, 45));
        g.fillRect(22, 36, w - 44, h - 36);
        g.setColor(new Color(215, 175, 65));
        g.drawLine(24, 36, 24, h - 1);
        g.drawLine(w - 25, 36, w - 25, h - 1);
        g.dispose();
        return img;
    }

    private static BufferedImage createCameraWall() {
        int w = 32, h = 32;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(75, 80, 88));
        g.fillRect(4, 8, 6, 16); // Wall mount
        g.setColor(new Color(135, 145, 158));
        g.fillPolygon(new int[]{10, 26, 26, 10}, new int[]{10, 6, 24, 20}, 4);
        g.setColor(new Color(40, 45, 52));
        g.fillOval(24, 8, 5, 14); // Lens cone
        g.setColor(new Color(255, 45, 45));
        g.fillOval(16, 10, 3, 3); // Red recording LED
        g.dispose();
        return img;
    }

    private static BufferedImage createCameraDome() {
        int w = 32, h = 28;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(135, 145, 158));
        g.fillRect(4, 2, w - 8, 6); // Ceiling flange
        g.setColor(new Color(35, 40, 48));
        g.fillArc(6, 4, w - 12, 20, 180, 180);
        g.setColor(new Color(255, 45, 45));
        g.fillOval(w/2 - 1, 14, 2, 2);
        g.dispose();
        return img;
    }

    private static BufferedImage createCrtTerminal() {
        int w = 40, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 5, w - 8, 5);
        g.setColor(new Color(165, 170, 175));
        g.fillRoundRect(4, 4, w - 8, 28, 6, 6);
        // Glowing Green/Blue Phosphor Screen
        g.setColor(new Color(20, 65, 85));
        g.fillRoundRect(8, 8, w - 16, 20, 4, 4);
        g.setColor(new Color(60, 220, 180));
        g.drawLine(10, 14, 24, 14);
        g.drawLine(10, 18, 20, 18);
        g.drawLine(10, 22, 28, 22);
        // Base / Stand
        g.setColor(new Color(125, 130, 135));
        g.fillRect(w/2 - 4, 32, 8, 6);
        g.fillRect(w/2 - 10, 38, 20, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createSecurityConsole() {
        int w = 44, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 5, w - 8, 5);
        // Slanted Desk
        g.setColor(new Color(65, 70, 78));
        g.fillRect(4, 12, w - 8, h - 16);
        g.setColor(new Color(110, 118, 128));
        g.fillRect(6, 14, w - 12, 16);
        // Small Monitor & Buttons
        g.setColor(new Color(25, 45, 65));
        g.fillRect(8, 16, 14, 12);
        g.setColor(new Color(225, 45, 45));
        g.fillRect(26, 18, 3, 3);
        g.setColor(new Color(45, 225, 45));
        g.fillRect(32, 18, 3, 3);
        g.setColor(new Color(225, 205, 45));
        g.fillRect(26, 23, 3, 3);
        g.fillRect(32, 23, 3, 3);
        g.dispose();
        return img;
    }

    private static BufferedImage createSecurityPanel() {
        int w = 28, h = 42;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(45, 48, 54));
        g.fillRect(2, 2, w - 4, h - 4);
        g.setColor(new Color(88, 95, 105));
        g.fillRect(4, 4, w - 8, h - 8);
        g.setColor(new Color(40, 215, 120));
        g.fillRect(6, 8, w - 12, 5); // Status light
        g.setColor(new Color(225, 185, 45));
        g.fillRect(6, 16, 4, 4);
        g.fillRect(12, 16, 4, 4);
        g.fillRect(18, 16, 4, 4);
        g.fillRect(6, 22, 4, 4);
        g.fillRect(12, 22, 4, 4);
        g.fillRect(18, 22, 4, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createVaultSafe() {
        int w = 52, h = 64;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Heavy Reinforced Steel Safe
        g.setColor(new Color(45, 48, 56));
        g.fillRect(4, 4, w - 8, h - 10);
        g.setColor(new Color(85, 92, 102));
        g.fillRect(7, 7, w - 14, h - 16);
        // Heavy Vault Dial & Wheel
        g.setColor(new Color(175, 185, 195));
        g.fillOval(w/2 - 10, h/2 - 10, 20, 20);
        g.setColor(new Color(45, 48, 56));
        g.fillOval(w/2 - 6, h/2 - 6, 12, 12);
        g.setColor(new Color(225, 185, 75));
        g.fillOval(w/2 - 3, h/2 - 3, 6, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createSwitchLever() {
        int w = 32, h = 42;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(65, 70, 78));
        g.fillRect(6, 18, 20, 20);
        g.setColor(new Color(110, 118, 128));
        g.fillRect(8, 20, 16, 16);
        // Lever Arm
        g.setColor(new Color(185, 192, 200));
        g.setStroke(new BasicStroke(3));
        g.drawLine(16, 28, 22, 10);
        g.setColor(new Color(225, 45, 45));
        g.fillOval(20, 8, 6, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createSwitchAlarmPull() {
        int w = 24, h = 38;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(165, 25, 35));
        g.fillRect(3, 4, w - 6, h - 8);
        g.setColor(new Color(225, 45, 55));
        g.fillRect(5, 6, w - 10, h - 12);
        // White pull lever
        g.setColor(Color.WHITE);
        g.fillRect(7, 16, w - 14, 8);
        g.dispose();
        return img;
    }

    private static BufferedImage createChandelier() {
        int w = 48, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cBrass = new Color(225, 185, 75);
        Color cGold = new Color(255, 215, 95);
        // Chain
        g.setColor(cBrass);
        g.drawLine(w/2, 2, w/2, 14);
        // Arms
        g.fillOval(w/2 - 6, 14, 12, 6);
        g.drawArc(6, 16, 36, 18, 180, 180);
        // Candles & Flame
        int[] candleX = {10, 20, w/2, 28, 38};
        for (int cx : candleX) {
            g.setColor(new Color(245, 240, 225));
            g.fillRect(cx - 1, 18, 3, 8);
            g.setColor(new Color(255, 185, 45));
            g.fillOval(cx - 2, 12, 5, 6);
            g.setColor(cGold);
            g.fillOval(cx - 1, 14, 3, 4);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createWallSconce() {
        int w = 24, h = 40;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cBrass = new Color(225, 185, 75);
        g.setColor(cBrass);
        g.fillRect(8, 16, 8, 14); // Wall mount
        g.fillArc(6, 12, 12, 18, 180, 180);
        // Glass shade / flame
        g.setColor(new Color(255, 225, 145));
        g.fillPolygon(new int[]{6, 18, 15, 9}, new int[]{14, 14, 4, 4}, 4);
        g.setColor(new Color(255, 255, 220));
        g.fillOval(9, 6, 6, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createFloorLamp() {
        int w = 28, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 5, w - 8, 5);
        Color cBrass = new Color(225, 185, 75);
        // Base & Pole
        g.setColor(cBrass);
        g.fillOval(6, h - 7, w - 12, 5);
        g.fillRect(w/2 - 1, 16, 3, h - 22);
        // Shade
        g.setColor(new Color(245, 225, 175));
        g.fillPolygon(new int[]{4, w - 4, w - 7, 7}, new int[]{16, 16, 6, 6}, 4);
        g.setColor(new Color(215, 195, 145));
        g.drawPolygon(new int[]{4, w - 4, w - 7, 7}, new int[]{16, 16, 6, 6}, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createSideTableLamp() {
        int w = 36, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 5, w - 6, 5);
        Color cWood = new Color(75, 45, 28);
        Color cWoodMid = new Color(115, 72, 45);
        // Table
        g.setColor(cWood);
        g.fillRect(w/2 - 2, 28, 4, h - 32);
        g.fillRect(w/2 - 6, h - 6, 12, 3);
        g.fillOval(4, 24, w - 8, 8);
        g.setColor(cWoodMid);
        g.fillOval(6, 25, w - 12, 6);
        // Lamp
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w/2 - 1, 14, 3, 11);
        g.setColor(new Color(245, 225, 175));
        g.fillPolygon(new int[]{w/2 - 7, w/2 + 8, w/2 + 5, w/2 - 4}, new int[]{14, 14, 6, 6}, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createGrandfatherClock() {
        int w = 36, h = 76;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        Color cWood = new Color(55, 30, 18);
        Color cWoodMid = new Color(95, 55, 32);
        Color cWoodLight = new Color(145, 88, 52);
        // Base
        g.setColor(cWood);
        g.fillRect(4, h - 14, w - 8, 10);
        // Body Trunk
        g.fillRect(6, 28, w - 12, h - 42);
        g.setColor(cWoodMid);
        g.fillRect(8, 30, w - 16, h - 46);
        // Pendulum glass window
        g.setColor(new Color(120, 160, 190, 80));
        g.fillRect(10, 32, w - 20, 24);
        // Brass Pendulum
        g.setColor(new Color(225, 185, 75));
        g.drawLine(w/2, 32, w/2, 46);
        g.fillOval(w/2 - 3, 46, 6, 6);
        // Clock Hood (Top)
        g.setColor(cWood);
        g.fillArc(4, 4, w - 8, 28, 0, 180);
        g.fillRect(4, 14, w - 8, 14);
        g.setColor(cWoodLight);
        g.fillRect(6, 16, w - 12, 12);
        // Clock Face
        g.setColor(new Color(245, 240, 230));
        g.fillOval(8, 10, 20, 20);
        g.setColor(new Color(40, 40, 40));
        g.drawOval(8, 10, 20, 20);
        g.drawLine(18, 20, 18, 14); // hands
        g.drawLine(18, 20, 23, 20);
        g.dispose();
        return img;
    }

    private static BufferedImage createNightstandVase() {
        int w = 36, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 5, w - 6, 5);
        Color cWood = new Color(68, 38, 24);
        Color cWoodMid = new Color(110, 65, 38);
        // Nightstand / Chest
        g.setColor(cWood);
        g.fillRect(5, 20, w - 10, h - 22);
        g.setColor(cWoodMid);
        g.fillRect(7, 22, w - 14, h - 26);
        g.setColor(new Color(225, 185, 75));
        g.fillRect(w/2 - 2, 28, 4, 3);
        // Porcelain Vase with Rose
        g.setColor(new Color(235, 230, 225));
        g.fillOval(w/2 - 5, 10, 10, 10);
        g.fillRect(w/2 - 2, 7, 4, 4);
        g.setColor(new Color(215, 35, 45));
        g.fillOval(w/2 - 3, 3, 6, 5);
        g.dispose();
        return img;
    }

    private static BufferedImage createCandelabra() {
        int w = 32, h = 54;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color cBrass = new Color(225, 185, 75);
        // Base
        g.setColor(cBrass);
        g.fillOval(8, h - 7, 16, 5);
        g.fillRect(15, 22, 3, h - 28);
        // Branches
        g.drawArc(4, 18, 24, 12, 180, 180);
        // 3 Candles
        int[] cx = {5, 16, 26};
        for (int x : cx) {
            g.setColor(new Color(245, 240, 230));
            g.fillRect(x - 1, 14, 3, 8);
            g.setColor(new Color(255, 185, 45));
            g.fillOval(x - 2, 8, 5, 6);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createVendingMachine() {
        int w = 44, h = 68;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Metal Casing
        g.setColor(new Color(65, 70, 80));
        g.fillRect(4, 4, w - 8, h - 8);
        g.setColor(new Color(110, 118, 130));
        g.fillRect(6, 6, w - 12, h - 12);
        // Display Glass
        g.setColor(new Color(25, 35, 50));
        g.fillRect(8, 8, w - 16, 34);
        // Snacks / Soda items
        Color[] items = {Color.RED, Color.YELLOW, Color.CYAN, Color.GREEN, Color.ORANGE};
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                g.setColor(items[(r * 4 + c) % items.length]);
                g.fillRect(10 + c * 6, 12 + r * 10, 4, 6);
            }
        }
        // Dispenser Tray
        g.setColor(new Color(35, 38, 45));
        g.fillRect(10, 48, w - 20, 10);
        g.dispose();
        return img;
    }

    private static BufferedImage createWaterCooler() {
        int w = 32, h = 64;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        // Base
        g.setColor(new Color(210, 215, 220));
        g.fillRect(6, 26, w - 12, h - 28);
        g.setColor(new Color(175, 180, 185));
        g.fillRect(8, 28, w - 16, h - 32);
        // Taps (Hot / Cold)
        g.setColor(Color.RED);
        g.fillRect(11, 34, 3, 4);
        g.setColor(Color.BLUE);
        g.fillRect(18, 34, 3, 4);
        // Blue Inverted Water Jug
        g.setColor(new Color(65, 155, 235, 185));
        g.fillRoundRect(8, 6, 16, 20, 6, 6);
        g.setColor(new Color(185, 225, 255, 210));
        g.drawLine(10, 8, 10, 22);
        g.dispose();
        return img;
    }

    private static BufferedImage createTrashCan() {
        int w = 24, h = 36;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(2, h - 5, w - 4, 5);
        g.setColor(new Color(75, 80, 88));
        g.fillPolygon(new int[]{3, w - 3, w - 5, 5}, new int[]{6, 6, h - 4, h - 4}, 4);
        g.setColor(new Color(125, 132, 142));
        g.fillPolygon(new int[]{5, w - 5, w - 7, 7}, new int[]{8, 8, h - 6, h - 6}, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createCoverPanelTall() {
        int w = 72, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        // Aluminum/Steel frame
        g.setColor(new Color(85, 90, 98));
        g.fillRect(4, 6, w - 8, h - 10);
        g.setColor(new Color(225, 220, 210));
        g.fillRect(8, 10, w - 16, h - 18); // Fabric panel
        g.setColor(new Color(55, 60, 68));
        g.fillRect(6, h - 8, 6, 6); // Feet
        g.fillRect(w - 12, h - 8, 6, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage createCoverBarricadeLow() {
        int w = 80, h = 40;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        g.setColor(new Color(85, 90, 98));
        g.fillRect(4, 10, w - 8, h - 14);
        g.setColor(new Color(195, 190, 180));
        g.fillRect(8, 14, w - 16, h - 22);
        g.setColor(new Color(55, 60, 68));
        g.fillRect(6, h - 6, 6, 4);
        g.fillRect(w - 12, h - 6, 6, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createCoverFoldingScreen() {
        int w = 72, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cWood = new Color(68, 38, 24);
        Color cSilk = new Color(155, 38, 48);
        int pw = (w - 12) / 3;
        for (int i = 0; i < 3; i++) {
            int px = 6 + i * pw;
            g.setColor(cWood);
            g.fillRect(px, 6, pw - 2, h - 10);
            g.setColor(cSilk);
            g.fillRect(px + 2, 10, pw - 6, h - 18);
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createFireExtinguisher() {
        int w = 20, h = 40;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(215, 35, 35));
        g.fillRoundRect(4, 10, 12, 26, 6, 6);
        g.setColor(new Color(45, 48, 54));
        g.fillRect(7, 4, 6, 6); // Handle
        g.drawLine(13, 8, 16, 18); // Hose
        g.setColor(Color.WHITE);
        g.fillRect(6, 18, 8, 8); // Label
        g.dispose();
        return img;
    }

    private static BufferedImage createWetFloorSign() {
        int w = 24, h = 36;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(245, 215, 35));
        g.fillPolygon(new int[]{3, w - 3, w - 6, 6}, new int[]{h - 4, h - 4, 4, 4}, 4);
        g.setColor(new Color(195, 165, 20));
        g.drawPolygon(new int[]{3, w - 3, w - 6, 6}, new int[]{h - 4, h - 4, 4, 4}, 4);
        // Black Caution Triangle
        g.setColor(Color.BLACK);
        g.drawPolygon(new int[]{w/2, w/2 + 5, w/2 - 5}, new int[]{10, 20, 20}, 3);
        g.fillRect(w/2, 13, 1, 4);
        g.fillRect(w/2, 18, 1, 1);
        g.dispose();
        return img;
    }

    private static BufferedImage createInfoPlacard() {
        int w = 24, h = 44;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 65));
        g.fillOval(3, h - 5, w - 6, 5);
        Color cBrass = new Color(225, 185, 75);
        g.setColor(cBrass);
        g.fillRect(w/2 - 1, 16, 3, h - 20);
        g.fillRect(w/2 - 5, h - 6, 10, 3);
        // Angled Placard Frame
        g.setColor(cBrass);
        g.fillRect(2, 4, w - 4, 14);
        g.setColor(new Color(245, 240, 230));
        g.fillRect(4, 6, w - 8, 10);
        g.setColor(new Color(60, 60, 60));
        g.drawLine(6, 9, w - 7, 9);
        g.drawLine(6, 12, w - 9, 12);
        g.dispose();
        return img;
    }

    private static BufferedImage createLuggageCart() {
        int w = 52, h = 48;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 65));
        g.fillOval(4, h - 6, w - 8, 6);
        Color cBrass = new Color(225, 185, 75);
        // Wheels
        g.setColor(new Color(45, 48, 54));
        g.fillOval(8, h - 10, 8, 8);
        g.fillOval(w - 16, h - 10, 8, 8);
        // Base deck
        g.setColor(new Color(145, 25, 45)); // Red carpet deck
        g.fillRect(6, 32, w - 12, 6);
        g.setColor(cBrass);
        g.drawRect(6, 32, w - 12, 6);
        // Upright Brass Arches
        g.drawArc(12, 6, w - 24, 32, 0, 180);
        g.drawLine(12, 22, 12, 32);
        g.drawLine(w - 13, 22, w - 13, 32);
        g.dispose();
        return img;
    }

    private static BufferedImage createTreasureChest() {
        int w = 44, h = 36;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(3, h - 6, w - 6, 6);
        Color cLeather = new Color(115, 65, 35);
        Color cLeatherDark = new Color(75, 40, 20);
        Color cBrass = new Color(225, 185, 75);
        // Box
        g.setColor(cLeather);
        g.fillRect(5, 14, w - 10, h - 18);
        // Rounded Lid
        g.fillArc(5, 6, w - 10, 16, 0, 180);
        // Brass Straps
        g.setColor(cBrass);
        g.fillRect(10, 8, 3, h - 12);
        g.fillRect(w - 13, 8, 3, h - 12);
        g.fillRect(w/2 - 3, 16, 6, 6); // Latch
        g.dispose();
        return img;
    }
}
