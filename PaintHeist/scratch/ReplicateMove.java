public class ReplicateMove {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 151; step++) {
            world.update(0.05, input);
        }
        System.out.printf("After step 150: x=%.6f y=%.6f\n", g.getX(), g.getY());

        // Now let's call g.update(0.05, ...) directly and trace!
        MuseumMap map = world.getMap();
        System.out.println("Calling update once:");
        double prevX = g.getX();
        g.update(0.05, map, 60, 520, false, false, false, false, 0, 0, 0, false, 0, 0);
        System.out.printf("After update: x=%.6f y=%.6f diffX=%.6f\n", g.getX(), g.getY(), g.getX() - prevX);
    }
}
