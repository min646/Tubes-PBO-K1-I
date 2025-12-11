package nimonscooked.util;

// Menyimpan semua konstanta game secara terpusat.

public class GameConfig {
    private static GameConfig instance;

    private GameConfig() {
    }

    // Dimensi 14x10
    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;
    
    // Setting sprite
    public static final int SPRITE_SIZE = 16;
    public static final int TILE_SCALE = 4;
    public static final int TILE_SIZE = SPRITE_SIZE * TILE_SCALE; // 64px di screen
    
    // Game
    public static final int MAX_CONSECUTIVE_FAILURES = 5;
    public static final int INITIAL_ACTIVE_ORDERS = 3;
    public static final int MAX_ACTIVE_ORDERS = 3;
    public static final int STAGE_DURATION_SECONDS = 180;
    public static final int ORDER_TIME_LIMIT = 60;
    public static final int SCORE_PASS_THRESHOLD = 100;
    
    // Timing
    public static final int CUTTING_DURATION = 3000;            // 3 detik
    public static final int COOKING_DURATION = 12000;           // 12 detik ke COOKED
    public static final int BURN_DURATION = 24000;              // 24 detik ke BURNED
    public static final int WASHING_DURATION = 3000;            // 3 detik per plate
    public static final int DIRTY_PLATE_RETURN_DELAY = 10000;   // 10 detik habis serving
    public static final int ORDER_SPAWN_INTERVAL = 25000;       // 25 detik order spawn
    
    // FPS and movement
    public static final double TARGET_FPS = 60.0;
<<<<<<< Updated upstream
    public static final long MOVEMENT_COOLDOWN = 70; // Per input WASD (biar gak kecepetan jalannya)
    
=======
    public static final double FRAME_TIME = 1000.0 / TARGET_FPS;
    public static final long MOVEMENT_COOLDOWN = 90;

>>>>>>> Stashed changes
    // Mw bonus 
    public static final int DASH_DISTANCE = 3;
    public static final long DASH_COOLDOWN_MS = 2000;
    
    // Kapasitas
    public static final int OVEN_CAPACITY = 3;
    
    

    public static GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }
}