// GameController.java
package nimonscooked.controller;

<<<<<<< Updated upstream
import javafx.stage.Stage;
=======
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;

import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
import nimonscooked.model.Direction;
import nimonscooked.model.Game;
import nimonscooked.model.StageStatus;
>>>>>>> Stashed changes
import nimonscooked.util.GameConfig;
import nimonscooked.view.HowToPlayView;
import nimonscooked.view.MenuView;
import javafx.scene.Scene;

public class GameController {
<<<<<<< Updated upstream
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
=======
    private Game game;
    private GameView gameView;
    private StageController stageController;
    private MenuController menuController;
    private AnimationTimer gameLoop;
    private boolean isPaused = false;
    private boolean gameOver = false;
    private String lastMapType = "default"; // remember map type for restart
    private long lastMoveTime = 0;
    
    public void initialize(javafx.stage.Stage primaryStage) {
        // Initialize Model
        game = new Game();
        
        // Initialize View
        gameView = new GameView();
        gameView.initialize(primaryStage);
        
        // Initialize Controllers
        menuController = new MenuController(game, gameView, this);
        
        // Show main menu
        menuController.showMainMenu();
        
        // Setup keyboard input
        setupInputHandling(primaryStage.getScene());
    }
    
    private void setupInputHandling(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (stageController != null) {
                handleKeyPressed(event);
            }
        });
    }
    
    public void handleKeyPressed(KeyEvent event) {
        // Block normal input if game over; allow R (restart) and M (menu)
        if (gameOver) {
            switch (event.getCode()) {
                case R:
                    restartStage();
                    break;
                case M:
                    exitToMenu();
                    break;
                default:
                    return; // ignore other keys
            }
            return;
        }
        
        // ESC always works (for pause/unpause)
        if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
            togglePause();
            return;
        }
        
        // All other inputs only work when not paused
        if (isPaused) {
            return;
        }
        
        // Check movement cooldown
        long currentTime = System.currentTimeMillis();
        boolean canMove = (currentTime - lastMoveTime) >= GameConfig.MOVEMENT_COOLDOWN;
        boolean isShiftPressed = event.isShiftDown();
        
        switch (event.getCode()) {
            // Movement (with cooldown) atau Dash (dengan Shift)
            case W:
                handleMovementInput(Direction.UP, isShiftPressed, canMove, currentTime);
                break;
            case A:
                handleMovementInput(Direction.LEFT, isShiftPressed, canMove, currentTime);
                break;
            case S:
                handleMovementInput(Direction.DOWN, isShiftPressed, canMove, currentTime);
                break;
            case D:
                handleMovementInput(Direction.RIGHT, isShiftPressed, canMove, currentTime);
                break;
            
            // Actions
            case Q: stageController.handlePickupDrop(); break;
            case E: stageController.handleInteract(); break;
            
            // Switch chef
            case TAB: stageController.handleSwitchChef(); break;
            
            default: break;
        }
    }
    
    // Helper: handle movement dengan dash check
    private void handleMovementInput(Direction dir, boolean isShiftPressed, boolean canMove, long currentTime) {
        if (isShiftPressed) {
            stageController.handleDash(dir);
        } else if (canMove) {
            stageController.handleMove(dir);
            lastMoveTime = currentTime;
        }
    }
    
    public void startGame(String mapType) {
        try {
            this.lastMapType = mapType;
            game.startStage(mapType);
            
            gameView.showStage(game.getCurrentStage());
            stageController = new StageController(game.getCurrentStage(), gameView.getStageView());
            
            stageController.updateView();
            AudioManager.getInstance().playMusic("bossa_nova_raw.mp3");
            
            setupGameLoop();
            gameLoop.start();
            
        } catch (Exception e) {
            System.err.println("Error starting game: " + e.getMessage());
        }
    }
    
    private void setupGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isPaused) {
                    if (game.getCurrentStage() != null) {
                        game.getCurrentStage().update(GameConfig.FRAME_TIME);
                        
                        // Check game over
                        if (game.getCurrentStage().getStatus() == StageStatus.FAIL ||
                            game.getCurrentStage().getStatus() == StageStatus.SUCCESS) {
                            handleGameOver();
                        }
                    }
                }
                // Always render to keep UI updated (including timer and pause overlay)
                stageController.updateView();
            }
        };
    }
    
    private void handleGameOver() {
        gameLoop.stop();
        gameOver = true;
        // Freeze chefs (set action IDLE)
        for (Chef chef : game.getCurrentStage().getChefs()) {
            chef.setCurrentAction(ChefAction.IDLE);
        }
        // Show enhanced overlay with restart
        stageController.getStageView().showFinalGameOver(
            game.getCurrentStage().getStatus(),
            () -> restartStage(),
            () -> exitToMenu()
        );
    }

    private void restartStage() {
        gameOver = false;
        startGame(lastMapType);
    }
    
    public void togglePause() {
        isPaused = !isPaused;
        
        if (isPaused) {
            game.pauseStage();
            AudioManager.getInstance().pauseMusic();
            if (stageController != null && stageController.getStageView() != null) {
                stageController.getStageView().showPauseOverlay();
            }
        } else {
            game.resumeStage();
            AudioManager.getInstance().resumeMusic();
            if (stageController != null && stageController.getStageView() != null) {
                stageController.getStageView().hidePauseOverlay();
            }
        }
    }
    
    public void exitToMenu() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        // Stop background music when exiting to menu
        AudioManager.getInstance().stopMusic();
        game.exitToMenu();
        
        // Reset game state
        gameOver = false;
        isPaused = false;
        stageController = null;
        
        menuController.showMainMenu();
    }
>>>>>>> Stashed changes
}
