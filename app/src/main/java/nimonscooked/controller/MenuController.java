package nimonscooked.controller;

import java.util.List;

import javafx.application.Platform;

import nimonscooked.model.Game;
import nimonscooked.model.StageResult;
import nimonscooked.view.GameView;
import nimonscooked.view.HowToPlayView;
import nimonscooked.view.MenuView;
import nimonscooked.view.StageSelectView;

public class MenuController {
    private GameView gameView;
    private GameController gameController;
    private MenuView menuView;
    private Game game;
    
    public MenuController(Game game, GameView gameView, GameController gameController) {
        this.game = game;
        this.gameView = gameView;
        this.gameController = gameController;
    }
    
    public void showMainMenu() {
        menuView = new MenuView();
        menuView.initialize();
        
        // Bind button events
        menuView.setOnStartGame(e -> showStageSelect());
        menuView.setOnHowToPlay(e -> showHowToPlay());
        menuView.setOnExit(e -> handleExit());
        
        gameView.showMenu(menuView);
    }
    
    private void showStageSelect() {
        StageSelectView stageSelectView = new StageSelectView();
        List<StageResult> history = game.getStageHistory();
        stageSelectView.initialize(history);
        
        stageSelectView.setOnStageSelect(mapType -> {
            gameController.startGame(mapType);
        });
        
        stageSelectView.setOnBack(v -> showMainMenu());
        
        gameView.showStageSelect(stageSelectView);
    }
    
    private void showHowToPlay() {
        HowToPlayView howToPlayView = new HowToPlayView();
        howToPlayView.initialize();
        howToPlayView.setOnBack(e -> showMainMenu());
        
        gameView.showHowToPlay(howToPlayView);
    }
    
    private void handleExit() {
        Platform.exit();
    }
}




