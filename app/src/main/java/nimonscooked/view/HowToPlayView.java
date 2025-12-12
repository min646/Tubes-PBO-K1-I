package nimonscooked.view;


import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

/**
 * How To Play View - Full Image-Based UI with Section Carousel
 * Uses FontManager and ImageManager for consistent styling
 * Navigate between sections using left/right arrow buttons
 */
public class HowToPlayView {
    private VBox root;
    private Button backButton;
    private Button prevButton;
    private Button nextButton;
    private Label pageIndicator;
    private VBox contentContainer;
    private final FontManager fontManager = FontManager.getInstance();
    private final ImageManager imageManager = ImageManager.getInstance();
    
    // Sections data
    private static class Section {
        String title;
        String content;
        
        Section(String title, String content) {
            this.title = title;
            this.content = content;
        }
    }
    
    private Section[] sections;
    private int currentSectionIndex = 0;
    
    public void initialize() {
        // Initialize sections
        sections = new Section[]{
            new Section(
                "KONTROL GAME",
                "WASD       - Gerakkan Chef Aktif\n" +
                "E          - Interaksi dengan Station / Ambil Item\n" +
                "Q          - Ambil / Letakkan Item ke Lantai\n" +
                "TAB        - Ganti Chef Aktif\n" +
                "ESC        - Pause Game"
            ),
            new Section(
                "NGAPAIN?",
                "• Kerjakan pesanan sebelum waktu habis\n" +
                "• Setiap stage memiliki target skor yang berbeda\n" +
                "• Koordinasikan 2 chef untuk efisiensi maksimal\n" +
                "• Gunakan station yang tepat untuk setiap bahan\n" +
                "• Pesanan yang terlambat akan expired"
            ),
            new Section(
                "CARA MASAK!",
                "1. Ambil bahan dari Ingredient Storage\n" +
                "2. Potong bahan di Cutting Station (jika perlu)\n" +
                "3. Masak bahan di Cooking Station\n" +
                "4. Ambil piring dari Plate Storage\n" +
                "5. Susun pizza sesuai resep pesanan\n" +
                "6. Kirim pesanan di Serving Counter"
            ),
            new Section(
                "TIPS!",
                "• Baca pesanan dengan teliti sebelum memasak\n" +
                "• Siapkan bahan-bahan terlebih dahulu\n" +
                "• Cuci piring kotor di Washing Station\n" +
                "• Manfaatkan kedua chef secara bersamaan\n" +
                "• Perhatikan timer pesanan!"
            )
        };
        
        root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40, 50, 40, 50));
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        
        // Apply background image
        imageManager.applyBackground(root, "howtoplay-bg.png", "#2c3e50");
        
        // Title
        Label title = new Label("HOW TO PLAY");
        title.setFont(fontManager.getFont(42));
        title.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        
        // Content container untuk section
        contentContainer = new VBox(15);
        contentContainer.setAlignment(Pos.CENTER);
        contentContainer.setMinHeight(300);
        contentContainer.setMaxHeight(350);
        
        // Navigation bar (Previous | Page Indicator | Next)
        HBox navigationBar = createNavigationBar();
        
        // Bottom buttons
        HBox bottomBar = createBottomBar();
        
        root.getChildren().addAll(
            title,
            contentContainer,
            navigationBar,
            bottomBar
        );
        
        // Display first section
        displaySection(0);
    }
    
    private HBox createNavigationBar() {
        HBox navBar = new HBox(20);
        navBar.setAlignment(Pos.CENTER);
        navBar.setPadding(new Insets(15, 0, 15, 0));
        
        // Previous button
        prevButton = new Button("◀ BACK");
        prevButton.setFont(fontManager.getFont(18));
        prevButton.setPrefSize(120, 45);
        // Pure CSS styling with preserved font family
        String prevFamily = fontManager.getFont(18).getFamily();
        String prevBase = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 8px 16px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + prevFamily + "'; -fx-font-size: 18px;";
        String prevHover = "-fx-background-color: #3d566e; -fx-text-fill: white; -fx-padding: 8px 16px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + prevFamily + "'; -fx-font-size: 18px;";
        prevButton.setStyle(prevBase);
        prevButton.setOnMouseEntered(e -> prevButton.setStyle(prevHover));
        prevButton.setOnMouseExited(e -> prevButton.setStyle(prevBase));

        prevButton.setOnAction(e -> previousSection());
        
        // Page indicator
        pageIndicator = new Label();
        pageIndicator.setFont(fontManager.getFont(18));
        pageIndicator.setStyle("-fx-text-fill: #ecf0f1; -fx-font-weight: bold;");
        pageIndicator.setMinWidth(150);
        pageIndicator.setAlignment(Pos.CENTER);
        
        // Next button
        nextButton = new Button("NEXT ▶");
        nextButton.setFont(fontManager.getFont(18));
        nextButton.setPrefSize(120, 45);
        // Pure CSS styling with preserved font family
        String nextFamily = fontManager.getFont(18).getFamily();
        String nextBase = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 8px 16px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + nextFamily + "'; -fx-font-size: 18px;";
        String nextHover = "-fx-background-color: #3d566e; -fx-text-fill: white; -fx-padding: 8px 16px; -fx-background-radius: 8; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + nextFamily + "'; -fx-font-size: 18px;";
        nextButton.setStyle(nextBase);
        nextButton.setOnMouseEntered(e -> nextButton.setStyle(nextHover));
        nextButton.setOnMouseExited(e -> nextButton.setStyle(nextBase));

        nextButton.setOnAction(e -> nextSection());
        
        navBar.getChildren().addAll(prevButton, pageIndicator, nextButton);
        return navBar;
    }
    
    private HBox createBottomBar() {
        HBox bottomBar = new HBox();
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(15, 0, 0, 0));
        
        // Back button
        backButton = new Button("BACK TO MENU");
        backButton.setFont(fontManager.getFont(20));
        backButton.setPrefSize(250, 50);
        // Pure CSS styling with preserved font family
        String backFamily = fontManager.getFont(20).getFamily();
        String backBase = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 10px 24px; -fx-background-radius: 10; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + backFamily + "'; -fx-font-size: 20px; -fx-font-weight: bold;";
        String backHover = "-fx-background-color: #3d566e; -fx-text-fill: white; -fx-padding: 10px 24px; -fx-background-radius: 10; -fx-border-color: transparent; -fx-cursor: hand; " +
            "-fx-font-family: '" + backFamily + "'; -fx-font-size: 20px; -fx-font-weight: bold;";
        backButton.setStyle(backBase);
        backButton.setOnMouseEntered(e -> backButton.setStyle(backHover));
        backButton.setOnMouseExited(e -> backButton.setStyle(backBase));

        
        bottomBar.getChildren().add(backButton);
        return bottomBar;
    }
    
    private void displaySection(int index) {
        if (index < 0 || index >= sections.length) {
            return;
        }
        
        currentSectionIndex = index;
        contentContainer.getChildren().clear();
        
        Section section = sections[index];
        VBox sectionBox = createSectionBox(section.title, section.content);
        contentContainer.getChildren().add(sectionBox);
        
        // Update page indicator
        pageIndicator.setText((index + 1) + " / " + sections.length);
        
        // Update button states
        prevButton.setDisable(index == 0);
        nextButton.setDisable(index == sections.length - 1);
    }
    
    private void previousSection() {
        if (currentSectionIndex > 0) {
            displaySection(currentSectionIndex - 1);
        }
    }
    
    private void nextSection() {
        if (currentSectionIndex < sections.length - 1) {
            displaySection(currentSectionIndex + 1);
        }
    }
    
    private VBox createSectionBox(String sectionTitle, String content) {
        VBox section = new VBox(10);
        section.setAlignment(Pos.TOP_CENTER);
        section.setMaxWidth(800);
        section.setPadding(new Insets(20, 25, 20, 25));
        section.setStyle(
            "-fx-background-color: rgba(52, 73, 94, 1); " +
            "-fx-background-radius: 15; " +
            "-fx-border-color: #3498db; " +
            "-fx-border-width: 3; " +
            "-fx-border-radius: 15;"
        );
        
        Label titleLabel = new Label(sectionTitle);
        titleLabel.setFont(fontManager.getFont(28));
        titleLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
        
        Label contentLabel = new Label(content);
        contentLabel.setFont(fontManager.getFont(16));
        contentLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-line-spacing: 6px;");
        contentLabel.setWrapText(true);
        contentLabel.setMaxWidth(750);
        contentLabel.setPadding(new Insets(15, 0, 0, 0));
        
        section.getChildren().addAll(titleLabel, contentLabel);
        return section;
    }
    
    public void setOnBack(EventHandler<ActionEvent> handler) {
        backButton.setOnAction(handler);
    }
    
    public Parent getRoot() {
        return root;
    }
}





