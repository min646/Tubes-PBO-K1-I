package nimonscooked.view;

import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.control.Button;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

// kelas singleton untuk manage dan cache gambar ui untuk background, button, frame, dan panel.
// sediakan method helper untuk apply gambar ke node javafx dengan fallback ke warna solid.
public class ImageManager {
    private static ImageManager instance;
    private final Map<String, Image> imageCache;
    
    // Image paths
    private static final String UI_PATH = "/ui/";
    private static final String BACKGROUNDS_PATH = UI_PATH + "backgrounds/";
    private static final String BUTTONS_PATH = UI_PATH + "buttons/";
    
    private ImageManager() {
        imageCache = new HashMap<>();
    }
    
    public static ImageManager getInstance() {
        if (instance == null) {
            instance = new ImageManager();
        }
        return instance;
    }
    
    // load gambar dari resource dengan cache
    public Image loadImage(String path) {
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }
        
        try {
            InputStream imageStream = getClass().getResourceAsStream(path);
            if (imageStream != null) {
                Image image = new Image(imageStream);
                imageCache.put(path, image);
                return image;
            }
        } catch (Exception e) {
            System.err.println("Failed to load image: " + path + " - " + e.getMessage());
        }
        
        return null;
    }
    
    // apply background gambar ke region (pane, vbox, hbox, dll)
// @param region region javafx untuk apply background
// @param imageName nama file gambar (misal "menu-bg.png")
// @param fallbackColor warna fallback css jika gambar tidak ditemukan
    public void applyBackground(Region region, String imageName, String fallbackColor) {
        String path = BACKGROUNDS_PATH + imageName;
        Image image = loadImage(path);
        
        if (image != null) {
            BackgroundImage bgImage = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                    BackgroundSize.AUTO, 
                    BackgroundSize.AUTO, 
                    false, 
                    false, 
                    true,  // Cover
                    false
                )
            );
            region.setBackground(new Background(bgImage));
        } else {
            // fallback ke warna solid
            region.setStyle("-fx-background-color: " + fallbackColor + ";");
        }
    }
    
    // Apply tiled/repeated background image
    public void applyTiledBackground(Region region, String imageName, String fallbackColor) {
        String path = BACKGROUNDS_PATH + imageName;
        Image image = loadImage(path);
        
        if (image != null) {
            BackgroundImage bgImage = new BackgroundImage(
                image,
                BackgroundRepeat.REPEAT,
                BackgroundRepeat.REPEAT,
                BackgroundPosition.DEFAULT,
                BackgroundSize.DEFAULT
            );
            region.setBackground(new Background(bgImage));
        } else {
            region.setStyle("-fx-background-color: " + fallbackColor + ";");
        }
    }
    
    // buat button berbasis gambar dengan state normal dan hover
// @param normalImage nama gambar state normal
// @param hoverImage nama gambar state hover
// @param width lebar button
// @param height tinggi button
    public Button createImageButton(String normalImage, String hoverImage, double width, double height) {
        Button button = new Button();
        button.setPrefSize(width, height);
        button.setMinSize(width, height);
        button.setMaxSize(width, height);
        
        String normalPath = BUTTONS_PATH + normalImage;
        String hoverPath = BUTTONS_PATH + hoverImage;
        
        Image normal = loadImage(normalPath);
        Image hover = loadImage(hoverPath);
        
        if (normal != null) {
            applyButtonImage(button, normal);
            
            if (hover != null) {
                button.setOnMouseEntered(e -> applyButtonImage(button, hover));
                button.setOnMouseExited(e -> applyButtonImage(button, normal));
            }
        } else {
            // fallback ke style sederhana
            button.setStyle(
                "-fx-background-color: #34495e; " +"-fx-text-fill: white; " +"-fx-cursor: hand;"
            );
        }
        
        return button;
    }
    
    // apply gambar ke button existing dengan state normal dan hover
    public void applyButtonImages(Button button, String normalImage, String hoverImage) {
        String normalPath = BUTTONS_PATH + normalImage;
        String hoverPath = BUTTONS_PATH + hoverImage;
        
        Image normal = loadImage(normalPath);
        Image hover = loadImage(hoverPath);
        
        if (normal != null) {
            applyButtonImage(button, normal);
            
            if (hover != null) {
                button.setOnMouseEntered(e -> applyButtonImage(button, hover));
                button.setOnMouseExited(e -> applyButtonImage(button, normal));
            }
        }
    }
    
    private void applyButtonImage(Button button, Image image) {
        BackgroundImage bgImage = new BackgroundImage(
            image,
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.CENTER,
            new BackgroundSize(
                button.getPrefWidth(),
                button.getPrefHeight(),
                false,
                false,
                false,
                true  // Contain
            )
        );
        button.setBackground(new Background(bgImage));
        button.setStyle(
            "-fx-cursor: hand; " +"-fx-border-width: 0; " +"-fx-background-insets: 0; " +"-fx-text-fill: white; " +"-fx-font-weight: bold;"
        );
    }
    
    
    // Clear image cache
    public void clearCache() {
        imageCache.clear();
    }
    
    // ambil jumlah image cache (untuk debug)
    public int getCachedImageCount() {
        return imageCache.size();
    }
}
