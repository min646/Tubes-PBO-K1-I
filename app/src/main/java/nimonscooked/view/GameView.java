package nimonscooked.view;

<<<<<<< Updated upstream
public class GameView {
    
=======
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Main View Container - MVC Pattern
 * Manages switching between different views
 */
public class GameView {
    private Scene scene;
    private Stage primaryStage;
    private StackPane rootContainer;
    
    // Sub-views
    private StageView stageView;
    
    public void initialize(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.rootContainer = new StackPane();
        this.rootContainer.setStyle("-fx-background-color: black;"); // Black background instead of white
        
        // Create scene
        scene = new Scene(rootContainer, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Nimonscooked - Pizza Kitchen");
        primaryStage.setResizable(false);
    }
    
    public void showMenu(MenuView menuView) {
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(menuView.getRoot());
    }
    
    public void showStage(nimonscooked.model.Stage stage) {
        if (stageView == null) {
            stageView = new StageView();
        }
        stageView.initialize(stage);
        
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(stageView.getRoot());
        
        // Request focus for immediate keyboard input
        Platform.runLater(() -> {
            rootContainer.requestFocus();
            scene.getRoot().requestFocus();
        });
    }
    
    public void showHowToPlay(HowToPlayView howToPlayView) {
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(howToPlayView.getRoot());
    }
    
    public void showStageSelect(StageSelectView stageSelectView) {
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(stageSelectView.getRoot());
    }
    
    public StageView getStageView() {
        return stageView;
    }
>>>>>>> Stashed changes
}




