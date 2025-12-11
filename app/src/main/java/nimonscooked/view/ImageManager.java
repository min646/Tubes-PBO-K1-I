package nimonscooked.view;

import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.control.Button;
import javafx.geometry.Insets;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton class to manage and cache UI images for backgrounds, buttons, frames, and panels.
 * Provides helper methods to apply images to JavaFX nodes with fallback to solid colors.
 */
public class ImageManager {
    private static ImageManager instance;
    private final Map<String, Image> imageCache;
    
    // Image paths
    private static final String UI_PATH = "/ui/";
    private static final String BACKGROUNDS_PATH = UI_PATH + "backgrounds/";
    private static final String BUTTONS_PATH = UI_PATH + "buttons/";
    private static final String FRAMES_PATH = UI_PATH + "frames/";
    private static final String PANELS_PATH = UI_PATH + "panels/";
    
    private ImageManager() {
        imageCache = new HashMap<>();
    }
    
    public static ImageManager getInstance() {
        if (instance == null) {
            instance = new ImageManager();
        }
        return instance;
    }
    
    /**
     * Load an image from resources with caching
     */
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
    
    /**
     * Apply background image to a Region (Pane, VBox, HBox, etc.)
     * @param region The JavaFX Region to apply background to
     * @param imageName Image filename (e.g., "menu-bg.png")
     * @param fallbackColor Fallback CSS color if image not found
     */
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
            // Fallback to solid color
            region.setStyle("-fx-background-color: " + fallbackColor + ";");
        }
    }
    
    /**
     * Apply tiled/repeated background image
     */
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
    
    /**
     * Create an image-based button with normal and hover states
     * @param normalImage Normal state image filename
     * @param hoverImage Hover state image filename
     * @param width Button width
     * @param height Button height
     */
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
            // Fallback to simple style
            button.setStyle(
                "-fx-background-color: #3498db; " +
                "-fx-text-fill: white; " +
                "-fx-cursor: hand;"
            );
        }
        
        return button;
    }
    
    /**
     * Apply image to existing button with normal and hover states
     */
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
        button.setStyle("-fx-cursor: hand; -fx-border-width: 0; -fx-background-insets: 0;");
    }
    
    /**
     * Apply frame/border image to a Region
     */
    public void applyFrame(Region region, String frameName, String fallbackBorder) {
        String path = FRAMES_PATH + frameName;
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
                    true,
                    false
                )
            );
            region.setBackground(new Background(bgImage));
        } else {
            // Fallback to CSS border
            region.setStyle(fallbackBorder);
        }
    }
    
    /**
     * Apply panel background image (for HUD elements like score panel, order panel)
     */
    public void applyPanel(Region region, String panelName, String fallbackColor) {
        String path = PANELS_PATH + panelName;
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
                    false,
                    true  // Contain
                )
            );
            region.setBackground(new Background(bgImage));
        } else {
            region.setStyle("-fx-background-color: " + fallbackColor + ";");
        }
    }
    
    /**
     * Clear image cache
     */
    public void clearCache() {
        imageCache.clear();
    }
    
    /**
     * Get cached image count (for debugging)
     */
    public int getCachedImageCount() {
        return imageCache.size();
    }
}
