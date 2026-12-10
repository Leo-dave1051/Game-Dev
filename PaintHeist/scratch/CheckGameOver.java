public class CheckGameOver {
    public static void main(String[] args) {
        GameWorld world = new GameWorld(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 200; step++) {
            world.update(0.05, input);
            if (world.isGameOver()) {
                System.out.printf("GAME OVER at step %d: %s\n", step, world.getEndReason());
                break;
            }
        }
    }
}
