package nimonscooked.view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MenuView {
    private VBox root; // Container utama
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
        
        imageManager.applyBackground(root, "menu-bg.png", "#ffcc95ff");
        
        Label title = new Label("NIMONSCOOKED");
        title.setFont(FontManager.getInstance().getFont(60));
        title.setStyle("-fx-text-fill: #ffffffff; -fx-effect: dropshadow(three-pass-box, #34495eff, 10, 0.0, 1, 1);");
        
        Label subtitle = new Label("Pizza Kitchen");
        subtitle.setFont(FontManager.getInstance().getFont(24));
        subtitle.setStyle("-fx-text-fill: #faead7ff; -fx-effect: dropshadow(three-pass-box, #34495eff, 3, 0.0, 1, 1);");
        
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
        
        // Ensure font family stays consistent on hover
        String family = FontManager.getInstance().getFont(18).getFamily();
        // Pure CSS styling (base + hover), keep background via ImageManager
        String base = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 10px 24px; -fx-background-radius: 10; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + family + "'; -fx-font-size: 18px; -fx-font-weight: bold;";
        String hover = "-fx-background-color: #3d566e; -fx-text-fill: white; -fx-padding: 10px 24px; -fx-background-radius: 10; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + family + "'; -fx-font-size: 18px; -fx-font-weight: bold;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
        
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
