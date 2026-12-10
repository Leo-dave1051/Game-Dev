public class TraceExactStep {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 160; step++) {
            if (step >= 135 && step <= 150) {
                System.out.printf("step %d: x=%.4f y=%.4f state=%s\n", step, g.getX(), g.getY(), g.getState());
            }
            world.update(0.05, input);
        }
    }
}
