package nimonscooked.util;


/**
 * Singleton - Game Configuration
 * Menyimpan semua konstanta game
 */
public class GameConfig {
    private static GameConfig instance;
    
    // Grid dimensions
    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;
    
    // Sprite settings
    public static final int SPRITE_SIZE = 16;      // Original sprite size (16x16px)
    public static final int TILE_SCALE = 4;        // Scale multiplier
    public static final int TILE_SIZE = SPRITE_SIZE * TILE_SCALE; // 64px on screen
    
    // Game rules
    public static final int MAX_CONSECUTIVE_FAILURES = 5;
    public static final int INITIAL_ACTIVE_ORDERS = 3;
    public static final int MAX_ACTIVE_ORDERS = 3;              // Maximum orders displayed simultaneously
    public static final int STAGE_DURATION_SECONDS = 180;       // 3 minutes (180 seconds)
    public static final int ORDER_TIME_LIMIT = 60;              // 60 seconds per order
    public static final int SCORE_PASS_THRESHOLD = 100;         // Minimum score to pass stage
    
    // Timing (milliseconds) - Per SPEK
    public static final int CUTTING_DURATION = 3000;            // 3 seconds
    public static final int COOKING_DURATION = 12000;           // 12 seconds to COOKED
    public static final int BURN_DURATION = 24000;              // 24 seconds to BURNED
    public static final int WASHING_DURATION = 3000;            // 3 seconds per plate
    public static final int DIRTY_PLATE_RETURN_DELAY = 10000;   // 10 seconds after serving
    public static final int ORDER_SPAWN_INTERVAL = 25000;       // 20 seconds between order spawns
    
    // FPS and movement
    public static final double TARGET_FPS = 60.0;
    public static final double FRAME_TIME = 1000.0 / TARGET_FPS; // ~16.67ms
    public static final long MOVEMENT_COOLDOWN = 70;  // milliseconds between moves

    // Dash configuration (bonus feature)
    public static final int DASH_DISTANCE = 3;       // number of tiles to attempt (balanced: 2-4)
    public static final long DASH_COOLDOWN_MS = 2000; // cooldown per chef in milliseconds
    
    // Kitchen utensils capacity
    public static final int OVEN_CAPACITY = 3;
    
    private GameConfig() {
        // Private constructor for singleton
    }
    
    public static GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }
}




