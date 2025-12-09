package nimonscooked.util;

// Menyimpan semua konstanta game secara terpusat.

public class GameConfig {

    // Grid & Spatial Dimensions (Core Map System)
    public static final int GRID_WIDTH = 14;
    public static final int GRID_HEIGHT = 10;

    // Sprite & Rendering
    public static final int SPRITE_SIZE = 16;
    public static final int TILE_SCALE = 4;
    public static final int TILE_SIZE = SPRITE_SIZE * TILE_SCALE; // 64px

    // Game Logic & Rules (Stage System)
    public static final int MAX_CONSECUTIVE_FAILURES = 5;
    public static final int STAGE_DURATION_SECONDS = 180;
    public static final int ORDER_TIME_LIMIT = 60;

    // Timings (Ingredient & Station System)
    public static final int CUTTING_DURATION = 3000;        // 3 detik
    public static final int COOKING_DURATION = 12000;       // 12 detik
    public static final int BURN_DURATION = 24000;          // 24 detik
    public static final int WASHING_DURATION = 3000;        // 3 detik/plate
    public static final int DIRTY_PLATE_RETURN_DELAY = 10000; // 10 detik

    // Bonus Features & Extras
    public static final int DASH_DISTANCE = 3;
    public static final long DASH_COOLDOWN_MS = 2000;

    // Membuat constructor private untuk mencegah inisiasi variabel karena isi gameconfig hanya konstanta
    private GameConfig() {}
}
