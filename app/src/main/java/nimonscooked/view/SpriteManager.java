package nimonscooked.view;


import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.Map;

/*
import nimonscooked.model.Direction;
import nimonscooked.model.TileType;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;
*/
import nimonscooked.util.GameConfig;

public class SpriteManager {
    private static SpriteManager instance;
    private Map<String, Image> sprites;
    private Map<String, Image> scaledSprites;
    
    private SpriteManager() {
        this.sprites = new HashMap<>();
        this.scaledSprites = new HashMap<>();
    }
    
    public static SpriteManager getInstance() {
        if (instance == null) {
            instance = new SpriteManager();
        }
        return instance;
    }
    
    public void loadSprites() {
        try {
            Image spritesheet = new Image(getClass().getResourceAsStream("/sprite/tiles.png"));
            
            loadTileSprites(spritesheet);
            loadChefSprites(spritesheet);
            loadIngredientSprites(spritesheet);
            loadStationSprites(spritesheet);
            loadUtensilSprites(spritesheet);
            scaleAllSprites();
            
        } catch (Exception e) {
            System.err.println("Error loading sprites: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadTileSprites(Image spritesheet) {
        sprites.put("floor", cropSprite(spritesheet, 0, 0, GameConfig.SPRITE_SIZE));
        sprites.put("wall", cropSprite(spritesheet, 16, 0, GameConfig.SPRITE_SIZE));
        sprites.put("spawn_point", cropSprite(spritesheet, 32, 0, GameConfig.SPRITE_SIZE));
    }
    
    private void loadChefSprites(Image spritesheet) {
        // Chef 1
        sprites.put("chef1_down", cropSprite(spritesheet, 0, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef1_up", cropSprite(spritesheet, 16, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef1_left", cropSprite(spritesheet, 32, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef1_right", cropSprite(spritesheet, 48, 16, GameConfig.SPRITE_SIZE));
        
        // Chef 2
        sprites.put("chef2_down", cropSprite(spritesheet, 64, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef2_up", cropSprite(spritesheet, 80, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef2_left", cropSprite(spritesheet, 96, 16, GameConfig.SPRITE_SIZE));
        sprites.put("chef2_right", cropSprite(spritesheet, 112, 16, GameConfig.SPRITE_SIZE));
    }
    
    private void loadIngredientSprites(Image spritesheet) {
        // RAW ingredients
        sprites.put("adonan_raw", cropSprite(spritesheet, 0, 32, GameConfig.SPRITE_SIZE));
        sprites.put("tomat_raw", cropSprite(spritesheet, 16, 32, GameConfig.SPRITE_SIZE));
        sprites.put("keju_raw", cropSprite(spritesheet, 32, 32, GameConfig.SPRITE_SIZE));
        sprites.put("sosis_raw", cropSprite(spritesheet, 48, 32, GameConfig.SPRITE_SIZE));
        sprites.put("ayam_raw", cropSprite(spritesheet, 64, 32, GameConfig.SPRITE_SIZE));
        
        // CHOPPED ingredients
        sprites.put("adonan_chopped", cropSprite(spritesheet, 0, 48, GameConfig.SPRITE_SIZE));
        sprites.put("tomat_chopped", cropSprite(spritesheet, 16, 48, GameConfig.SPRITE_SIZE));
        sprites.put("keju_chopped", cropSprite(spritesheet, 32, 48, GameConfig.SPRITE_SIZE));
        sprites.put("sosis_chopped", cropSprite(spritesheet, 48, 48, GameConfig.SPRITE_SIZE));
        sprites.put("ayam_chopped", cropSprite(spritesheet, 64, 48, GameConfig.SPRITE_SIZE));
        
        // COOKED ingredients
        sprites.put("adonan_cooked", cropSprite(spritesheet, 0, 64, GameConfig.SPRITE_SIZE));
        sprites.put("tomat_cooked", cropSprite(spritesheet, 16, 64, GameConfig.SPRITE_SIZE));
        sprites.put("keju_cooked", cropSprite(spritesheet, 32, 64, GameConfig.SPRITE_SIZE));
        sprites.put("sosis_cooked", cropSprite(spritesheet, 48, 64, GameConfig.SPRITE_SIZE));
        sprites.put("ayam_cooked", cropSprite(spritesheet, 64, 64, GameConfig.SPRITE_SIZE));
    }
    
    private void loadStationSprites(Image spritesheet) {
        sprites.put("station_cutting_station", cropSprite(spritesheet, 0, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_cooking_station", cropSprite(spritesheet, 16, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_assembly_station", cropSprite(spritesheet, 32, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_washing_station", cropSprite(spritesheet, 48, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_washing_storage", cropSprite(spritesheet, 128, 80, GameConfig.SPRITE_SIZE)); // Utensil rack sprite
        sprites.put("station_serving_counter", cropSprite(spritesheet, 64, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_ingredient_storage", cropSprite(spritesheet, 80, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_plate_storage", cropSprite(spritesheet, 96, 80, GameConfig.SPRITE_SIZE));
        sprites.put("station_trash_station", cropSprite(spritesheet, 112, 80, GameConfig.SPRITE_SIZE));
    }

    private void loadUtensilSprites(Image spritesheet) {
        sprites.put("plate_clean", cropSprite(spritesheet, 0, 96, GameConfig.SPRITE_SIZE));
        sprites.put("plate_dirty", cropSprite(spritesheet, 16, 96, GameConfig.SPRITE_SIZE));
        
        sprites.put("dish_margherita", cropSprite(spritesheet, 80, 96, GameConfig.SPRITE_SIZE));
        sprites.put("dish_sosis", cropSprite(spritesheet, 96, 96, GameConfig.SPRITE_SIZE));
        sprites.put("dish_ayam", cropSprite(spritesheet, 112, 96, GameConfig.SPRITE_SIZE));
        sprites.put("dish_unknown", cropSprite(spritesheet, 128, 96, GameConfig.SPRITE_SIZE));
    }

    private Image cropSprite(Image spritesheet, int x, int y, int size) {
        try {
            PixelReader reader = spritesheet.getPixelReader();
            
            if (x + size > spritesheet.getWidth() || y + size > spritesheet.getHeight()) {
                System.err.println("Warning: Sprite at (" + x + "," + y + ") out of bounds.");
            }
            
            WritableImage sprite = new WritableImage(reader, x, y, size, size);
            return sprite;
        } catch (Exception e) {
            System.err.println("Error cropping sprite at (" + x + "," + y + "): " + e.getMessage());
            throw e;
        }
    }

    private Image scaleImage(Image source) {
        int srcWidth = (int)source.getWidth();
        int srcHeight = (int)source.getHeight();
        int destWidth = (int)(srcWidth * GameConfig.TILE_SCALE);
        int destHeight = (int)(srcHeight * GameConfig.TILE_SCALE);
        
        WritableImage scaled = new WritableImage(destWidth, destHeight);
        PixelReader reader = source.getPixelReader();
        
        // Nearest neighbor scaling
        for (int y = 0; y < destHeight; y++) {
            for (int x = 0; x < destWidth; x++) {
                int srcX = (int)(x / GameConfig.TILE_SCALE);
                int srcY = (int)(y / GameConfig.TILE_SCALE);
                Color color = reader.getColor(srcX, srcY);
                scaled.getPixelWriter().setColor(x, y, color);
            }
        }
        return scaled;
    }

    private void scaleAllSprites() {
        for (Map.Entry<String, Image> entry : sprites.entrySet()) {
            Image scaled = scaleImage(entry.getValue());
            scaledSprites.put(entry.getKey(), scaled);
        }
    }

    public Image getSprite(String name) {
        return sprites.get(name);
    }

<<<<<<< Updated upstream
    /* PERLUU IngredientState dan TileType
    public Image getChefSprite(String chefId, Direction dir) {
        String prefix = chefId.contains("2") ? "chef2" : "chef1";
        return getSprite(prefix + "_" + dir.name().toLowerCase());
=======
    public Image getScaledSprite(String name) {
        return scaledSprites.get(name);
>>>>>>> Stashed changes
    }

    public Image getIngredientSprite(String type, IngredientState state) {
        if (state == IngredientState.BURNED) {
            return getScaledSprite("dish_unknown");
        }
        String key = type.toLowerCase() + "_" + state.name().toLowerCase();
        return getScaledSprite(key);
    }

    public Image getStationSprite(String stationType) {
        String key = "station_" + stationType.toLowerCase();
        return getScaledSprite(key);
    }


    public Image getChefSprite(String id, Direction dir) {
        String chefNum = id.toLowerCase().contains("1") || id.equals("chef_1") ? "chef1" : "chef2";
        String key = chefNum + "_" + dir.name().toLowerCase();
        return getScaledSprite(key);
    }

    public Image getDishSprite(Dish dish) {
        if (dish.getState() == IngredientState.BURNED) {
            return getScaledSprite("dish_unknown");
        }
        String pizzaType = dish.getPizzaType();
        String key = "dish_" + pizzaType;
        return getScaledSprite(key);
    }
<<<<<<< Updated upstream
    */
=======

    public Image getTileSprite(TileType type) {
        String key = type.name().toLowerCase();
        if (type == TileType.STATION) {
            key = "floor"; // Stations gambar diatas floor
        }
        return getScaledSprite(key);
    }

    public double getScale() {
        return GameConfig.TILE_SCALE;
    }
>>>>>>> Stashed changes
}
