package jraffic.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import jraffic.model.Approach;
import jraffic.model.Direction;
import jraffic.model.IntersectionGeometry;
import jraffic.model.Lane;
import jraffic.model.Route;
import jraffic.model.Vec2;
import jraffic.model.Vehicle;
import jraffic.sim.Simulation;
import jraffic.sim.TrafficLightController;

/** Canvas renderer for the map and the side panel. */
public final class SimulationView {

    public static final double WIDTH = 1200.0;
    public static final double HEIGHT = 900.0;
    public static final double MAP_SIZE = 900.0;
    public static final double PANEL_X = MAP_SIZE;
    public static final double PANEL_WIDTH = WIDTH - MAP_SIZE;

    private static final Color BACKGROUND = Color.web("#11171a");
    private static final Color BLOCK = Color.web("#182226");
    private static final Color BLOCK_STROKE = Color.web("#213038");
    private static final Color SIDEWALK = Color.web("#3b454b");
    private static final Color ASPHALT = Color.web("#2a3136");
    private static final Color EDGE_LINE = Color.web("#69777d");
    private static final Color CENTER_LINE = Color.web("#d9b84a");
    private static final Color WHITE = Color.web("#e8edf0");
    private static final Color PANEL_BG = Color.web("#0d1215");
    private static final Color PANEL_LINE = Color.web("#1f2b31");
    private static final Color TEXT = Color.web("#e6edf0");
    private static final Color MUTED = Color.web("#8b9aa1");
    private static final Color ACCENT = Color.web("#56ccf2");
    private static final Color RED_ON = Color.web("#ff5252");
    private static final Color RED_OFF = Color.web("#171d20");
    private static final Color GREEN_ON = Color.web("#53ff9a");
    private static final Color GREEN_OFF = Color.web("#171d20");

    private static final Color STRAIGHT_COLOR = Color.web("#56ccf2");
    private static final Color LEFT_COLOR = Color.web("#f2c94c");
    private static final Color RIGHT_COLOR = Color.web("#bb6bd9");

    private static final Font TITLE_FONT = Font.font("SansSerif", FontWeight.BOLD, 38);
    private static final Font HEADING_FONT = Font.font("SansSerif", FontWeight.BOLD, 13);
    private static final Font BODY_FONT = Font.font("SansSerif", FontWeight.NORMAL, 12.5);
    private static final Font SMALL_FONT = Font.font("SansSerif", FontWeight.NORMAL, 10.5);
    private static final Font MONO_FONT = Font.font("Monospaced", FontWeight.NORMAL, 12);
    private static final Font KEY_FONT = Font.font("Monospaced", FontWeight.BOLD, 12);

    private final GraphicsContext gc;

    public SimulationView(Canvas canvas) {
        this.gc = canvas.getGraphicsContext2D();
    }

    public void render(Simulation simulation, boolean paused) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        gc.save();
        gc.beginPath();
        gc.rect(0, 0, MAP_SIZE, MAP_SIZE);
        gc.clip();

        drawCity();
        drawRoads();
        drawMarkings();
        drawStopLinesAndCrosswalks();
        drawLaneArrows();
        drawTrafficLights(simulation);
        drawVehicles(simulation);

        gc.setStroke(PANEL_LINE);
        gc.setLineWidth(1.0);
        gc.strokeRect(0.5, 0.5, MAP_SIZE - 1.0, MAP_SIZE - 1.0);
        gc.restore();

        drawPanel(simulation, paused);
    }

    private void drawCity() {
        drawQuadrant(0, 0);
        drawQuadrant(524, 0);
        drawQuadrant(0, 524);
        drawQuadrant(524, 524);
    }

    private void drawQuadrant(double originX, double originY) {
        double size = 156.0;
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 2; column++) {
                double x = originX + 24.0 + column * (size + 16.0);
                double y = originY + 24.0 + row * (size + 16.0);
                gc.setFill(BLOCK);
                gc.fillRoundRect(x, y, size, size, 10, 10);
                gc.setStroke(BLOCK_STROKE);
                gc.setLineWidth(1.0);
                gc.strokeRoundRect(x + 0.5, y + 0.5, size - 1.0, size - 1.0, 10, 10);

                gc.setFill(Color.web("#1f2d33"));
                gc.fillRoundRect(x + 22.0, y + 24.0, size - 44.0, 5.0, 2.5, 2.5);
                gc.fillRoundRect(x + 22.0, y + 38.0, size - 70.0, 5.0, 2.5, 2.5);
            }
        }
    }

    private void drawRoads() {
        double half = IntersectionGeometry.ROAD_HALF;
        double centerX = IntersectionGeometry.CENTER_X;
        double centerY = IntersectionGeometry.CENTER_Y;
        double sidewalk = 14.0;

        gc.setFill(SIDEWALK);
        gc.fillRect(0, centerY - half - sidewalk, MAP_SIZE, 2.0 * (half + sidewalk));
        gc.fillRect(centerX - half - sidewalk, 0, 2.0 * (half + sidewalk), MAP_SIZE);

        gc.setFill(ASPHALT);
        gc.fillRect(0, centerY - half, MAP_SIZE, 2.0 * half);
        gc.fillRect(centerX - half, 0, 2.0 * half, MAP_SIZE);

        gc.setStroke(Color.web("#3c474d"));
        gc.setLineWidth(1.0);
        gc.strokeLine(0, centerY - half + 0.5, MAP_SIZE, centerY - half + 0.5);
        gc.strokeLine(0, centerY + half - 0.5, MAP_SIZE, centerY + half - 0.5);
        gc.strokeLine(centerX - half + 0.5, 0, centerX - half + 0.5, MAP_SIZE);
        gc.strokeLine(centerX + half - 0.5, 0, centerX + half - 0.5, MAP_SIZE);
    }

    private void drawMarkings() {
        double half = IntersectionGeometry.ROAD_HALF;
        double centerX = IntersectionGeometry.CENTER_X;
        double centerY = IntersectionGeometry.CENTER_Y;

        gc.setLineCap(StrokeLineCap.BUTT);
        dashedLine(0, centerY, centerX - half, centerY);
        dashedLine(centerX + half, centerY, MAP_SIZE, centerY);
        dashedLine(centerX, 0, centerX, centerY - half);
        dashedLine(centerX, centerY + half, centerX, MAP_SIZE);

        gc.setStroke(EDGE_LINE);
        gc.setLineWidth(2.0);
        gc.strokeLine(0, centerY - half, centerX - half, centerY - half);
        gc.strokeLine(centerX + half, centerY - half, MAP_SIZE, centerY - half);
        gc.strokeLine(0, centerY + half, centerX - half, centerY + half);
        gc.strokeLine(centerX + half, centerY + half, MAP_SIZE, centerY + half);
        gc.strokeLine(centerX - half, 0, centerX - half, centerY - half);
        gc.strokeLine(centerX - half, centerY + half, centerX - half, MAP_SIZE);
        gc.strokeLine(centerX + half, 0, centerX + half, centerY - half);
        gc.strokeLine(centerX + half, centerY + half, centerX + half, MAP_SIZE);
    }

    private void dashedLine(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.hypot(dx, dy);
        if (length <= 0.0) {
            return;
        }
        double ux = dx / length;
        double uy = dy / length;
        gc.setStroke(CENTER_LINE);
        gc.setLineWidth(3.0);
        for (double distance = 0.0; distance < length; distance += 32.0) {
            double end = Math.min(distance + 18.0, length);
            gc.strokeLine(x1 + ux * distance, y1 + uy * distance,
                    x1 + ux * end, y1 + uy * end);
        }
    }

    private void drawStopLinesAndCrosswalks() {
        double half = IntersectionGeometry.ROAD_HALF;
        double centerX = IntersectionGeometry.CENTER_X;
        double centerY = IntersectionGeometry.CENTER_Y;

        gc.setFill(WHITE);
        gc.fillRect(centerX - half + 2.0, centerY - half - 4.0, half - 4.0, 4.0);
        gc.fillRect(centerX + 2.0, centerY + half, half - 4.0, 4.0);
        gc.fillRect(centerX - half - 4.0, centerY + 2.0, 4.0, half - 4.0);
        gc.fillRect(centerX + half, centerY - half + 2.0, 4.0, half - 4.0);

        gc.setFill(Color.rgb(232, 237, 240, 0.42));
        for (int i = 0; i < 4; i++) {
            gc.fillRect(centerX - half, centerY - half - 24.0 + i * 4.0, 2.0 * half, 2.0);
            gc.fillRect(centerX - half, centerY + half + 12.0 + i * 4.0, 2.0 * half, 2.0);
            gc.fillRect(centerX - half - 24.0 + i * 4.0, centerY - half, 2.0, 2.0 * half);
            gc.fillRect(centerX + half + 12.0 + i * 4.0, centerY - half, 2.0, 2.0 * half);
        }
    }

    private void drawLaneArrows() {
        drawLaneArrow(420.0, 300.0, Math.PI / 2.0);
        drawLaneArrow(480.0, 600.0, -Math.PI / 2.0);
        drawLaneArrow(300.0, 480.0, 0.0);
        drawLaneArrow(600.0, 420.0, Math.PI);
    }

    private void drawLaneArrow(double x, double y, double angle) {
        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(angle));
        gc.setFill(Color.rgb(232, 237, 240, 0.55));
        gc.fillRect(-18.0, -2.0, 24.0, 4.0);
        gc.fillPolygon(new double[]{6.0, 18.0, 6.0}, new double[]{-7.0, 0.0, 7.0}, 3);
        gc.restore();
    }

    private void drawTrafficLights(Simulation simulation) {
        for (Direction direction : Direction.values()) {
            Approach approach = simulation.geometry().approach(direction);
            Vec2 position = approach.lightPosition();
            boolean green = simulation.lane(direction).light().isGreen();

            gc.setFill(green ? Color.rgb(83, 255, 154, 0.10) : Color.rgb(255, 82, 82, 0.10));
            gc.fillOval(position.x() - 20.0, position.y() - 26.0, 40.0, 52.0);

            gc.setFill(Color.web("#0a0e10"));
            gc.fillRoundRect(position.x() - 11.0, position.y() - 20.0, 22.0, 40.0, 7.0, 7.0);
            gc.setStroke(Color.web("#46545b"));
            gc.setLineWidth(1.0);
            gc.strokeRoundRect(position.x() - 11.5, position.y() - 20.5, 23.0, 41.0, 7.0, 7.0);

            drawLamp(position.x(), position.y() - 9.0, 6.2, !green, RED_ON, RED_OFF);
            drawLamp(position.x(), position.y() + 9.0, 6.2, green, GREEN_ON, GREEN_OFF);
        }
    }

    private void drawLamp(double x, double y, double radius,
                          boolean on, Color onColor, Color offColor) {
        if (on) {
            gc.setFill(onColor.deriveColor(0.0, 1.0, 1.0, 0.22));
            gc.fillOval(x - radius - 4.0, y - radius - 4.0,
                    2.0 * radius + 8.0, 2.0 * radius + 8.0);
        }
        gc.setFill(on ? onColor : offColor);
        gc.fillOval(x - radius, y - radius, 2.0 * radius, 2.0 * radius);
    }

    private void drawVehicles(Simulation simulation) {
        for (Vehicle vehicle : simulation.vehicles()) {
            Vec2 position = vehicle.position();
            if (position.x() < -30.0 || position.x() > MAP_SIZE + 30.0
                    || position.y() < -30.0 || position.y() > MAP_SIZE + 30.0) {
                continue;
            }
            drawCar(position.x(), position.y(), vehicle.heading(), routeColor(vehicle.route()));
        }
    }

    private void drawCar(double x, double y, double heading, Color color) {
        double length = IntersectionGeometry.VEHICLE_LENGTH;
        double width = IntersectionGeometry.VEHICLE_WIDTH;

        gc.save();
        gc.translate(x, y);
        gc.rotate(Math.toDegrees(heading));

        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillRoundRect(-length / 2.0 + 2.0, -width / 2.0 + 3.0,
                length, width, 8.0, 8.0);

        gc.setFill(color);
        gc.fillRoundRect(-length / 2.0, -width / 2.0, length, width, 8.0, 8.0);
        gc.setStroke(color.deriveColor(0.0, 1.0, 0.55, 1.0));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(-length / 2.0, -width / 2.0, length, width, 8.0, 8.0);

        gc.setFill(Color.rgb(225, 242, 250, 0.75));
        gc.fillRoundRect(2.0, -width / 2.0 + 3.0, 8.0, width - 6.0, 3.0, 3.0);
        gc.setFill(Color.rgb(225, 242, 250, 0.30));
        gc.fillRoundRect(-12.0, -width / 2.0 + 4.0, 5.0, width - 8.0, 2.0, 2.0);

        gc.setFill(Color.web("#fff4c2"));
        gc.fillOval(length / 2.0 - 5.0, -width / 2.0 + 3.0, 4.0, 4.0);
        gc.fillOval(length / 2.0 - 5.0, width / 2.0 - 7.0, 4.0, 4.0);

        gc.setFill(Color.web("#ff5a5a"));
        gc.fillOval(-length / 2.0 + 1.0, -width / 2.0 + 3.0, 3.0, 3.0);
        gc.fillOval(-length / 2.0 + 1.0, width / 2.0 - 6.0, 3.0, 3.0);

        gc.setFill(Color.web("#101416"));
        gc.fillRoundRect(-11.0, -width / 2.0 - 2.0, 8.0, 3.0, 2.0, 2.0);
        gc.fillRoundRect(4.0, -width / 2.0 - 2.0, 8.0, 3.0, 2.0, 2.0);
        gc.fillRoundRect(-11.0, width / 2.0 - 1.0, 8.0, 3.0, 2.0, 2.0);
        gc.fillRoundRect(4.0, width / 2.0 - 1.0, 8.0, 3.0, 2.0, 2.0);

        gc.restore();
    }

    private Color routeColor(Route route) {
        return switch (route) {
            case STRAIGHT -> STRAIGHT_COLOR;
            case LEFT -> LEFT_COLOR;
            case RIGHT -> RIGHT_COLOR;
        };
    }

    private void drawPanel(Simulation simulation, boolean paused) {
        gc.setFill(PANEL_BG);
        gc.fillRect(PANEL_X, 0.0, PANEL_WIDTH, HEIGHT);
        gc.setFill(ACCENT);
        gc.fillRect(PANEL_X, 0.0, 4.0, HEIGHT);
        gc.setStroke(PANEL_LINE);
        gc.setLineWidth(1.0);
        gc.strokeLine(PANEL_X + 0.5, 0.0, PANEL_X + 0.5, HEIGHT);

        double x = PANEL_X + 28.0;
        double right = WIDTH - 28.0;

        text("jraffic", x, 56.0, TITLE_FONT, TEXT);
        text("adaptive intersection", x, 78.0, BODY_FONT, MUTED);
        if (paused) {
            text("PAUSED", right, 78.0, HEADING_FONT, LEFT_COLOR, TextAlignment.RIGHT);
        }
        divider(96.0);

        drawStatus(simulation, x, right);
        divider(238.0);
        drawApproaches(simulation, x, right);
        divider(474.0);
        drawLegend(x, right);
        divider(598.0);
        drawControls(x);

        String message = simulation.lastSpawnMessage();
        Color messageColor = !simulation.spawnMessageFresh()
                ? MUTED
                : (message.startsWith("Spawned") ? GREEN_ON : RED_ON);
        text(message, x, 834.0, SMALL_FONT, messageColor);

        text("capacity = floor(390 / (34 + 18)) = " + simulation.laneCapacity(),
                x, 858.0, SMALL_FONT, MUTED);
        text("Zone01 Kisumu  ·  piscine-java", x, 882.0, SMALL_FONT,
                Color.web("#53656d"));
    }

    private void drawStatus(Simulation simulation, double x, double right) {
        TrafficLightController controller = simulation.controller();
        boolean greenPhase = controller.phase() == TrafficLightController.Phase.GREEN;
        String phaseText = greenPhase
                ? "GREEN · " + controller.activeDirection().label()
                : "ALL RED · clearance";
        Color phaseColor = greenPhase ? GREEN_ON : RED_ON;

        text("STATUS", x, 118.0, HEADING_FONT, MUTED);
        text("LIGHT", x, 142.0, SMALL_FONT, MUTED);
        text(phaseText, x + 52.0, 142.0, HEADING_FONT, phaseColor);

        double duration = greenPhase
                ? controller.greenDuration()
                : TrafficLightController.CLEARANCE;
        double progress = Math.min(1.0, controller.phaseTime() / Math.max(0.001, duration));
        double barWidth = right - x;
        gc.setFill(Color.web("#223036"));
        gc.fillRoundRect(x, 154.0, barWidth, 6.0, 3.0, 3.0);
        gc.setFill(phaseColor);
        gc.fillRoundRect(x, 154.0, barWidth * progress, 6.0, 3.0, 3.0);

        text("LANE CAPACITY", x, 182.0, SMALL_FONT, MUTED);
        text(String.valueOf(simulation.laneCapacity()), right, 182.0,
                MONO_FONT, TEXT, TextAlignment.RIGHT);
        text("CARS ON ROAD", x, 202.0, SMALL_FONT, MUTED);
        text(simulation.vehicles().size() + " / " + simulation.totalSpawned() + " spawned",
                right, 202.0, MONO_FONT, TEXT, TextAlignment.RIGHT);
        text("AUTO TRAFFIC", x, 222.0, SMALL_FONT, MUTED);
        text(simulation.autoTraffic() ? "ON" : "OFF", right, 222.0,
                MONO_FONT, simulation.autoTraffic() ? GREEN_ON : MUTED, TextAlignment.RIGHT);
    }

    private void drawApproaches(Simulation simulation, double x, double right) {
        text("APPROACHES", x, 262.0, HEADING_FONT, MUTED);
        double rowY = 292.0;
        double barWidth = right - x;

        for (Direction direction : Direction.values()) {
            Lane lane = simulation.lane(direction);
            int queue = lane.queueCount();
            int capacity = simulation.laneCapacity();
            boolean green = lane.light().isGreen();

            text(direction.label(), x, rowY, HEADING_FONT, TEXT);
            gc.setFill(green ? GREEN_ON : RED_ON);
            gc.fillOval(x + 92.0, rowY - 10.0, 9.0, 9.0);

            boolean congested = queue >= capacity;
            boolean busy = queue >= capacity * 0.7;
            Color queueColor = congested ? RED_ON : (busy ? LEFT_COLOR : MUTED);
            text(queue + " / " + capacity, right, rowY, MONO_FONT,
                    queueColor, TextAlignment.RIGHT);

            double ratio = Math.min(1.0, (double) queue / Math.max(1, capacity));
            Color barColor = congested ? RED_ON : (green ? GREEN_ON : (busy ? LEFT_COLOR : ACCENT));
            gc.setFill(Color.web("#223036"));
            gc.fillRoundRect(x, rowY + 8.0, barWidth, 6.0, 3.0, 3.0);
            gc.setFill(barColor);
            gc.fillRoundRect(x, rowY + 8.0, barWidth * ratio, 6.0, 3.0, 3.0);

            rowY += 50.0;
        }
    }

    private void drawLegend(double x, double right) {
        text("ROUTE COLOURS", x, 498.0, HEADING_FONT, MUTED);
        double rowY = 524.0;
        for (Route route : Route.values()) {
            gc.setFill(routeColor(route));
            gc.fillRoundRect(x, rowY - 12.0, 14.0, 14.0, 4.0, 4.0);
            text(route.label(), x + 24.0, rowY, BODY_FONT, TEXT);
            text(switch (route) {
                        case STRAIGHT -> "go straight";
                        case LEFT -> "turn left";
                        case RIGHT -> "turn right";
                    },
                    right, rowY, SMALL_FONT, MUTED, TextAlignment.RIGHT);
            rowY += 26.0;
        }
    }

    private void drawControls(double x) {
        text("CONTROLS", x, 622.0, HEADING_FONT, MUTED);
        double rowY = 648.0;
        drawKey("↑", x, rowY, "spawn from South");
        rowY += 22.0;
        drawKey("↓", x, rowY, "spawn from North");
        rowY += 22.0;
        drawKey("→", x, rowY, "spawn from West");
        rowY += 22.0;
        drawKey("←", x, rowY, "spawn from East");
        rowY += 22.0;
        drawKey("R", x, rowY, "random direction");
        rowY += 22.0;
        drawKey("A", x, rowY, "auto traffic");
        rowY += 22.0;
        drawKey("P", x, rowY, "pause");
        rowY += 22.0;
        drawKey("Esc", x, rowY, "quit");
    }

    private void drawKey(String key, double x, double y, String description) {
        gc.setFill(Color.web("#1a2429"));
        gc.fillRoundRect(x, y - 14.0, 36.0, 19.0, 5.0, 5.0);
        gc.setStroke(Color.web("#32434a"));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(x + 0.5, y - 13.5, 35.0, 18.0, 5.0, 5.0);
        text(key, x + 18.0, y, KEY_FONT, TEXT, TextAlignment.CENTER);
        text(description, x + 46.0, y, BODY_FONT, MUTED);
    }

    private void divider(double y) {
        gc.setStroke(PANEL_LINE);
        gc.setLineWidth(1.0);
        gc.strokeLine(PANEL_X + 24.0, y, WIDTH - 24.0, y);
    }

    private void text(String value, double x, double y, Font font, Color color) {
        text(value, x, y, font, color, TextAlignment.LEFT);
    }

    private void text(String value, double x, double y, Font font, Color color,
                      TextAlignment alignment) {
        gc.setFont(font);
        gc.setFill(color);
        gc.setTextAlign(alignment);
        gc.fillText(value, x, y);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
