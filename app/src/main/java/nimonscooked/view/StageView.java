package nimonscooked.view;

import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Map;
import nimonscooked.model.Order;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.StageStatus;
import nimonscooked.model.Tile;
import nimonscooked.model.TileType;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Preparable;
import nimonscooked.model.RecipeComponent;
import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.IngredientStorage;
import nimonscooked.model.station.PlateStorage;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.WashingStation;
import nimonscooked.model.station.WashingStorage;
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
    private StackPane pauseOverlay;
    private final FontManager fontManager = FontManager.getInstance();
    private final ImageManager imageManager = ImageManager.getInstance();
    
    private int tileSize;
    
    public void initialize(Stage stage) {
        this.stageModel = stage;
        this.spriteManager = SpriteManager.getInstance();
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

        // Initial paint and text so fonts apply before first update callback
        render();
        updateOrders(stage.getActiveOrders());
        updateScore(stage.getScore());
        updateChefInfo(stage.getActiveChef());
        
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
        
        // Right: Order panel with image background
        orderPanel = new VBox(10);
        orderPanel.setPadding(new Insets(10));
        orderPanel.setMinWidth(250);
        
        // Apply panel image
        imageManager.applyPanel(orderPanel, "order-panel.png", "#2c3e50");
        
        root.setRight(orderPanel);
        
        // Top: Score & Chef info with image background
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(10));
        
        // Apply panel image to top bar
        imageManager.applyPanel(topBar, "top-bar.png", "#34495e");
        
        scorePanel = new HBox();
        chefPanel = new HBox();
        scorePanel.setSpacing(10);
        chefPanel.setSpacing(10);
        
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
            
            // Draw item on station (positioned at 2/3 from top)
            if (station.hasItem()) {
                drawItemOnStation(station.getItem(), screenX, screenY);
            }
            
            // Draw ingredient preview for IngredientStorage
            if (station instanceof IngredientStorage) {
                drawIngredientStoragePreview((IngredientStorage) station, screenX, screenY);
            }
            
            // Draw dirty plate indicator for PlateStorage
            if (station instanceof PlateStorage) {
                drawPlateStorageInfo((PlateStorage) station, screenX, screenY);
            }
            
            // Draw clean plate stack for WashingStorage
            if (station instanceof WashingStorage) {
                drawWashingStorageInfo((WashingStorage) station, screenX, screenY);
            }
            
            // Draw progress bars
            if (station instanceof CuttingStation) {
                CuttingStation cs = (CuttingStation) station;
                if (cs.isCutting()) {
                    // Draw bar BELOW tile for visibility
                    drawProgressBar(screenX, screenY + tileSize - 14, cs.getProgress(), Color.ORANGE);
                }
            } else if (station instanceof CookingStation) {
                CookingStation cs = (CookingStation) station;
                if (cs.isCooking()) {
                    int cookProgress = cs.getProgress();
                    int burnProgress = cs.getBurnProgress();
                    
                    // Show cook progress (0-100% in 12s) with RED color
                    drawProgressBar(screenX, screenY, cookProgress, Color.RED);
                    // Burn bar muncul di bawah bar utama agar tidak keluar canvas atas
                    if (burnProgress > 0) {
                        drawProgressBar(screenX, screenY + tileSize - 14, burnProgress, Color.DARKRED);
                    }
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
        drawItemAtPosition(item, screenX, screenY, 0.9, 0.5, 0.2); // 2/3 from top, 75% size
    }
    
    /**
     * Draw item on station at 2/3 from top
     */
    private void drawItemOnStation(Item item, int screenX, int screenY) {
        drawItemAtPosition(item, screenX, screenY, 0.9, 0.5, 0.2); // 2/3 from top, 75% size
    }
    
    /**
     * Generic method to draw item at specific position
     * @param normalizedX 0.0 (left) to 1.0 (right)
     * @param normalizedY 0.0 (top) to 1.0 (bottom)
     */
    private void drawItemAtPosition(Item item, int screenX, int screenY, double itemScale, double normalizedX, double normalizedY) {
        if (item instanceof Ingredient) {
            Ingredient ing = (Ingredient) item;
            Image sprite = spriteManager.getIngredientSprite(
                ing.getIngredientType(), 
                ing.getState()
            );
            if (sprite != null) {
                int itemSize = (int)(tileSize * itemScale);
                int offsetX = (tileSize - itemSize) / 2;  // Always center horizontally
                int offsetY = (int)((tileSize - itemSize) * normalizedY);
                gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
        } else if (item instanceof Plate) {
            Plate plate = (Plate) item;
            
            // Draw plate (clean or dirty)
            String key = plate.isDirty() ? "plate_dirty" : "plate_clean";
            Image plateSprite = spriteManager.getScaledSprite(key);
            if (plateSprite != null) {
                int itemSize = (int)(tileSize * itemScale);
                int offsetX = (tileSize - itemSize) / 2;  // Always center horizontally
                int offsetY = (int)((tileSize - itemSize) * normalizedY);
                gc.drawImage(plateSprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
            
            // Draw dish/pizza on top of plate if exists
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                
                if (dish.isComplete()) {
                    // Draw pizza sprite on top of plate
                    Image dishSprite = spriteManager.getDishSprite(dish);
                    if (dishSprite != null) {
                        int itemSize = (int)(tileSize * itemScale);
                        int offsetX = (tileSize - itemSize) / 2;  // Always center horizontally
                        int offsetY = (int)((tileSize - itemSize) * normalizedY);
                        // Draw pizza slightly higher on the plate
                        gc.drawImage(dishSprite, screenX + offsetX, screenY + offsetY - 5, itemSize, itemSize);
                    }
                } else {
                    // Draw stacked ingredients on plate
                    int itemSize = (int)(tileSize * itemScale);
                    int offsetY = (int)((tileSize - itemSize) * normalizedY);
                    // Pass base coordinates only - drawStackedIngredients calculates its own offsets
                    drawStackedIngredients(dish, screenX, screenY + offsetY - 5);
                }
            }
        } else if (item instanceof Dish) {
            Dish dish = (Dish) item;
            
            // If complete (cooked), show pizza sprite
            if (dish.isComplete()) {
                Image sprite = spriteManager.getDishSprite(dish);
                if (sprite != null) {
                    int itemSize = (int)(tileSize * itemScale);
                    int offsetX = (tileSize - itemSize) / 2;  // Always center horizontally
                    int offsetY = (int)((tileSize - itemSize) * normalizedY);
                    gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
                }
            } else {
                // Not cooked yet - stack ingredient sprites
                drawStackedIngredients(dish, screenX, screenY);
            }
        } else if (item instanceof KitchenUtensil) {
            String key = item.getName().toLowerCase().replace(" ", "_");
            Image sprite = spriteManager.getScaledSprite(key);
            if (sprite != null) {
                int itemSize = (int)(tileSize * itemScale);
                int offsetX = (tileSize - itemSize) / 2;  // Always center horizontally
                int offsetY = (int)((tileSize - itemSize) * normalizedY);
                gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
        }
    }
    
    /**
     * Draw small ingredient preview on IngredientStorage
     */
    private void drawIngredientStoragePreview(IngredientStorage storage, int screenX, int screenY) {
        Ingredient preview = storage.createIngredient();
        Image sprite = spriteManager.getIngredientSprite(
            preview.getIngredientType(),
            preview.getState()
        );
        
        if (sprite != null) {
            // Small sprite at top-left corner
            int smallSize = (int)(tileSize * 0.3); // 30% of tile
            int offsetX = 5; // Small margin from left
            int offsetY = 5; // Small margin from top
            gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, smallSize, smallSize);
        }
    }
    
    /**
     * Draw plate stack on PlateStorage (both clean and dirty plates)
     * Stack grows UPWARD: clean plates at bottom, dirty plates on top
     */
    private void drawPlateStorageInfo(PlateStorage storage, int screenX, int screenY) {
        int cleanCount = storage.getCleanPlateCount();
        int dirtyCount = storage.getDirtyPlateCount();
        
        int plateSize = (int)(tileSize * 0.9); // Sama dengan item scale di station lain
        int stackOffset = 3; // Offset for each plate (negative = upward)
        int baseOffsetX = (tileSize - plateSize) / 2; // Center horizontally
        
        // Base position: middle of tile
        int baseY = screenY + (tileSize - plateSize) / 2;
        
        // Draw clean plates stack (bottom) - stack UPWARD
        if (cleanCount > 0) {
            Image cleanSprite = spriteManager.getScaledSprite("plate_clean");
            if (cleanSprite != null) {
                int platesToShow = Math.min(cleanCount, 5);
                // Draw from bottom up: first plate (i=0) at base, others stack above
                for (int i = 0; i < platesToShow; i++) {
                    int offsetX = screenX + baseOffsetX;
                    int offsetY = baseY - (i * stackOffset); // Negative = upward
                    gc.drawImage(cleanSprite, offsetX, offsetY, plateSize, plateSize);
                }
            }
        }
        
        // Draw dirty plates stack (on top of clean plates)
        if (dirtyCount > 0) {
            Image dirtySprite = spriteManager.getScaledSprite("plate_dirty");
            if (dirtySprite != null) {
                int platesToShow = Math.min(dirtyCount, 5);
                // Start above clean plates and stack further up
                int dirtyBaseY = baseY - (Math.min(cleanCount, 5) * stackOffset);
                for (int i = 0; i < platesToShow; i++) {
                    int offsetX = screenX + baseOffsetX;
                    int offsetY = dirtyBaseY - (i * stackOffset); // Negative = upward
                    gc.drawImage(dirtySprite, offsetX, offsetY, plateSize, plateSize);
                }
            }
        }
    }
    
    private void drawWashingStorageInfo(WashingStorage storage, int screenX, int screenY) {
        int cleanCount = storage.getCleanPlateCount();
        
        if (cleanCount == 0) return;
        
        int plateSize = (int)(tileSize * 0.9); // Sama dengan item scale di station lain
        int stackOffset = 3; // Offset for each plate (negative = upward)
        int baseOffsetX = (tileSize - plateSize) / 2; // Center horizontally
        
        // Base position: middle of tile
        int baseY = screenY + (tileSize - plateSize) / 2;
        
        // Draw clean plates stack UPWARD
        Image cleanSprite = spriteManager.getScaledSprite("plate_clean");
        if (cleanSprite != null) {
            int platesToShow = Math.min(cleanCount, 5);
            // Draw from bottom up: first plate (i=0) at base, others stack above
            for (int i = 0; i < platesToShow; i++) {
                int offsetX = screenX + baseOffsetX;
                int offsetY = baseY - (i * stackOffset); // Negative = upward
                gc.drawImage(cleanSprite, offsetX, offsetY, plateSize, plateSize);
            }
            
            // Draw count text if more than 5
            if (cleanCount > 5) {
                gc.setFill(Color.WHITE);
                gc.setFont(FontManager.getInstance().getFont(12));
                gc.fillText("x" + cleanCount, screenX + 4, screenY + tileSize - 4);
            }
        }
    }
    
    private void drawStackedIngredients(Dish dish, int screenX, int screenY) {
        List<Preparable> components = dish.getComponents();
        if (components.isEmpty()) return;
        
        // Sort ingredients by specific order: adonan, tomat, ayam, sosis, keju
        List<Preparable> sortedComponents = new ArrayList<>(components);
        sortedComponents.sort((a, b) -> {
            int orderA = getIngredientOrder(a.getIngredientType());
            int orderB = getIngredientOrder(b.getIngredientType());
            return Integer.compare(orderA, orderB);
        });
        
        int itemSize = (int)(tileSize * 0.75);
        // screenX is already at tile position, calculate center offset relative to tile width
        int centerOffsetX = (tileSize - itemSize) / 2;
        int centerOffsetY = (tileSize - itemSize) / 2;
        
        // Stack ingredients with slight offset for visibility (vertical only, no horizontal drift)
        int stackOffset = 3; // pixels offset for each layer (vertical only)
        
        for (int i = 0; i < sortedComponents.size(); i++) {
            Preparable component = sortedComponents.get(i);
            Image sprite = spriteManager.getIngredientSprite(
                component.getIngredientType(),
                component.getState()
            );
            
            if (sprite != null) {
                // ONLY offset vertically - no horizontal drift!
                int offsetX = centerOffsetX;  // FIXED: Always center, no change with i
                int offsetY = centerOffsetY - (i * stackOffset);  // Only Y changes (upward)
                gc.drawImage(sprite, screenX + offsetX, screenY + offsetY, itemSize, itemSize);
            }
        }
    }
    
    private int getIngredientOrder(String ingredientType) {
        String type = ingredientType.toLowerCase();
        switch (type) {
            case "adonan": return 1; // Bottom
            case "tomat": return 2;
            case "ayam": return 3;
            case "sosis": return 4;
            case "keju": return 5; // Top
            default: return 99; // Unknown ingredients at top
        }
    }
    
    private void drawProgressBar(int x, int y, int progress, Color color) {
        int barWidth = tileSize;
        int barHeight = 8;
        int barY = y; // y already adjusted by caller
        
        // Background
        gc.setFill(Color.rgb(50, 50, 50, 0.8));
        gc.fillRect(x, barY, barWidth, barHeight);
        
        // Progress
        double progressWidth = barWidth * (progress / 100.0);
        gc.setFill(color);
        gc.fillRect(x, barY, progressWidth, barHeight);
        
        // Border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x, barY, barWidth, barHeight);
    }
    // Percentage text removed per latest UI simplification request.
    
    public void updateOrders(List<Order> orders) {
        orderPanel.getChildren().clear();
        
        Label title = new Label("ACTIVE ORDERS");
        title.setFont(fontManager.getFont(16));
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        orderPanel.getChildren().add(title);
        
        for (Order order : orders) {
            VBox orderBox = new VBox(5);
            orderBox.setStyle("-fx-background-color: #34495e; -fx-padding: 10; -fx-border-color: #ecf0f1; -fx-border-width: 2;");
            
            Label orderLabel = new Label("Order #" + order.getOrderPosition());
            orderLabel.setFont(fontManager.getFont(14));
            orderLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
            
            Label recipeLabel = new Label(order.getRecipeName());
            recipeLabel.setFont(fontManager.getFont(14));
            recipeLabel.setStyle("-fx-text-fill: #ecf0f1;");
            
            // Per SPEK: Show remaining time for each order
            int remainingTime = order.getRemainingTime();
            String timeColor = remainingTime < 15 ? "#e74c3c" : "#3498db"; // Red if < 15s
            Label timeLabel = new Label("Time: " + remainingTime + "s");
            timeLabel.setFont(fontManager.getFont(13));
            timeLabel.setStyle("-fx-text-fill: " + timeColor + "; -fx-font-weight: bold;");
            
            Label rewardLabel = new Label("Reward: " + order.getReward() + " pts");
            rewardLabel.setFont(fontManager.getFont(13));
            rewardLabel.setStyle("-fx-text-fill: #2ecc71;");
            
            // Show ingredients
            VBox ingredientsBox = new VBox(2);
            for (RecipeComponent comp : order.getRecipe().getComponents()) {
                Label ingLabel = new Label("  • " + comp.getIngredientName() + 
                    " (" + comp.getRequiredState().getDisplayName() + ")");
                ingLabel.setFont(fontManager.getFont(11));
                ingLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 11px;");
                ingredientsBox.getChildren().add(ingLabel);
            }
            
            orderBox.getChildren().addAll(orderLabel, recipeLabel, timeLabel, ingredientsBox, rewardLabel);
            orderPanel.getChildren().add(orderBox);
        }
    }
    
    public void updateScore(int score) {
        scorePanel.getChildren().clear();
        
        Label scoreLabel = new Label("SCORE: " + score);
        scoreLabel.setFont(fontManager.getFont(18));
        scoreLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Per SPEK: Display countdown timer
        int remainingTime = stageModel.getRemainingTime();
        int minutes = remainingTime / 60;
        int seconds = remainingTime % 60;
        String timeStr = String.format("%d:%02d", minutes, seconds);
        
        Label timerLabel = new Label("TIME: " + timeStr);
        timerLabel.setFont(fontManager.getFont(18));
        timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + 
            (remainingTime < 30 ? "red" : "white") + ";");
        
        // Add spacing between labels
        scorePanel.setSpacing(30);
        scorePanel.getChildren().addAll(scoreLabel, timerLabel);
    }
    
    public void updateChefInfo(Chef activeChef) {
        chefPanel.getChildren().clear();
        
        String inventoryInfo = activeChef.hasItem() ? 
            activeChef.getInventory().getDisplayInfo() : "Empty";
        
        Label chefLabel = new Label("Active: " + activeChef.getName() + " || Holding: " + inventoryInfo);
        chefLabel.setFont(fontManager.getFont(18));
        chefLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
        
        chefPanel.getChildren().add(chefLabel);
    }
    
    public void showGameOver(StageStatus status) {
        // Create game over overlay
        VBox overlay = new VBox(20);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-padding: 50;");
        
        Label title = new Label(status == StageStatus.SUCCESS ? "STAGE CLEARED!" : "STAGE FAILED");
        title.setFont(fontManager.getFont(36));
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + 
            (status == StageStatus.SUCCESS ? "#2ecc71" : "#e74c3c") + ";");
        
        Label scoreLabel = new Label("Final Score: " + stageModel.getScore());
        scoreLabel.setFont(fontManager.getFont(24));
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white;");
        
        Button backButton = new Button("Back to Menu");
        backButton.setFont(fontManager.getFont(16));
        backButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 30;");
        backButton.setOnAction(e -> {
            // Handled by controller
        });
        
        overlay.getChildren().addAll(title, scoreLabel, backButton);
        
        StackPane stackPane = new StackPane();
        stackPane.getChildren().addAll(root, overlay);
        
        // Show overlay
        root.setCenter(stackPane);
    }
    
    private int toScreenX(int gridX) {
        return gridX * tileSize;
    }
    
    private int toScreenY(int gridY) {
        return gridY * tileSize;
    }
    
    @Override
    public void update(Observable o, Object arg) {
        // Observer pattern: auto re-render when model changes
        Platform.runLater(() -> {
            // Game over overlays are handled by GameController (final overlay only)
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
        title.setFont(FontManager.getInstance().getFont(48));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
        
        Label instruction = new Label("Press ESC to resume");
        instruction.setFont(FontManager.getInstance().getFont(24));
        instruction.setStyle("-fx-text-fill: white;");
        
        Label menuInstruction = new Label("Press M to return to Main Menu");
        menuInstruction.setFont(FontManager.getInstance().getFont(20));
        menuInstruction.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
        
        content.getChildren().addAll(title, instruction, menuInstruction);
        pauseOverlay.getChildren().add(content);
        
        wrapper.getChildren().add(pauseOverlay);
    }
    
    public void hidePauseOverlay() {
        if (pauseOverlay == null) {
            return;
        }
        
        wrapper.getChildren().remove(pauseOverlay);
        pauseOverlay = null;
    }
    
    public void showGameOverOverlay() {
        StackPane gameOverOverlay = new StackPane();
        gameOverOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.9);");
        gameOverOverlay.setId("gameOverOverlay");
        
        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        
        Label title = new Label("GAME OVER");
        title.setFont(FontManager.getInstance().getFont(64));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        
        Label reason = new Label("Too Many Failed Orders");
        reason.setFont(FontManager.getInstance().getFont(32));
        reason.setStyle("-fx-text-fill: white;");
        
        Label scoreLabel = new Label("Final Score: " + stageModel.getScore());
        scoreLabel.setFont(FontManager.getInstance().getFont(28));
        scoreLabel.setStyle("-fx-text-fill: white;");
        
        Label instructions = new Label("Press R to Restart | Press M for Menu");
        instructions.setFont(FontManager.getInstance().getFont(20));
        instructions.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
        
        content.getChildren().addAll(title, reason, scoreLabel, instructions);
        gameOverOverlay.getChildren().add(content);
        
        wrapper.getChildren().add(gameOverOverlay);
    }

    // Enhanced game over overlay with Restart & Menu callbacks
    public void showFinalGameOver(StageStatus status, Runnable onRestart, Runnable onMenu) {
        StackPane gameOverOverlay = new StackPane();
        gameOverOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.9);");
        gameOverOverlay.setId("finalGameOverOverlay");

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);

        Label title = new Label(status == StageStatus.SUCCESS ? "STAGE CLEARED" : "GAME OVER");
        title.setFont(FontManager.getInstance().getFont(64));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (status == StageStatus.SUCCESS ? "#2ecc71" : "#e74c3c") + ";");

        Label reason = new Label(status == StageStatus.SUCCESS ? "Time's Up - Passed" : "Stage Failed");
        reason.setFont(FontManager.getInstance().getFont(28));
        reason.setStyle("-fx-text-fill: white;");

        Label scoreLabel = new Label("Final Score: " + stageModel.getScore());
        scoreLabel.setFont(FontManager.getInstance().getFont(32));
        scoreLabel.setStyle("-fx-text-fill: white;");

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




