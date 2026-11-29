package jraffic.model;

import java.util.EnumMap;
import java.util.Map;

/** One incoming lane of the junction, including its three route paths. */
public final class Approach {

    private final Direction direction;
    private final Vec2 spawn;
    private final Vec2 entry;
    private final double laneLength;
    private final Map<Route, RoutePath> paths;
    private final Map<Route, Double> crossingLengths;

    public Approach(Direction direction,
                    Vec2 spawn,
                    Vec2 entry,
                    double laneLength,
                    Map<Route, RoutePath> paths,
                    Map<Route, Double> crossingLengths) {
        this.direction = direction;
        this.spawn = spawn;
        this.entry = entry;
        this.laneLength = laneLength;
        this.paths = new EnumMap<>(paths);
        this.crossingLengths = new EnumMap<>(crossingLengths);
    }

    public Direction direction() {
        return direction;
    }

    /** Centre of the spawn point at the edge of the map. */
    public Vec2 spawn() {
        return spawn;
    }

    /** Point where the lane meets the intersection (the stop line). */
    public Vec2 entry() {
        return entry;
    }

    /** Distance from spawn to the stop line. */
    public double laneLength() {
        return laneLength;
    }

    public RoutePath path(Route route) {
        return paths.get(route);
    }

    /** Length of the part of the route that lies inside the intersection. */
    public double crossingLength(Route route) {
        return crossingLengths.get(route);
    }

    /** Position of this approach's traffic light, just outside the road. */
    public Vec2 lightPosition() {
        return entry.sub(direction.forward().mul(35.0)).add(direction.right().mul(45.0));
    }
}
