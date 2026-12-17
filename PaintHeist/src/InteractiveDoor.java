import java.awt.Rectangle;

/**
 * An interactive museum door that can be sneaked through quietly, toggled with [E],
 * or slammed open while sprinting to generate sound.
 * Closed doors block vision cones and physical movement.
 */
public final class InteractiveDoor {
    // === Door Configuration and State ===
    private final int id;
    private final String name;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final boolean horizontal;
    private boolean open;
    private double openProgress; // 0.0 = fully closed, 1.0 = fully open
    private double autoCloseTimer;
    private int swingDirection = 1;

    // === Constructors ===
    public InteractiveDoor(int id, String name, int x, int y, int width, int height, boolean horizontal) {
        this.id = id;
        this.name = name != null ? name : "Museum Door";
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.horizontal = horizontal;
        this.open = false;
        this.openProgress = 0.0;
    }

    // === Door Update ===
    public void update(double dt, boolean actorInsideDoorway) {
        double target = open ? 1.0 : 0.0;
        if (openProgress < target) {
            openProgress = Math.min(target, openProgress + dt * 4.5);
        } else if (openProgress > target) {
            openProgress = Math.max(target, openProgress - dt * 3.5);
        }

        if (open && autoCloseTimer > 0) {
            autoCloseTimer -= dt;
            if (autoCloseTimer <= 0 && !actorInsideDoorway) {
                close();
            }
        }
    }

    // === Door Queries ===
    public boolean isBlockingMovement() {
        return openProgress < 0.65;
    }

    public boolean isBlockingVision() {
        return openProgress < 0.40;
    }

    public boolean isOpen() {
        return open;
    }

    public double getOpenProgress() {
        return openProgress;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isHorizontal() {
        return horizontal;
    }

    public int getSwingDirection() {
        return swingDirection;
    }

    public void setSwingDirection(int dir) {
        this.swingDirection = dir >= 0 ? 1 : -1;
    }

    public Rectangle getClosedBounds() {
        return new Rectangle(x, y, width, height);
    }

    public Rectangle getInteractionZone() {
        int padding = 22;
        return new Rectangle(x - padding, y - padding, width + padding * 2, height + padding * 2);
    }

    // === Door Actions ===
    public void open(boolean slam) {
        this.open = true;
        this.autoCloseTimer = 9.0;
        if (slam) {
            this.openProgress = 1.0;
        }
    }

    public void close() {
        this.open = false;
        this.autoCloseTimer = 0.0;
    }

    public void toggle(boolean slam) {
        if (open) {
            close();
        } else {
            open(slam);
        }
    }

    // === Configuration Data ===
    public static final class Data {
        private final int id;
        private final String name;
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final boolean horizontal;

        public Data(int id, String name, int x, int y, int width, int height, boolean horizontal) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.horizontal = horizontal;
        }

        public InteractiveDoor createDoor() {
            return new InteractiveDoor(id, name, x, y, width, height, horizontal);
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public int getX() { return x; }
        public int getY() { return y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public boolean isHorizontal() { return horizontal; }
    }
}
