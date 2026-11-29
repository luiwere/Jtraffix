package jraffic.sim;

import jraffic.model.Direction;
import jraffic.model.IntersectionGeometry;
import jraffic.model.Route;
import jraffic.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationTest {

    @Test
    void spawnRejectsACarThatWouldBeTooClose() {
        Simulation simulation = new Simulation(1L);

        assertTrue(simulation.spawn(Direction.NORTH, Route.STRAIGHT));
        assertFalse(simulation.spawn(Direction.NORTH, Route.STRAIGHT),
                "a second car must not spawn on top of the first one");

        for (int i = 0; i < 60; i++) {
            simulation.update(0.02);
        }

        assertTrue(simulation.spawn(Direction.NORTH, Route.STRAIGHT),
                "once the first car has moved away a new car may spawn");
    }

    @Test
    void carsNeverOverlapOnTheApproachLanes() {
        Simulation simulation = new Simulation(42L);

        for (int step = 0; step < 6000; step++) {
            if (step % 20 == 0) {
                Direction direction = Direction.values()[(step / 20) % Direction.values().length];
                simulation.spawnRandom(direction);
            }
            simulation.update(1.0 / 60.0);

            for (Direction direction : Direction.values()) {
                List<Vehicle> lane = simulation.lane(direction).vehicles();
                for (int i = 1; i < lane.size(); i++) {
                    Vehicle ahead = lane.get(i - 1);
                    Vehicle behind = lane.get(i);
                    double gap = (ahead.distance() - ahead.length() / 2.0)
                            - (behind.distance() + behind.length() / 2.0);
                    assertTrue(gap >= IntersectionGeometry.SAFETY_GAP - 1e-6,
                            "unsafe gap on " + direction + " lane: " + gap);
                }
            }
        }
    }

    @Test
    void carsNeverComeCloseToEachOther() {
        Simulation simulation = new Simulation(123L);
        simulation.setAutoTraffic(true);

        for (int step = 0; step < 12000; step++) {
            simulation.update(1.0 / 60.0);
            List<Vehicle> vehicles = simulation.vehicles();
            for (int i = 0; i < vehicles.size(); i++) {
                for (int j = i + 1; j < vehicles.size(); j++) {
                    double distance = vehicles.get(i).position()
                            .distance(vehicles.get(j).position());
                    assertTrue(distance > 20.0,
                            "cars came too close: " + distance + " at step " + step);
                }
            }
            for (Direction direction : Direction.values()) {
                assertTrue(simulation.lane(direction).queueCount() <= simulation.laneCapacity(),
                        "lane " + direction + " exceeded its capacity");
            }
        }
    }

    @Test
    void junctionIsNeverOccupiedByTwoApproachesAtOnce() {
        Simulation simulation = new Simulation(7L);

        for (int step = 0; step < 4000; step++) {
            if (step % 25 == 0) {
                simulation.spawnRandom(Direction.values()[(step / 25) % Direction.values().length]);
            }
            simulation.update(1.0 / 60.0);

            int greenCount = 0;
            for (Direction direction : Direction.values()) {
                if (simulation.lane(direction).light().isGreen()) {
                    greenCount++;
                }
            }
            assertTrue(greenCount <= 1, "more than one approach has a green light");
        }
    }
}
