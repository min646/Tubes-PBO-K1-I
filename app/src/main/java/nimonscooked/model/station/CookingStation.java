package nimonscooked.model.station;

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
import nimonscooked.view.AudioManager;
import java.util.ArrayList;
import java.util.List;

public class CookingStation extends Station {
    private CookingDevice device;      // Oven untuk tipe D
    private int cookingProgress;
    private int cookingDuration;
    private boolean isCooking;
    private Chef usingChef;            // Chef yang sedang menggunakan station
    
    public CookingStation(Position pos) {
        super(pos);
        this.stationType = "COOKING_STATION";
        this.cookingDuration = GameConfig.COOKING_DURATION; // 5000ms
        this.cookingProgress = 0;
        this.isCooking = false;
        this.device = null;
        this.usingChef = null;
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
        
        // Case 1: Chef taruh dish ke dalam oven - LANGSUNG START COOKING
        if (chef.hasItem() && oven.isEmpty()) {
            Item item = chef.getInventory();
            
            if (item instanceof Dish) {
                Dish dish = (Dish) item;
                
                System.out.println("[OVEN] Checking dish: " + dish.getComponentCount() + " components");
                for (Preparable p : dish.getComponents()) {
                    System.out.println("  - " + p.getIngredientType() + " (" + p.getState() + ")");
                }
                
                if (oven.canAccept((Ingredient)(Object)dish)) {
                    // Pass dish directly to oven
                    oven.addIngredient((Ingredient)(Object)dish);
                    chef.setInventory(null);
                    
                    // LANGSUNG START COOKING
                    startCooking(chef);
                    System.out.println("[COOKING] Auto-started cooking for " + chef.getId());
                    return;
                } else {
                    System.out.println("[OVEN] Dish rejected - needs 3+ CHOPPED ingredients");
                }
            }
        }
        
        // Case 2: Ambil dish yang sudah matang
        if (!chef.hasItem()) {
            System.out.println("[OVEN] Checking pickup: isCooking=" + isCooking + 
                ", isReady=" + oven.isReady() + ", isEmpty=" + oven.isEmpty());
            
            if (oven.isReady() && !isCooking) {
                Dish cookedDish = oven.extractDish();
                chef.setInventory(cookedDish);
                System.out.println("[OVEN] Chef picked up cooked dish");
                return;
            }
        }
    }
    
    private void handlePortableDeviceInteraction(Chef chef) {
        // Untuk map lain (Boiling Pot, Frying Pan)
        // Logic untuk pickup/putdown pot/pan
    }
    
    public void startCooking(Chef chef) {
        if (device == null) {
            throw new InvalidInteractionException("No cooking device");
        }
        
        // For oven, check dishInOven instead of contents
        if (device instanceof Oven) {
            Oven oven = (Oven) device;
            if (oven.getDishInOven() == null) {
                throw new InvalidInteractionException("Nothing to cook");
            }
        } else {
            if (device.getContents().isEmpty()) {
                throw new InvalidInteractionException("Nothing to cook");
            }
        }
        
        device.startCooking();
        this.isCooking = true;
        this.cookingProgress = 0;
        // Don't set usingChef - chef should be free to move during cooking
    }
    
    public void updateProgress(double deltaTime) {
        if (!isCooking) {
            System.out.println("[COOKING] updateProgress skipped - not cooking");
            return;
        }
        
        cookingProgress += (int) deltaTime;
        
        if (cookingProgress % 1000 == 0) { // Log every second
            System.out.println("[COOKING] Progress: " + cookingProgress + "/" + cookingDuration + 
                " (" + getProgress() + "%)");
        }
        
        // Per SPEK: Bahan yang telah dimasak selama lebih dari 24 detik akan otomatis BURNED
        if (cookingProgress >= GameConfig.BURN_DURATION) {
            burnFood();
            return;
        }
        
        // Auto-complete at COOKING_DURATION (12s)
        if (cookingProgress >= cookingDuration) {
            completeCooking();
        }
    }
    
    private void burnFood() {
        System.out.println("[COOKING] Food BURNED after 24 seconds!");
        
        if (device != null) {
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Dish dish = oven.getDishInOven();
                if (dish != null) {
                    // Burn all ingredients in dish
                    for (Preparable ingredient : dish.getComponents()) {
                        if (ingredient.canBeCooked()) {
                            ingredient.burn();
                        }
                    }
                    System.out.println("[COOKING] Dish ingredients BURNED!");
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
        cookingProgress = 0;
        AudioManager.getInstance().playSFX("fail.wav");
    }
    
    public void completeCooking() {
        System.out.println("[COOKING] completeCooking() called, isCooking=" + isCooking + ", device=" + (device != null ? device.getClass().getSimpleName() : "null"));
        
        if (device != null && isCooking) {
            // Mark dish as complete if it's an oven
            if (device instanceof Oven) {
                Oven oven = (Oven) device;
                Dish dish = oven.getDishInOven();
                if (dish != null) {
                    System.out.println("[COOKING] Cooking " + dish.getComponentCount() + " ingredients...");
                    // Cook ingredients directly in the dish
                    for (Preparable ingredient : dish.getComponents()) {
                        System.out.println("[COOKING] Ingredient: " + ingredient.getIngredientType() + 
                            " (" + ingredient.getState() + ") canBeCooked=" + ingredient.canBeCooked());
                        if (ingredient.canBeCooked()) {
                            ingredient.cook();
                            System.out.println("[COOKING] Cooked! New state: " + ingredient.getState());
                        }
                    }
                    
                    dish.markAsComplete();
                    
                    // Play cooking complete sound
                    AudioManager.getInstance().playSFX("cook-complete.wav");
                    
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
        
        isCooking = false;
        cookingProgress = 0;
        usingChef = null;
        System.out.println("[COOKING] Cooking complete, chef can move now");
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
        
        if (device instanceof Oven) {
            ((Oven) device).setLocation(this);
        }
    }
    
    public CookingDevice getDevice() { return device; }
    public boolean hasDevice() { return device != null; }
    public boolean isCooking() { return isCooking; }
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        if (!isCooking) return 0;
        return (cookingProgress * 100) / cookingDuration;
    }
}