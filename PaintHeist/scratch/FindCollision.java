import java.awt.Rectangle;

public class FindCollision {
    public static void main(String[] args) {
        GameWorld world = new GameWorld(0);
        MuseumMap map = world.getMap();
        double gx = 167.1441;
        double gy = 138.0001;
        int w = 24, h = 24;

        System.out.println("canStandAt current: " + map.canStandAt(gx, gy, w, h));
        // Guard wants to move left towards (158, 138)
        double nextX = gx - 3.25;
        System.out.println("canStandAt nextX: " + map.canStandAt(nextX, gy, w, h));

        Rectangle r = new Rectangle((int)Math.round(nextX), (int)Math.round(gy), w, h);
        System.out.println("Testing rect: " + r);
        for (Rectangle s : map.getSolids()) {
            if (r.intersects(s)) {
                System.out.println("BLOCKED BY SOLID: " + s);
            }
        }
        for (MovableObject m : map.getMovableObjects()) {
            if (r.intersects(m.getBounds())) {
                System.out.println("BLOCKED BY MOVABLE: " + m.getName() + " " + m.getBounds());
            }
        }
        for (InteractiveDoor d : map.getDoors()) {
            Rectangle dr = new Rectangle(d.getX(), d.getY(), d.getWidth(), d.getHeight());
            if (r.intersects(dr)) {
                System.out.println("BLOCKED BY DOOR: " + dr + " blocking=" + d.isBlockingMovement());
            }
        }
        for (LaserBarrier b : map.getLaserBarriers()) {
            if (r.intersects(b.getBounds())) {
                System.out.println("BLOCKED BY LASER: " + b.getBounds());
            }
        }
    }
}
