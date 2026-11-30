import java.awt.Point;
import java.awt.Rectangle;

public class TestCameraAndFusePanel {
    public static void main(String[] args) throws Exception {
        System.out.println("==========================================");
        System.out.println("  TESTING SECURITY CAMERAS & FUSE PANELS  ");
        System.out.println("==========================================");

        // 1. Camera Range & Continuous Sweep Tests
        SecurityCamera cam = new SecurityCamera("Entry Cam", 200, 200, 90, 45, 350, 1.2, 1.0);
        
        double camRadius = cam.getRadius();
        System.out.printf("Camera Radius: %.1f px (Expected: >= 350.0)\n", camRadius);
        if (camRadius < 350.0) {
            throw new AssertionError("Camera radius must be at least 350 px, got: " + camRadius);
        }

        // Test continuous sweep angle variation over time
        MuseumMap map = new MuseumMap();
        double a1 = cam.getFacingAngle();
        cam.update(0.5, map, 0, 0, false, false);
        double a2 = cam.getFacingAngle();
        cam.update(0.5, map, 0, 0, false, false);
        double a3 = cam.getFacingAngle();

        if (a1 == a2 && a2 == a3) {
            throw new AssertionError("Camera must sweep/rotate dynamically over time.");
        }
        System.out.println("  [PASS] Camera sweeps continuously across sector!");

        // 2. Detection & Suspicion Buildup
        // Aim camera directly down (90 deg) in clear space at (50, 200) and place player at (50, 320) - 120px away
        SecurityCamera staticCam = new SecurityCamera("Static Test Cam", 50, 200, 90, 0, 350, 0, 1.0);
        double targetX = 50, targetY = 320;

        // Initially no detection
        staticCam.update(0.01, map, targetX, targetY, false, false);
        double initialProgress = staticCam.getDetectionProgress();
        System.out.printf("Initial progress: %.2f\n", initialProgress);

        // Build up detection over 1.2s (exceeding 1.0s delay)
        for (int i = 0; i < 25; i++) {
            staticCam.update(0.05, map, targetX, targetY, false, false);
        }

        if (!staticCam.isDetecting()) {
            throw new AssertionError("Camera should trigger detection after remaining in cone for 1.0s!");
        }
        System.out.println("  [PASS] Camera triggered alarm detection at 100% suspicion!");

        // 3. Wall occlusion test
        // Add a wall directly between camera (200, 200) and player (200, 350)
        SecurityCamera blockedCam = new SecurityCamera("Blocked Cam", 200, 200, 90, 0, 350, 0, 1.0);
        // Level 0 has wall at y=460, let's test camera placed at (100, 400) and target at (100, 500)
        SecurityCamera wallCam = new SecurityCamera("Wall Cam", 100, 400, 90, 0, 350, 0, 1.0);
        wallCam.update(0.5, map, 100, 500, false, false); // Blocked by wall at y=460
        if (wallCam.getDetectionProgress() > 0) {
            throw new AssertionError("Camera should not detect through solid wall!");
        }
        System.out.println("  [PASS] Camera detection blocked by walls!");

        // 4. GameWorld Fuse Panel Tests
        GameWorld world = new GameWorld(0);
        if (world.isSecurityGridDisabled()) {
            throw new AssertionError("Security grid should be active by default.");
        }

        // Position player right at the West Foyer fuse panel (x=160, y=420)
        world.setPlayerPositionForTest(160, 420);
        boolean interacted = world.interactFusePanel();
        if (!interacted) {
            throw new AssertionError("Should be able to interact with fuse panel when nearby!");
        }

        if (!world.isSecurityGridDisabled()) {
            throw new AssertionError("Security grid should be disabled after tripping fuse panel!");
        }
        System.out.println("  [PASS] Fuse panel successfully tripped! Security grid disabled.");

        double remainingDisabled = world.getSecurityDisabledRemainingTime();
        System.out.printf("Disabled countdown: %.1f s (Expected: ~25.0)\n", remainingDisabled);
        if (remainingDisabled < 24.0 || remainingDisabled > 26.0) {
            throw new AssertionError("Disabled timer should be ~25 seconds, got: " + remainingDisabled);
        }

        // Camera must not track while security grid disabled
        staticCam.update(0.1, map, targetX, targetY, false, true); // disabled=true
        if (staticCam.isDetecting()) {
            throw new AssertionError("Camera should be completely disabled when security is bypassed!");
        }
        System.out.println("  [PASS] Cameras disabled while security panel timer is running.");

        System.out.println("\n>>> ALL CAMERA & FUSE PANEL TESTS PASSED! <<<");
    }
}
