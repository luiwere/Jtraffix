package jraffic.model;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Static geometry of the two crossing roads. The map is a 900 x 900 square,
 * the junction is centred at (450, 450) and each direction has one 60 px lane.
 */
public final class IntersectionGeometry {

    public static final double CENTER_X = 450.0;
    public static final double CENTER_Y = 450.0;
    public static final double ROAD_HALF = 60.0;
    public static final double LANE_OFFSET = 30.0;
    public static final double LANE_LENGTH = CENTER_X - ROAD_HALF;

    public static final double VEHICLE_LENGTH = 34.0;
    public static final double VEHICLE_WIDTH = 20.0;
    public static final double SAFETY_GAP = 18.0;

    public static final Vec2 CENTER = new Vec2(CENTER_X, CENTER_Y);

    private final Map<Direction, Approach> approaches = new EnumMap<>(Direction.class);

    public IntersectionGeometry() {
        for (Direction direction : Direction.values()) {
            approaches.put(direction, buildApproach(direction));
        }
    }

    public Approach approach(Direction direction) {
        return approaches.get(direction);
    }

    public Collection<Approach> approaches() {
        return Collections.unmodifiableCollection(approaches.values());
    }

    public double laneLength() {
        return LANE_LENGTH;
    }

    /**
     * Dynamic congestion rule:
     * capacity = floor(lane_length / (vehicle_length + safety_gap)).
     */
    public int laneCapacity() {
        return (int) Math.floor(LANE_LENGTH / (VEHICLE_LENGTH + SAFETY_GAP));
    }

    private Approach buildApproach(Direction direction) {
        Vec2 forward = direction.forward();
        Vec2 right = direction.right();
        Vec2 laneBase = CENTER.add(right.mul(LANE_OFFSET));
        Vec2 entry = laneBase.sub(forward.mul(ROAD_HALF));
        Vec2 spawn = laneBase.sub(forward.mul(ROAD_HALF + LANE_LENGTH));

        Map<Route, RoutePath> paths = new EnumMap<>(Route.class);
        Map<Route, Double> crossingLengths = new EnumMap<>(Route.class);

        for (Route route : Route.values()) {
            RoutePath path = buildPath(direction, route, spawn, entry);
            paths.put(route, path);
            crossingLengths.put(route, path.totalLength() - 2.0 * LANE_LENGTH);
        }

        return new Approach(direction, spawn, entry, LANE_LENGTH, paths, crossingLengths);
    }

    private RoutePath buildPath(Direction direction, Route route, Vec2 spawn, Vec2 entry) {
        Vec2 forward = direction.forward();
        Vec2 right = direction.right();
        RoutePath.Builder builder = RoutePath.builder().line(spawn, entry);

        switch (route) {
            case STRAIGHT -> {
                Vec2 exit = entry.add(forward.mul(2.0 * ROAD_HALF));
                builder.line(entry, exit);
                builder.line(exit, exit.add(forward.mul(LANE_LENGTH)));
            }
            case RIGHT -> {
                Vec2 arcCenter = CENTER.add(right.mul(ROAD_HALF)).sub(forward.mul(ROAD_HALF));
                double radius = ROAD_HALF - LANE_OFFSET;
                double startAngle = entry.sub(arcCenter).angle();
                Vec2 exit = CENTER.sub(forward.mul(LANE_OFFSET)).add(right.mul(ROAD_HALF));
                builder.arc(arcCenter, radius, startAngle, Math.PI / 2.0);
                builder.line(exit, exit.add(right.mul(LANE_LENGTH)));
            }
            case LEFT -> {
                Vec2 arcCenter = CENTER.sub(right.mul(ROAD_HALF)).sub(forward.mul(ROAD_HALF));
                double radius = ROAD_HALF + LANE_OFFSET;
                double startAngle = entry.sub(arcCenter).angle();
                Vec2 exit = CENTER.add(forward.mul(LANE_OFFSET)).sub(right.mul(ROAD_HALF));
                builder.arc(arcCenter, radius, startAngle, -Math.PI / 2.0);
                builder.line(exit, exit.sub(right.mul(LANE_LENGTH)));
            }
        }

        return builder.build();
    }
}
