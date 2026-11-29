package jraffic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The vehicles belonging to one incoming lane, ordered front to back. */
public final class Lane {

    private final Direction origin;
    private final TrafficLight light = new TrafficLight();
    private final List<Vehicle> vehicles = new ArrayList<>();
    private double lastSpawnTime = Double.NEGATIVE_INFINITY;

    public Lane(Direction origin) {
        this.origin = origin;
    }

    public Direction origin() {
        return origin;
    }

    public TrafficLight light() {
        return light;
    }

    public void add(Vehicle vehicle) {
        vehicles.add(vehicle);
        sort();
    }

    public void sort() {
        vehicles.sort(Comparator.comparingDouble(Vehicle::distance).reversed());
    }

    public List<Vehicle> vehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public int size() {
        return vehicles.size();
    }

    /** Cars that have not crossed the stop line yet. */
    public int queueCount() {
        int count = 0;
        for (Vehicle vehicle : vehicles) {
            if (!vehicle.committed()) {
                count++;
            }
        }
        return count;
    }

    /** Distance of the car nearest to the spawn point, or +infinity when empty. */
    public double rearmostDistance() {
        double minimum = Double.POSITIVE_INFINITY;
        for (Vehicle vehicle : vehicles) {
            minimum = Math.min(minimum, vehicle.distance());
        }
        return minimum;
    }

    public double lastSpawnTime() {
        return lastSpawnTime;
    }

    public void setLastSpawnTime(double time) {
        this.lastSpawnTime = time;
    }

    public void removeExited() {
        vehicles.removeIf(Vehicle::hasExited);
    }
}
