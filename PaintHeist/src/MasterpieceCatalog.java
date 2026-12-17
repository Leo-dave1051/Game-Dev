import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class MasterpieceCatalog {
    // DSA CONCEPT: HASHMAP
    // Maps provide key-based caching for masterpieces, palettes, and artist names.
    // === Painting Constants and Caches ===
    public static final int CANVAS_WIDTH = 224;
    public static final int CANVAS_HEIGHT = 136;

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Map<String, Color[]> PALETTES = new HashMap<>();
    private static final Map<String, String> ARTISTS = new HashMap<>();

    // === Catalog Access ===
    private MasterpieceCatalog() { }

    public static synchronized BufferedImage getMasterpiece(String name) {
        return CACHE.computeIfAbsent(name, MasterpieceCatalog::renderMasterpiece);
    }

    public static Color[] getPalette(String name) {
        getMasterpiece(name); // Ensure populated
        return PALETTES.getOrDefault(name, new Color[]{
            new Color(35, 55, 75), new Color(85, 120, 150), new Color(180, 140, 90),
            new Color(240, 210, 140), new Color(40, 80, 50), new Color(160, 60, 50),
            new Color(245, 238, 220), new Color(20, 20, 25)
        });
    }

    public static String getArtist(String name) {
        getMasterpiece(name);
        return ARTISTS.getOrDefault(name, "Master of the Heist");
    }

    public static int getReplicationTimeSeconds(String name, String levelDifficulty) {
        // Strict requirement: Minimum 5 minutes (300 seconds) for easy paintings
        int base = 300;
        String diff = levelDifficulty != null ? levelDifficulty.toUpperCase() : "";
        if (diff.contains("VERY HARD") || diff.contains("EXPERT")) {
            base = 480; // 8 minutes for Expert / National Art Museum
        } else if (diff.contains("HARD")) {
            base = 420; // 7 minutes for Hard
        } else if (diff.contains("MEDIUM")) {
            base = 360; // 6 minutes for Medium
        } else {
            base = 300; // 5 minutes for Easy
        }
        return base;
    }

    public static String getDifficultyLabel(String name, String levelDifficulty) {
        String diff = levelDifficulty != null ? levelDifficulty.toUpperCase() : "EASY";
        if (diff.contains("VERY HARD")) return "VERY HARD";
        if (diff.contains("HARD")) return "HARD";
        if (diff.contains("MEDIUM")) return "MEDIUM";
        return "EASY";
    }

    // === Procedural Painting Rendering ===
    private static BufferedImage renderMasterpiece(String name) {
        BufferedImage img = new BufferedImage(CANVAS_WIDTH, CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        switch (name) {
            case "Mona Lisa" -> {
                ARTISTS.put(name, "Leonardo da Vinci, 1503");
                Color[] pal = {
                    new Color(45, 40, 30),   // 0: Dark Umber Gown
                    new Color(75, 70, 50),   // 1: Olive Drapery
                    new Color(110, 100, 70), // 2: Tuscan Landscape Mid
                    new Color(60, 85, 95),   // 3: Hazy Aqua River & Distant Peaks
                    new Color(195, 160, 125),// 4: Soft Skin Tone
                    new Color(25, 22, 18),   // 5: Veil & Hair Charcoal
                    new Color(145, 125, 80), // 6: Warm Ochre Horizon
                    new Color(225, 195, 155) // 7: Highlight Flesh Tone
                };
                PALETTES.put(name, pal);

                // Background: Hazy Tuscan mountain vista and winding river
                g.setPaint(new GradientPaint(0, 0, pal[3], 0, 65, pal[6]));
                g.fillRect(0, 0, CANVAS_WIDTH, 65);
                g.setColor(pal[2]);
                g.fillOval(-20, 48, 120, 45);
                g.fillOval(125, 52, 120, 45);
                // Winding bridge & river
                g.setColor(pal[3]);
                g.fillRect(160, 58, 40, 6);
                g.fillOval(35, 54, 30, 8);

                // Foreground terrace balustrade
                g.setColor(pal[1]);
                g.fillRect(0, 68, CANVAS_WIDTH, 68);

                // Mona Lisa Figure - Body & Shoulders
                int cx = CANVAS_WIDTH / 2;
                g.setColor(pal[0]);
                g.fillOval(cx - 52, 54, 104, 85);
                g.fillRect(cx - 48, 78, 96, 58);

                // Folded hands in lower foreground
                g.setColor(pal[4]);
                g.fillOval(cx - 32, 108, 64, 24);
                g.setColor(pal[7]);
                g.fillOval(cx - 24, 112, 48, 16);

                // Dark hair & translucent veil draping over shoulders
                g.setColor(pal[5]);
                g.fillOval(cx - 28, 16, 56, 75);
                g.fillRect(cx - 26, 42, 52, 50);

                // Face & Enigmatic expression
                g.setColor(pal[4]);
                g.fillOval(cx - 18, 22, 36, 44);
                g.setColor(pal[7]);
                g.fillOval(cx - 14, 26, 28, 34);

                // Eyes & subtle smile
                g.setColor(pal[5]);
                g.fillRect(cx - 10, 36, 5, 2);
                g.fillRect(cx + 5, 36, 5, 2);
                g.fillRect(cx - 6, 48, 12, 2);
                // Gown neckline trim
                g.setColor(pal[6]);
                g.drawArc(cx - 18, 60, 36, 16, 180, 180);
            }
            case "The Starry Night" -> {
                ARTISTS.put(name, "Vincent van Gogh, 1889");
                Color[] pal = {
                    new Color(18, 28, 62),   // 0: Deep Cobalt Night
                    new Color(36, 68, 124),  // 1: Swirling Ultramarine
                    new Color(255, 222, 92), // 2: Luminous Crescent Moon & Stars
                    new Color(245, 245, 205),// 3: Brilliant Starburst Core
                    new Color(22, 42, 30),   // 4: Cypress Dark Olive Silhouette
                    new Color(58, 96, 72),   // 5: Rolling Alpilles Hills
                    new Color(75, 90, 120),  // 6: Village Roofs & Church Spire
                    new Color(220, 180, 50)  // 7: Swirling Sky Light
                };
                PALETTES.put(name, pal);

                // Swirling night sky backdrop
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, 85, pal[1]));
                g.fillRect(0, 0, CANVAS_WIDTH, 85);

                // Sky swirl curves
                g.setColor(pal[7]);
                g.fillArc(50, 18, 130, 48, 20, 140);
                g.fillArc(80, 24, 110, 38, 200, 140);
                g.setColor(pal[1]);
                g.fillArc(56, 24, 118, 36, 20, 140);

                // Golden Crescent Moon in upper right
                g.setColor(pal[2]);
                g.fillOval(175, 12, 32, 32);
                g.setColor(pal[0]);
                g.fillOval(170, 10, 28, 28);
                // Glowing aura rings around moon
                g.setColor(new Color(255, 222, 92, 90));
                g.drawOval(168, 5, 46, 46);

                // Glowing stars
                int[][] stars = {{40, 22, 16}, {95, 14, 12}, {145, 32, 14}, {70, 48, 10}, {130, 55, 10}, {200, 50, 12}};
                for (int[] s : stars) {
                    g.setColor(pal[2]);
                    g.fillOval(s[0] - s[2]/2, s[1] - s[2]/2, s[2], s[2]);
                    g.setColor(pal[3]);
                    g.fillOval(s[0] - s[2]/4, s[1] - s[2]/4, s[2]/2, s[2]/2);
                }

                // Rolling Alpilles hills
                g.setColor(pal[5]);
                g.fillOval(20, 62, 140, 55);
                g.fillOval(110, 58, 140, 55);

                // Saint-Rémy Village base
                g.setColor(pal[6]);
                g.fillRect(45, 88, CANVAS_WIDTH - 45, 48);
                // Church with towering spire
                g.setColor(new Color(28, 34, 48));
                g.fillRect(108, 76, 22, 35);
                int[] spireX = {114, 119, 124};
                int[] spireY = {76, 42, 76};
                g.fillPolygon(spireX, spireY, 3);
                // Warm glowing cottage windows
                g.setColor(pal[2]);
                g.fillRect(68, 102, 5, 5);
                g.fillRect(86, 98, 4, 4);
                g.fillRect(142, 104, 5, 5);
                g.fillRect(168, 100, 4, 4);

                // Towering foreground Cypress tree on the left
                g.setColor(pal[4]);
                int[] cypX = {12, 28, 42, 34, 44, 28, 10};
                int[] cypY = {CANVAS_HEIGHT, 15, CANVAS_HEIGHT, 75, 45, 18, CANVAS_HEIGHT};
                g.fillPolygon(cypX, cypY, 7);
                g.fillOval(14, 25, 24, 75);
            }
            case "Girl with a Pearl Earring" -> {
                ARTISTS.put(name, "Johannes Vermeer, 1665");
                Color[] pal = {
                    new Color(15, 14, 18),   // 0: Deep Obsidian Canvas
                    new Color(28, 78, 138),  // 1: Ultramarine Turban
                    new Color(235, 185, 65), // 2: Golden Ochre Turban Band
                    new Color(245, 205, 168),// 3: Soft Alabaster Skin
                    new Color(255, 255, 255),// 4: Pearl Earring Glimmer & Collar
                    new Color(145, 95, 62),  // 5: Earth Umber Jacket
                    new Color(195, 58, 68),  // 6: Vermilion Rose Lips
                    new Color(40, 32, 25)    // 7: Deep Shadow Accent
                };
                PALETTES.put(name, pal);

                // Deep dark canvas
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

                int cx = CANVAS_WIDTH / 2;

                // Earth Umber Jacket / Shoulders turned away
                g.setColor(pal[5]);
                g.fillOval(cx - 52, 75, 105, 75);
                g.fillRect(cx - 48, 92, 96, 44);

                // White collar peeking out
                g.setColor(pal[4]);
                g.fillRect(cx - 24, 76, 32, 10);

                // Head turned over shoulder
                g.setColor(pal[3]);
                g.fillOval(cx - 22, 34, 44, 50);

                // Ultramarine & Ochre Turban
                g.setColor(pal[1]);
                g.fillOval(cx - 28, 14, 56, 40);
                g.fillRect(cx + 6, 26, 22, 54); // Turban tail hanging down
                g.setColor(pal[2]);
                g.fillRect(cx - 24, 32, 48, 12); // Golden band

                // Eyes & Features looking at viewer
                g.setColor(pal[7]);
                g.fillOval(cx - 10, 46, 6, 4);
                g.fillOval(cx + 6, 46, 6, 4);
                g.setColor(pal[6]);
                g.fillOval(cx - 4, 64, 8, 5); // Lips

                // The Legendary Glowing Pearl Earring
                g.setColor(new Color(190, 195, 210));
                g.fillOval(cx + 12, 60, 10, 12);
                g.setColor(pal[4]);
                g.fillOval(cx + 14, 61, 4, 4); // Bright reflection dot
            }
            case "The Great Wave off Kanagawa" -> {
                ARTISTS.put(name, "Katsushika Hokusai, c. 1831");
                Color[] pal = {
                    new Color(242, 235, 215),// 0: Parchment Sky
                    new Color(18, 48, 95),   // 1: Deep Prussian Blue
                    new Color(55, 115, 175), // 2: Indigo Wave Crest
                    new Color(255, 255, 255),// 3: Frothing White Sea Foam
                    new Color(175, 195, 215),// 4: Spray Droplets
                    new Color(40, 52, 68),   // 5: Mt. Fuji Slate Base
                    new Color(180, 130, 80), // 6: Wooden Oar Boats
                    new Color(90, 145, 195)  // 7: Shallow Trough Azure
                };
                PALETTES.put(name, pal);

                // Sky
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

                // Mt Fuji in center distance
                int fx = CANVAS_WIDTH / 2 - 12;
                g.setColor(pal[5]);
                int[] fujiX = {fx - 24, fx, fx + 24};
                int[] fujiY = {96, 62, 96};
                g.fillPolygon(fujiX, fujiY, 3);
                g.setColor(pal[3]); // Snow cap
                int[] snowX = {fx - 8, fx, fx + 8};
                int[] snowY = {74, 62, 74};
                g.fillPolygon(snowX, snowY, 3);

                // Wooden boats battling swells
                g.setColor(pal[6]);
                g.fillRoundRect(85, 96, 50, 8, 4, 4);
                g.fillRoundRect(140, 108, 45, 7, 4, 4);

                // Lower Rolling Wave base
                g.setColor(pal[7]);
                g.fillOval(-15, 85, 160, 80);
                g.setColor(pal[1]);
                g.fillOval(50, 92, 180, 85);
                g.fillRect(0, 112, CANVAS_WIDTH, 24);

                // The Colossal Cresting Great Wave on Left
                g.setColor(pal[1]);
                int[] waveX = {0, 0, 75, 135, 120, 85, 0};
                int[] waveY = {CANVAS_HEIGHT, 35, 18, 42, 75, 95, CANVAS_HEIGHT};
                g.fillPolygon(waveX, waveY, 7);

                g.setColor(pal[2]);
                g.fillOval(10, 24, 90, 55);

                // Frothing Wave Claws (Hokusai's signature white foam tentacles)
                g.setColor(pal[3]);
                g.fillOval(120, 36, 18, 14);
                g.fillOval(105, 26, 16, 16);
                g.fillOval(85, 16, 20, 18);
                g.fillOval(62, 14, 22, 16);
                g.fillOval(38, 20, 18, 16);
                // Spray droplets
                g.setColor(pal[4]);
                for (int i = 0; i < 18; i++) {
                    int sx = 65 + (i * 7) % 65;
                    int sy = 22 + (i * 5) % 45;
                    g.fillRect(sx, sy, 3, 3);
                }
            }
            case "The Scream" -> {
                ARTISTS.put(name, "Edvard Munch, 1893");
                Color[] pal = {
                    new Color(235, 75, 35),  // 0: Fiery Blood-Orange Sky
                    new Color(245, 165, 35), // 1: Blazing Yellow Clouds
                    new Color(25, 45, 85),   // 2: Deep Dark Fjord Waters
                    new Color(135, 65, 42),  // 3: Wooden Bridge Handrail
                    new Color(215, 205, 165),// 4: Ghostly Agonized Face
                    new Color(18, 22, 36),   // 5: Flowing Dark Garment
                    new Color(185, 125, 85), // 6: Bridge Planks
                    new Color(95, 125, 145)  // 7: Distant Hills & Horizon
                };
                PALETTES.put(name, pal);

                // Fiery undulating sunset sky
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, 48, pal[1]));
                g.fillRect(0, 0, CANVAS_WIDTH, 48);
                g.setColor(pal[0]);
                g.fillArc(20, 12, 180, 30, 0, 180);
                g.fillArc(60, 22, 140, 24, 0, 180);

                // Dark Fjord & distant shoreline
                g.setColor(pal[7]);
                g.fillOval(85, 42, 145, 42);
                g.setColor(pal[2]);
                g.fillOval(70, 52, 160, 58);
                g.fillRect(80, 75, CANVAS_WIDTH - 80, 61);

                // Diagonal bridge railing receding into background
                g.setColor(pal[6]);
                int[] bridgeX = {0, 140, 140, 0};
                int[] bridgeY = {58, 115, CANVAS_HEIGHT, CANVAS_HEIGHT};
                g.fillPolygon(bridgeX, bridgeY, 4);

                g.setColor(pal[3]);
                g.drawLine(0, 72, 140, 118);
                g.drawLine(0, 84, 140, 128);

                // Distant stalking figures on the bridge
                g.setColor(pal[5]);
                g.fillRect(28, 62, 7, 18);
                g.fillRect(42, 66, 6, 17);

                // The Central Agonized Figure
                int fx = 112;
                int fy = 65;
                // Flowing dark garment
                g.setColor(pal[5]);
                g.fillOval(fx - 20, fy + 26, 40, 54);
                g.fillRect(fx - 16, fy + 48, 32, 25);

                // Skull-like face with hands on ears
                g.setColor(pal[4]);
                g.fillOval(fx - 14, fy, 28, 38);
                // Hands grasping head
                g.fillOval(fx - 18, fy + 12, 10, 18);
                g.fillOval(fx + 8, fy + 12, 10, 18);

                // Open screaming mouth and hollow eyes
                g.setColor(pal[5]);
                g.fillOval(fx - 9, fy + 8, 6, 8);  // Left eye
                g.fillOval(fx + 3, fy + 8, 6, 8);  // Right eye
                g.fillOval(fx - 5, fy + 22, 10, 14); // O-shaped mouth
            }
            case "Marble Garden" -> {
                ARTISTS.put(name, "Claude Monet, 1899");
                Color[] pal = {
                    new Color(28, 72, 68),   // 0: Deep Pond Teal
                    new Color(52, 118, 98),  // 1: Water Reflection
                    new Color(95, 165, 92),  // 2: Willow Foliage
                    new Color(145, 200, 115),// 3: Sunlit Leaves
                    new Color(225, 220, 210),// 4: Marble Bridge
                    new Color(235, 130, 155),// 5: Water Lilies Pink
                    new Color(245, 230, 180),// 6: Lily Cream
                    new Color(32, 48, 38)    // 7: Shadow Green
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[1], 0, CANVAS_HEIGHT, pal[0]));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Weeping willow canopy
                g.setColor(pal[7]);
                g.fillOval(-15, -15, 110, 65);
                g.fillOval(135, -10, 105, 60);
                g.setColor(pal[2]);
                g.fillOval(10, -10, 80, 48);
                g.fillOval(145, -5, 85, 45);
                // Arched marble footbridge
                g.setColor(pal[4]);
                g.fillArc(28, 46, 168, 70, 0, 180);
                g.setColor(pal[0]);
                g.fillArc(42, 62, 140, 56, 0, 180);
                // Water lilies
                g.setColor(pal[3]);
                g.fillOval(35, 104, 24, 10);
                g.fillOval(150, 108, 28, 11);
                g.fillOval(92, 114, 22, 9);
                g.setColor(pal[5]);
                g.fillOval(42, 102, 10, 7);
                g.fillOval(158, 106, 11, 7);
                g.setColor(pal[6]);
                g.fillOval(98, 112, 9, 6);
            }
            case "Portrait in Blue" -> {
                ARTISTS.put(name, "Pablo Picasso, 1902");
                Color[] pal = {
                    new Color(18, 32, 62),   // 0: Deep Midnight Blue
                    new Color(36, 62, 108),  // 1: Cobalt Background
                    new Color(68, 108, 162), // 2: Cerulean Highlight
                    new Color(135, 175, 215),// 3: Pale Blue Skin
                    new Color(185, 215, 240),// 4: Frost Highlight
                    new Color(14, 22, 42),   // 5: Dark Coat & Hair
                    new Color(92, 130, 175), // 6: Midtone Cheek
                    new Color(225, 238, 250) // 7: Collar White-Blue
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[1], CANVAS_WIDTH, CANVAS_HEIGHT, pal[0]));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                g.setColor(pal[2]);
                g.fillRect(16, 14, 52, 84);
                int cx = CANVAS_WIDTH / 2;
                g.setColor(pal[5]);
                g.fillOval(cx - 42, 64, 84, 78);
                g.fillOval(cx - 26, 18, 52, 54);
                g.setColor(pal[7]);
                g.fillPolygon(new int[]{cx - 12, cx + 12, cx}, new int[]{68, 68, 88}, 3);
                g.setColor(pal[3]);
                g.fillOval(cx - 19, 26, 38, 44);
                g.setColor(pal[4]);
                g.fillOval(cx - 14, 30, 16, 20);
                g.setColor(pal[5]);
                g.fillRect(cx - 11, 41, 6, 3);
                g.fillRect(cx + 5, 41, 6, 3);
                g.fillRect(cx - 5, 57, 10, 2);
            }
            case "The Royal Seal" -> {
                ARTISTS.put(name, "Master of the Crown, 1680");
                Color[] pal = {
                    new Color(62, 14, 22),   // 0: Royal Crimson Backdrop
                    new Color(125, 22, 36),  // 1: Velvet Cushion Red
                    new Color(185, 42, 55),  // 2: Velvet Highlight
                    new Color(215, 165, 45), // 3: Royal Gold
                    new Color(255, 225, 105),// 4: Gold Highlight
                    new Color(45, 28, 16),   // 5: Pedestal Wood
                    new Color(35, 115, 215), // 6: Sapphire Gem
                    new Color(245, 240, 225) // 7: Pearl Trim
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, CANVAS_HEIGHT, new Color(32, 8, 12)));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Pedestal & Crimson Velvet Cushion
                g.setColor(pal[5]);
                g.fillRect(46, 102, 132, 34);
                g.setColor(pal[1]);
                g.fillRoundRect(54, 78, 116, 28, 14, 14);
                g.setColor(pal[2]);
                g.fillRoundRect(62, 81, 100, 10, 8, 8);
                // Gold Crown
                g.setColor(pal[3]);
                g.fillRect(72, 60, 80, 22);
                g.fillArc(72, 32, 80, 52, 0, 180);
                g.setColor(pal[1]);
                g.fillArc(80, 38, 64, 40, 0, 180);
                g.setColor(pal[4]);
                g.fillRect(108, 22, 8, 16);
                g.fillRect(104, 26, 16, 6);
                g.fillRect(72, 74, 80, 6);
                // Jewels & Pearls
                g.setColor(pal[6]);
                g.fillOval(108, 64, 8, 8);
                g.setColor(pal[7]);
                for (int px = 78; px <= 146; px += 12) {
                    g.fillOval(px, 75, 4, 4);
                }
            }
            case "Gilded Promise" -> {
                ARTISTS.put(name, "Gustav Klimt, 1907");
                Color[] pal = {
                    new Color(45, 32, 18),   // 0: Bronze Shadow
                    new Color(165, 120, 40), // 1: Antique Gold
                    new Color(225, 185, 65), // 2: Leaf Gold
                    new Color(255, 228, 120),// 3: Bright Gold
                    new Color(235, 195, 160),// 4: Porcelain Skin
                    new Color(35, 22, 18),   // 5: Dark Hair
                    new Color(185, 55, 48),  // 6: Crimson Mosaic
                    new Color(45, 95, 125)   // 7: Lapis Mosaic
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[1], CANVAS_WIDTH, CANVAS_HEIGHT, pal[0]));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Gold mosaic tiles
                for (int y = 8; y < CANVAS_HEIGHT - 8; y += 14) {
                    for (int x = 8; x < CANVAS_WIDTH - 8; x += 16) {
                        g.setColor(((x + y) % 3 == 0) ? pal[2] : ((x + y) % 5 == 0) ? pal[6] : pal[7]);
                        g.fillRect(x, y, 8, 8);
                    }
                }
                // Central golden cloak & embracing figure
                g.setColor(pal[2]);
                g.fillRoundRect(74, 34, 76, 98, 28, 28);
                g.setColor(pal[3]);
                g.drawRoundRect(78, 38, 68, 90, 24, 24);
                g.setColor(pal[5]);
                g.fillOval(92, 18, 34, 30);
                g.setColor(pal[4]);
                g.fillOval(98, 24, 22, 24);
            }
            case "Queen at Dusk" -> {
                ARTISTS.put(name, "Élisabeth Vigée Le Brun, 1785");
                Color[] pal = {
                    new Color(38, 22, 48),   // 0: Dusk Plum Sky
                    new Color(115, 55, 85),  // 1: Rose Horizon
                    new Color(225, 135, 95), // 2: Sunset Glow
                    new Color(42, 65, 115),  // 3: Royal Satin Gown
                    new Color(95, 130, 190), // 4: Gown Highlight
                    new Color(235, 200, 170),// 5: Fair Skin
                    new Color(225, 195, 95), // 6: Tiara Gold
                    new Color(25, 20, 28)    // 7: Dark Velvet
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, CANVAS_HEIGHT, pal[2]));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                int cx = CANVAS_WIDTH / 2;
                g.setColor(pal[3]);
                g.fillPolygon(new int[]{cx - 56, cx + 56, cx + 22, cx - 22}, new int[]{136, 136, 62, 62}, 4);
                g.setColor(pal[4]);
                g.fillPolygon(new int[]{cx - 24, cx + 24, cx + 10, cx - 10}, new int[]{136, 136, 66, 66}, 4);
                g.setColor(pal[5]);
                g.fillOval(cx - 14, 28, 28, 34);
                g.setColor(pal[7]);
                g.fillOval(cx - 17, 22, 34, 20);
                g.setColor(pal[6]);
                g.fillPolygon(new int[]{cx - 12, cx - 6, cx, cx + 6, cx + 12}, new int[]{24, 15, 20, 15, 24}, 5);
            }
            case "Hidden Pharaoh" -> {
                ARTISTS.put(name, "XVIII Dynasty Artisan, 1323 BC");
                Color[] pal = {
                    new Color(48, 34, 22),   // 0: Sandstone Tomb Wall
                    new Color(110, 78, 42),  // 1: Carved Limestone
                    new Color(215, 165, 45), // 2: Pharaoh Gold
                    new Color(255, 220, 95), // 3: Gold Highlight
                    new Color(24, 68, 135),  // 4: Lapis Lazuli Stripes
                    new Color(215, 95, 25),  // 5: Torch Flame
                    new Color(255, 230, 125),// 6: Flame Core
                    new Color(22, 18, 16)    // 7: Eye Kohl
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, CANVAS_HEIGHT, new Color(28, 20, 14)));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Tomb pillars & torches
                g.setColor(pal[1]);
                g.fillRect(14, 10, 26, 116);
                g.fillRect(CANVAS_WIDTH - 40, 10, 26, 116);
                g.setColor(pal[5]);
                g.fillOval(46, 72, 16, 22);
                g.fillOval(CANVAS_WIDTH - 62, 72, 16, 22);
                g.setColor(pal[6]);
                g.fillOval(50, 78, 8, 12);
                g.fillOval(CANVAS_WIDTH - 58, 78, 8, 12);
                // Nemes Headdress (Gold + Lapis Stripes)
                int cx = CANVAS_WIDTH / 2;
                g.setColor(pal[2]);
                g.fillPolygon(new int[]{cx - 38, cx + 38, cx + 46, cx - 46}, new int[]{22, 22, 108, 108}, 4);
                g.setColor(pal[4]);
                for (int sy = 30; sy <= 94; sy += 12) {
                    g.fillRect(cx - 42, sy, 84, 5);
                }
                // Golden Mask Face & Cobra
                g.setColor(pal[3]);
                g.fillOval(cx - 22, 30, 44, 54);
                g.fillRect(cx - 4, 14, 8, 16); // Uraeus cobra
                g.setColor(pal[4]);
                g.fillRect(cx - 6, 84, 12, 28); // Pharaoh beard
                // Kohl eyes
                g.setColor(pal[7]);
                g.fillRect(cx - 14, 48, 10, 4);
                g.fillRect(cx + 4, 48, 10, 4);
                g.fillRect(cx - 6, 68, 12, 3);
            }
            case "The Bronze Oracle" -> {
                ARTISTS.put(name, "Delphi Sanctuary, 450 BC");
                Color[] pal = {
                    new Color(38, 32, 28),   // 0: Temple Interior
                    new Color(95, 82, 68),   // 1: Stone Arch
                    new Color(145, 102, 55), // 2: Cast Bronze
                    new Color(205, 155, 85), // 3: Bronze Sheen
                    new Color(65, 135, 125), // 4: Verdigris Patina
                    new Color(235, 225, 205),// 5: Marble Plinth
                    new Color(245, 185, 65), // 6: Brazier Ember
                    new Color(20, 18, 16)    // 7: Deep Shadow
                };
                PALETTES.put(name, pal);
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                g.setColor(pal[1]);
                g.fillRect(22, 8, 22, 120);
                g.fillRect(CANVAS_WIDTH - 44, 8, 22, 120);
                // Bronze Oracle Bust
                int cx = CANVAS_WIDTH / 2;
                g.setColor(pal[5]);
                g.fillRect(cx - 28, 96, 56, 40);
                g.setColor(pal[2]);
                g.fillOval(cx - 22, 22, 44, 56);
                g.fillRoundRect(cx - 32, 72, 64, 26, 10, 10);
                g.setColor(pal[4]);
                g.fillOval(cx - 18, 26, 12, 22);
                g.setColor(pal[3]);
                g.fillOval(cx + 2, 30, 12, 18);
                g.setColor(pal[6]);
                g.fillOval(cx - 10, 44, 5, 5);
                g.fillOval(cx + 5, 44, 5, 5);
            }
            case "Amber Dynasty" -> {
                ARTISTS.put(name, "Tang Court Painter, 720 AD");
                Color[] pal = {
                    new Color(75, 42, 18),   // 0: Lacquer Brown
                    new Color(155, 88, 28),  // 1: Deep Amber
                    new Color(225, 155, 45), // 2: Golden Amber
                    new Color(255, 215, 105),// 3: Translucent Glow
                    new Color(245, 232, 200),// 4: Silk Scroll
                    new Color(185, 45, 38),  // 5: Vermilion Seal
                    new Color(35, 85, 65),   // 6: Jade Accent
                    new Color(28, 22, 18)    // 7: Sumi Ink
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[4], 0, CANVAS_HEIGHT, pal[2]));
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Misty amber mountains
                g.setColor(pal[1]);
                g.fillPolygon(new int[]{0, 68, 138}, new int[]{115, 34, 115}, 3);
                g.fillPolygon(new int[]{96, 170, 224}, new int[]{115, 26, 115}, 3);
                g.setColor(pal[3]);
                g.fillOval(88, 22, 34, 34);
                g.setColor(pal[0]);
                g.fillRect(0, 106, CANVAS_WIDTH, 30);
                // Vermilion dynasty chop seal
                g.setColor(pal[5]);
                g.fillRect(18, 16, 18, 24);
                g.setColor(pal[6]);
                g.fillOval(160, 88, 22, 16);
            }
            case "River of Kings" -> {
                ARTISTS.put(name, "Nile Valley Mural, 1200 BC");
                Color[] pal = {
                    new Color(225, 195, 135),// 0: Papyrus Sand
                    new Color(185, 140, 75), // 1: Ochre Dune
                    new Color(45, 115, 155), // 2: Nile Blue
                    new Color(85, 165, 195), // 3: River Ripple
                    new Color(245, 205, 65), // 4: Solar Disk
                    new Color(65, 125, 65),  // 5: Papyrus Reeds
                    new Color(165, 55, 45),  // 6: Royal Barge
                    new Color(32, 24, 18)    // 7: Outline Ink
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[0], 0, 72, pal[1]));
                g.fillRect(0, 0, CANVAS_WIDTH, 72);
                g.setColor(pal[4]);
                g.fillOval(CANVAS_WIDTH / 2 - 20, 12, 40, 40);
                // Twin pyramids
                g.setColor(pal[1]);
                g.fillPolygon(new int[]{24, 64, 104}, new int[]{78, 26, 78}, 3);
                g.fillPolygon(new int[]{132, 168, 204}, new int[]{78, 34, 78}, 3);
                // Nile river
                g.setColor(pal[2]);
                g.fillRect(0, 76, CANVAS_WIDTH, 60);
                g.setColor(pal[3]);
                for (int y = 88; y < 128; y += 14) g.fillRect(16, y, CANVAS_WIDTH - 32, 4);
                // Royal barge
                g.setColor(pal[6]);
                g.fillArc(74, 72, 76, 30, 180, 180);
                g.setColor(pal[5]);
                g.fillRect(10, 66, 8, 38);
                g.fillRect(204, 66, 8, 38);
            }
            case "New City" -> {
                ARTISTS.put(name, "Piet Mondrian, 1930");
                Color[] pal = {
                    new Color(242, 238, 228),// 0: Off-White Canvas
                    new Color(210, 38, 38),  // 1: Primary Red
                    new Color(28, 78, 168),  // 2: Primary Blue
                    new Color(242, 196, 36), // 3: Primary Yellow
                    new Color(20, 20, 24),   // 4: Grid Black
                    new Color(218, 214, 204),// 5: Soft Light Grey
                    new Color(175, 30, 32),  // 6: Deep Red
                    new Color(24, 58, 130)   // 7: Deep Blue
                };
                PALETTES.put(name, pal);
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                // Mondrian Primary Color Blocks (matching Stage 5 icon)
                g.setColor(pal[1]);
                g.fillRect(0, 0, 92, 72);
                g.fillRect(142, 92, 34, 44);
                g.setColor(pal[2]);
                g.fillRect(142, 0, 82, 60);
                g.fillRect(92, 92, 50, 44);
                g.setColor(pal[3]);
                g.fillRect(92, 60, 50, 32);
                g.fillRect(176, 60, 48, 76);
                g.setColor(pal[5]);
                g.fillRect(0, 72, 92, 64);
                // Bold Black Grid Lines
                g.setColor(pal[4]);
                g.fillRect(89, 0, 6, CANVAS_HEIGHT);
                g.fillRect(139, 0, 6, CANVAS_HEIGHT);
                g.fillRect(173, 60, 6, CANVAS_HEIGHT - 60);
                g.fillRect(0, 57, CANVAS_WIDTH, 6);
                g.fillRect(0, 70, 95, 6);
                g.fillRect(89, 89, CANVAS_WIDTH - 89, 6);
            }
            case "After the Rain" -> {
                ARTISTS.put(name, "Leonid Afremov, 2005");
                Color[] pal = {
                    new Color(24, 34, 56),   // 0: Wet Asphalt Blue
                    new Color(55, 82, 128),  // 1: Evening Sky
                    new Color(245, 165, 45), // 2: Streetlamp Amber
                    new Color(255, 220, 110),// 3: Lamp Reflection
                    new Color(215, 65, 75),  // 4: Crimson Leaves
                    new Color(45, 165, 185), // 5: Rain Cyan
                    new Color(18, 20, 28),   // 6: Silhouette Black
                    new Color(245, 240, 235) // 7: Raindrop White
                };
                PALETTES.put(name, pal);
                g.setPaint(new GradientPaint(0, 0, pal[1], 0, 80, pal[0]));
                g.fillRect(0, 0, CANVAS_WIDTH, 80);
                g.setColor(pal[0]);
                g.fillRect(0, 80, CANVAS_WIDTH, 56);
                // Autumn trees & glowing streetlamps
                g.setColor(pal[4]);
                g.fillOval(10, 12, 64, 58);
                g.fillOval(150, 16, 64, 54);
                g.setColor(pal[2]);
                g.fillOval(58, 22, 18, 18);
                g.fillOval(148, 22, 18, 18);
                g.fillRect(64, 86, 8, 44);
                g.fillRect(152, 86, 8, 44);
                g.setColor(pal[3]);
                g.fillOval(62, 26, 10, 10);
                g.fillOval(150, 26, 10, 10);
                g.setColor(pal[6]);
                g.fillRect(66, 38, 3, 46);
                g.fillRect(154, 38, 3, 46);
                g.fillRect(106, 68, 12, 28);
            }
            case "Glass Horizon" -> {
                ARTISTS.put(name, "Edward Hopper, 1942");
                Color[] pal = {
                    new Color(18, 28, 38),   // 0: Night Street
                    new Color(36, 72, 82),   // 1: Teal Glass
                    new Color(110, 185, 175),// 2: Neon Mint
                    new Color(245, 225, 145),// 3: Diner Warm Light
                    new Color(185, 65, 52),  // 4: Brick Facade
                    new Color(125, 92, 62),  // 5: Mahogany Counter
                    new Color(235, 240, 242),// 6: Bright Rim
                    new Color(14, 16, 22)    // 7: Deep Shadow
                };
                PALETTES.put(name, pal);
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                g.setColor(pal[4]);
                g.fillRect(0, 16, 72, 102);
                // Illuminated glass corner pavilion
                g.setColor(pal[3]);
                g.fillRect(66, 34, 146, 72);
                g.setColor(pal[1]);
                g.fillRect(66, 18, 146, 16);
                g.setColor(pal[5]);
                g.fillRect(78, 80, 122, 26);
                g.setColor(pal[2]);
                g.drawRect(66, 34, 146, 72);
            }
            case "The Last Original" -> {
                ARTISTS.put(name, "Kazimir Malevich, 1915");
                Color[] pal = {
                    new Color(238, 232, 218),// 0: Cream Gallery Canvas
                    new Color(22, 22, 26),   // 1: Suprematist Black
                    new Color(195, 42, 38),  // 2: Dynamic Red
                    new Color(38, 82, 165),  // 3: Cobalt Angle
                    new Color(235, 185, 42), // 4: Ochre Bar
                    new Color(65, 135, 95),  // 5: Emerald Accent
                    new Color(180, 175, 165),// 6: Warm Stone
                    new Color(115, 65, 125)  // 7: Violet Triangle
                };
                PALETTES.put(name, pal);
                g.setColor(pal[0]);
                g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
                g.setColor(pal[1]);
                g.fillRect(36, 28, 58, 58);
                g.setColor(pal[2]);
                g.fillPolygon(new int[]{108, 182, 168, 94}, new int[]{24, 48, 82, 58}, 4);
                g.setColor(pal[3]);
                g.fillPolygon(new int[]{118, 196, 188, 110}, new int[]{88, 72, 92, 108}, 4);
                g.setColor(pal[4]);
                g.fillRect(28, 98, 74, 14);
                g.setColor(pal[5]);
                g.fillOval(166, 18, 22, 22);
            }
            default -> {
                // Procedural Masterpiece for secondary exhibits
                ARTISTS.put(name, "Master of the Heist, 1888");
                Color[] pal = {
                    new Color(42, 65, 88), new Color(78, 114, 139), new Color(198, 152, 92),
                    new Color(238, 206, 130), new Color(52, 94, 68), new Color(184, 68, 62),
                    new Color(245, 240, 230), new Color(22, 24, 32)
                };
                PALETTES.put(name, pal);
                int hash = Math.abs(name.hashCode());
                Color sky = pal[hash % 3];
                g.setPaint(new GradientPaint(0, 0, sky, 0, 80, pal[3]));
                g.fillRect(0, 0, CANVAS_WIDTH, 80);
                g.setColor(pal[3]);
                g.fillOval(CANVAS_WIDTH - 70, 20, 36, 36);
                g.setColor(pal[4]);
                g.fillRect(0, 75, CANVAS_WIDTH, 61);
                g.setColor(pal[2]);
                g.fillRect(30, 40, 80, 50);
                g.setColor(pal[5]);
                g.fillPolygon(new int[]{20, 70, 120}, new int[]{40, 16, 40}, 3);
                g.setColor(pal[7]);
                g.fillRect(60, 62, 20, 28);
            }
        }
        g.dispose();
        return img;
    }
}
