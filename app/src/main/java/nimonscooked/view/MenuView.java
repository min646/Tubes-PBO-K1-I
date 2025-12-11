package nimonscooked.view;


import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.image.Image;

/**
 * Main Menu View - Full Image-Based UI
 * Uses ImageManager for all backgrounds, buttons, and frames
 */
public class MenuView {
    private VBox root;
    private Button startButton;
    private Button howToPlayButton;
    private Button exitButton;
    private ImageManager imageManager;
    
    public void initialize() {
        imageManager = ImageManager.getInstance();
        
        root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        
        // Apply background image (with fallback)
        imageManager.applyBackground(root, "menu-bg.png", "#2c3e50");
        
        // Title with custom font
        Label title = new Label("NIMONSCOOKED");
        title.setFont(FontManager.getInstance().getFont(60));
        title.setStyle("-fx-text-fill: #ffffffff;");
        
        Label subtitle = new Label("Pizza Kitchen");
        subtitle.setFont(FontManager.getInstance().getFont(24));
        subtitle.setStyle("-fx-text-fill: #ffffffff;");
        
        // Create image-based buttons
        startButton = createButton("START GAME");
        howToPlayButton = createButton("HOW TO PLAY");
        exitButton = createButton("EXIT");
        
        root.getChildren().addAll(
            title,
            subtitle,
            startButton,
            howToPlayButton,
            exitButton
        );
    }
    
    private Button createButton(String text) {
        Button button = new Button(text);
        button.setFont(FontManager.getInstance().getFont(18));
        button.setPrefWidth(250);
        button.setPrefHeight(50);
        
        // Apply button images with hover effect
        imageManager.applyButtonImages(button, "button-normal.png", "button-hover.png");
        
        // Ensure text is visible
        button.setStyle(button.getStyle() + "-fx-text-fill: white;");
        
        return button;
    }
    
    public void setOnStartGame(EventHandler<ActionEvent> handler) {
        startButton.setOnAction(handler);
    }
    
    public void setOnHowToPlay(EventHandler<ActionEvent> handler) {
        howToPlayButton.setOnAction(handler);
    }
    
    public void setOnExit(EventHandler<ActionEvent> handler) {
        exitButton.setOnAction(handler);
    }
    
    public Parent getRoot() {
        return root;
    }
}




