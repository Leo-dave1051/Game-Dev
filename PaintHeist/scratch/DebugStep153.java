import java.lang.reflect.Field;
import java.util.List;

public class DebugStep153 {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        Field fPath = Guard.class.getDeclaredField("path");
        fPath.setAccessible(true);
        Field fPIdx = Guard.class.getDeclaredField("patrolIndex");
        fPIdx.setAccessible(true);
        Field fReplan = Guard.class.getDeclaredField("replanTimer");
        fReplan.setAccessible(true);
        Field fFacingX = Guard.class.getDeclaredField("facingX");
        fFacingX.setAccessible(true);
        Field fFacingY = Guard.class.getDeclaredField("facingY");
        fFacingY.setAccessible(true);

        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 165; step++) {
            world.update(0.05, input);
            if (step >= 150) {
                List<?> path = (List<?>) fPath.get(g);
                int pIdx = (int) fPIdx.get(g);
                double replan = (double) fReplan.get(g);
                double fx = (double) fFacingX.get(g);
                double fy = (double) fFacingY.get(g);
                System.out.printf("step %3d: pos=(%.2f, %.2f) state=%s pathLen=%d replan=%.2f pIdx=%d moving=%b playerVis=%b facing=(%.2f, %.2f)\n",
                    step, g.getX(), g.getY(), g.getState(), path.size(), replan, pIdx, g.isMoving(), g.isPlayerVisible(), fx, fy);
                if (!path.isEmpty()) {
                    System.out.println("   path[0]=" + path.get(0));
                }
            }
        }
    }
}
