package jraffic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * An immutable polyline/arc path. Distances are measured in simulation units
 * from the start of the path (the spawn point).
 */
public final class RoutePath {

    private final List<Segment> segments;
    private final double[] cumulativeEnds;
    private final double totalLength;

    private RoutePath(List<Segment> segments) {
        if (segments.isEmpty()) {
            throw new IllegalArgumentException("A route path needs at least one segment");
        }
        this.segments = List.copyOf(segments);
        this.cumulativeEnds = new double[segments.size()];
        double sum = 0.0;
        for (int i = 0; i < segments.size(); i++) {
            sum += segments.get(i).length();
            cumulativeEnds[i] = sum;
        }
        this.totalLength = sum;
    }

    public static Builder builder() {
        return new Builder();
    }

    public double totalLength() {
        return totalLength;
    }

    public Vec2 pointAt(double distance) {
        double clamped = clamp(distance);
        int index = segmentIndex(clamped);
        double local = clamped - startOf(index);
        return segments.get(index).pointAt(local);
    }

    public double headingAt(double distance) {
        double clamped = clamp(distance);
        int index = segmentIndex(clamped);
        double local = clamped - startOf(index);
        return segments.get(index).headingAt(local);
    }

    private double clamp(double distance) {
        if (distance <= 0.0) {
            return 0.0;
        }
        if (distance >= totalLength) {
            return totalLength;
        }
        return distance;
    }

    private double startOf(int index) {
        return index == 0 ? 0.0 : cumulativeEnds[index - 1];
    }

    private int segmentIndex(double distance) {
        int low = 0;
        int high = cumulativeEnds.length - 1;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (distance <= cumulativeEnds[middle]) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        return low;
    }

    /** Fluent builder used by the geometry factory. */
    public static final class Builder {
        private final List<Segment> segments = new ArrayList<>();

        public Builder line(Vec2 from, Vec2 to) {
            if (from.distance(to) > 1e-9) {
                segments.add(new LineSegment(from, to));
            }
            return this;
        }

        public Builder arc(Vec2 center, double radius, double startAngle, double sweepAngle) {
            if (radius * Math.abs(sweepAngle) > 1e-9) {
                segments.add(new ArcSegment(center, radius, startAngle, sweepAngle));
            }
            return this;
        }

        public RoutePath build() {
            return new RoutePath(segments);
        }
    }

    private interface Segment {
        double length();

        Vec2 pointAt(double localDistance);

        double headingAt(double localDistance);
    }

    private static final class LineSegment implements Segment {
        private final Vec2 from;
        private final Vec2 to;
        private final double length;
        private final double heading;

        private LineSegment(Vec2 from, Vec2 to) {
            this.from = from;
            this.to = to;
            this.length = from.distance(to);
            this.heading = to.sub(from).angle();
        }

        @Override
        public double length() {
            return length;
        }

        @Override
        public Vec2 pointAt(double localDistance) {
            double ratio = length == 0.0 ? 0.0 : localDistance / length;
            return from.add(to.sub(from).mul(ratio));
        }

        @Override
        public double headingAt(double localDistance) {
            return heading;
        }
    }

    private static final class ArcSegment implements Segment {
        private final Vec2 center;
        private final double radius;
        private final double startAngle;
        private final double sweepAngle;
        private final double length;
        private final double sweepSign;

        private ArcSegment(Vec2 center, double radius, double startAngle, double sweepAngle) {
            this.center = center;
            this.radius = radius;
            this.startAngle = startAngle;
            this.sweepAngle = sweepAngle;
            this.length = radius * Math.abs(sweepAngle);
            this.sweepSign = Math.signum(sweepAngle);
        }

        @Override
        public double length() {
            return length;
        }

        @Override
        public Vec2 pointAt(double localDistance) {
            double ratio = length == 0.0 ? 0.0 : localDistance / length;
            double angle = startAngle + sweepAngle * ratio;
            return center.add(new Vec2(Math.cos(angle), Math.sin(angle)).mul(radius));
        }

        @Override
        public double headingAt(double localDistance) {
            double ratio = length == 0.0 ? 0.0 : localDistance / length;
            double angle = startAngle + sweepAngle * ratio;
            // Derivative of the circle, reversed when the sweep is negative.
            Vec2 tangent = new Vec2(-Math.sin(angle), Math.cos(angle)).mul(sweepSign);
            return tangent.angle();
        }
    }
}
