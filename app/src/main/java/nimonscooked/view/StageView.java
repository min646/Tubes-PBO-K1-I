package nimonscooked.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Map;
import nimonscooked.model.Order;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.StageStatus;
import nimonscooked.model.Tile;
import nimonscooked.model.TileType;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.WashingStation;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.util.Observable;
import nimonscooked.util.Observer;

public class StageView implements Observer {
    private BorderPane root;
    private StackPane wrapper; // Wrapper to hold root + overlays
    private Canvas gameCanvas;
    private VBox orderPanel;
    private HBox scorePanel;
    private HBox chefPanel;
    private GraphicsContext gc;
    private Stage stageModel;
    private SpriteManager spriteManager;
    private FontManager fontManager;
    private StackPane pauseOverlay;
    
    private int tileSize;
    
    public void initialize(Stage stage) {
        this.stageModel = stage;
        this.spriteManager = SpriteManager.getInstance();
        this.fontManager = FontManager.getInstance();
        this.tileSize = GameConfig.TILE_SIZE; // 64px
        
        // Create canvas
        int canvasWidth = GameConfig.GRID_WIDTH * tileSize;   // 896px
        int canvasHeight = GameConfig.GRID_HEIGHT * tileSize; // 640px
        
        gameCanvas = new Canvas(canvasWidth, canvasHeight);
        gc = gameCanvas.getGraphicsContext2D();
        gc.setImageSmoothing(false); // Pixel art mode
        
        // Make canvas focusable for keyboard input
        gameCanvas.setFocusTraversable(true);
        
        // Create UI panels
        setupUI();
        
        // Register as observer
        stage.addObserver(this);
    }
    
    private void setupUI() {
        root = new BorderPane();
        root.setStyle("-fx-padding: 0;"); // Remove gaps
        
        // Create wrapper to hold root + overlays
        wrapper = new StackPane();
        wrapper.getChildren().add(root);
        
        // Center: Game canvas
        root.setCenter(gameCanvas);
        
        // Right: Order panel
        orderPanel = new VBox(10);
        orderPanel.setPadding(new Insets(10));
        orderPanel.setStyle("-fx-background-color: #2c3e50; -fx-min-width: 250px;");
        root.setRight(orderPanel);
        
        // Top: Score & Chef info
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #34495e;");
        
        scorePanel = new HBox();
        chefPanel = new HBox();
        
        topBar.getChildren().addAll(scorePanel, chefPanel);
        root.setTop(topBar);
        
        // Request focus on canvas for immediate keyboard input
        Platform.runLater(() -> {
            gameCanvas.requestFocus();
        });
    }
    
    public void render() {
        // Clear canvas
        gc.clearRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());
        
        // Draw in layers (back to front)
        drawMap(stageModel.getMap());
        drawStations(stageModel.getMap().getAllStations());
        drawItems();
        drawChefs(stageModel.getChefs());
    }
    
    private void drawMap(Map map) {
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                drawTile(x, y, tile.getType());
            }
        }
    }
    
    private void drawTile(int gridX, int gridY, TileType type) {
        int screenX = toScreenX(gridX);
        int screenY = toScreenY(gridY);
        
        Image sprite = spriteManager.getTileSprite(type);
        gc.setImageSmoothing(false); // CRITICAL: Disable smoothing for pixel art
        gc.drawImage(sprite, screenX, screenY, tileSize, tileSize);
    }
    
    private void drawStations(List<Station> stations) {
        for (Station station : stations) {
            Position pos = station.getPosition();
            int screenX = toScreenX(pos.getX());
            int screenY = toScreenY(pos.getY());
            
            // Draw station sprite
            Image sprite = spriteManager.getStationSprite(station.getStationType());
            gc.setImageSmoothing(false); // CRITICAL: Disable smoothing for pixel art
            gc.drawImage(sprite, screenX, screenY, tileSize, tileSize);
            
            // Draw item on station
            if (station.hasItem()) {
                drawItemOnStation(station.getItem(), screenX, screenY);
            }
            
            // Draw progress bars
            if (station instanceof CuttingStation) {
                CuttingStation cs = (CuttingStation) station;
                if (cs.isCutting()) {
                    drawProgressBar(screenX, screenY + tileSize - 14, cs.getProgress(), Color.ORANGE);
                }
            } else if (station instanceof CookingStation) {
                CookingStation cs = (CookingStation) station;
                if (cs.isCooking()) {
                    int cookProgress = cs.getProgress();
                    drawProgressBar(screenX, screenY, cookProgress, Color.RED);
                }
            } else if (station instanceof WashingStation) {
                WashingStation ws = (WashingStation) station;
                if (ws.isWashing()) {
                    drawProgressBar(screenX, screenY, ws.getProgress(), Color.BLUE);
                }
            }
        }
    }
    
    private void drawChefs(List<Chef> chefs) {
        for (Chef chef : chefs) {
            drawChef(chef, 
                toScreenX(chef.getPosition().getX()), 
                toScreenY(chef.getPosition().getY())
            );
        }
    }
    
    private void drawChef(Chef chef, int screenX, int screenY) {
        // Draw chef sprite
        Image sprite = spriteManager.getChefSprite(chef.getId(), chef.getDirection());
        gc.setImageSmoothing(false);
        gc.drawImage(sprite, screenX, screenY, tileSize, tileSize);
        
        // Highlight active chef with thicker border
        if (chef.isActive()) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(4);
            gc.strokeRect(screenX + 2, screenY + 2, tileSize - 4, tileSize - 4);
            
            // Draw direction indicator (arrow)
            drawDirectionArrow(screenX, screenY, chef.getDirection());
        }
        
        // Draw item in hand (above chef)
        if (chef.hasItem()) {
            drawItem(chef.getInventory(), screenX, screenY - tileSize/2);
        }
    }
    
    private void drawDirectionArrow(int screenX, int screenY, Direction dir) {
        gc.setFill(Color.YELLOW);
        int centerX = screenX + tileSize / 2;
        int centerY = screenY + tileSize / 2;
        int arrowSize = 10;
        
        switch (dir) {
            case UP:
                gc.fillPolygon(
                    new double[]{centerX, centerX - arrowSize, centerX + arrowSize},
                    new double[]{screenY - 5, screenY + arrowSize - 5, screenY + arrowSize - 5},
                    3
                );
                break;
            case DOWN:
                gc.fillPolygon(
                    new double[]{centerX, centerX - arrowSize, centerX + arrowSize},
                    new double[]{screenY + tileSize + 5, screenY + tileSize - arrowSize + 5, screenY + tileSize - arrowSize + 5},
                    3
                );
                break;
            case LEFT:
                gc.fillPolygon(
                    new double[]{screenX - 5, screenX + arrowSize - 5, screenX + arrowSize - 5},
                    new double[]{centerY, centerY - arrowSize, centerY + arrowSize},
                    3
                );
                break;
            case RIGHT:
                gc.fillPolygon(
                    new double[]{screenX + tileSize + 5, screenX + tileSize - arrowSize + 5, screenX + tileSize - arrowSize + 5},
                    new double[]{centerY, centerY - arrowSize, centerY + arrowSize},
                    3
                );
                break;
        }
    }
    
    private void drawItems() {
        // Draw items on floor tiles
        Map map = stageModel.getMap();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                if (tile.hasItem()) {
                    drawItem(tile.getItem(), toScreenX(x), toScreenY(y));
                }
            }
        }
    }
    
    private void drawItem(Item item, int screenX, int screenY) {
        drawItemAtPosition(item, screenX, screenY, 0.9, 0.5, 0.2);
    }
    
    private void drawItemOnStation(Item item, int screenX, int screenY) {
        drawItemAtPosition(item, screenX, screenY, 0.9, 0.5, 0.2);
    }
    
    private void drawItemAtPosition(Item item, int screenX, int screenY, double itemScale, double normalizedX, double normalizedY) {
        if (item instanceof Ingredient) {
            Ingredient ing = (Ingredient) item;
            Image sprite = spriteManager.getIngredientSprite(
                ing.getIngredientType(), 
                ing.getState()
            );
            if (sprite != null) {
                int itemSize = (int)(tileSize * itemScale);
                int offsetX = (tileSize - itemSize) / 2;
                int offsetY = (int)((tileSize - itemSize) * normalizedY);
                gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
        } else if (item instanceof Plate) {
            Plate plate = (Plate) item;
            String key = plate.isDirty() ? "plate_dirty" : "plate_clean";
            Image plateSprite = spriteManager.getScaledSprite(key);
            if (plateSprite != null) {
                int itemSize = (int)(tileSize * itemScale);
                int offsetX = (tileSize - itemSize) / 2;
                int offsetY = (int)((tileSize - itemSize) * normalizedY);
                gc.drawImage(plateSprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
            
            if (plate.hasDish()) {
                Dish dish = plate.getDishOnPlate();
                if (dish.isComplete()) {
                    Image dishSprite = spriteManager.getDishSprite(dish);
                    if (dishSprite != null) {
                        int itemSize = (int)(tileSize * itemScale);
                        int offsetX = (tileSize - itemSize) / 2;
                        int offsetY = (int)((tileSize - itemSize) * normalizedY);
                        gc.drawImage(dishSprite, screenX + offsetX, screenY + offsetY - 5, itemSize, itemSize);
                    }
                } else {
                    int itemSize = (int)(tileSize * itemScale);
                    int offsetY = (int)((tileSize - itemSize) * normalizedY);
                    drawStackedIngredients(dish, screenX, screenY + offsetY - 5);
                }
            }
        } else if (item instanceof Dish) {
            Dish dish = (Dish) item;
            if (dish.isComplete()) {
                Image sprite = spriteManager.getDishSprite(dish);
                if (sprite != null) {
                    int itemSize = (int)(tileSize * itemScale);
                    int offsetX = (tileSize - itemSize) / 2;
                    int offsetY = (int)((tileSize - itemSize) * normalizedY);
                    gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
                }
            } else {
                drawStackedIngredients(dish, screenX, screenY);
            }
        }
    }
    
    private void drawStackedIngredients(Dish dish, int screenX, int screenY) {
        List<Preparable> components = dish.getComponents();
        if (components.isEmpty()) return;
        
        List<Preparable> sortedComponents = new ArrayList<>(components);
        sortedComponents.sort((a, b) -> {
            int orderA = getIngredientOrder(a.getIngredientType());
            int orderB = getIngredientOrder(b.getIngredientType());
            return Integer.compare(orderA, orderB);
        });
        
        int itemSize = (int)(tileSize * 0.75);
        int centerOffsetX = (tileSize - itemSize) / 2;
        int centerOffsetY = (tileSize - itemSize) / 2;
        int stackOffset = 3;
        
        for (int i = 0; i < sortedComponents.size(); i++) {
            Preparable component = sortedComponents.get(i);
            Image sprite = spriteManager.getIngredientSprite(
                component.getIngredientType(),
                component.getState()
            );
            
            if (sprite != null) {
                int offsetX = centerOffsetX;
                int offsetY = centerOffsetY - (i * stackOffset);
                gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
        }
    }
    
    private int getIngredientOrder(String ingredientType) {
        String type = ingredientType.toLowerCase();
        switch (type) {
            case "adonan": return 1;
            case "tomat": return 2;
            case "ayam": return 3;
            case "sosis": return 4;
            case "keju": return 5;
            default: return 99;
        }
    }
    
    private void drawProgressBar(int x, int y, int progress, Color color) {
        int barWidth = tileSize;
        int barHeight = 8;
        int barY = y;
        
        gc.setFill(Color.rgb(50, 50, 50, 0.8));
        gc.fillRect(x, barY, barWidth, barHeight);
        
        double progressWidth = barWidth * (progress / 100.0);
        gc.setFill(color);
        gc.fillRect(x, barY, progressWidth, barHeight);
        
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x, barY, barWidth, barHeight);
    }
    
    public void updateOrders(List<Order> orders) {
        orderPanel.getChildren().clear();
        
        Label title = new Label("ACTIVE ORDERS");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        orderPanel.getChildren().add(title);
        
        for (Order order : orders) {
            VBox orderBox = new VBox(5);
            orderBox.setStyle("-fx-background-color: #34495e; -fx-padding: 10; -fx-border-color: #ecf0f1; -fx-border-width: 2;");
            
            Label orderLabel = new Label("Order #" + order.getOrderPosition());
            orderLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
            
            Label recipeLabel = new Label(order.getRecipeName());
            recipeLabel.setStyle("-fx-text-fill: #ecf0f1;");
            
            int remainingTime = order.getRemainingTime();
            String timeColor = remainingTime < 15 ? "#e74c3c" : "#3498db";
            Label timeLabel = new Label("Time: " + remainingTime + "s");
            timeLabel.setStyle("-fx-text-fill: " + timeColor + "; -fx-font-weight: bold;");
            
            Label rewardLabel = new Label("Reward: " + order.getReward() + " pts");
            rewardLabel.setStyle("-fx-text-fill: #2ecc71;");
            
            orderBox.getChildren().addAll(orderLabel, recipeLabel, timeLabel, rewardLabel);
            orderPanel.getChildren().add(orderBox);
        }
    }
    
    public void updateScore(int score) {
        scorePanel.getChildren().clear();
        
        Label scoreLabel = new Label("SCORE: " + score);
        scoreLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        int remainingTime = stageModel.getRemainingTime();
        int minutes = remainingTime / 60;
        int seconds = remainingTime % 60;
        String timeStr = String.format("%d:%02d", minutes, seconds);
        
        Label timerLabel = new Label("TIME: " + timeStr);
        timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + 
            (remainingTime < 30 ? "red" : "white") + ";");
        
        scorePanel.setSpacing(30);
        scorePanel.getChildren().addAll(scoreLabel, timerLabel);
    }
    
    public void updateChefInfo(Chef activeChef) {
        chefPanel.getChildren().clear();
        
        String inventoryInfo = activeChef.hasItem() ? 
            activeChef.getInventory().getDisplayInfo() : "Empty";
        
        Label chefLabel = new Label("Active: " + activeChef.getName() + " || Holding: " + inventoryInfo);
        chefLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
        
        chefPanel.getChildren().add(chefLabel);
    }
    
    public void showGameOver(StageStatus status) {
        VBox overlay = new VBox(20);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-padding: 50;");
        
        Label title = new Label(status == StageStatus.SUCCESS ? "STAGE CLEARED!" : "STAGE FAILED");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + 
            (status == StageStatus.SUCCESS ? "#2ecc71" : "#e74c3c") + ";");
        
        Label scoreLabel = new Label("Final Score: " + stageModel.getScore());
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white;");
        
        Button backButton = new Button("Back to Menu");
        backButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 30;");
        
        overlay.getChildren().addAll(title, scoreLabel, backButton);
    }
    
    private int toScreenX(int gridX) {
        return gridX * tileSize;
    }
    
    private int toScreenY(int gridY) {
        return gridY * tileSize;
    }
    
    @Override
    public void update(Observable o, Object arg) {
        Platform.runLater(() -> {
            if ("GAME_OVER_FAIL".equals(arg)) {
                return;
            }
            
            render();
            updateOrders(stageModel.getActiveOrders());
            updateScore(stageModel.getScore());
            updateChefInfo(stageModel.getActiveChef());
        });
    }
    
    public Parent getRoot() {
        return wrapper;
    }
    
    public void showPauseOverlay() {
        if (pauseOverlay != null) {
            hidePauseOverlay();
        }
        
        pauseOverlay = new StackPane();
        pauseOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.8);");
        
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        
        Label title = new Label("GAME PAUSED");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 48;");
        
        Label instruction = new Label("Press ESC to resume");
        instruction.setStyle("-fx-text-fill: white; -fx-font-size: 24;");
        
        content.getChildren().addAll(title, instruction);
        pauseOverlay.getChildren().add(content);
        
        wrapper.getChildren().add(pauseOverlay);
    }
    
    public void hidePauseOverlay() {
        if (pauseOverlay != null) {
            wrapper.getChildren().remove(pauseOverlay);
            pauseOverlay = null;
        }
    }
    
    public void showFinalGameOver(StageStatus status, Runnable onRestart, Runnable onMenu) {
        StackPane gameOverOverlay = new StackPane();
        gameOverOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.9);");
        gameOverOverlay.setId("finalGameOverOverlay");

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);

        Label title = new Label(status == StageStatus.SUCCESS ? "STAGE CLEARED" : "GAME OVER");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (status == StageStatus.SUCCESS ? "#2ecc71" : "#e74c3c") + "; -fx-font-size: 64;");

        Label reason = new Label(status == StageStatus.SUCCESS ? "Time's Up - Passed" : "Stage Failed");
        reason.setStyle("-fx-text-fill: white; -fx-font-size: 28;");

        Label scoreLabel = new Label("Final Score: " + stageModel.getScore());
        scoreLabel.setStyle("-fx-text-fill: white; -fx-font-size: 32;");

        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);

        Button restartBtn = new Button("Restart (R)");
        restartBtn.setStyle("-fx-font-size: 20px; -fx-padding: 10 25;");
        restartBtn.setOnAction(e -> onRestart.run());

        Button menuBtn = new Button("Menu (M)");
        menuBtn.setStyle("-fx-font-size: 20px; -fx-padding: 10 25;");
        menuBtn.setOnAction(e -> onMenu.run());

        buttons.getChildren().addAll(restartBtn, menuBtn);
        content.getChildren().addAll(title, reason, scoreLabel, buttons);
        gameOverOverlay.getChildren().add(content);
        wrapper.getChildren().add(gameOverOverlay);
    }
}
