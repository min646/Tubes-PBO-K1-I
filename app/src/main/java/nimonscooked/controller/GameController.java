package nimonscooked.controller;

import javafx.stage.Stage;
import nimonscooked.util.GameConfig;
import nimonscooked.view.HowToPlayView;
import nimonscooked.view.MenuView;
import javafx.scene.Scene;

public class GameController {
    private Stage stage;
    private MenuView menuView;
    
    public void initialize(Stage stage) {
        this.stage = stage;
        showMainMenu();
    }
    
    public void showMainMenu() {
        menuView = new MenuView();
        
        menuView.setOnStartGame(e -> System.out.println("msk ke stage select"));
        menuView.setOnHowToPlay(e -> showHowToPlay());
        menuView.setOnExit(e -> stage.close());
        
        // Scene
        Scene scene = new Scene(menuView.getRoot(), 
            GameConfig.GRID_WIDTH * GameConfig.TILE_SIZE, 
            GameConfig.GRID_HEIGHT * GameConfig.TILE_SIZE
        );
        
        stage.setScene(scene);
    }
    
    private void showHowToPlay() {
        HowToPlayView helpView = new HowToPlayView();
        helpView.setOnBack(e -> showMainMenu());
        
        stage.getScene().setRoot(helpView.getRoot());
    }
}
