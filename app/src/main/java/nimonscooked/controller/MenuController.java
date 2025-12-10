package nimonscooked.controller;

import nimonscooked.model.Game;
import nimonscooked.view.GameView;
import nimonscooked.view.MenuView;
import nimonscooked.view.StageSelectView;

/**
 * Menu Controller - handles menu navigation and stage selection
 */
public class MenuController {
    private GameView gameView;
    private GameController gameController;
    
    public MenuController(Game game, GameView gameView, GameController gameController) {
        this.gameView = gameView;
        this.gameController = gameController;
    }
    
    /**
     * Create and configure main menu view with event handlers
     */
    public MenuView createMenuView() {
        MenuView menuView = new MenuView();
        
        menuView.setOnStartGame(e -> showStageSelect());
        menuView.setOnHowToPlay(e -> gameView.showHowToPlay());
        menuView.setOnExit(e -> System.exit(0));
        
        return menuView;
    }
    
    /**
     * Show stage selection screen (with hardcoded Map D)
     */
    private void showStageSelect() {
        StageSelectView stageSelectView = new StageSelectView();
        
        // Set callback for stage selection - always uses Map D (hardcoded)
        stageSelectView.setOnStageSelect(e -> {
            gameController.startGame("D");
        });
        
        stageSelectView.setOnBack(e -> {
            gameView.showMenu(createMenuView());
        });
        
        gameView.showStageSelect(stageSelectView);
    }
}
