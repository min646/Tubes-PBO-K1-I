package nimonscooked.view;

import javafx.scene.text.Font;
import java.io.InputStream;

public class FontManager {
    private static FontManager instance;
    private String gameFontFamily;
    
    // Default
    private static final String DEFAULT_FONT = "Arial"; 

    private FontManager() {
        loadCustomFont();
    }
    
    public static FontManager getInstance() {
        if (instance == null) {
            instance = new FontManager();
        }
        return instance;
    }
    
    private void loadCustomFont() {
        try {
            // Di folder src/main/resources/fonts/
            InputStream fontStream = getClass().getResourceAsStream("/fonts/game-font.ttf");
            
            if (fontStream != null) {
                // Load font random
                Font font = Font.loadFont(fontStream, 67);
                
                if (font != null) {
                    this.gameFontFamily = font.getFamily();
                    System.out.println("[Info] Font " + this.gameFontFamily);
                } else {
                    useFallback();
                }
            } else {
                System.err.println("[Warning] Tidak ditemukan font");
                useFallback();
            }
        } catch (Exception e) {
            System.err.println("[Error] Gagal load font " + e.getMessage());
            useFallback();
        }
    }
    
    private void useFallback() {
        this.gameFontFamily = DEFAULT_FONT;
        System.out.println("[Info] Pakai font default");
    }
    
    public Font getFont(double size) {
        return Font.font(gameFontFamily, size);
    }
    
    // Ukuran base
    public Font getTitleFont() {
        return getFont(48);
    }
    
    public Font getBodyFont() {
        return getFont(24);
    }
    
    public Font getSmallFont() {
        return getFont(16);
    }
}
