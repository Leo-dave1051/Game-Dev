import java.awt.Point;

public class TestGuardAI2 {
    public static void main(String[] args) throws Exception {
        System.out.println("==========================================");
        System.out.println("  TESTING GUARD AI 2.0 SENSORY ENGINE     ");
        System.out.println("==========================================");

        // 1. Vision Range & Angle Tests
        Guard normalGuard = new Guard("Sentry Normal", Guard.GuardType.REGULAR, 200, 200, 70, new Point(200, 200), new Point(400, 200));
        Guard seniorGuard = new Guard("Sentry Senior", Guard.GuardType.ELITE, 200, 200, 70, new Point(200, 200));

        double normalRange = normalGuard.getVisionDistance();
        double seniorRange = seniorGuard.getVisionDistance();
        double coneAngle = normalGuard.getVisionAngleDegrees();

        System.out.printf("Normal Guard Range: %.1f px (Expected: 140.0)\n", normalRange);
        System.out.printf("Senior Guard Range: %.1f px (Expected: 165.0)\n", seniorRange);
        System.out.printf("Vision Cone Angle: %.1f deg (Expected: 56.0)\n", coneAngle);

        if (Math.abs(normalRange - 140.0) > 1.0) throw new AssertionError("Normal guard vision range must be 140 px, got: " + normalRange);
        if (Math.abs(seniorRange - 165.0) > 1.0) throw new AssertionError("Senior guard vision range must be 165 px, got: " + seniorRange);
        if (Math.abs(coneAngle - 56.0) > 1.0) throw new AssertionError("Vision cone angle must be 56 deg, got: " + coneAngle);
        System.out.println("  [PASS] Vision ranges & cone angles match spec!");

        // 2. Map for sensory state tests
        MuseumMap map = new MuseumMap();

        // 3. State Transitions: PATROL -> SUSPICIOUS -> INVESTIGATING -> CHASE
        Guard guard = new Guard("Test Guard", Guard.GuardType.REGULAR, 100, 100, 70, new Point(100, 100), new Point(300, 100));
        guard.setFacingDirection(0); // Facing East (X positive)

        if (guard.getState() != Guard.State.PATROL) {
            throw new AssertionError("Initial state must be PATROL, got: " + guard.getState());
        }
        System.out.println("  [PASS] Initial state is PATROL.");

        // Player placed 120px in front (well within 175px cone)
        double playerX = 220, playerY = 100;
        
        // Update frames to build suspicion gradually
        for (int i = 0; i < 5; i++) {
            guard.update(0.05, map, playerX, playerY, false, false);
        }
        
        if (guard.getSuspicion() <= 0) {
            throw new AssertionError("Suspicion should be building up when player is in cone.");
        }
        System.out.printf("  [PASS] Suspicion building up: %.1f%%\n", guard.getSuspicion());

        // Drive suspicion above 25% -> SUSPICIOUS
        while (guard.getSuspicion() < 30.0) {
            guard.update(0.05, map, playerX, playerY, false, false);
        }
        if (guard.getState() != Guard.State.SUSPICIOUS && guard.getDetectionStage() != Guard.DetectionStage.SUSPICIOUS) {
            throw new AssertionError("Expected SUSPICIOUS stage when suspicion > 25%, got state=" + guard.getState() + ", stage=" + guard.getDetectionStage());
        }
        System.out.println("  [PASS] Reached SUSPICIOUS stage (halts and checks disturbance).");

        // Drive suspicion above 65% -> INVESTIGATING
        while (guard.getSuspicion() < 70.0) {
            guard.update(0.05, map, playerX, playerY, false, false);
        }
        if (guard.getState() != Guard.State.INVESTIGATING && guard.getState() != Guard.State.INSPECT && guard.getDetectionStage() != Guard.DetectionStage.INVESTIGATING) {
            throw new AssertionError("Expected INVESTIGATING stage when suspicion > 65%, got state=" + guard.getState());
        }
        System.out.println("  [PASS] Reached INVESTIGATING stage (moves toward disturbance).");

        // Drive suspicion to 100% -> CHASE
        while (guard.getSuspicion() < 100.0) {
            guard.update(0.05, map, playerX, playerY, false, false);
        }
        if (guard.getState() != Guard.State.CHASE) {
            throw new AssertionError("Expected CHASE state when suspicion reaches 100%, got: " + guard.getState());
        }
        System.out.println("  [PASS] Reached CHASE state at 100% suspicion!");

        // Chase speed must be 1.3x normal patrol speed (70 * 1.3 ~ 91-95)
        double chaseSpeed = guard.getCurrentSpeed();
        if (chaseSpeed < 88.0) {
            throw new AssertionError("Chase speed must be accelerated (expected >= 90 px/s, got: " + chaseSpeed + ")");
        }
        System.out.printf("  [PASS] Chase speed accelerated: %.1f px/s\n", chaseSpeed);

        // 4. Player breaks sightline -> SEARCH state
        // Move player far away / behind cover
        double farPlayerX = 800, farPlayerY = 800;
        guard.update(0.1, map, farPlayerX, farPlayerY, false, true); // Hidden

        if (guard.getState() != Guard.State.SEARCH) {
            throw new AssertionError("Guard must transition to SEARCH after losing sight in chase, got: " + guard.getState());
        }
        System.out.println("  [PASS] Transitioned to SEARCH upon losing sight.");

        // Simulate 6.0 seconds of searching without re-spotting -> RETURN -> PATROL
        for (int i = 0; i < 60; i++) {
            guard.update(0.1, map, farPlayerX, farPlayerY, false, true);
        }

        if (guard.getState() != Guard.State.RETURN && guard.getState() != Guard.State.PATROL) {
            throw new AssertionError("Guard must transition to RETURN or PATROL after search expires, got: " + guard.getState());
        }
        System.out.println("  [PASS] Returned toward patrol after search timeout.");

        System.out.println("\n>>> ALL GUARD AI 2.0 SENSORY & STATE TESTS PASSED! <<<");
    }
}
