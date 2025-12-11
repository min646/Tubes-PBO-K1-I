package nimonscooked;

import javafx.application.Application;
import javafx.stage.Stage;
import nimonscooked.controller.GameController;
import nimonscooked.view.SpriteManager;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load sprites PERTAMA
        SpriteManager.getInstance().loadSprites();
        
        // Initialize game controller
        GameController gameController = new GameController();
        gameController.initialize(primaryStage);
        
        primaryStage.setTitle("Nimonscooked - Pizza Kitchen");
        primaryStage.setResizable(false);
        
        // Handle window close to stop all threads properly
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("[EXIT] Application closing...");
            javafx.application.Platform.exit();
            System.exit(0);
        });
        
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}




