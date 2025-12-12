package nimonscooked;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import nimonscooked.controller.GameController;
import nimonscooked.view.SpriteManager;

public class Main extends Application{
    @Override
    public void start(Stage primaryStage) {
        try {
            SpriteManager.getInstance().loadSprites();

            GameController controller = new GameController();
            controller.initialize(primaryStage);

            // Setup window
            primaryStage.setTitle("Nimonscooked - Pizza Kitchen");
            primaryStage.setResizable(false);
            
            // Handle window close
            primaryStage.setOnCloseRequest(event -> {
                Platform.exit();
                System.exit(0);
            });
            
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
