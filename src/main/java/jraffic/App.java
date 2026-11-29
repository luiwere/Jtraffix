package jraffic;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import jraffic.model.Direction;
import jraffic.sim.Simulation;
import jraffic.ui.SimulationView;

import java.util.HashSet;
import java.util.Set;

/** JavaFX entry point and keyboard input. */
public final class App extends Application {

    private final Simulation simulation = new Simulation();
    private final Set<KeyCode> heldKeys = new HashSet<>();
    private boolean paused;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(SimulationView.WIDTH, SimulationView.HEIGHT);
        SimulationView view = new SimulationView(canvas);
        Pane root = new Pane(canvas);

        Scene scene = new Scene(root, SimulationView.WIDTH, SimulationView.HEIGHT);
        scene.setFill(Color.web("#11171a"));
        installKeyboard(scene);

        stage.setTitle("jraffic - adaptive traffic junction");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        view.render(simulation, paused);

        new AnimationTimer() {
            private long previous;

            @Override
            public void handle(long now) {
                if (previous == 0L) {
                    previous = now;
                    return;
                }
                double deltaSeconds = (now - previous) / 1_000_000_000.0;
                previous = now;

                if (!paused) {
                    simulation.update(deltaSeconds);
                }
                view.render(simulation, paused);
            }
        }.start();
    }

    private void installKeyboard(Scene scene) {
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();

            if (code == KeyCode.ESCAPE) {
                Platform.exit();
                return;
            }

            // Ignore operating-system key repeats: one action per key press.
            if (!heldKeys.add(code)) {
                return;
            }

            switch (code) {
                case A -> simulation.toggleAutoTraffic();
                case P -> paused = !paused;
                case UP -> simulation.spawnRandom(Direction.SOUTH);
                case DOWN -> simulation.spawnRandom(Direction.NORTH);
                case RIGHT -> simulation.spawnRandom(Direction.WEST);
                case LEFT -> simulation.spawnRandom(Direction.EAST);
                case R -> simulation.spawnRandom();
                default -> {
                }
            }
        });

        scene.setOnKeyReleased(event -> heldKeys.remove(event.getCode()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
