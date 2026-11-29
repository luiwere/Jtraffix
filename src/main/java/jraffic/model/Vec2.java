package jraffic.model;

/** Small immutable 2D vector used by the simulation model. */
public record Vec2(double x, double y) {

    public Vec2 add(Vec2 other) {
        return new Vec2(x + other.x, y + other.y);
    }

    public Vec2 sub(Vec2 other) {
        return new Vec2(x - other.x, y - other.y);
    }

    public Vec2 mul(double scale) {
        return new Vec2(x * scale, y * scale);
    }

    public double length() {
        return Math.hypot(x, y);
    }

    public double distance(Vec2 other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    public double angle() {
        return Math.atan2(y, x);
    }
}
