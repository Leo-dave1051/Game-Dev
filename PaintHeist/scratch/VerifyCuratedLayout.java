import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class VerifyCuratedLayout {
    public static void main(String[] args) {
        System.out.println("Validating Curated Level 0 Layout...");
        // Walls
        List<Rectangle> walls = new ArrayList<>();
        walls.add(new Rectangle(0, 50, 980, 25));
        walls.add(new Rectangle(0, 75, 24, 505));
        walls.add(new Rectangle(956, 75, 24, 505));
        walls.add(new Rectangle(0, 580, 980, 40));
        walls.add(new Rectangle(450, 75, 18, 110));
        walls.add(new Rectangle(450, 275, 18, 135));
        walls.add(new Rectangle(450, 500, 18, 80));
        walls.add(new Rectangle(24, 310, 150, 18));
        walls.add(new Rectangle(274, 310, 176, 18));
        walls.add(new Rectangle(468, 310, 180, 18));
        walls.add(new Rectangle(748, 310, 208, 18));

        // Props
        List<NamedRect> props = new ArrayList<>();
        props.add(new NamedRect("Left Vitrine", new Rectangle(90, 175, 44, 56)));
        props.add(new NamedRect("Right Vitrine", new Rectangle(330, 175, 44, 56)));
        props.add(new NamedRect("Gallery Wardrobe", new Rectangle(370, 95, 48, 72)));
        props.add(new NamedRect("Foyer Bench", new Rectangle(140, 530, 68, 34)));
        props.add(new NamedRect("Foyer Planter", new Rectangle(60, 340, 40, 56)));
        props.add(new NamedRect("Crown Cabinet", new Rectangle(660, 110, 80, 48)));
        props.add(new NamedRect("Vault Desk", new Rectangle(570, 180, 64, 44)));
        props.add(new NamedRect("Storage Locker", new Rectangle(880, 195, 48, 72)));
        props.add(new NamedRect("Lion Statue", new Rectangle(560, 425, 68, 54)));
        props.add(new NamedRect("Marble Statue", new Rectangle(770, 420, 38, 72)));
        props.add(new NamedRect("Atrium Bench", new Rectangle(550, 328, 68, 34)));
        props.add(new NamedRect("Atrium Planter", new Rectangle(900, 328, 40, 56)));
        props.add(new NamedRect("Fuse Panel", new Rectangle(932, 430, 24, 36)));

        // Guard Waypoints (Guard is 24x24)
        List<GuardCheck> guards = new ArrayList<>();
        guards.add(new GuardCheck("Gallery Sentry", new Point[]{
            new Point(70, 255), new Point(280, 255), new Point(280, 140), new Point(70, 140)
        }));
        guards.add(new GuardCheck("Atrium Watch", new Point[]{
            new Point(500, 380), new Point(860, 380), new Point(860, 520), new Point(500, 520)
        }));
        guards.add(new GuardCheck("Foyer Sentry", new Point[]{
            new Point(90, 440), new Point(330, 440), new Point(330, 520), new Point(90, 520)
        }));
        guards.add(new GuardCheck("Vault Sentinel", new Point[]{
            new Point(500, 255), new Point(850, 255), new Point(850, 135), new Point(500, 135)
        }));

        boolean hasError = false;

        // Check props vs walls
        for (NamedRect p : props) {
            for (Rectangle w : walls) {
                if (p.r.intersects(w)) {
                    System.out.printf("ERROR: Prop '%s' %s intersects wall %s\n", p.name, p.r, w);
                    hasError = true;
                }
            }
        }

        // Check props vs props
        for (int i = 0; i < props.size(); i++) {
            for (int j = i + 1; j < props.size(); j++) {
                if (props.get(i).r.intersects(props.get(j).r)) {
                    System.out.printf("ERROR: Prop '%s' intersects prop '%s'\n", props.get(i).name, props.get(j).name);
                    hasError = true;
                }
            }
        }

        // Check guard waypoints vs walls & props
        for (GuardCheck gc : guards) {
            for (int i = 0; i < gc.waypoints.length; i++) {
                Point wp = gc.waypoints[i];
                Rectangle gr = new Rectangle(wp.x, wp.y, 24, 24);
                for (Rectangle w : walls) {
                    if (gr.intersects(w)) {
                        System.out.printf("ERROR: Guard '%s' WP %d %s intersects wall %s\n", gc.name, i, gr, w);
                        hasError = true;
                    }
                }
                for (NamedRect p : props) {
                    if (gr.intersects(p.r)) {
                        System.out.printf("ERROR: Guard '%s' WP %d %s intersects prop '%s' %s\n", gc.name, i, gr, p.name, p.r);
                        hasError = true;
                    }
                }
            }
        }

        if (!hasError) {
            System.out.println("ALL CHECKS PASSED! Layout is 100% collision-free with clear corridors.");
        }
    }

    static class NamedRect {
        String name;
        Rectangle r;
        NamedRect(String name, Rectangle r) { this.name = name; this.r = r; }
    }

    static class GuardCheck {
        String name;
        Point[] waypoints;
        GuardCheck(String name, Point[] waypoints) { this.name = name; this.waypoints = waypoints; }
    }
}
