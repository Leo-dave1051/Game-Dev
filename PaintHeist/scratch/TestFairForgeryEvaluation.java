import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;

public class TestFairForgeryEvaluation {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  TESTING FAIR FORGERY EVALUATION & RANKS ");
        System.out.println("==========================================");

        int w = MasterpieceCatalog.CANVAS_WIDTH;
        int h = MasterpieceCatalog.CANVAS_HEIGHT;

        // Target: Mona Lisa or reference image with 2 distinct colored halves
        BufferedImage target = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D tg = target.createGraphics();
        tg.setColor(new Color(40, 80, 160));
        tg.fillRect(0, 0, w, h / 2);
        tg.setColor(new Color(20, 140, 60));
        tg.fillRect(0, h / 2, w, h / 2);
        tg.dispose();

        // 1. Identical copy -> Rank S (>= 90%)
        BufferedImage identical = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D ig = identical.createGraphics();
        ig.drawImage(target, 0, 0, null);
        ig.dispose();

        ForgeryEvaluator.EvaluationBreakdown sBreakdown = ForgeryEvaluator.evaluate(identical, target);
        System.out.println("Identical Score: " + sBreakdown.getScore() + "% (Rank: " + sBreakdown.getRank() + ")");
        System.out.println("  Color: " + sBreakdown.getColorScore() + "% (30%), Composition: " + sBreakdown.getCompositionScore()
            + "% (35%), Shape: " + sBreakdown.getShapeScore() + "% (20%), Coverage: " + sBreakdown.getCoverageScore() + "% (15%)");

        if (sBreakdown.getScore() < 90 || !"S".equals(sBreakdown.getRank())) {
            throw new AssertionError("Expected Rank S for identical painting! Found: " + sBreakdown.getRank() + " (" + sBreakdown.getScore() + "%)");
        }
        System.out.println("  [PASS] Identical replica evaluated as Rank S (>= 90%).");

        // 2. High-quality variant -> Rank A (75-89%)
        BufferedImage goodFake = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gg = goodFake.createGraphics();
        gg.setColor(new Color(45, 85, 155));
        gg.fillRect(0, 0, w, h / 2);
        gg.setColor(new Color(25, 135, 65));
        gg.fillRect(0, h / 2, w, h / 2);
        gg.dispose();

        ForgeryEvaluator.EvaluationBreakdown aBreakdown = ForgeryEvaluator.evaluate(goodFake, target);
        System.out.println("Good Fake Score: " + aBreakdown.getScore() + "% (Rank: " + aBreakdown.getRank() + ")");
        if (aBreakdown.getScore() < 75 || (!"A".equals(aBreakdown.getRank()) && !"S".equals(aBreakdown.getRank()))) {
            throw new AssertionError("Expected Rank A or S for good fake! Found: " + aBreakdown.getRank());
        }
        System.out.println("  [PASS] High-match replica evaluated as Rank A or higher.");

        // 3. Flawed replica -> Rank C (< 60%)
        BufferedImage blankFake = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D bg = blankFake.createGraphics();
        bg.setColor(ForgeryEvaluator.BLANK_CANVAS_COLOR);
        bg.fillRect(0, 0, w, h);
        bg.dispose();

        ForgeryEvaluator.EvaluationBreakdown cBreakdown = ForgeryEvaluator.evaluate(blankFake, target);
        System.out.println("Blank Fake Score: " + cBreakdown.getScore() + "% (Rank: " + cBreakdown.getRank() + ")");
        if (cBreakdown.getScore() >= 60 || !"C".equals(cBreakdown.getRank())) {
            throw new AssertionError("Expected Rank C for blank canvas! Found: " + cBreakdown.getRank());
        }
        System.out.println("  [PASS] Blank or terrible canvas evaluated as Rank C (< 60%).");

        // 4. Guard Art Deception Reactions
        Guard guard = new Guard("Sentry", Guard.GuardType.REGULAR, 100, 100, 70, new Point(100, 100), new Point(200, 100));

        // Test S-Rank reaction -> guard fooled (returns to patrol)
        guard.reactToForgeryRank("S");
        if (guard.getState() != Guard.State.RETURN && guard.getState() != Guard.State.PATROL) {
            throw new AssertionError("Guard not fooled by S-Rank! State: " + guard.getState());
        }
        System.out.println("  [PASS] Guard is completely fooled by Rank S replica (Returns to patrol).");

        // Test A-Rank reaction -> guard fooled (returns to patrol)
        guard.reactToForgeryRank("A");
        if (guard.getState() != Guard.State.RETURN && guard.getState() != Guard.State.PATROL) {
            throw new AssertionError("Guard not fooled by A-Rank! State: " + guard.getState());
        }
        System.out.println("  [PASS] Guard is completely fooled by Rank A replica (Returns to patrol).");

        // Test B-Rank reaction -> guard suspicious / searching
        guard.reactToForgeryRank("B");
        if (guard.getState() != Guard.State.SEARCH && guard.getState() != Guard.State.SUSPICIOUS) {
            throw new AssertionError("Guard did not pause/search on B-Rank! State: " + guard.getState());
        }
        System.out.println("  [PASS] Guard pauses and searches area upon inspecting Rank B replica.");

        // Test C-Rank reaction -> alarm triggers chase!
        guard.reactToForgeryRank("C");
        if (guard.getState() != Guard.State.CHASE) {
            throw new AssertionError("Guard did not initiate CHASE on Rank C counterfeit! State: " + guard.getState());
        }
        System.out.println("  [PASS] Guard instantly initiates CHASE upon discovering Rank C counterfeit.");

        System.out.println("\n>>> ALL MULTI-FACTOR FORGERY & GUARD DECEPTION TESTS PASSED! <<<");
    }
}
