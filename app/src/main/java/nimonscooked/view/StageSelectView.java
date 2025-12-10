package nimonscooked.view;

import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Stage Selection View - shows stage options for Map D
 */
public class StageSelectView {
    private BorderPane root;
    private EventHandler<javafx.event.ActionEvent> onStageSelect;
    private EventHandler<javafx.event.ActionEvent> onBack;
    
    public StageSelectView() {
        initView();
    }
    
    private void initView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");
        
        // Title
        VBox topBar = new VBox(10);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(30, 20, 20, 20));
        
        Label title = new Label("SELECT STAGE");
        title.setFont(FontManager.getInstance().getTitleFont());
        title.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        
        topBar.getChildren().add(title);
        root.setTop(topBar);
        
        // Stage selection area (single stage for Map D)
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));
        
        VBox stageCard = createStageCard("Stage 1", "D", 180, "Basic kitchen layout");
        centerBox.getChildren().add(stageCard);
        
        root.setCenter(centerBox);
        
        // Back button
        HBox bottomBar = new HBox();
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(20));
        
        Button backButton = new Button("Back to Menu");
        backButton.setFont(FontManager.getInstance().getFont(18));
        backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 10px 30px; -fx-background-radius: 5;");
        backButton.setOnAction(e -> {
            if (onBack != null) {
                onBack.handle(e);
            }
        });
        
        bottomBar.getChildren().add(backButton);
        root.setBottom(bottomBar);
    }
    
    private VBox createStageCard(String stageName, String mapType, int duration, String description) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color: #34495e; -fx-background-radius: 10; -fx-border-color: #7f8c8d; -fx-border-radius: 10; -fx-border-width: 2;");
        card.setMinWidth(280);
        card.setMaxWidth(280);
        
        Label nameLabel = new Label(stageName);
        nameLabel.setFont(FontManager.getInstance().getFont(24));
        nameLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        
        Label mapLabel = new Label("Map: " + mapType);
        mapLabel.setFont(FontManager.getInstance().getFont(16));
        mapLabel.setStyle("-fx-text-fill: #bdc3c7;");
        
        Label durationLabel = new Label("Duration: " + duration + "s");
        durationLabel.setFont(FontManager.getInstance().getFont(16));
        durationLabel.setStyle("-fx-text-fill: #bdc3c7;");
        
        Label descLabel = new Label(description);
        descLabel.setFont(FontManager.getInstance().getFont(14));
        descLabel.setStyle("-fx-text-fill: #95a5a6;");
        descLabel.setWrapText(true);
        
        Button playButton = new Button("PLAY");
        playButton.setFont(FontManager.getInstance().getFont(18));
        playButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 12px 40px; -fx-background-radius: 5;");
        playButton.setMinWidth(150);
        playButton.setOnMouseEntered(e -> playButton.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-padding: 12px 40px; -fx-background-radius: 5;"));
        playButton.setOnMouseExited(e -> playButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 12px 40px; -fx-background-radius: 5;"));
        playButton.setOnAction(e -> {
            if (onStageSelect != null) {
                onStageSelect.handle(e);
            }
        });
        
        card.getChildren().addAll(nameLabel, mapLabel, durationLabel, descLabel, playButton);
        return card;
    }
    
    // Event setters
    public void setOnStageSelect(EventHandler<javafx.event.ActionEvent> handler) {
        this.onStageSelect = handler;
    }
    
    public void setOnBack(EventHandler<javafx.event.ActionEvent> handler) {
        this.onBack = handler;
    }
    
    public Parent getRoot() {
        return root;
    }
}

