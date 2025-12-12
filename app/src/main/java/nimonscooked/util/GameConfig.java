package nimonscooked.util;

// Konfigurasi terpusat untuk konstanta game
public class GameConfig {

    // Dimensi map
    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;

    // Rendering (sprite dan tile)
    public static final int SPRITE_SIZE = 16;
    public static final int TILE_SCALE = 4;
    public static final int TILE_SIZE = SPRITE_SIZE * TILE_SCALE;

    // Game rules
    public static final int MAX_CONSECUTIVE_FAILURES = 5;
    public static final int INITIAL_ACTIVE_ORDERS = 3;
    public static final int MAX_ACTIVE_ORDERS = 3;
    public static final int STAGE_DURATION_SECONDS = 180;
    public static final int ORDER_TIME_LIMIT = 90;
    public static final int SCORE_PASS_THRESHOLD = 100;

    // Durasi proses (milidetik)
    public static final int CUTTING_DURATION = 3000;
    public static final int COOKING_DURATION = 12000;
    public static final int BURN_DURATION = 24000;
    public static final int WASHING_DURATION = 3000;
    public static final int DIRTY_PLATE_RETURN_DELAY = 10000;
    public static final int ORDER_SPAWN_INTERVAL = 30000;

    // Frame rate dan input
    public static final double TARGET_FPS = 60.0;
    public static final double FRAME_TIME = 1000.0 / TARGET_FPS;
    public static final long MOVEMENT_COOLDOWN = 90;

    // Skill dash
    public static final int DASH_DISTANCE = 3;
    public static final long DASH_COOLDOWN_MS = 1500;

    // Kapasitas
    public static final int OVEN_CAPACITY = 3;

    private GameConfig() {
        // Utility class, tidak perlu di-instantiate
    }
}