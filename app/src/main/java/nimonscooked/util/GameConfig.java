package nimonscooked.util;

// Menyimpan semua konstanta game secara terpusat.

public class GameConfig {
    private GameConfig() {
    }

    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;
    
    public static final int SPRITE_SIZE = 16;
    public static final int TILE_SCALE = 4;
    public static final int TILE_SIZE = SPRITE_SIZE * TILE_SCALE;
    
    public static final int MAX_CONSECUTIVE_FAILURES = 5;
    public static final int MAX_ACTIVE_ORDERS = 3;
    public static final int STAGE_DURATION_SECONDS = 180;
    public static final int ORDER_TIME_LIMIT = 60;
    public static final int SCORE_PASS_THRESHOLD = 100;
    public static final int CUTTING_DURATION = 3000;
    public static final int COOKING_DURATION = 12000;
    public static final int BURN_DURATION = 24000;
    public static final int WASHING_DURATION = 3000;
    public static final int DIRTY_PLATE_RETURN_DELAY = 10000;
    public static final int ORDER_SPAWN_INTERVAL = 15000;
    
    public static final double TARGET_FPS = 60.0;
    public static final long FRAME_TIME = (long)(1000.0 / TARGET_FPS); // 16.67ms per frame
    public static final long MOVEMENT_COOLDOWN = 70; // Per input WASD (biar gak kecepatan jalannya)
    
    // Mw bonus 
    public static final int DASH_DISTANCE = 3;
    public static final long DASH_COOLDOWN_MS = 2000;
    
    public static final int OVEN_CAPACITY = 3;
}
