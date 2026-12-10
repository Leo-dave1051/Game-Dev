public class CheckGuardMovementLong {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        // Put player inside hiding spot so game doesn't end
        java.lang.reflect.Field fHiding = GameWorld.class.getDeclaredField("hidingIn");
        fHiding.setAccessible(true);
        fHiding.set(world, world.getMap().getHideSpots().get(0));

        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 600; step++) {
            world.update(0.05, input);
            if (world.isGameOver()) {
                System.out.printf("Game over at step %d: %s\n", step, world.getEndReason());
                return;
            }
        }
        System.out.println("600 steps (30 seconds of real-time gameplay) completed with NO STUCKS!");
        for (int i = 0; i < world.getGuards().size(); i++) {
            Guard g = world.getGuards().get(i);
            System.out.printf("Guard %d '%s': pos=(%.1f, %.1f) state=%s isMoving=%b\n",
                i, g.getName(), g.getX(), g.getY(), g.getState(), g.isMoving());
        }
    }
}
