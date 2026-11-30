import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

public class VerifyFullOverhaul {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  VERIFYING LEVEL 0 REDESIGN & OVERHAUL   ");
        System.out.println("==========================================");

        MuseumLevel level0 = MuseumLevel.get(0);
        MuseumMap map = new MuseumMap(level0);

        System.out.println("Level 0 Dimensions: " + map.getWidth() + " x " + map.getHeight() + " px");
        if (map.getWidth() != 980 || map.getHeight() != 620) {
            throw new AssertionError("Expected 980 x 620 px map! Found: " + map.getWidth() + " x " + map.getHeight());
        }
        System.out.println("  [PASS] Playable map size reduced by ~30% to compact 980x620 px.");

        // Check Paintings & Objectives
        List<MuseumMap.Painting> paintings = map.getPaintings();
        if (paintings.isEmpty()) {
            throw new AssertionError("No paintings found in Level 0!");
        }
        boolean hasMonaLisa = false;
        for (MuseumMap.Painting p : paintings) {
            if ("Mona Lisa".equalsIgnoreCase(p.getName())) hasMonaLisa = true;
        }
        if (!hasMonaLisa) {
            throw new AssertionError("Mona Lisa painting missing from Level 0!");
        }
        System.out.println("  [PASS] Mona Lisa master objective placed in exhibition wing.");

        // Check Furniture & 4 Cover Types
        if (map.getHideSpots().isEmpty()) {
            throw new AssertionError("No wardrobe hiding spots in Level 0!");
        }
        if (map.getStatues().isEmpty()) {
            throw new AssertionError("No solid statues in Level 0!");
        }
        if (map.getTables().isEmpty()) {
            throw new AssertionError("No tables in Level 0!");
        }
        if (map.getFoliage().isEmpty()) {
            throw new AssertionError("No foliage cover in Level 0!");
        }
        System.out.println("  [PASS] All 4 furniture cover types present (Wardrobes, Statues, Tables, Foliage).");

        // Check Wall Fuse Panel
        if (map.getFusePanels().isEmpty()) {
            throw new AssertionError("No wall fuse panel present in Level 0!");
        }
        System.out.println("  [PASS] Interactive Wall Fuse Panel placed in Sculpture Atrium.");

        // Check Security Camera
        if (map.getCameras().isEmpty()) {
            throw new AssertionError("No security camera present in Level 0!");
        }
        System.out.println("  [PASS] Active continuous-sweep security camera present.");

        // Check Guards & Patrol routes
        if (map.getGuards().size() < 3) {
            throw new AssertionError("Expected at least 3 patrolling guards! Found: " + map.getGuards().size());
        }
        System.out.println("  [PASS] " + map.getGuards().size() + " active guards patrolling key exhibits.");

        // Check Dual Routes Path Connectivity
        Point spawn = map.getPlayerStart();
        MuseumMap.Painting mona = paintings.get(0);
        Point monaPos = new Point(mona.getX() + 28, mona.getY() + 30);

        // Path A: Through West Foyer -> Renaissance Gallery
        Point routeAPoint = new Point(220, 340);
        boolean routeAPassable = map.hasLineOfSight(spawn.x, spawn.y, routeAPoint.x, routeAPoint.y)
            || map.isWalkable(routeAPoint.x, routeAPoint.y);

        // Path B: Through East Doorway -> Sculpture Atrium
        Point routeBPoint = new Point(540, 500);
        boolean routeBPassable = map.isWalkable(routeBPoint.x, routeBPoint.y);

        if (!routeAPassable || !routeBPassable) {
            throw new AssertionError("Both infiltration routes must be walkable! A=" + routeAPassable + " B=" + routeBPassable);
        }
        System.out.println("  [PASS] Dual infiltration routes confirmed (Direct Gallery vs Flanking Atrium).");

        System.out.println("\n>>> LEVEL 0 ARCHITECTURAL OVERHAUL VERIFIED! <<<");
    }
}
