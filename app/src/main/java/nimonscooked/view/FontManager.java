package nimonscooked.view;


import javafx.scene.text.Font;
import java.io.InputStream;

/**
 * FontManager - Manages custom fonts for the game
 */
public class FontManager {
    private static FontManager instance;
    private Font customFont;
    private Font titleFont;
    private Font bodyFont;
    private String customFamily;
    
    private FontManager() {
        loadFonts();
    }
    
    public static FontManager getInstance() {
        if (instance == null) {
            instance = new FontManager();
        }
        return instance;
    }
    
    private void loadFonts() {
        try {
            // Load custom font from resources
            // Put your .ttf or .otf file in src/main/resources/font/
            InputStream fontStream = getClass().getResourceAsStream("/font/game-font.ttf");
            
            if (fontStream != null) {
                customFont = Font.loadFont(fontStream, 16);
                if (customFont != null) {
                    titleFont = Font.loadFont(getClass().getResourceAsStream("/font/game-font.ttf"), 48);
                    bodyFont = Font.loadFont(getClass().getResourceAsStream("/font/game-font.ttf"), 24);
                    customFamily = customFont.getFamily();
                    System.out.println("[FONT] Custom font loaded successfully: " + customFamily);
                } else {
                    System.out.println("[FONT] Custom font stream present but load returned null, using fallback");
                    setFallbackFonts();
                }
            } else {
                // Fallback to system fonts
                System.out.println("[FONT] Custom font not found, using fallback");
                setFallbackFonts();
            }
        } catch (Exception e) {
            System.err.println("[FONT] Error loading font: " + e.getMessage());
            // Fallback
            setFallbackFonts();
        }
    }

    private void setFallbackFonts() {
        customFont = Font.font("Arial", 16);
        titleFont = Font.font("Arial", 48);
        bodyFont = Font.font("Arial", 24);
        customFamily = customFont.getFamily();
    }
    
    public Font getFont(double size) {
        if (customFont != null && customFamily != null) {
            try {
                // Reuse loaded family to avoid repeated stream loading/fallback issues
                return Font.font(customFamily, size);
            } catch (Exception e) {
                // Fall through to system font
            }
        }
        return Font.font("Arial", size);
    }
    
    public Font getTitleFont() {
        return titleFont;
    }
    
    public Font getBodyFont() {
        return bodyFont;
    }
    
    public String getFontStyle(double size) {
        // Return CSS style string for JavaFX
        return String.format("-fx-font-family: 'Custom Game Font'; -fx-font-size: %.0fpx;", size);
    }
}





