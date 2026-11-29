package jraffic.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutePathTest {

    private final IntersectionGeometry geometry = new IntersectionGeometry();

    @Test
    void everyPathStartsAtSpawnAndEndsOnTheCorrectExitHeading() {
        for (Direction direction : Direction.values()) {
            Approach approach = geometry.approach(direction);
            for (Route route : Route.values()) {
                RoutePath path = approach.path(route);

                assertEquals(0.0, path.pointAt(0).distance(approach.spawn()), 1e-6,
                        direction + " " + route + " spawn");
                assertEquals(0.0, path.pointAt(approach.laneLength()).distance(approach.entry()), 1e-6,
                        direction + " " + route + " entry");

                Vec2 end = path.pointAt(path.totalLength());
                assertTrue(end.distance(IntersectionGeometry.CENTER) > 200.0,
                        direction + " " + route + " should leave the junction");

                double expectedHeading = switch (route) {
                    case STRAIGHT -> direction.forward().angle();
                    case RIGHT -> direction.right().angle();
                    case LEFT -> direction.right().mul(-1.0).angle();
                };
                assertAngleEquals(expectedHeading, path.headingAt(path.totalLength()),
                        direction + " " + route + " exit heading");
            }
        }
    }

    @Test
    void pathIsContinuousAtSegmentBoundaries() {
        for (Direction direction : Direction.values()) {
            Approach approach = geometry.approach(direction);
            for (Route route : Route.values()) {
                RoutePath path = approach.path(route);
                double exitBoundary = approach.laneLength() + approach.crossingLength(route);
                double[] boundaries = {0.0, approach.laneLength(), exitBoundary, path.totalLength()};

                for (double boundary : boundaries) {
                    double before = Math.max(0.0, boundary - 1e-6);
                    double after = Math.min(path.totalLength(), boundary + 1e-6);
                    assertTrue(path.pointAt(before).distance(path.pointAt(after)) < 1e-3,
                            direction + " " + route + " discontinuity at " + boundary);
                }
            }
        }
    }

    private static void assertAngleEquals(double expected, double actual, String message) {
        double difference = Math.atan2(Math.sin(expected - actual), Math.cos(expected - actual));
        assertEquals(0.0, difference, 1e-6, message);
    }

    @Test
    void capacityUsesTheRequiredFormula() {
        int expected = (int) Math.floor(IntersectionGeometry.LANE_LENGTH
                / (IntersectionGeometry.VEHICLE_LENGTH + IntersectionGeometry.SAFETY_GAP));
        assertEquals(expected, geometry.laneCapacity());
    }
}
