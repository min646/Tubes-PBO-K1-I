package nimonscooked.model.station;

<<<<<<< Updated upstream
import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.Chef;
import nimonscooked.model.Map;
import nimonscooked.model.Recipe;
import nimonscooked.model.RecipeComponent;
import nimonscooked.model.Position;
import nimonscooked.model.ChefAction;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.GameException;
import nimonscooked.util.GameConfig;
=======
>>>>>>> Stashed changes
import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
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
        }
    }
    
    private void handleOvenInteraction(Chef chef) {
        Oven oven = (Oven) device;
        
        // Case 1: Chef taruh dish ke dalam oven - LANGSUNG START COOKING
        if (chef.hasItem() && oven.isEmpty()) {
            Item item = chef.getInventory();
<<<<<<< Updated upstream
            
            if (item instanceof Dish) {
                Dish dish = (Dish) item;
                
                System.out.println("[OVEN] Checking dish: " + dish.getComponentCount() + " components");
                for (Preparable p : dish.getComponents()) {
                    System.out.println("  - " + p.getIngredientType() + " (" + p.getState() + ")");
                }
                
                if (oven.canAccept(dish)) {
                    // Pass dish directly to oven
                    oven.addIngredient(dish);
=======
            if (item instanceof Plate) {
                Plate plate = (Plate) item;
                if (plate.hasDish() && oven.canAccept(plate)) {
                    oven.addIngredient(plate);
>>>>>>> Stashed changes
                    chef.setInventory(null);
                    startCooking(chef);
                    System.out.println("[COOKING] Auto-started cooking for " + chef.getId());
                    return;
                } else {
                    System.out.println("[OVEN] Plate rejected - must have a dish on it");
                }
            }
        }
        
        // Case 2: Ambil dish yang sudah matang
        if (!chef.hasItem()) {
            System.out.println("[OVEN] Checking pickup: isCooking=" + isCooking + 
                ", cookingCompleted=" + cookingCompleted + ", isEmpty=" + oven.isEmpty());
            
<<<<<<< Updated upstream
            if (oven.isReady() && !isCooking) {
                Dish cookedDish = oven.extractDish();
                chef.pickUp(cookedDish);
                System.out.println("[OVEN] Chef picked up cooked dish");
=======
            if (!oven.isEmpty() && cookingCompleted) {
                Plate plate = oven.extractPlate();
                chef.pickUp(plate);
                Dish dish = plate.getDish();
                System.out.println("[OVEN] Chef picked up plate with dish (state: " + (dish != null ? dish.getState() : "NONE") + ")");
                
                isCooking = false;
                cookingCompleted = false;
                cookCompleteSoundPlayed = false;
                
>>>>>>> Stashed changes
                return;
            }
        }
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
        
        cookingThread = new Thread(() -> {
            try {
                // Cooking progress
                long cookingDuration = GameConfig.COOKING_DURATION;  // 12000ms
                long tickInterval = 100;  // Update setiap 100ms
                int totalCookingTicks = (int) (cookingDuration / tickInterval);
                
                for (int tick = 0; tick <= totalCookingTicks; tick++) {
                    if (!isCooking) break;  // Stop kalau diinterupsi
                    
                    // Update cooking progress
                    int progress = (totalCookingTicks > 0) ? (int) ((tick * 100) / totalCookingTicks) : 100;
                    cookingProgress = progress;
                    
                    // Update UI
                    Platform.runLater(() -> {});
                    
                    if (tick < totalCookingTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah selesai panggil completeCooking
                Platform.runLater(() -> {
                    completeCooking();
                });
                
                // Burning progress
                long burnDuration = GameConfig.BURN_DURATION - GameConfig.COOKING_DURATION;  // 12000ms
                int totalBurnTicks = (int) (burnDuration / tickInterval);
                
                for (int tick = 0; tick <= totalBurnTicks; tick++) {
                    if (!isCooking) break;  // Stop kalau diinterupsi
                    
                    // Update burn progress
                    int progress = (totalBurnTicks > 0) ? (int) ((tick * 100) / totalBurnTicks) : 100;
                    burnProgress = progress;
                    
                    // Update UI
                    Platform.runLater(() -> {});
                    
                    if (tick < totalBurnTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah selesai panggil burnFood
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
    
    private void burnFood() {
        System.out.println("[COOKING] Food BURNED after 24 seconds!");
        
        if (device != null) {
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Plate plate = oven.getPlateInOven();
                if (plate != null && plate.hasDish()) {
                    Dish dish = plate.getDish();
                    // Burn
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
                    
                    // Cek apakah semua ingredient CHOPPED 
                    if (!dish.areAllIngredientsChoppedOrCooked()) {
                        System.out.println("[COOKING] ERROR: Ada ingredient yang masih RAW! Dish menjadi Unknown/Burnt!");
                        // Burn dish karena ada bahan RAW
                        burnFood();
                        return;
                    }

                    // Cook 
                    for (Preparable ingredient : dish.getComponents()) {
                        System.out.println("[COOKING] Ingredient: " + ingredient.getIngredientType() + 
                            " (" + ingredient.getState() + ") canBeCooked=" + ingredient.canBeCooked());
                        if (ingredient.canBeCooked()) {
                            ingredient.cook();
                            System.out.println("[COOKING] Cooked! New state: " + ingredient.getState());
                        }
                    }
                    dish.markAsComplete();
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
        // Cooking progress yang diupdate thread
        return cookingProgress;
    }
    
    public int getBurnProgress() {
        // Burn progress yang diupdate thread
        return burnProgress;
    }
}






