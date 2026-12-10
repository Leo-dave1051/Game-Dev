import java.lang.reflect.Field;

public class DebugTimers {
    public static void main(String[] args) throws Exception {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        GameWorld.Input input = new GameWorld.Input(false, false, false, false, false, false, false);
        for (int step = 0; step < 160; step++) {
            world.update(0.05, input);
            if (step >= 151 && step <= 155) {
                System.out.println("--- Step " + step + " ---");
                for (Field f : Guard.class.getDeclaredFields()) {
                    if (f.getType() == double.class || f.getType() == boolean.class) {
                        f.setAccessible(true);
                        System.out.printf("  %s = %s\n", f.getName(), f.get(g));
                    }
                }
            }
        }
    }
}
