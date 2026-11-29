package jraffic.sim;

import jraffic.model.Direction;
import jraffic.model.TrafficLight;

import java.util.EnumMap;
import java.util.Map;

/**
 * Adaptive, collision-safe light controller.
 *
 * <p>Only one approach is green at a time, so left turns can never meet
 * oncoming traffic. An all-red clearance interval separates phases, and the
 * interval is extended while any car is still inside the junction.</p>
 *
 * <p>Green time adapts to the queue: a congested lane gets up to
 * {@link #MAX_GREEN} seconds. When choosing the next lane, queue pressure and
 * waiting time are combined so that a busy lane is served quickly without
 * starving the others.</p>
 */
public final class TrafficLightController {

    public enum Phase {
        ALL_RED,
        GREEN
    }

    public static final double MIN_GREEN = 4.0;
    public static final double BASE_GREEN = 5.5;
    public static final double MAX_GREEN = 12.0;
    public static final double CLEARANCE = 2.0;

    private static final double WAITING_WEIGHT = 0.15;
    private static final double CONGESTION_BONUS = 100.0;

    private final Map<Direction, TrafficLight> lights = new EnumMap<>(Direction.class);
    private final Map<Direction, Double> waiting = new EnumMap<>(Direction.class);

    private Phase phase = Phase.ALL_RED;
    private Direction active = Direction.NORTH;
    private double phaseTime = CLEARANCE;
    private double greenDuration = BASE_GREEN;

    public TrafficLightController() {
        this(null);
    }

    /**
     * @param sharedLights lights owned by the lanes, or {@code null} to create
     *                     private lights (useful in isolated tests)
     */
    public TrafficLightController(Map<Direction, TrafficLight> sharedLights) {
        for (Direction direction : Direction.values()) {
            TrafficLight light = sharedLights == null ? null : sharedLights.get(direction);
            lights.put(direction, light != null ? light : new TrafficLight());
            waiting.put(direction, 0.0);
        }
    }

    public void update(double deltaSeconds,
                       Map<Direction, Integer> queues,
                       int capacity,
                       boolean intersectionOccupied) {
        if (deltaSeconds <= 0.0) {
            return;
        }

        for (Direction direction : Direction.values()) {
            if (phase == Phase.GREEN && direction == active) {
                waiting.put(direction, 0.0);
            } else {
                waiting.merge(direction, deltaSeconds, Double::sum);
            }
        }
        phaseTime += deltaSeconds;

        if (phase == Phase.GREEN) {
            int queue = queues.getOrDefault(active, 0);
            if (queue >= capacity) {
                // Dynamic congestion rule: keep the green while the lane is full.
                greenDuration = Math.max(greenDuration, MAX_GREEN);
            }
            boolean empty = queue == 0;
            if (phaseTime >= greenDuration || (empty && phaseTime >= MIN_GREEN)) {
                beginAllRed();
            }
        } else if (phaseTime >= CLEARANCE && !intersectionOccupied) {
            Direction next = selectNext(queues, capacity);
            beginGreen(next, queues.getOrDefault(next, 0), capacity);
        }
    }

    private void beginAllRed() {
        phase = Phase.ALL_RED;
        phaseTime = 0.0;
        for (TrafficLight light : lights.values()) {
            light.setState(TrafficLight.State.RED);
        }
    }

    private void beginGreen(Direction next, int queue, int capacity) {
        phase = Phase.GREEN;
        phaseTime = 0.0;
        active = next;
        waiting.put(next, 0.0);
        for (Map.Entry<Direction, TrafficLight> entry : lights.entrySet()) {
            entry.getValue().setState(entry.getKey() == next
                    ? TrafficLight.State.GREEN
                    : TrafficLight.State.RED);
        }
        greenDuration = computeGreenDuration(queue, capacity);
    }

    private Direction selectNext(Map<Direction, Integer> queues, int capacity) {
        Direction best = Direction.NORTH;
        double bestScore = Double.NEGATIVE_INFINITY;
        int safeCapacity = Math.max(1, capacity);

        for (Direction direction : Direction.values()) {
            int queue = queues.getOrDefault(direction, 0);
            double score = (double) queue / safeCapacity
                    + waiting.get(direction) * WAITING_WEIGHT;
            if (queue >= capacity) {
                score += CONGESTION_BONUS;
            }
            if (score > bestScore) {
                bestScore = score;
                best = direction;
            }
        }
        return best;
    }

    private double computeGreenDuration(int queue, int capacity) {
        if (queue >= capacity) {
            return MAX_GREEN;
        }
        return Math.max(MIN_GREEN,
                Math.min(MAX_GREEN, BASE_GREEN + 0.7 * queue));
    }

    public Phase phase() {
        return phase;
    }

    public Direction activeDirection() {
        return active;
    }

    public TrafficLight light(Direction direction) {
        return lights.get(direction);
    }

    public double phaseTime() {
        return phaseTime;
    }

    public double greenDuration() {
        return greenDuration;
    }

    public double waitingTime(Direction direction) {
        return waiting.get(direction);
    }

    /** Seconds until the current phase is allowed to change. */
    public double timeUntilChange() {
        if (phase == Phase.GREEN) {
            return Math.max(0.0, greenDuration - phaseTime);
        }
        return Math.max(0.0, CLEARANCE - phaseTime);
    }
}
