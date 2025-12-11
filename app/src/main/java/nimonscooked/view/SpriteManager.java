package nimonscooked.view;


import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

import nimonscooked.model.Direction;
import nimonscooked.model.TileType;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;
import nimonscooked.util.GameConfig;

/**
 * Singleton - Sprite Manager
 * Loads and manages all game sprites (16x16 scaled to 64x64)
 */
public class SpriteManager {
    private static SpriteManager instance;
    
    private Map<String, Image> sprites;
    private Map<String, Image> scaledSprites;
    
    private static final int SPRITE_SIZE = GameConfig.SPRITE_SIZE; // 16
    private double scale;
    
    private SpriteManager() {
        this.sprites = new HashMap<>();
        this.scaledSprites = new HashMap<>();
        this.scale = GameConfig.TILE_SCALE; // 4.0
    }
    
    public static SpriteManager getInstance() {
        if (instance == null) {
            instance = new SpriteManager();
        }
        return instance;
    }
    
    /**
     * Load all sprites from resources
     */
    public void loadSprites() {
        try {
            // Load spritesheet (example: 256x256 with 16x16 tiles)
            Image spritesheet = new Image(
                getClass().getResourceAsStream("/sprite/tiles.png")
            );
            
            // Crop and load individual sprites
            loadTileSprites(spritesheet);
            loadChefSprites(spritesheet);
            loadIngredientSprites(spritesheet);
            loadStationSprites(spritesheet);
            loadUtensilSprites(spritesheet);
            
            // Add placeholder for missing sprites
            sprites.put("missing", createMissingSprite());
            
            // Scale all sprites
            scaleAllSprites();
            
        } catch (Exception e) {
            System.err.println("Error loading sprites: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadTileSprites(Image spritesheet) {
        sprites.put("floor", cropSprite(spritesheet, 0, 0, SPRITE_SIZE));
        sprites.put("wall", cropSprite(spritesheet, 16, 0, SPRITE_SIZE));
        sprites.put("spawn_point", cropSprite(spritesheet, 32, 0, SPRITE_SIZE));
    }
    
    private void loadChefSprites(Image spritesheet) {
        // Chef 1 (Row 1)
        sprites.put("chef1_down", cropSprite(spritesheet, 0, 16, SPRITE_SIZE));
        sprites.put("chef1_up", cropSprite(spritesheet, 16, 16, SPRITE_SIZE));
        sprites.put("chef1_left", cropSprite(spritesheet, 32, 16, SPRITE_SIZE));
        sprites.put("chef1_right", cropSprite(spritesheet, 48, 16, SPRITE_SIZE));
        
        // Chef 2 (Row 1 continued)
        sprites.put("chef2_down", cropSprite(spritesheet, 64, 16, SPRITE_SIZE));
        sprites.put("chef2_up", cropSprite(spritesheet, 80, 16, SPRITE_SIZE));
        sprites.put("chef2_left", cropSprite(spritesheet, 96, 16, SPRITE_SIZE));
        sprites.put("chef2_right", cropSprite(spritesheet, 112, 16, SPRITE_SIZE));
    }
    
    private void loadIngredientSprites(Image spritesheet) {
        // Row 2: RAW ingredients
        sprites.put("adonan_raw", cropSprite(spritesheet, 0, 32, SPRITE_SIZE));
        sprites.put("tomat_raw", cropSprite(spritesheet, 16, 32, SPRITE_SIZE));
        sprites.put("keju_raw", cropSprite(spritesheet, 32, 32, SPRITE_SIZE));
        sprites.put("sosis_raw", cropSprite(spritesheet, 48, 32, SPRITE_SIZE));
        sprites.put("ayam_raw", cropSprite(spritesheet, 64, 32, SPRITE_SIZE));
        
        // Row 3: CHOPPED ingredients
        sprites.put("adonan_chopped", cropSprite(spritesheet, 0, 48, SPRITE_SIZE));
        sprites.put("tomat_chopped", cropSprite(spritesheet, 16, 48, SPRITE_SIZE));
        sprites.put("keju_chopped", cropSprite(spritesheet, 32, 48, SPRITE_SIZE));
        sprites.put("sosis_chopped", cropSprite(spritesheet, 48, 48, SPRITE_SIZE));
        sprites.put("ayam_chopped", cropSprite(spritesheet, 64, 48, SPRITE_SIZE));
        
        // Row 4: COOKED ingredients
        sprites.put("adonan_cooked", cropSprite(spritesheet, 0, 64, SPRITE_SIZE));
        sprites.put("tomat_cooked", cropSprite(spritesheet, 16, 64, SPRITE_SIZE));
        sprites.put("keju_cooked", cropSprite(spritesheet, 32, 64, SPRITE_SIZE));
        sprites.put("sosis_cooked", cropSprite(spritesheet, 48, 64, SPRITE_SIZE));
        sprites.put("ayam_cooked", cropSprite(spritesheet, 64, 64, SPRITE_SIZE));
    }
    
    private void loadStationSprites(Image spritesheet) {
        sprites.put("station_cutting_station", cropSprite(spritesheet, 0, 80, SPRITE_SIZE));
        sprites.put("station_cooking_station", cropSprite(spritesheet, 16, 80, SPRITE_SIZE));
        sprites.put("station_assembly_station", cropSprite(spritesheet, 32, 80, SPRITE_SIZE));
        sprites.put("station_washing_station", cropSprite(spritesheet, 48, 80, SPRITE_SIZE));
        sprites.put("station_washing_storage", cropSprite(spritesheet, 128, 80, SPRITE_SIZE)); // Utensil rack sprite
        sprites.put("station_serving_counter", cropSprite(spritesheet, 64, 80, SPRITE_SIZE));
        sprites.put("station_ingredient_storage", cropSprite(spritesheet, 80, 80, SPRITE_SIZE));
        sprites.put("station_plate_storage", cropSprite(spritesheet, 96, 80, SPRITE_SIZE));
        sprites.put("station_trash_station", cropSprite(spritesheet, 112, 80, SPRITE_SIZE));
    }

    private void loadUtensilSprites(Image spritesheet) {
        sprites.put("plate_clean", cropSprite(spritesheet, 0, 96, SPRITE_SIZE));
        sprites.put("plate_dirty", cropSprite(spritesheet, 16, 96, SPRITE_SIZE));
        // Removed: oven sprite here (stations use cooking_station sprite)
        
        // Different pizza sprites based on type
        sprites.put("dish_margherita", cropSprite(spritesheet, 80, 96, SPRITE_SIZE));
        sprites.put("dish_sosis", cropSprite(spritesheet, 96, 96, SPRITE_SIZE));
        sprites.put("dish_ayam", cropSprite(spritesheet, 112, 96, SPRITE_SIZE));
        sprites.put("dish_unknown", cropSprite(spritesheet, 128, 96, SPRITE_SIZE));
    }

    /**
     * Crop sprite from spritesheet
     */
    private Image cropSprite(Image spritesheet, int x, int y, int size) {
        try {
            PixelReader reader = spritesheet.getPixelReader();
            
            if (x + size > spritesheet.getWidth() || y + size > spritesheet.getHeight()) {
                System.err.println("Warning: Sprite at (" + x + "," + y + ") out of bounds. Using missing sprite.");
                return createMissingSprite();
            }
            
            WritableImage sprite = new WritableImage(reader, x, y, size, size);
            return sprite;
        } catch (Exception e) {
            System.err.println("Error cropping sprite at (" + x + "," + y + "): " + e.getMessage());
            return createMissingSprite();
        }
    }

    /**
     * Create placeholder sprite for missing assets
     */
    private Image createMissingSprite() {
        WritableImage img = new WritableImage(SPRITE_SIZE, SPRITE_SIZE);
        for (int y = 0; y < SPRITE_SIZE; y++) {
            for (int x = 0; x < SPRITE_SIZE; x++) {
                // Pink checkerboard pattern
                boolean isPink = ((x / 4) + (y / 4)) % 2 == 0;
                img.getPixelWriter().setColor(x, y, 
                    isPink ? Color.MAGENTA : Color.BLACK);
            }
        }
        return img;
    }

    /**
     * Scale sprite with nearest neighbor (no blur for pixel art)
     * Using WritableImage for pixel-perfect scaling
     */
    private Image scaleImage(Image source, double scale) {
        int srcWidth = (int)source.getWidth();
        int srcHeight = (int)source.getHeight();
        int destWidth = (int)(srcWidth * scale);
        int destHeight = (int)(srcHeight * scale);
        
        WritableImage scaled = new WritableImage(destWidth, destHeight);
        PixelReader reader = source.getPixelReader();
        
        // Nearest neighbor scaling - pixel perfect
        for (int y = 0; y < destHeight; y++) {
            for (int x = 0; x < destWidth; x++) {
                int srcX = (int)(x / scale);
                int srcY = (int)(y / scale);
                Color color = reader.getColor(srcX, srcY);
                scaled.getPixelWriter().setColor(x, y, color);
            }
        }
        
        return scaled;
    }

    /**
     * Scale all loaded sprites
     */
    private void scaleAllSprites() {
        for (Map.Entry<String, Image> entry : sprites.entrySet()) {
            Image scaled = scaleImage(entry.getValue(), scale);
            scaledSprites.put(entry.getKey(), scaled);
        }
    }

    /**
     * Get original (16x16) sprite
     */
    public Image getSprite(String name) {
        return sprites.getOrDefault(name, sprites.get("missing"));
    }

    /**
     * Get scaled (64x64) sprite
     */
    public Image getScaledSprite(String name) {
        return scaledSprites.getOrDefault(name, scaledSprites.get("missing"));
    }

    /**
     * Get ingredient sprite based on type and state
     */
    public Image getIngredientSprite(String type, IngredientState state) {
        if (state == IngredientState.BURNED) {
            // Use dish_unknown sprite for burned ingredients
            return getScaledSprite("dish_unknown");
        }
        String key = type.toLowerCase() + "_" + state.name().toLowerCase();
        return getScaledSprite(key);
    }

    /**
     * Get station sprite
     */
    public Image getStationSprite(String stationType) {
        String key = "station_" + stationType.toLowerCase();
        return getScaledSprite(key);
    }

    /**
     * Get chef sprite with direction
     * Supports chef1 and chef2 with different sprites
     */
    public Image getChefSprite(String id, Direction dir) {
        // Determine which chef sprite to use based on ID
        String chefNum = id.toLowerCase().contains("1") || id.equals("chef_1") ? "chef1" : "chef2";
        String key = chefNum + "_" + dir.name().toLowerCase();
        return getScaledSprite(key);
    }

    /**
     * Get dish sprite based on pizza type
     */
    public Image getDishSprite(Dish dish) {
        // If dish burned (any component burned), show dish_unknown sprite
        if (dish.getState() == IngredientState.BURNED) {
            return getScaledSprite("dish_unknown");
        }
        String pizzaType = dish.getPizzaType();
        String key = "dish_" + pizzaType;
        return getScaledSprite(key);
    }

    /**
     * Get tile sprite
     */
    public Image getTileSprite(TileType type) {
        String key = type.name().toLowerCase();
        if (type == TileType.STATION) {
            key = "floor"; // Stations are drawn on top of floor
        }
        return getScaledSprite(key);
    }

    /**
     * Change scale (for zoom feature)
     */
    public void setScale(double newScale) {
        this.scale = newScale;
        scaleAllSprites();
    }

    public double getScale() {
        return scale;
    }

}




