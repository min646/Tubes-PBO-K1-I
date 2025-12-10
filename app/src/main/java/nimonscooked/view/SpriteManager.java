package nimonscooked.view;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import nimonscooked.model.Direction;
import nimonscooked.model.TileType;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;
import nimonscooked.util.GameConfig;


import java.util.HashMap;
import java.util.Map;

public class SpriteManager {
    private static SpriteManager instance;
    
    // Simpan gambar dan yang sudah di zoom
    private Map<String, Image> originalImages;
    private Map<String, Image> gameImages;
    
    private SpriteManager() {
        this.originalImages = new HashMap<>();
        this.gameImages = new HashMap<>();
    }
    
    public static SpriteManager getInstance() {
        if (instance == null) {
            instance = new SpriteManager();
        }
        return instance;
    }
    
    public void loadSprites() {
        try {
            // Load spritesheet
            Image sheet = new Image(getClass().getResourceAsStream("/sprites/tiles.png"));
            
            // Potong sesuai koordinat
            loadTiles(sheet);
            loadChefs(sheet);
            loadIngredients(sheet);
            loadStations(sheet);
            loadUtensils(sheet);
            
            processScaling();
            
        } catch (Exception e) {
            System.err.println("Gagal load gambar: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadTiles(Image sheet) {
        int size = GameConfig.SPRITE_SIZE;
        originalImages.put("floor", crop(sheet, 0, 0, size));
        originalImages.put("wall", crop(sheet, 16, 0, size));
        originalImages.put("spawn_point", crop(sheet, 32, 0, size));
    }
    
    private void loadChefs(Image sheet) {
        int size = GameConfig.SPRITE_SIZE;
        // Chef 1
        originalImages.put("chef1_down", crop(sheet, 0, 16, size));
        originalImages.put("chef1_up", crop(sheet, 16, 16, size));
        originalImages.put("chef1_left", crop(sheet, 32, 16, size));
        originalImages.put("chef1_right", crop(sheet, 48, 16, size));
        
        // Chef 2
        originalImages.put("chef2_down", crop(sheet, 64, 16, size));
        originalImages.put("chef2_up", crop(sheet, 80, 16, size));
        originalImages.put("chef2_left", crop(sheet, 96, 16, size));
        originalImages.put("chef2_right", crop(sheet, 112, 16, size));
    }
    
    private void loadIngredients(Image sheet) {
        int size = GameConfig.SPRITE_SIZE;
        // Bahan mentah
        originalImages.put("adonan_raw", crop(sheet, 0, 32, size));
        originalImages.put("tomat_raw", crop(sheet, 16, 32, size));
        originalImages.put("keju_raw", crop(sheet, 32, 32, size));
        originalImages.put("sosis_raw", crop(sheet, 48, 32, size));
        originalImages.put("ayam_raw", crop(sheet, 64, 32, size));
        
        // Bahan dipotong
        originalImages.put("adonan_chopped", crop(sheet, 0, 48, size));
        originalImages.put("tomat_chopped", crop(sheet, 16, 48, size));
        originalImages.put("keju_chopped", crop(sheet, 32, 48, size));
        originalImages.put("sosis_chopped", crop(sheet, 48, 48, size));
        originalImages.put("ayam_chopped", crop(sheet, 64, 48, size));
    }
    
    private void loadStations(Image sheet) {
        int size = GameConfig.SPRITE_SIZE;
        originalImages.put("station_cutting_station", crop(sheet, 0, 80, size));
        originalImages.put("station_cooking_station", crop(sheet, 16, 80, size));
        originalImages.put("station_assembly_station", crop(sheet, 32, 80, size));
        originalImages.put("station_washing_station", crop(sheet, 48, 80, size));
        originalImages.put("station_serving_counter", crop(sheet, 64, 80, size));
        originalImages.put("station_ingredient_storage", crop(sheet, 80, 80, size));
        originalImages.put("station_plate_storage", crop(sheet, 96, 80, size));
        originalImages.put("station_trash_station", crop(sheet, 112, 80, size));
    }

    private void loadUtensils(Image sheet) {
        int size = GameConfig.SPRITE_SIZE;
        originalImages.put("plate_clean", crop(sheet, 0, 96, size));
        originalImages.put("plate_dirty", crop(sheet, 16, 96, size));
        
        // Masakan jadi
        originalImages.put("dish_margherita", crop(sheet, 80, 96, size));
        originalImages.put("dish_sosis", crop(sheet, 96, 96, size));
        originalImages.put("dish_ayam", crop(sheet, 112, 96, size));
        originalImages.put("dish_unknown", crop(sheet, 128, 96, size));
    }

    private Image crop(Image sheet, int x, int y, int size) {
        // Cek batas gambar
        if (x + size > sheet.getWidth() || y + size > sheet.getHeight()) {
            System.err.println("Warning: luar batas");
            return null; 
        }
        
        PixelReader reader = sheet.getPixelReader();
        return new WritableImage(reader, x, y, size, size);
    }

    private void processScaling() {
        double scale = GameConfig.TILE_SCALE;
        
        for (String key : originalImages.keySet()) {
            Image original = originalImages.get(key);
            
            if (original == null) continue;
            
            int newWidth = (int) (original.getWidth() * scale);
            int newHeight = (int) (original.getHeight() * scale);
            
            WritableImage scaled = new WritableImage(newWidth, newHeight);
            PixelReader reader = original.getPixelReader();
            PixelWriter writer = scaled.getPixelWriter();
            
            // Copy
            for (int y = 0; y < newHeight; y++) {
                for (int x = 0; x < newWidth; x++) {
                    int srcX = (int) (x / scale);
                    int srcY = (int) (y / scale);
                    Color color = reader.getColor(srcX, srcY);
                    writer.setColor(x, y, color);
                }
            }
            
            gameImages.put(key, scaled);
        }
    }

    public Image getSprite(String name) {
        return gameImages.get(name);
    }

    public Image getChefSprite(String chefId, Direction dir) {
        String prefix = chefId.contains("2") ? "chef2" : "chef1";
        return getSprite(prefix + "_" + dir.name().toLowerCase());
    }

    public Image getIngredientSprite(String type, IngredientState state) {
        if (state == IngredientState.BURNED) {
            return getSprite("dish_unknown");
        }
        return getSprite(type.toLowerCase() + "_" + state.name().toLowerCase());
    }
    
    public Image getStationSprite(String type) {
        return getSprite("station_" + type.toLowerCase());
    }

    public Image getDishSprite(Dish dish) {
        if (dish.getState() == IngredientState.BURNED) {
            return getSprite("dish_unknown");
        }
        return getSprite("dish_" + dish.getPizzaType());
    }
    
    public Image getTileSprite(TileType type) {
        if (type == TileType.STATION) {
            return getSprite("floor");
        }
        return getSprite(type.name().toLowerCase());
    }

    public Image getScaledSprite(String name) {
        return gameImages.get(name);
    }
}
