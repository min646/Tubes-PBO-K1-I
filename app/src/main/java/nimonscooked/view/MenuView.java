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
    
    public MenuView() {
        initView();
    }
    
    private void initView() {
        root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        
        root.setStyle("-fx-background-color: #2c3e50;");
        
        Label title = new Label("NIMONSCOOKED");
        title.setFont(FontManager.getInstance().getTitleFont());
        title.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        
        Label subtitle = new Label("Pizza Kitchen");
        subtitle.setFont(FontManager.getInstance().getBodyFont());
        subtitle.setStyle("-fx-text-fill: #bdc3c7;");
        
        startButton = createButton("START GAME");
        howToPlayButton = createButton("HOW TO PLAY");
        exitButton = createButton("EXIT");
        
        // Masukkan ke dalam VBox
        root.getChildren().addAll(title, subtitle, startButton, howToPlayButton, exitButton);
    }
    
    private Button createButton(String text) {
        Button btn = new Button(text);
        btn.setFont(FontManager.getInstance().getFont(18));
        btn.setPrefSize(250, 50); // Ukuran tombol
        
        String defaultStyle = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;";
        String hoverStyle = "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;";
        
        btn.setStyle(defaultStyle);
        
        // Hover
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(defaultStyle));
        
        return btn;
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
