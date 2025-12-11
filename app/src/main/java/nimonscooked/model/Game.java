package nimonscooked.model;

import java.util.logging.Logger;

import nimonscooked.util.Observable;
import nimonscooked.util.Observer;

/**
 * Main Controller class yang mengatur flow aplikasi.
 * Mengelola transisi state (Menu -> Playing -> Result) dan jembatan input ke Stage.
 */
public class Game implements Observer {
    private static final Logger LOGGER = Logger.getLogger(Game.class.getName());

    public enum GameState {
        MAIN_MENU,
        STAGE_SELECT,
        PLAYING,
        RESULT_SCREEN
    }

    private GameState currentState;
    private Stage currentStage;
    private StageResult lastResult;

    public Game() {
        this.currentState = GameState.MAIN_MENU;
        this.currentStage = null;
        this.lastResult = null;
        LOGGER.info("Game initialized in Main Menu");
    }

    /**
     * Update loop utama yang dipanggil setiap frame.
     * Meneruskan delta time ke stage aktif jika sedang dalam state PLAYING.
     */
    public void update(double deltaTime) {
        if (currentState == GameState.PLAYING && currentStage != null) {
            currentStage.update(deltaTime); // Meneruskan update ke currentStage
        }
    }

    // State Management & Navigation

    public void startStage(String mapType) {
        LOGGER.info("Initializing stage: " + mapType);

        // Setup Map dan Stage baru
        Map map = new Map(mapType);
        this.currentStage = new Stage(map);

        // Register observer untuk menangani event game over
        this.currentStage.addObserver(this);

        // Start game logic
        this.currentStage.initialize();
        this.currentState = GameState.PLAYING;
    }

    public void goToMainMenu() {
        this.currentState = GameState.MAIN_MENU;

        // Cleanup stage sebelumnya
        if (this.currentStage != null) {
            this.currentStage.removeObserver(this);
            this.currentStage = null;
        }
        LOGGER.info("State changed to Main Menu");
    }

    public void goToStageSelect() {
        this.currentState = GameState.STAGE_SELECT;
        LOGGER.info("State changed to Stage Select");
    }

    // Input Handling

    public void handleInputMove(Direction dir) {
        if (currentState == GameState.PLAYING && currentStage != null) {
            Chef activeChef = currentStage.getActiveChef();

            // Validasi busy state sebelum menggerakkan chef
            if (!activeChef.isBusy()) {
                activeChef.move(dir, currentStage.getMap());
            }
        }
    }

    public void handleInputInteract() {
        // TODO: Implementasi interaksi chef dengan station
    }

    public void handleInputSwitchChef() {
        if (currentState == GameState.PLAYING && currentStage != null) {
            currentStage.switchChef();
        }
    }

    public void handlePauseResume() {
        if (currentState == GameState.PLAYING && currentStage != null) {
            if (currentStage.isPaused()) {
                currentStage.resume();
            } else {
                currentStage.pause();
            }
        }
    }

    // Observer Implementation

    @Override
    public void update(Observable o, Object arg) {
        // Filter event hanya dari stage yang sedang aktif
        if (o == currentStage && arg instanceof String) {
            String message = (String) arg;

            // Handle kondisi game over
            if (message.equals("GAME_OVER_SUCCESS") || message.equals("GAME_OVER_FAIL")) {
                LOGGER.info("Received Game Over signal: " + message);
                handleGameOver();
            }
        }
    }

    private void handleGameOver() {
        // Collect data statistik dari stage
        String mapType = currentStage.getMap().getMapType();
        int score = currentStage.getScore();
        StageStatus status = currentStage.getStatus();

        // Placeholder statistik pesanan (akan diimplementasikan di Stage getter)
        int served = 0;
        int failed = 0;

        // Buat result object
        this.lastResult = new StageResult(mapType, score, served, failed, status);
        LOGGER.info("Game Over. Result: " + lastResult);

        // Transisi ke layar hasil
        this.currentState = GameState.RESULT_SCREEN;

        // Detach observer
        this.currentStage.removeObserver(this);
        this.currentStage = null;
    }

    // Getters

    public GameState getCurrentState() { return currentState; }
    public Stage getCurrentStage() { return currentStage; }
    public StageResult getLastResult() { return lastResult; }
}