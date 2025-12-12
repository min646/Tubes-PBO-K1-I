// GameController.java
package nimonscooked.controller;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;

import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
import nimonscooked.model.Direction;
import nimonscooked.model.Game;
import nimonscooked.model.StageStatus;
import nimonscooked.util.GameConfig;
import nimonscooked.view.AudioManager;
import nimonscooked.view.GameView;

// Mengontrol jalannya game dan tangani input pemain
public class GameController {
    // ===== DEPENDENCIES =====
    private Game game;
    private GameView gameView;
    private StageController stageController;
    private MenuController menuController;
    
    // ===== STATE =====
    private AnimationTimer gameLoop;
    private boolean isPaused = false;
    private boolean gameOver = false;
    private String lastMapType = "default";
    private long lastMoveTime = 0;
    // ===== INITIALIZATION =====
    
    // Setup controller dan tampilin main menu
    public void initialize(javafx.stage.Stage primaryStage) {
        // Inisialisasi model
        game = new Game();
        
        // Inisialisasi view
        gameView = new GameView();
        gameView.initialize(primaryStage);
        
        // Inisialisasi controllers
        menuController = new MenuController(game, gameView, this);
        
        // Tampilkan main menu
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
    
    // Penanganan input keyboard
    
    // Tangani tombol yang ditekan pemain
    public void handleKeyPressed(KeyEvent event) {
        // Saat game over, hanya izinkan R (restart) dan M (menu)
        if (gameOver) {
            handleGameOverInput(event);
            return;
        }
        
        // ESC selalu aktif untuk pause/unpause
        if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
            togglePause();
            return;
        }
        
        // Input lain hanya bekerja saat tidak sedang pause
        if (isPaused) {
            return;
        }
        
        handleGameInput(event);
    }
    
    // Saat game selesai, hanya terima R (restart) dan M (menu)
    private void handleGameOverInput(KeyEvent event) {
        switch (event.getCode()) {
            case R:
                restartStage();
                break;
            case M:
                exitToMenu();
                break;
            default:
                break;
        }
    }
    
    // Tangani input saat game sedang berjalan
    private void handleGameInput(KeyEvent event) {
        long currentTime = System.currentTimeMillis();
        boolean canMove = (currentTime - lastMoveTime) >= GameConfig.MOVEMENT_COOLDOWN;
        boolean isShiftPressed = event.isShiftDown();
        
        switch (event.getCode()) {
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
            case Q:
                stageController.handlePickupDrop();
                break;
            case E:
                stageController.handleInteract();
                break;
            case TAB:
                stageController.handleSwitchChef();
                break;
            default:
                break;
        }
    }
    
    // Cek cooldown dan shift-key untuk dash atau gerak normal
    private void handleMovementInput(Direction dir, boolean isShiftPressed, boolean canMove, long currentTime) {
        if (isShiftPressed) {
            stageController.handleDash(dir);
        } else if (canMove) {
            stageController.handleMove(dir);
            lastMoveTime = currentTime;
        }
    }
    
    // Siklus hidup game
    
    // Mulai permainan di map yang dipilih
    public void startGame(String mapType) {
        try {
            this.lastMapType = mapType;
            game.startStage(mapType);
            
            gameView.showStage(game.getCurrentStage());
            stageController = new StageController(game.getCurrentStage(), gameView.getStageView());
            
            // Wire 'M' key dalam pause overlay untuk kembali ke main menu
            if (gameView.getStageView() != null) {
                gameView.getStageView().setOnMenuAction(() -> exitToMenu());
            }
            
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
                        
                        // Cek apakah game selesai
                        checkGameStatus();
                    }
                }
                // Selalu render untuk update UI (timer dan pause overlay)
                stageController.updateView();
            }
        };
    }
    
    // Cek apakah game sudah berakhir
    private void checkGameStatus() {
        StageStatus status = game.getCurrentStage().getStatus();
        if (status == StageStatus.FAIL || status == StageStatus.SUCCESS) {
            handleGameOver();
        }
    }
    
    // Game selesai (menang atau kalah), freeze chef dan tampil hasil
    private void handleGameOver() {
        gameLoop.stop();
        gameOver = true;
        
        // Freeze semua chefs (set action IDLE)
        for (Chef chef : game.getCurrentStage().getChefs()) {
            chef.setCurrentAction(ChefAction.IDLE);
        }
        
        // Save hasil stage ke history segera saat game over (jangan tunggu exit ke menu)
        game.saveStageResult();
        
        // Tampilkan overlay dengan opsi restart/menu
        stageController.getStageView().showFinalGameOver(
            game.getCurrentStage().getStatus(),
            this::restartStage,
            this::exitToMenu
        );
    }
    
    // Restart stage yang sama
    private void restartStage() {
        gameOver = false;
        startGame(lastMapType);
    }
    
    // Pause atau lanjut permainan
    public void togglePause() {
        isPaused = !isPaused;
        
        if (isPaused) {
            pauseGame();
        } else {
            resumeGame();
        }
    }
    
    // Pause game dan tampil pause overlay
    private void pauseGame() {
        game.pauseStage();
        AudioManager.getInstance().pauseMusic();
        
        if (stageController != null && stageController.getStageView() != null) {
            stageController.getStageView().showPauseOverlay();
        }
    }
    
    // Lanjut game dan tutup pause overlay
    private void resumeGame() {
        game.resumeStage();
        AudioManager.getInstance().resumeMusic();
        
        if (stageController != null && stageController.getStageView() != null) {
            stageController.getStageView().hidePauseOverlay();
        }
    }
    
    // Kembali ke main menu dan stop game
    public void exitToMenu() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        
        // Hentikan semua background thread
        if (game.getCurrentStage() != null) {
            game.getCurrentStage().stopAllThreads();
        }
        
        // Hentikan musik background
        AudioManager.getInstance().stopMusic();
        game.exitToMenu();
        
        // Reset game state
        gameOver = false;
        isPaused = false;
        stageController = null;
        
        menuController.showMainMenu();
    }
}
