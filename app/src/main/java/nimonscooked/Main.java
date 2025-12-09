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

            // window
            primaryStage.setTitle("Nimonscooked - Pizza Kitchen");
            primaryStage.setResizable(false);
            
            // CLOSE
            primaryStage.setOnCloseRequest(event -> {
                System.out.println("Menutup aplikasi...");
                Platform.exit();
                System.exit(0);
            });
            
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Gagal memulai aplikasi: ");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
