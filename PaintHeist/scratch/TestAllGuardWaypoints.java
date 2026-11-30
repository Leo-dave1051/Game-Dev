import java.awt.Point;
import java.util.List;

public class TestAllGuardWaypoints {
    public static void main(String[] args) {
        System.out.println("Checking all guard waypoints across all levels...");
        for (int lvlId = 0; lvlId <= 4; lvlId++) {
            MuseumLevel level = MuseumLevel.get(lvlId);
            if (level == null) continue;
            MuseumMap map = new MuseumMap(level);
            System.out.println("\n--- Level " + lvlId + ": " + level.getName() + " ---");
            for (MuseumLevel.GuardRoute route : level.getGuards()) {
                List<Point> wps = route.getWaypoints();
                System.out.printf("Guard '%s' (type=%s, speed=%d, waypoints=%d):\n",
                    route.getName(), route.getGuardType(), route.getSpeed(), wps.size());
                if (wps.size() <= 1) {
                    System.out.println("  [!] SENTRY (1 waypoint only!): Guard will not patrol!");
                }
                for (int i = 0; i < wps.size(); i++) {
                    Point p = wps.get(i);
                    boolean canStand = map.canStandAt(p.x, p.y, Guard.WIDTH, Guard.HEIGHT);
                    if (!canStand) {
                        System.err.printf("  [FAIL] Guard '%s' WP %d (%d, %d) is inside a solid obstacle!\n",
                            route.getName(), i, p.x, p.y);
                    } else {
                        System.out.printf("    WP %d (%d, %d): OK\n", i, p.x, p.y);
                    }
                    if (i > 0) {
                        Point prev = wps.get(i - 1);
                        List<Point> path = map.findPath(prev.x, prev.y, p.x, p.y, Guard.WIDTH, Guard.HEIGHT);
                        if (path.isEmpty()) {
                            System.err.printf("  [FAIL] No path from WP %d to WP %d for '%s'!\n", i - 1, i, route.getName());
                        } else {
                            System.out.printf("    Path %d->%d: %d nodes (OK)\n", i - 1, i, path.size());
                        }
                    }
                }
                if (wps.size() > 1) {
                    Point last = wps.get(wps.size() - 1);
                    Point first = wps.get(0);
                    List<Point> loopPath = map.findPath(last.x, last.y, first.x, first.y, Guard.WIDTH, Guard.HEIGHT);
                    if (loopPath.isEmpty()) {
                        System.err.printf("  [FAIL] No loop path from last WP (%d, %d) to first WP (%d, %d) for '%s'!\n",
                            last.x, last.y, first.x, first.y, route.getName());
                    } else {
                        System.out.printf("    Loop Path last->first: %d nodes (OK)\n", loopPath.size());
                    }
                }
            }
        }
    }
}
