import java.lang.reflect.Field;
import java.util.List;

public class InspectStep147 {
    public static void main(String[] args) throws Exception {
        // Run 5 trials with different seeds or runs
        for (int trial = 0; trial < 3; trial++) {
            System.out.println("=== TRIAL " + trial + " ===");
            GameWorld world = new GameWorld(0);
            Guard g = world.getGuards().get(0);
            Field fPath = Guard.class.getDeclaredField("path");
            fPath.setAccessible(true);
            Field fReplan = Guard.class.getDeclaredField("replanTimer");
            fReplan.setAccessible(true);
            Field fStuck = Guard.class.getDeclaredField("patrolStuckTimer");
            fStuck.setAccessible(true);
            Field fPIdx = Guard.class.getDeclaredField("patrolIndex");
            fPIdx.setAccessible(true);

            GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
            for (int step = 0; step < 200; step++) {
                double prevX = g.getX();
                double prevY = g.getY();
                world.update(0.05, input);
                if (Math.abs(g.getX() - prevX) < 0.001 && Math.abs(g.getY() - prevY) < 0.001) {
                    List<?> path = (List<?>) fPath.get(g);
                    double replan = (double) fReplan.get(g);
                    double stuck = (double) fStuck.get(g);
                    int pIdx = (int) fPIdx.get(g);
                    System.out.printf("  step %3d: pos=(%.2f, %.2f) pIdx=%d moving=%b pathLen=%d replan=%.2f stuck=%.2f\n",
                        step, g.getX(), g.getY(), pIdx, g.isMoving(), path.size(), replan, stuck);
                    if (!path.isEmpty()) {
                        System.out.println("     path[0]=" + path.get(0));
                    }
                }
            }
        }
    }
}
