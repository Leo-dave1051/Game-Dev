import java.lang.reflect.Field;
import java.util.List;

public class DebugStep150 {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        Field fPath = Guard.class.getDeclaredField("path");
        fPath.setAccessible(true);
        Field fPIdx = Guard.class.getDeclaredField("patrolIndex");
        fPIdx.setAccessible(true);
        Field fReplan = Guard.class.getDeclaredField("replanTimer");
        fReplan.setAccessible(true);
        Field fWait = Guard.class.getDeclaredField("waypointWaitTimer");
        fWait.setAccessible(true);
        Field fSusp = Guard.class.getDeclaredField("suspicion");
        fSusp.setAccessible(true);
        Field fStage = Guard.class.getDeclaredField("detectionStage");
        fStage.setAccessible(true);

        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 160; step++) {
            if (step >= 148 && step <= 153) {
                List<?> path = (List<?>) fPath.get(g);
                System.out.printf("step %d before update: x=%.4f y=%.4f pIdx=%d wait=%.2f susp=%.2f stage=%s pathLen=%d replan=%.2f vis=%b\n",
                    step, g.getX(), g.getY(), fPIdx.get(g), fWait.get(g), fSusp.get(g), fStage.get(g), path.size(), fReplan.get(g), g.isPlayerVisible());
                if (!path.isEmpty()) System.out.println("   path[0]=" + path.get(0));
            }
            world.update(0.05, input);
            if (step >= 148 && step <= 153) {
                List<?> path = (List<?>) fPath.get(g);
                System.out.printf("step %d after  update: x=%.4f y=%.4f pIdx=%d wait=%.2f susp=%.2f stage=%s pathLen=%d replan=%.2f vis=%b\n",
                    step, g.getX(), g.getY(), fPIdx.get(g), fWait.get(g), fSusp.get(g), fStage.get(g), path.size(), fReplan.get(g), g.isPlayerVisible());
            }
        }
    }
}
