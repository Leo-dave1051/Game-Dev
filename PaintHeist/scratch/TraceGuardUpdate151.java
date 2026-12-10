public class TraceGuardUpdate151 {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        int stoppedCount = 0;
        for (int step = 0; step < 500; step++) {
            double prevX = g.getX();
            double prevY = g.getY();
            world.update(0.05, input);
            java.lang.reflect.Field fWait = Guard.class.getDeclaredField("waypointWaitTimer");
            fWait.setAccessible(true);
            double wait = (double) fWait.get(g);
            if (Math.abs(g.getX() - prevX) < 0.0001 && Math.abs(g.getY() - prevY) < 0.0001 && wait <= 0) {
                stoppedCount++;
                if (stoppedCount >= 3) {
                    System.out.printf("Truly stuck for >= 3 frames at step %d: pos=(%.2f, %.2f) state=%s isMoving=%b\n",
                        step, g.getX(), g.getY(), g.getState(), g.isMoving());
                    java.lang.reflect.Field fPath = Guard.class.getDeclaredField("path");
                    fPath.setAccessible(true);
                    java.lang.reflect.Field fPIdx = Guard.class.getDeclaredField("patrolIndex");
                    fPIdx.setAccessible(true);
                    java.lang.reflect.Field fReplan = Guard.class.getDeclaredField("replanTimer");
                    fReplan.setAccessible(true);
                    System.out.printf("   wait=%.3f pIdx=%d pathLen=%d replan=%.3f\n",
                        fWait.get(g), fPIdx.get(g), ((java.util.List<?>)fPath.get(g)).size(), fReplan.get(g));
                    break;
                }
            } else {
                stoppedCount = 0;
            }
        }
    }
}
