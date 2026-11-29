package jraffic.sim;

import jraffic.model.Direction;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrafficLightControllerTest {

    private Map<Direction, Integer> emptyQueues() {
        Map<Direction, Integer> queues = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            queues.put(direction, 0);
        }
        return queues;
    }

    private int greenCount(TrafficLightController controller) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (controller.light(direction).isGreen()) {
                count++;
            }
        }
        return count;
    }

    @Test
    void startsWithOneGreenAndNeverShowsTwoGreens() {
        TrafficLightController controller = new TrafficLightController();
        Map<Direction, Integer> queues = emptyQueues();

        for (int step = 0; step < 2000; step++) {
            controller.update(0.05, queues, 7, false);
            assertTrue(greenCount(controller) <= 1);
            if (controller.phase() == TrafficLightController.Phase.GREEN) {
                assertEquals(1, greenCount(controller));
            } else {
                assertEquals(0, greenCount(controller));
            }
        }
    }

    @Test
    void congestedLaneIsSelectedNext() {
        TrafficLightController controller = new TrafficLightController();
        Map<Direction, Integer> queues = emptyQueues();
        queues.put(Direction.SOUTH, 7);

        controller.update(0.1, queues, 7, false);

        assertEquals(TrafficLightController.Phase.GREEN, controller.phase());
        assertEquals(Direction.SOUTH, controller.activeDirection());
    }

    @Test
    void fullLaneExtendsGreenToTheMaximum() {
        TrafficLightController controller = new TrafficLightController();
        Map<Direction, Integer> queues = emptyQueues();
        queues.put(Direction.NORTH, 7);

        controller.update(0.1, queues, 7, false);

        assertEquals(Direction.NORTH, controller.activeDirection());
        assertEquals(TrafficLightController.MAX_GREEN, controller.greenDuration(), 1e-9);
    }

    @Test
    void allRedIsExtendedWhileTheJunctionIsOccupied() {
        TrafficLightController controller = new TrafficLightController();
        Map<Direction, Integer> queues = emptyQueues();

        controller.update(0.1, queues, 7, false);
        assertEquals(TrafficLightController.Phase.GREEN, controller.phase());

        controller.update(20.0, queues, 7, true);
        assertEquals(TrafficLightController.Phase.ALL_RED, controller.phase());

        controller.update(10.0, queues, 7, true);
        assertEquals(TrafficLightController.Phase.ALL_RED, controller.phase());

        controller.update(0.1, queues, 7, false);
        assertEquals(TrafficLightController.Phase.GREEN, controller.phase());
    }
}
