package nimonscooked.view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

public class HowToPlayView {
    private VBox root;
    private Button backButton;
    
    public HowToPlayView() {
        initView();
    }
    
    private void initView() {
        
        root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #2c3e50;");
        
        Label title = new Label("HOW TO PLAY");
        
        title.setFont(FontManager.getInstance().getFont(32)); 
        title.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        
        String textContent = 
            "WASD   : Gerak Chef\n" +
            "E         : Interaksi (Potong/Masak/Cuci)\n" +
            "Q        : Ambil / Taruh Item\n" +
            "TAB    : Ganti Chef (Switch)\n" +
            "ESC    : Pause Game";
            
        Label instructions = new Label(textContent);
        instructions.setFont(FontManager.getInstance().getFont(20));
        instructions.setStyle("-fx-text-fill: #bdc3c7;");
        instructions.setTextAlignment(TextAlignment.LEFT);
        
        backButton = new Button("BACK TO MENU");
        backButton.setFont(FontManager.getInstance().getFont(18));
        
        // Styling tombol
        String defaultStyle = "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;";
        String hoverStyle = "-fx-background-color: #c0392b; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5;";
        
        backButton.setStyle(defaultStyle);
        backButton.setPrefWidth(200);
        
        // Hover
        backButton.setOnMouseEntered(e -> backButton.setStyle(hoverStyle));
        backButton.setOnMouseExited(e -> backButton.setStyle(defaultStyle));
        
        root.getChildren().addAll(title, instructions, backButton);
    }
    
    public void setOnBack(EventHandler<ActionEvent> handler) {
        backButton.setOnAction(handler);
    }
    
    public Parent getRoot() {
        return root;
    }
}
