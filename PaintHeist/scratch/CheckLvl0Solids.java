import java.awt.Rectangle;

public class CheckLvl0Solids {
    public static void main(String[] args) {
        MuseumLevel level0 = MuseumLevel.get(0);
        MuseumMap map = new MuseumMap(level0);
        int gx = 360, gy = 460, gw = Guard.WIDTH, gh = Guard.HEIGHT;
        Rectangle guardBox = new Rectangle(gx, gy, gw, gh);
        System.out.println("Testing Guard Box at (360, 460, " + gw + ", " + gh + "):");

        for (Rectangle solid : map.getSolids()) {
            if (solid.intersects(guardBox)) {
                System.out.println("  COLLIDES WITH SOLID: " + solid);
            }
        }
        for (InteractiveDoor door : map.getDoors()) {
            Rectangle db = new Rectangle(door.getX(), door.getY(), door.getWidth(), door.getHeight());
            if (db.intersects(guardBox)) {
                System.out.println("  COLLIDES WITH DOOR: " + door.getName() + " at " + db);
            }
        }
    }
}
