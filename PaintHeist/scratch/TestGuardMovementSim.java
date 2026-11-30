import java.awt.Point;
import java.util.List;

public class TestGuardMovementSim {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        System.out.println("Tracing Guard 0: " + g.getName());

        java.lang.reflect.Field pIdx = Guard.class.getDeclaredField("patrolIndex");
        pIdx.setAccessible(true);
        java.lang.reflect.Field wpWait = Guard.class.getDeclaredField("waypointWaitTimer");
        wpWait.setAccessible(true);

        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 300; step++) {
            double prevX = g.getX();
            double prevY = g.getY();
            world.update(0.05, input);
            if (step % 20 == 0 || Math.abs(g.getX() - prevX) < 0.001 && Math.abs(g.getY() - prevY) < 0.001) {
                System.out.printf("step %3d (t=%.2fs): pos=(%.1f, %.1f) moving=%b pIdx=%d wait=%.2f state=%s\n",
                    step, step * 0.05, g.getX(), g.getY(), g.isMoving(), (int) pIdx.get(g), (double) wpWait.get(g), g.getState());
            }
        }
    }
}
