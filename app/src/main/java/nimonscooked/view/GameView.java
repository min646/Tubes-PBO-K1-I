package nimonscooked.view;

import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;

import nimonscooked.util.GameConfig;

/**
 * Main Game View - manages view switching between Menu, HowToPlay, StageSelect, and Stage
 */
public class GameView {
    private Stage primaryStage;
    private StackPane root;
    private MenuView menuView;
    private HowToPlayView howToPlayView;
    private StageSelectView stageSelectView;
    private StageView stageView;
    
    public void initialize(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Create root container
        root = new StackPane();
        root.setPrefWidth(GameConfig.GRID_WIDTH * GameConfig.TILE_SIZE);
        root.setPrefHeight(GameConfig.GRID_HEIGHT * GameConfig.TILE_SIZE);
        
        // Create scene
        Scene scene = new Scene(root, 
            GameConfig.GRID_WIDTH * GameConfig.TILE_SIZE, 
            GameConfig.GRID_HEIGHT * GameConfig.TILE_SIZE
        );
        
        // Setup stage
        primaryStage.setTitle("Nimons Cooked - Pizza Kitchen");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(e -> System.exit(0));
        primaryStage.show();
        
        // Request focus for keyboard input
        root.requestFocus();
    }
    
    /**
     * Show the main menu view
     */
    public void showMenu(MenuView menu) {
        this.menuView = menu;
        root.getChildren().clear();
        root.getChildren().add(menuView.getRoot());
        root.requestFocus();
    }
    
    /**
     * Show the how to play view
     */
    public void showHowToPlay() {
        if (howToPlayView == null) {
            howToPlayView = new HowToPlayView();
        }
        howToPlayView.setOnBack(e -> showMenu(menuView));
        root.getChildren().clear();
        root.getChildren().add(howToPlayView.getRoot());
        root.requestFocus();
    }
    
    /**
     * Show the stage select view
     */
    public void showStageSelect(StageSelectView stageSelectView) {
        this.stageSelectView = stageSelectView;
        root.getChildren().clear();
        root.getChildren().add(stageSelectView.getRoot());
        root.requestFocus();
    }
    
    /**
     * Show the stage gameplay view
     */
    public void showStage(nimonscooked.model.Stage stage) {
        stageView = new StageView();
        stageView.initialize(stage);
        root.getChildren().clear();
        root.getChildren().add(stageView.getRoot());
        root.requestFocus();
    }
    
    // Getters
    public StackPane getRoot() { return root; }
    public StageView getStageView() { return stageView; }
    public Stage getPrimaryStage() { return primaryStage; }
}
