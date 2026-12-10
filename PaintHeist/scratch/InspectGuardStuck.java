import java.awt.Rectangle;

public class InspectGuardStuck {
    public static void main(String[] args) {
        GameWorld world = new GameWorld(0);
        Guard g = world.getGuards().get(0);
        System.out.println("Guard: " + g.getName());
        System.out.println("Solids near (167, 138):");
        for (Rectangle r : world.getMap().getSolids()) {
            if (r.intersects(140, 110, 60, 60)) {
                System.out.println("  Solid: " + r);
            }
        }
        for (InteractiveDoor d : world.getMap().getDoors()) {
            Rectangle r = new Rectangle(d.getX(), d.getY(), d.getWidth(), d.getHeight());
            if (r.intersects(140, 110, 60, 60)) {
                System.out.println("  Door: " + r + " (isBlocking: " + d.isBlockingMovement() + ")");
            }
        }
        for (MovableObject m : world.getMap().getMovableObjects()) {
            if (m.getBounds().intersects(140, 110, 60, 60)) {
                System.out.println("  MovableObject: " + m.getName() + " " + m.getBounds());
            }
        }
    }
}
