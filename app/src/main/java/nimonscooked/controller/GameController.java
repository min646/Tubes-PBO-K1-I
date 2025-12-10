package nimonscooked.controller;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import nimonscooked.model.Game;
import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.ChefAction;
import nimonscooked.model.StageStatus;
import nimonscooked.util.GameConfig;
import nimonscooked.view.GameView;
import nimonscooked.view.AudioManager;

/**
 * Main Game Controller - handles game loop, input, and scene transitions
 * Implements MVC pattern coordinating Model (Game) and View (GameView)
 */
public class GameController {
    private Stage primaryStage;
    private Game game;
    private GameView gameView;
    private StageController stageController;
    private MenuController menuController;
    private AnimationTimer gameLoop;
    
    private boolean isPaused = false;
    private boolean gameOver = false;
    private String lastMapType = "D"; // Remember map type for restart
    private long lastMoveTime = 0;
    
    public void initialize(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialize Model
        game = new Game();
        
        // Initialize View
        gameView = new GameView();
        gameView.initialize(primaryStage);
        
        // Initialize Controllers
        menuController = new MenuController(game, gameView, this);
        
        // Setup scene with keyboard input handling
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            // If no scene yet, we'll set it up in showMainMenu
            Platform.runLater(this::showMainMenu);
        } else {
            setupInputHandling(scene);
            showMainMenu();
        }
    }
    
    /**
     * Setup keyboard input handling for the scene
     */
    private void setupInputHandling(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (stageController != null && !gameView.getRoot().isFocused()) {
                gameView.getRoot().requestFocus();
            }
            
            if (stageController != null) {
                handleKeyPressed(event);
            }
        });
    }
    
    /**
     * Handle keyboard input events
     */
    public void handleKeyPressed(KeyEvent event) {
        if (event.isConsumed()) return;
        
        // Block input if game over; only allow R (restart) and M (menu)
        if (gameOver) {
            switch (event.getCode()) {
                case R:
                    restartStage();
                    break;
                case M:
                    exitToMenu();
                    break;
                default:
                    return; // Ignore other keys
            }
            event.consume();
            return;
        }
        
        // ESC always works for pause/unpause
        if (event.getCode() == KeyCode.ESCAPE) {
            togglePause();
            event.consume();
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
            // Movement with cooldown OR Dash with Shift
            case W:
                handleMovementInput(Direction.UP, isShiftPressed, canMove, currentTime);
                event.consume();
                break;
            case A:
                handleMovementInput(Direction.LEFT, isShiftPressed, canMove, currentTime);
                event.consume();
                break;
            case S:
                handleMovementInput(Direction.DOWN, isShiftPressed, canMove, currentTime);
                event.consume();
                break;
            case D:
                handleMovementInput(Direction.RIGHT, isShiftPressed, canMove, currentTime);
                event.consume();
                break;
            
            // Actions
            case Q:
                stageController.handlePickupDrop();
                event.consume();
                break;
            case E:
                stageController.handleInteract();
                event.consume();
                break;
            
            // Switch chef
            case TAB:
                stageController.handleSwitchChef();
                event.consume();
                break;
            
            default:
                break;
        }
    }
    
    /**
     * Handle movement input - check for dash (Shift) or normal move
     */
    private void handleMovementInput(Direction dir, boolean isShiftPressed, boolean canMove, long currentTime) {
        if (isShiftPressed) {
            stageController.handleDash(dir);
        } else if (canMove) {
            stageController.handleMove(dir);
            lastMoveTime = currentTime;
        }
    }
    
    /**
     * Start game with specified map type
     */
    public void startGame(String mapType) {
        try {
            this.lastMapType = mapType;
            game.startStage(mapType);
            
            stageController = new StageController(game.getCurrentStage(), gameView.getStageView());
            
            // Initialize StageView
            gameView.getStageView().initialize(game.getCurrentStage());
            gameView.showStage(game.getCurrentStage());
            
            // Setup scene input after switching to stage view
            Scene scene = primaryStage.getScene();
            if (scene != null && scene.getOnKeyPressed() == null) {
                setupInputHandling(scene);
            }
            
            stageController.updateView();
            AudioManager.getInstance().playMusic("bossa_nova_raw.mp3");
            
            setupGameLoop();
            gameLoop.start();
            
            // Request focus for immediate keyboard input
            Platform.runLater(() -> {
                gameView.getRoot().requestFocus();
            });
            
        } catch (Exception e) {
            System.err.println("Error starting game: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Setup and manage the game loop
     */
    private void setupGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isPaused && game.getCurrentStage() != null) {
                    // Update game model
                    game.getCurrentStage().update(GameConfig.FRAME_TIME);
                    
                    // Check for game over condition
                    StageStatus status = game.getCurrentStage().getStatus();
                    if (status == StageStatus.FAIL || status == StageStatus.SUCCESS) {
                        handleGameOver();
                    }
                }
                
                // Always render to keep UI updated (timer, score, pause overlay)
                if (stageController != null) {
                    stageController.updateView();
                }
            }
        };
    }
    
    /**
     * Handle game over - show overlay with restart/menu options
     */
    private void handleGameOver() {
        gameLoop.stop();
        gameOver = true;
        
        // Freeze all chefs
        if (game.getCurrentStage() != null) {
            for (Chef chef : game.getCurrentStage().getChefs()) {
                chef.setCurrentAction(ChefAction.IDLE);
            }
        }
        
        // Show game over overlay
        if (stageController != null && stageController.getStageView() != null) {
            stageController.getStageView().showFinalGameOver(
                game.getCurrentStage().getStatus(),
                this::restartStage,
                this::exitToMenu
            );
        }
    }
    
    /**
     * Restart the current stage
     */
    private void restartStage() {
        gameOver = false;
        startGame(lastMapType);
    }
    
    /**
     * Toggle pause state
     */
    public void togglePause() {
        isPaused = !isPaused;
        
        if (isPaused) {
            if (game.getCurrentStage() != null) {
                game.getCurrentStage().pause();
            }
            AudioManager.getInstance().pauseMusic();
            if (stageController != null && stageController.getStageView() != null) {
                stageController.getStageView().showPauseOverlay();
            }
        } else {
            if (game.getCurrentStage() != null) {
                game.getCurrentStage().resume();
            }
            AudioManager.getInstance().resumeMusic();
            if (stageController != null && stageController.getStageView() != null) {
                stageController.getStageView().hidePauseOverlay();
            }
        }
    }
    
    /**
     * Exit to main menu
     */
    public void exitToMenu() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        
        AudioManager.getInstance().stopMusic();
        
        if (game.getCurrentStage() != null) {
            game.goToMainMenu();
        }
        
        // Reset game state
        gameOver = false;
        isPaused = false;
        stageController = null;
        
        showMainMenu();
    }
    
    /**
     * Show main menu
     */
    private void showMainMenu() {
        gameView.showMenu(menuController.createMenuView());
        
        // Setup scene input for menu
        Scene scene = primaryStage.getScene();
        if (scene != null) {
            scene.setOnKeyPressed(null); // Clear any stage-specific handlers
        }
    }
    
    // Getters for testing/debugging
    public Game getGame() { return game; }
    public GameView getGameView() { return gameView; }
    public StageController getStageController() { return stageController; }
    public boolean isPaused() { return isPaused; }
    public boolean isGameOver() { return gameOver; }
}
