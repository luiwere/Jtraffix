package jraffic.sim;

import jraffic.model.Approach;
import jraffic.model.Direction;
import jraffic.model.IntersectionGeometry;
import jraffic.model.Lane;
import jraffic.model.Route;
import jraffic.model.RoutePath;
import jraffic.model.TrafficLight;
import jraffic.model.Vehicle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/** Headless simulation state: lanes, cars and the adaptive light controller. */
public final class Simulation {

    public static final double SPEED = 120.0;
    public static final double SPAWN_COOLDOWN = 0.25;
    public static final double AUTO_INTERVAL = 0.55;

    private final IntersectionGeometry geometry = new IntersectionGeometry();
    private final Map<Direction, Lane> lanes = new EnumMap<>(Direction.class);
    private final TrafficLightController controller;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final Random random;

    private long nextVehicleId = 1;
    private int totalSpawned;
    private double time;
    private boolean autoTraffic;
    private double autoTimer;
    private String lastSpawnMessage = "Press an arrow key to spawn a car";
    private double lastSpawnMessageTime = Double.NEGATIVE_INFINITY;

    public Simulation() {
        this(new Random());
    }

    public Simulation(long seed) {
        this(new Random(seed));
    }

    public Simulation(Random random) {
        this.random = Objects.requireNonNull(random);
        Map<Direction, TrafficLight> lights = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            Lane lane = new Lane(direction);
            lanes.put(direction, lane);
            lights.put(direction, lane.light());
        }
        this.controller = new TrafficLightController(lights);
    }

    public void update(double deltaSeconds) {
        double dt = Math.max(0.0, Math.min(deltaSeconds, 0.1));
        if (dt == 0.0) {
            return;
        }
        time += dt;

        Map<Direction, Integer> queues = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            queues.put(direction, lanes.get(direction).queueCount());
        }
        controller.update(dt, queues, geometry.laneCapacity(), intersectionOccupied());

        for (Lane lane : lanes.values()) {
            updateLane(lane, dt);
        }
        for (Lane lane : lanes.values()) {
            lane.removeExited();
        }
        vehicles.removeIf(Vehicle::hasExited);

        if (autoTraffic) {
            autoTimer += dt;
            if (autoTimer >= AUTO_INTERVAL) {
                autoTimer = 0.0;
                spawnRandom(randomDirection());
            }
        }
    }

    private void updateLane(Lane lane, double dt) {
        lane.sort();
        List<Vehicle> ordered = lane.vehicles();
        double stopDistance = geometry.laneLength()
                - IntersectionGeometry.VEHICLE_LENGTH / 2.0
                - 2.0;

        for (int index = 0; index < ordered.size(); index++) {
            Vehicle vehicle = ordered.get(index);
            double target = vehicle.distance() + vehicle.speed() * dt;

            if (vehicle.committed()) {
                vehicle.setDistance(target);
                continue;
            }

            double limit = target;
            if (lane.light().isRed()) {
                limit = Math.min(limit, stopDistance);
            }
            if (index > 0) {
                Vehicle leader = ordered.get(index - 1);
                double leaderLimit = leader.distance()
                        - leader.length() / 2.0
                        - IntersectionGeometry.SAFETY_GAP
                        - vehicle.length() / 2.0;
                limit = Math.min(limit, leaderLimit);
            }

            limit = Math.max(vehicle.distance(), limit);
            vehicle.setDistance(limit);

            if (vehicle.distance() + vehicle.length() / 2.0 >= geometry.laneLength()) {
                vehicle.setCommitted(true);
            }
        }
    }

    public boolean spawn(Direction origin, Route route) {
        Objects.requireNonNull(origin);
        Objects.requireNonNull(route);

        Lane lane = lanes.get(origin);
        double spawnCenter = IntersectionGeometry.VEHICLE_LENGTH / 2.0;
        double requiredRearDistance = spawnCenter
                + IntersectionGeometry.VEHICLE_LENGTH
                + IntersectionGeometry.SAFETY_GAP;

        if (lane.queueCount() >= geometry.laneCapacity()) {
            lastSpawnMessage = "Blocked: lane at capacity";
            lastSpawnMessageTime = time;
            return false;
        }
        if (time - lane.lastSpawnTime() < SPAWN_COOLDOWN
                || lane.rearmostDistance() < requiredRearDistance) {
            lastSpawnMessage = "Blocked: keep a safe gap";
            lastSpawnMessageTime = time;
            return false;
        }

        Approach approach = geometry.approach(origin);
        RoutePath path = approach.path(route);
        Vehicle vehicle = new Vehicle(
                nextVehicleId++,
                origin,
                route,
                path,
                geometry.laneLength(),
                approach.crossingLength(route),
                IntersectionGeometry.VEHICLE_LENGTH,
                SPEED);

        lane.add(vehicle);
        vehicles.add(vehicle);
        totalSpawned++;
        lane.setLastSpawnTime(time);
        lastSpawnMessage = "Spawned " + route.label().toLowerCase()
                + " from " + origin.label();
        lastSpawnMessageTime = time;
        return true;
    }

    public boolean spawnRandom(Direction origin) {
        return spawn(origin, randomRoute());
    }

    public boolean spawnRandom() {
        return spawnRandom(randomDirection());
    }

    public Route randomRoute() {
        double value = random.nextDouble();
        if (value < 0.50) {
            return Route.STRAIGHT;
        }
        if (value < 0.75) {
            return Route.LEFT;
        }
        return Route.RIGHT;
    }

    public Direction randomDirection() {
        Direction[] values = Direction.values();
        return values[random.nextInt(values.length)];
    }

    public boolean intersectionOccupied() {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.inIntersection()) {
                return true;
            }
        }
        return false;
    }

    public IntersectionGeometry geometry() {
        return geometry;
    }

    public Lane lane(Direction direction) {
        return lanes.get(direction);
    }

    public List<Vehicle> vehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public TrafficLightController controller() {
        return controller;
    }

    public double time() {
        return time;
    }

    public int totalSpawned() {
        return totalSpawned;
    }

    public int laneCapacity() {
        return geometry.laneCapacity();
    }

    public boolean autoTraffic() {
        return autoTraffic;
    }

    public void setAutoTraffic(boolean autoTraffic) {
        this.autoTraffic = autoTraffic;
        this.autoTimer = 0.0;
    }

    public void toggleAutoTraffic() {
        setAutoTraffic(!autoTraffic);
    }

    public String lastSpawnMessage() {
        return lastSpawnMessage;
    }

    public boolean spawnMessageFresh() {
        return time - lastSpawnMessageTime < 1.6;
    }
}
