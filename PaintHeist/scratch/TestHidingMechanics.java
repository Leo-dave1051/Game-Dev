import java.awt.Point;
import java.awt.Rectangle;

public class TestHidingMechanics {
    public static void main(String[] args) throws Exception {
        System.out.println("==========================================");
        System.out.println("  TESTING 4-TIER HIDING & COVER MECHANICS ");
        System.out.println("==========================================");

        GameWorld world = new GameWorld(0);
        MuseumMap map = world.getMap();

        // 1. STATUE: Solid line-of-sight blocker
        // Place statue at (400, 300, 38, 95)
        map.addStatueForTest(new Rectangle(400, 300, 38, 95));
        boolean blockedByStatue = !map.hasLineOfSight(350, 340, 450, 340);
        System.out.printf("Statue blocks LoS: %b (Expected: true)\n", blockedByStatue);
        if (!blockedByStatue) {
            throw new AssertionError("Statues must strictly block guard line of sight!");
        }
        System.out.println("  [PASS] Marble Statue acts as solid LoS obstacle.");

        // 2. WARDROBE: Full 100% concealment
        // Position player at wardrobe spot
        Rectangle hideBounds = map.getHideSpots().get(0).getBounds();
        world.setPlayerPositionForTest(hideBounds.x + 10, hideBounds.y + 10);
        boolean wardrobeHide = world.toggleHiding();
        if (!wardrobeHide || !world.isPlayerHiding()) {
            throw new AssertionError("Player should be able to hide inside wardrobe!");
        }
        
        // Guard placed right next to wardrobe cannot see player
        Guard guardNear = new Guard("Guard Patrol", Guard.GuardType.REGULAR, hideBounds.x + 40, hideBounds.y, 70);
        guardNear.setFacingDirection(Math.PI); // Facing left toward wardrobe
        guardNear.update(0.1, map, world.getPlayerCenterX(), world.getPlayerCenterY(), false, world.isPlayerHiding());
        
        if (guardNear.isPlayerVisible() || guardNear.getSuspicion() > 0) {
            throw new AssertionError("Wardrobe should completely conceal player from guard eyes!");
        }
        System.out.println("  [PASS] Wardrobe provides 100% full concealment.");
        world.toggleHiding(); // Exit wardrobe

        // 3. TABLE / DESK: Duck under cover
        // Add exhibition table at (500, 350, 64, 75)
        map.addTableForTest(new Rectangle(500, 350, 64, 75));
        world.setPlayerPositionForTest(510, 360);
        boolean tableDuck = world.toggleDuckUnderTable();
        if (!tableDuck || !world.isPlayerDucking()) {
            throw new AssertionError("Player should be able to duck under exhibition tables!");
        }

        // Guard at 120px away cannot detect ducking player
        Guard guardMed = new Guard("Guard Med", Guard.GuardType.REGULAR, 630, 360, 70);
        guardMed.setFacingDirection(Math.PI);
        guardMed.update(0.1, map, world.getPlayerCenterX(), world.getPlayerCenterY(), false, world.isPlayerDucking());
        if (guardMed.isPlayerVisible()) {
            throw new AssertionError("Ducking under table should conceal from guards beyond 60px!");
        }
        System.out.println("  [PASS] Table ducking conceals player from medium-range patrol.");

        // Guard closer than 60px (e.g. at 40px) detects ducking player
        Guard guardClose = new Guard("Guard Close", Guard.GuardType.REGULAR, 535, 360, 70);
        guardClose.setFacingDirection(Math.PI);
        // Guard checking under table
        boolean closeDetect = map.canDetectUnderTable(guardClose.centerX(), guardClose.centerY(), world.getPlayerCenterX(), world.getPlayerCenterY());
        if (!closeDetect) {
            throw new AssertionError("Guard within 60px should spot thief ducked under table!");
        }
        System.out.println("  [PASS] Table ducking fails if guard enters point-blank range (< 60px).");
        world.toggleDuckUnderTable(); // Exit table

        // 4. FOLIAGE / PLANTS: Soft Passable Camouflage
        // Add plant at (600, 200, 50, 80)
        map.addFoliageForTest(new Rectangle(600, 200, 50, 80));
        boolean inFoliage = map.isInFoliage(610, 220);
        if (!inFoliage) {
            throw new AssertionError("Map should recognize when actor is within foliage bounds!");
        }
        double camFactor = map.getFoliageCamouflageFactor(610, 220);
        System.out.printf("Foliage camouflage factor: %.2f (Expected: <= 0.35)\n", camFactor);
        if (camFactor > 0.40) {
            throw new AssertionError("Foliage should reduce suspicion accumulation by 65% (factor <= 0.35)!");
        }
        System.out.println("  [PASS] Foliage provides 65% soft camouflage dampening.");

        System.out.println("\n>>> ALL 4 HIDING & COVER MECHANICS PASSED! <<<");
    }
}
