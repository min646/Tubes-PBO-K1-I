package nimonscooked.view;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.List;
import java.util.function.Consumer;
import nimonscooked.model.StageResult;
import nimonscooked.model.StageStatus;

public class StageSelectView {
    private BorderPane root;
    private Consumer<String> onStageSelect;
    private Consumer<Void> onBack;
    private List<StageResult> history;
    private final FontManager fontManager = FontManager.getInstance();
    private final ImageManager imageManager = ImageManager.getInstance();
    
    private static class StageConfig {
        String name;
        String mapType;
        int targetScore;
        int timeLimit;
        String description;
        
        StageConfig(String name, String mapType, int targetScore, int timeLimit, String description) {
            this.name = name;
            this.mapType = mapType;
            this.targetScore = targetScore;
            this.timeLimit = timeLimit;
            this.description = description;
        }
    }

    private static final StageConfig[] STAGES = {
        new StageConfig("Easy", "D", 100, 180, "Easy target score"),
        new StageConfig("Normal", "D", 150, 180, "Increased target score"),
        new StageConfig("Hard", "D", 200, 180, "Expert challenge")
    };
    
    public void initialize(List<StageResult> history) {
        this.history = history;
        root = new BorderPane();
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        
        // background
        imageManager.applyBackground(root, "stage-select-bg.png", "#2c3e50");
        
        // Title
        VBox topBar = new VBox(10);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(30, 20, 20, 20));
        
        Label title = new Label("SELECT STAGE");
        title.setFont(fontManager.getFont(60));
        title.setStyle("-fx-text-fill: #0a1b2dff; -fx-effect: dropshadow(three-pass-box, #55aaffff, 3, 0.0, 1, 1");
        
        topBar.getChildren().add(title);
        root.setTop(topBar);
        
        // Stage selection
        GridPane stageGrid = new GridPane();
        stageGrid.setHgap(10);
        stageGrid.setVgap(10);
        stageGrid.setPadding(new Insets(20, 10, 20, 10));
        stageGrid.setAlignment(Pos.CENTER);
        
        for (int i = 0; i < STAGES.length; i++) {
            VBox stageCard = createStageCard(STAGES[i], i);
            stageGrid.add(stageCard, i % 3, i / 3);
        }
        
        ScrollPane scrollPane = new ScrollPane(stageGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #34495e; -fx-background-color: #34495e;");
        root.setCenter(scrollPane);
        
        // Back
        HBox bottomBar = new HBox();
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(20));
        
        Button backButton = new Button("Back to Menu");
        backButton.setFont(fontManager.getFont(20));
        backButton.setPrefSize(200, 50);
        
        // Pure CSS styling for button (keep background image for the view) with preserved font family
        String backFamily = fontManager.getFont(20).getFamily();
        String backBase = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 10px 30px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + backFamily + "'; -fx-font-size: 20px;";
        String backHover = "-fx-background-color: #293b4dff; -fx-text-fill: white; -fx-padding: 10px 30px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + backFamily + "'; -fx-font-size: 20px;";
        backButton.setStyle(backBase);
        backButton.setOnMouseEntered(e -> backButton.setStyle(backHover));
        backButton.setOnMouseExited(e -> backButton.setStyle(backBase));

        
        backButton.setOnAction(e -> {
            if (onBack != null) {
                onBack.accept(null);
            }
        });
        
        bottomBar.getChildren().add(backButton);
        root.setBottom(bottomBar);
    }
    
    private VBox createStageCard(StageConfig config, int stageIndex) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setMinWidth(280);
        card.setMaxWidth(280);
        
        // Stage name
        Label stageName = new Label(config.name);
        stageName.setFont(fontManager.getFont(24));
        stageName.setStyle("-fx-text-fill: #ffffffff;");
        
        // Status
        StageStatus status = getStageStatus(config.mapType);
        Label statusLabel = new Label(status.getDisplayName());
        statusLabel.setFont(fontManager.getFont(16));
        
        String statusColor = switch (status) {
            case SUCCESS -> "#27ae60";
            case IN_PROGRESS -> "#f39c12";
            case FAIL -> "#e74c3c";
            default -> "#95a5a6";
        };
        statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold;");
        
        // Map preview
        GridPane mapPreview = createMapPreview(config.mapType);
        
        // Stage info
        VBox infoBox = new VBox(5);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        infoBox.setPadding(new Insets(10));
        
        Label targetLabel = new Label("Target: " + config.targetScore + " points");
        Label timeLabel = new Label("Time: " + config.timeLimit + " seconds");
        Label descLabel = new Label("" + config.description);
        
        for (Label label : new Label[]{targetLabel, timeLabel, descLabel}) {
            label.setFont(fontManager.getFont(14));
            label.setStyle("-fx-text-fill: #bdc3c7;");
            label.setWrapText(true);
        }
        
        infoBox.getChildren().addAll(targetLabel, timeLabel, descLabel);
        
        // Play button with image
        Button playButton = new Button("PLAY");
        playButton.setFont(fontManager.getFont(18));
        playButton.setPrefSize(120, 40);
        
        // Pure CSS styling for play button with preserved font family
        String playFamily = fontManager.getFont(18).getFamily();
        String playBase = "-fx-background-color: #447E70; -fx-text-fill: white; -fx-padding: 8px 24px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + playFamily + "'; -fx-font-size: 18px;";
        String playHover = "-fx-background-color: #2a4b44ff; -fx-text-fill: white; -fx-padding: 8px 24px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + playFamily + "'; -fx-font-size: 18px;";
        playButton.setStyle(playBase);
        playButton.setOnMouseEntered(e -> playButton.setStyle(playHover));
        playButton.setOnMouseExited(e -> playButton.setStyle(playBase));

        
        playButton.setOnAction(e -> {
            if (onStageSelect != null) {
                onStageSelect.accept(config.mapType);
            }
        });
        
        card.getChildren().addAll(stageName, statusLabel, mapPreview, infoBox, playButton);
        
        return card;
    }
    
    private GridPane createMapPreview(String mapType) {
        GridPane preview = new GridPane();
        preview.setAlignment(Pos.CENTER);
        preview.setStyle("-fx-background-color: #1a252f; -fx-padding: 5;");
        
        int previewWidth = 14;
        int previewHeight = 10;
        int cellSize = 12;
        
        // Simplified map representation
        for (int y = 0; y < previewHeight; y++) {
            for (int x = 0; x < previewWidth; x++) {
                Rectangle cell = new Rectangle(cellSize, cellSize);
                
                // Determine cell type based on hardcoded map
                if (isWall(x, y)) {
                    cell.setFill(Color.web("#7f8c8d"));
                } else if (isStation(x, y)) {
                    cell.setFill(Color.web("#e67e22"));
                } else {
                    cell.setFill(Color.web("#ecf0f1"));
                }
                
                preview.add(cell, x, y);
            }
        }
        
        return preview;
    }
    
    private boolean isWall(int x, int y) {
        int[][] walls = {
            {0,0},{12,0},{13,0},
            {0,1},{12,1},{13,1},
            {0,2},{13,2},
            {0,3},{13,3},
            {0,4},{13,4},
            {0,5},{13,5},
            {0,6},{1,6},{2,6},{3,6},{10,6},{11,6},{12,6},{13,6},
            {0,7},{13,7},
            {0,8},{1,8},{2,8},{3,8},{10,8},{11,8},{12,8},{13,8},
            {0,9},{1,9},{2,9},{3,9},{10,9},{11,9},{12,9},{13,9}
        };
        for (int[] wall : walls) {
            if (wall[0] == x && wall[1] == y) return true;
        }
        return false;
    }
    
    private boolean isStation(int x, int y) {
        int[][] stations = {
            {1,0},{2,0},{3,0},{4,0},{5,0},{6,0},{7,0},{8,0},{9,0},{10,0},{11,0},
            {6,2},{12,2},{12,3},
            {1,4},{2,4},{3,4},{4,4},{5,4},{6,4},{7,4},{8,4},{9,4},{10,4},{11,4},{12,4},
            {6,6},{1,7},{12,7},
            {4,9},{5,9},{6,9},{7,9},{8,9},{9,9}
        };
        for (int[] station : stations) {
            if (station[0] == x && station[1] == y) return true;
        }
        return false;
    }
    
    private StageStatus getStageStatus(String mapType) {
        if (history == null) return StageStatus.NOT_STARTED;
        
        for (StageResult result : history) {
            if (result.getMapType().equals(mapType)) {
                if (result.getStatus() == StageStatus.SUCCESS) {
                    return StageStatus.SUCCESS;
                }
            }
        }
        return StageStatus.NOT_STARTED;
    }
    
    public void setOnStageSelect(Consumer<String> handler) {
        this.onStageSelect = handler;
    }
    
    public void setOnBack(Consumer<Void> handler) {
        this.onBack = handler;
    }
    
    public Parent getRoot() {
        return root;
    }
}
