import java.awt.Rectangle;

public class TestCanStand {
    public static void main(String[] args) {
        GameWorld world = new GameWorld(0);
        MuseumMap map = world.getMap();
        double startX = 167.1;
        double startY = 138.0;
        int w = Guard.WIDTH;
        int h = Guard.HEIGHT;
        System.out.printf("canStandAt(%.1f, %.1f): %b\n", startX, startY, map.canStandAt(startX, startY, w, h));

        // Let's test moving towards waypoint 3 (80, 130)
        double targetX = 80, targetY = 130;
        var path = map.findPath(startX, startY, targetX, targetY, w, h);
        System.out.println("findPath size: " + path.size());
        for (int i = 0; i < path.size(); i++) {
            System.out.println("  path[" + i + "]: " + path.get(i));
        }

        if (!path.isEmpty()) {
            java.awt.Point next = path.get(0);
            double dx = next.x - startX;
            double dy = next.y - startY;
            double dist = Math.hypot(dx, dy);
            double step = Math.min(dist, 65 * 0.05);
            double vx = dx / dist * step;
            double vy = dy / dist * step;
            System.out.printf("dx=%.2f dy=%.2f vx=%.2f vy=%.2f\n", dx, dy, vx, vy);
            System.out.printf("canStandAt(%.2f, %.2f) with vx: %b\n", startX + vx, startY, map.canStandAt(startX + vx, startY, w, h));
            System.out.printf("canStandAt(%.2f, %.2f) with vy: %b\n", startX, startY + vy, map.canStandAt(startX, startY + vy, w, h));

            // Test what blocks:
            Rectangle rX = new Rectangle((int)Math.round(startX + vx), (int)Math.round(startY), w, h);
            System.out.println("isBlocked(rX): " + map.isBlocked(rX));
            for (Rectangle s : map.getSolids()) {
                if (rX.intersects(s)) System.out.println("  Intersects solid: " + s);
            }
            for (MovableObject m : map.getMovableObjects()) {
                if (rX.intersects(m.getBounds())) System.out.println("  Intersects movable: " + m.getName() + " " + m.getBounds());
            }
            for (InteractiveDoor d : map.getDoors()) {
                Rectangle dr = new Rectangle(d.getX(), d.getY(), d.getWidth(), d.getHeight());
                if (rX.intersects(dr)) System.out.println("  Intersects door: " + dr + " blocking=" + d.isBlockingMovement());
            }
            for (LaserBarrier b : map.getLaserBarriers()) {
                if (rX.intersects(b.getBounds())) System.out.println("  Intersects laser: " + b.getBounds() + " active=" + b.isActive());
            }
        }
    }
}
