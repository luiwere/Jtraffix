package jraffic.model;

/**
 * The four approaches of the junction, named after the side of the map the
 * traffic starts on.
 */
public enum Direction {
    NORTH("North", new Vec2(0, 1), new Vec2(-1, 0)),
    SOUTH("South", new Vec2(0, -1), new Vec2(1, 0)),
    EAST("East", new Vec2(-1, 0), new Vec2(0, -1)),
    WEST("West", new Vec2(1, 0), new Vec2(0, 1));

    private final String label;
    private final Vec2 forward;
    private final Vec2 right;

    Direction(String label, Vec2 forward, Vec2 right) {
        this.label = label;
        this.forward = forward;
        this.right = right;
    }

    /** Human readable name used by the HUD. */
    public String label() {
        return label;
    }

    /** Unit vector pointing in the direction of travel on this approach. */
    public Vec2 forward() {
        return forward;
    }

    /** Unit vector pointing to the driver's right (screen coordinates). */
    public Vec2 right() {
        return right;
    }
}
