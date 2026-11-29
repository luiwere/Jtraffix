package jraffic.model;

/** A single car travelling along one immutable route. */
public final class Vehicle {

    private final long id;
    private final Direction origin;
    private final Route route;
    private final RoutePath path;
    private final double length;
    private final double speed;
    private final double entryDistance;
    private final double intersectionEndDistance;

    private double distance;
    private boolean committed;

    public Vehicle(long id,
                   Direction origin,
                   Route route,
                   RoutePath path,
                   double entryDistance,
                   double crossingLength,
                   double length,
                   double speed) {
        this.id = id;
        this.origin = origin;
        this.route = route;
        this.path = path;
        this.length = length;
        this.speed = speed;
        this.entryDistance = entryDistance;
        this.intersectionEndDistance = entryDistance + crossingLength;
        this.distance = length / 2.0;
    }

    public long id() {
        return id;
    }

    public Direction origin() {
        return origin;
    }

    public Route route() {
        return route;
    }

    public RoutePath path() {
        return path;
    }

    public double length() {
        return length;
    }

    public double speed() {
        return speed;
    }

    /** Distance of the vehicle centre from the start of its path. */
    public double distance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public boolean committed() {
        return committed;
    }

    public void setCommitted(boolean committed) {
        this.committed = committed;
    }

    public Vec2 position() {
        return path.pointAt(distance);
    }

    public double heading() {
        return path.headingAt(distance);
    }

    /** True while any part of the car overlaps the intersection box. */
    public boolean inIntersection() {
        return distance + length / 2.0 > entryDistance
                && distance - length / 2.0 < intersectionEndDistance;
    }

    public boolean hasExited() {
        return distance - length / 2.0 > path.totalLength();
    }
}
