public class ReplicateMove2 {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 151; step++) {
            world.update(0.05, input);
        }
        System.out.printf("After step 150: x=%.6f y=%.6f\n", g.getX(), g.getY());

        double prevX = g.getX();
        world.update(0.05, input);
        System.out.printf("After world.update: x=%.6f y=%.6f diffX=%.6f\n", g.getX(), g.getY(), g.getX() - prevX);
    }
}
