package nimonscooked.model.station;

import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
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
            if (item instanceof Plate) {
                Plate plate = (Plate) item;
                if (plate.hasDish() && oven.canAccept(plate)) {
                    oven.addIngredient(plate);
                    chef.setInventory(null);
                    startCooking(chef);
                    return;
                }
            }
        }
        
        // Case 2: Ambil dish yang sudah matang
        if (!chef.hasItem()) {
            if (!oven.isEmpty() && cookingCompleted) {
                Plate plate = oven.extractPlate();
                chef.pickUp(plate);
                
                isCooking = false;
                cookingCompleted = false;
                cookCompleteSoundPlayed = false;
                
                return;
            }
        }
    }
    
    
    public void startCooking(Chef chef) {
        if (device == null) {
            throw new InvalidInteractionException("No cooking device");
        }
        
        // untuk oven, cek dishInOven bukan contents
        if (device instanceof Oven) {
            Oven oven = (Oven) device;
            Plate plate = oven.getPlateInOven();
            if (plate == null || !plate.hasDish()) {
                throw new InvalidInteractionException("Nothing to cook");
            }
            // set semua bahan dalam dish ke state COOKING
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
            
            // set semua bahan ke state COOKING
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
                Thread.currentThread().interrupt();
            }
        });
        
        cookingThread.setName("CookingThread");
        cookingThread.start();
    }
    
    private void burnFood() {
        if (device != null) {
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Plate plate = oven.getPlateInOven();
                if (plate != null && plate.hasDish()) {
                    Dish dish = plate.getDish();
                    dish.burn();
                }
            } else {
                // gosong bahan di device memasak lain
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
        
        if (device != null && isCooking) {
            // Mark dish as complete if it's an oven
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Plate plate = oven.getPlateInOven();
                if (plate != null && plate.hasDish()) {
                    Dish dish = plate.getDish();
                    
                    // Cek apakah semua ingredient sudah dicincang atau dimasak
                    if (!dish.areAllIngredientsChoppedOrCooked()) {
                        burnFood();
                        return;
                    }

                    // Masak semua ingredient
                    for (Preparable ingredient : dish.getComponents()) {
                        if (ingredient.canBeCooked()) {
                            ingredient.cook();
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
                    }
                }
            } else {
                // untuk device lain, masak isinya
                for (Preparable ingredient : device.getContents()) {
                    if (ingredient.canBeCooked()) {
                        ingredient.cook();
                    }
                }
            }
        }
        
        usingChef = null; // chef bebas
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
    
    // Stop cooking thread saat game exit
    public void stopCooking() {
        isCooking = false;
        if (cookingThread != null && cookingThread.isAlive()) {
            cookingThread.interrupt();
        }
        if (usingChef != null) {
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null;
        }
    }
}






