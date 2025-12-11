// CookingStation.java
// PENTING: Cooking validation logic
// - Semua ingredient HARUS sudah CHOPPED sebelum bisa dimasak
// - Jika ada ingredient RAW saat memasak, dish otomatis BURNED/Unknown
// - Setelah memasak, ingredient berubah jadi COOKED
// - Hanya ingredient COOKED yang bisa form valid pizza
// CONCURRENCY: Cooking dijalankan di thread terpisah (bukan game loop)

package nimonscooked.model.station;

import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.Recipe;
import nimonscooked.model.RecipeComponent;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.view.AudioManager;
import nimonscooked.model.station.CookingDevice;
import nimonscooked.model.station.Oven;

public class CookingStation extends Station {
    private CookingDevice device;      // Oven untuk tipe D
    private boolean isCooking;
    private boolean cookingCompleted;  // TRUE setelah mencapai COOKED, tetap lanjut ke fase burn
    private Chef usingChef;            // Chef yang sedang menggunakan station
    private boolean cookCompleteSoundPlayed; // Prevent repeated SFX/log spam
    private Thread cookingThread;      // Thread untuk cooking process
    private int cookingProgress;       // Progress 0-100 untuk fase cooking
    private int burnProgress;          // Progress 0-100 untuk fase burning
    
    public CookingStation(Position pos) {
        super(pos);
        this.stationType = "COOKING_STATION";
        this.isCooking = false;
        this.cookingCompleted = false;
        this.cookCompleteSoundPlayed = false;
        this.device = null;
        this.usingChef = null;
        this.cookingThread = null;
    }
    
    @Override
    public void interact(Chef chef) {
        if (device == null) {
            throw new InvalidInteractionException("No cooking device on this station");
        }
        
        // Ref Spek: "Oven tidak portabel (diam di cooking station)"
        if (device instanceof Oven) {
            handleOvenInteraction(chef);
        } else {
            handlePortableDeviceInteraction(chef);
        }
    }
    
    private void handleOvenInteraction(Chef chef) {
        Oven oven = (Oven) device;
        
        // Case 1: Chef taruh Plate berisi Dish ke dalam oven - LANGSUNG START COOKING
        if (chef.hasItem() && oven.isEmpty()) {
            Item item = chef.getInventory();
            if (item instanceof Plate) {
                Plate plate = (Plate) item;
                if (plate.hasDish() && oven.canAccept(plate)) {
                    oven.addIngredient(plate);
                    chef.setInventory(null);
                    startCooking(chef);
                    System.out.println("[COOKING] Auto-started cooking for " + chef.getId());
                    return;
                } else {
                    System.out.println("[OVEN] Plate rejected - must have a dish on it");
                }
            }
        }
        
        // Case 2: Ambil dish yang sudah matang atau burned
        if (!chef.hasItem()) {
            System.out.println("[OVEN] Checking pickup: isCooking=" + isCooking + 
                ", cookingCompleted=" + cookingCompleted + ", isEmpty=" + oven.isEmpty());
            
            // Allow pickup when cooking completed (COOKED) or during burn phase or BURNED
            if (!oven.isEmpty() && cookingCompleted) {
                Plate plate = oven.extractPlate();
                chef.pickUp(plate);
                Dish dish = plate.getDish();
                System.out.println("[OVEN] Chef picked up plate with dish (state: " + (dish != null ? dish.getState() : "NONE") + ")");
                
                // Reset cooking state after pickup
                isCooking = false;
                cookingCompleted = false;
                cookCompleteSoundPlayed = false;
                
                return;
            }
        }
    }
    
    private void handlePortableDeviceInteraction(Chef chef) {
        // Not used: this game does not include portable devices (pot/pan)
    }
    
    public void startCooking(Chef chef) {
        if (device == null) {
            throw new InvalidInteractionException("No cooking device");
        }
        
        // For oven, check dishInOven instead of contents
        if (device instanceof Oven) {
            Oven oven = (Oven) device;
            Plate plate = oven.getPlateInOven();
            if (plate == null || !plate.hasDish()) {
                throw new InvalidInteractionException("Nothing to cook");
            }
            // Set all ingredients in the dish to COOKING state
            Dish dish = plate.getDish();
            for (Preparable ingredient : dish.getComponents()) {
                if (ingredient.canBeCooked()) {
                    ingredient.setState(IngredientState.COOKING);
                }
            }
        } else {
            if (device.getContents().isEmpty()) {
                throw new InvalidInteractionException("Nothing to cook");
            }
            
            // Set all ingredients to COOKING state
            for (Preparable ingredient : device.getContents()) {
                if (ingredient.canBeCooked()) {
                    ingredient.setState(IngredientState.COOKING);
                }
            }
        }
        
        device.startCooking();
        this.isCooking = true;
        this.cookingCompleted = false;
        this.cookCompleteSoundPlayed = false;
        this.cookingProgress = 0;
        this.burnProgress = 0;
        
        // CONCURRENCY: Jalankan cooking di thread terpisah dengan smooth progress
        cookingThread = new Thread(() -> {
            try {
                // ===== PHASE 1: COOKING PROGRESS (0-12 detik) =====
                long cookingDuration = GameConfig.COOKING_DURATION;  // 12000ms
                long tickInterval = 100;  // Update setiap 100ms
                int totalCookingTicks = (int) (cookingDuration / tickInterval);
                
                for (int tick = 0; tick <= totalCookingTicks; tick++) {
                    if (!isCooking) break;  // Stop if interrupted
                    
                    // Update cooking progress (0-100)
                    int progress = (totalCookingTicks > 0) ? (int) ((tick * 100) / totalCookingTicks) : 100;
                    cookingProgress = progress;
                    
                    // Update UI (progress bar akan di-render sesuai getProgress())
                    Platform.runLater(() -> {
                        // Progress diupdate melalui render yang memanggil getProgress()
                    });
                    
                    if (tick < totalCookingTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah cooking selesai, panggil completeCooking
                Platform.runLater(() -> {
                    completeCooking();
                });
                
                // ===== PHASE 2: BURN PROGRESS (12-24 detik) =====
                long burnDuration = GameConfig.BURN_DURATION - GameConfig.COOKING_DURATION;  // 12000ms
                int totalBurnTicks = (int) (burnDuration / tickInterval);
                
                for (int tick = 0; tick <= totalBurnTicks; tick++) {
                    if (!isCooking) break;  // Stop if interrupted
                    
                    // Update burn progress (0-100)
                    int progress = (totalBurnTicks > 0) ? (int) ((tick * 100) / totalBurnTicks) : 100;
                    burnProgress = progress;
                    
                    // Update UI (burn progress akan di-render sesuai getBurnProgress())
                    Platform.runLater(() -> {
                        // Burn progress diupdate melalui render yang memanggil getBurnProgress()
                    });
                    
                    if (tick < totalBurnTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah burn phase selesai, panggil burnFood
                Platform.runLater(() -> {
                    burnFood();
                });
            } catch (InterruptedException e) {
                System.out.println("[COOKING] Cooking thread interrupted");
                Thread.currentThread().interrupt();
            }
        });
        
        cookingThread.setName("CookingThread");
        cookingThread.start();
    }
    
    public void updateProgress(double deltaTime) {
        // Tidak perlu lagi - progress dihandle oleh thread
    }
    
    private void burnFood() {
        System.out.println("[COOKING] Food BURNED after 24 seconds!");
        
        if (device != null) {
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Plate plate = oven.getPlateInOven();
                if (plate != null && plate.hasDish()) {
                    Dish dish = plate.getDish();
                    // Burn the dish (which burns all ingredients inside)
                    dish.burn();
                    System.out.println("[COOKING] Dish BURNED! Name: " + dish.getDisplayInfo());
                }
            } else {
                // Burn ingredients in other cooking devices
                for (Preparable ingredient : device.getContents()) {
                    if (ingredient.canBeCooked()) {
                        ingredient.burn();
                    }
                }
            }
        }
        
        isCooking = false;
        AudioManager.getInstance().playSFX("burst-flash.wav");
    }
    
    public void completeCooking() {
        // Idempotent guard: avoid duplicate completion spam
        if (cookingCompleted) {
            return;
        }
        cookingCompleted = true;
        System.out.println("[COOKING] completeCooking() called, isCooking=" + isCooking + ", device=" + (device != null ? device.getClass().getSimpleName() : "null"));
        
        if (device != null && isCooking) {
            // Mark dish as complete if it's an oven
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Plate plate = oven.getPlateInOven();
                if (plate != null && plate.hasDish()) {
                    Dish dish = plate.getDish();
                    System.out.println("[COOKING] Cooking " + dish.getComponentCount() + " ingredients...");
                    
                    // VALIDASI: Cek apakah semua ingredient sudah CHOPPED (tidak RAW)
                    if (!dish.areAllIngredientsChoppedOrCooked()) {
                        System.out.println("[COOKING] ERROR: Ada ingredient yang masih RAW! Dish menjadi Unknown/Burnt!");
                        // Burn the dish karena ada bahan mentah
                        burnFood();
                        return;
                    }
                    
                    // Cook ingredients directly in the dish on the plate
                    for (Preparable ingredient : dish.getComponents()) {
                        System.out.println("[COOKING] Ingredient: " + ingredient.getIngredientType() + 
                            " (" + ingredient.getState() + ") canBeCooked=" + ingredient.canBeCooked());
                        if (ingredient.canBeCooked()) {
                            ingredient.cook();
                            System.out.println("[COOKING] Cooked! New state: " + ingredient.getState());
                        }
                    }
                    dish.markAsComplete();
                    // Play cooking complete sound only once
                    if (!cookCompleteSoundPlayed) {
                        AudioManager.getInstance().playSFX("toaster-oven-ding.wav");
                        cookCompleteSoundPlayed = true;
                    }
                    
                    // Set dish name based on pizza type
                    String pizzaType = dish.getPizzaType();
                    Recipe matchedRecipe = findMatchingRecipe(pizzaType);
                    if (matchedRecipe != null) {
                        dish.setRecipe(matchedRecipe);
                        System.out.println("[COOKING] " + matchedRecipe.getName() + " is ready!");
                    } else {
                        System.out.println("[COOKING] Unknown dish is ready");
                    }
                }
            } else {
                // For other cooking devices, cook contents
                for (Preparable ingredient : device.getContents()) {
                    if (ingredient.canBeCooked()) {
                        ingredient.cook();
                    }
                }
            }
        }
        
        // Jangan hentikan cooking: lanjutkan ke fase burning
        usingChef = null; // chef bebas
        System.out.println("[COOKING] Cooking complete, entering burn phase");
    }
    
    private Recipe findMatchingRecipe(String pizzaType) {
        List<RecipeComponent> components = new ArrayList<>();
        
        if (pizzaType.equals("margherita")) {
            components.add(new RecipeComponent("Adonan", IngredientState.COOKED));
            components.add(new RecipeComponent("Tomat", IngredientState.COOKED));
            components.add(new RecipeComponent("Keju", IngredientState.COOKED));
            return new Recipe("Pizza Margherita", components);
        } else if (pizzaType.equals("sosis")) {
            components.add(new RecipeComponent("Adonan", IngredientState.COOKED));
            components.add(new RecipeComponent("Tomat", IngredientState.COOKED));
            components.add(new RecipeComponent("Keju", IngredientState.COOKED));
            components.add(new RecipeComponent("Sosis", IngredientState.COOKED));
            return new Recipe("Pizza Sosis", components);
        } else if (pizzaType.equals("ayam")) {
            components.add(new RecipeComponent("Adonan", IngredientState.COOKED));
            components.add(new RecipeComponent("Tomat", IngredientState.COOKED));
            components.add(new RecipeComponent("Keju", IngredientState.COOKED));
            components.add(new RecipeComponent("Ayam", IngredientState.COOKED));
            return new Recipe("Pizza Ayam", components);
        }
        return null;
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return device != null;
    }
    
    public void setDevice(CookingDevice device) {
        this.device = device;
    }
    
    public CookingDevice getDevice() { return device; }
    public boolean hasDevice() { return device != null; }
    public boolean isCooking() { return isCooking; }
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        // Return actual cooking progress yang diupdate oleh thread loop (0-100)
        // Ini dipanggil setiap frame oleh render untuk smooth progress bar animation
        return cookingProgress;
    }
    
    /**
     * Get burn progress (0-100) untuk fase burning
     * Diupdate setiap 100ms dalam thread loop untuk smooth animation
     */
    public int getBurnProgress() {
        // Return actual burn progress yang diupdate oleh thread loop (0-100)
        return burnProgress;
    }
}






