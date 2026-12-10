public class TestAllLevelsGuards {
    public static void main(String[] args) throws Exception {
        for (int lvl = 0; lvl <= 4; lvl++) {
            GameWorld world = new GameWorld(lvl);
            java.lang.reflect.Field fHiding = GameWorld.class.getDeclaredField("hidingIn");
            fHiding.setAccessible(true);
            if (!world.getMap().getHideSpots().isEmpty()) {
                fHiding.set(world, world.getMap().getHideSpots().get(0));
            }
            double[] totalDist = new double[world.getGuards().size()];
            GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
            for (int step = 0; step < 400; step++) {
                double[] prevX = new double[world.getGuards().size()];
                double[] prevY = new double[world.getGuards().size()];
                for (int i = 0; i < world.getGuards().size(); i++) {
                    prevX[i] = world.getGuards().get(i).getX();
                    prevY[i] = world.getGuards().get(i).getY();
                }
                world.update(0.05, input);
                for (int i = 0; i < world.getGuards().size(); i++) {
                    totalDist[i] += Math.hypot(world.getGuards().get(i).getX() - prevX[i], world.getGuards().get(i).getY() - prevY[i]);
                }
            }
            System.out.println("=== Level " + lvl + " (" + world.getLevel().getName() + ") ===");
            for (int i = 0; i < world.getGuards().size(); i++) {
                Guard g = world.getGuards().get(i);
                System.out.printf("  Guard %d '%s': moved %.1f px (state=%s)\n", i, g.getName(), totalDist[i], g.getState());
            }
        }
    }
}
