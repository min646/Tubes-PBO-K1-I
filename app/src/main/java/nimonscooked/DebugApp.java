package nimonscooked;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Game;
import nimonscooked.model.Map;
import nimonscooked.model.Position;
import nimonscooked.model.station.Station;

public class DebugApp extends Application {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final int TILE_SIZE = 40;

    private Game game;
    private GraphicsContext gc;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Initialize Game and Stage
        game = new Game();
        game.startStage("D"); // Map "D" (Pizza) or simple map

        // Setup JavaFX Canvas
        Canvas canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        Pane root = new Pane(canvas);
        Scene scene = new Scene(root);

        // Handle Input
        setupInput(scene);

        // Game Loop
        AnimationTimer gameLoop = new AnimationTimer() {
            private long lastTime = 0;

            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                double deltaTime = (now - lastTime) / 1_000_000.0; // Convert nanoseconds to milliseconds
                lastTime = now;

                // Update game logic
                game.update(deltaTime);

                // Render game state
                render();
            }
        };
        gameLoop.start();

        // Setup Stage
        primaryStage.setTitle("DebugApp - Nimonscooked");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();
            Direction direction = null;

            switch (key) {
                case W -> direction = Direction.UP;
                case A -> direction = Direction.LEFT;
                case S -> direction = Direction.DOWN;
                case D -> direction = Direction.RIGHT;
            }

            if (direction != null) {
                game.handleInputMove(direction);
            }
        });
    }

    private void render() {
        // Clear canvas
        gc.clearRect(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);

        // Draw Map
        Map map = game.getCurrentStage().getMap();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                gc.setFill(Color.LIGHTGRAY);
                gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                gc.setStroke(Color.DARKGRAY);
                gc.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        // Draw Stations
        for (Station station : map.getAllStations()) {
            Position pos = station.getPosition();
            gc.setFill(Color.BLUE);
            gc.fillRect(pos.getX() * TILE_SIZE, pos.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            gc.setFill(Color.WHITE);
            gc.fillText(station.getStationType(), pos.getX() * TILE_SIZE + 5, pos.getY() * TILE_SIZE + 20);
        }

        // Draw Chefs
        for (Chef chef : game.getCurrentStage().getChefs()) {
            Position pos = chef.getPosition();
            gc.setFill(Color.RED);
            gc.fillOval(pos.getX() * TILE_SIZE, pos.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }

        // Draw Score and Time Remaining
        gc.setFill(Color.BLACK);
        gc.fillText("Score: " + game.getCurrentStage().getScore(), 10, 20);
        gc.fillText("Time Remaining: " + game.getCurrentStage().getRemainingTime(), 10, 40);
    }
}