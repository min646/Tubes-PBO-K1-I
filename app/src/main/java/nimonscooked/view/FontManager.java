package nimonscooked.view;

import javafx.scene.text.Font;
import java.io.InputStream;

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
            InputStream fontStream = getClass().getResourceAsStream("/font/game-font.ttf");
            customFont = Font.loadFont(fontStream, 16);
            titleFont = Font.loadFont(getClass().getResourceAsStream("/font/game-font.ttf"), 48);
            bodyFont = Font.loadFont(getClass().getResourceAsStream("/font/game-font.ttf"), 24);
            customFamily = customFont.getFamily();
            System.out.println("[FONT] Custom font loaded successfully: " + customFamily);
        } catch (Exception e) {
            System.err.println("[FONT] Error loading font: " + e.getMessage());
        }
    }

    public Font getFont(double size) {
        return Font.font(customFamily, size);
    }

    public Font getFont() {
        return Font.font(customFamily, 16);
    }

    public Font getTitleFont() {
        return titleFont;
    }

    public Font getBodyFont() {
        return bodyFont;
    }

    public String getFontStyle(double size) {
        String family = (customFamily != null && !customFamily.isEmpty()) ? customFamily : Font.getDefault().getFamily();
        return String.format("-fx-font-family: '%s'; -fx-font-size: %.0fpx;", family, size);
    }

    public String getFamily() {
        return customFamily;
    }
}





