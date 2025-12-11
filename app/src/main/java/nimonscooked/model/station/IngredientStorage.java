// IngredientStorage.java
package nimonscooked.model.station;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

public class IngredientStorage extends Station {
    private IngredientType ingredientType;
    private int quantity;
    private int maxQuantity;
    private boolean isInfinite;
    
    public IngredientStorage(Position pos, IngredientType type) {
        super(pos);
        this.stationType = "INGREDIENT_STORAGE";
        this.ingredientType = type;
        this.maxQuantity = 5; // Default stock 5 ingredient
        this.quantity = maxQuantity;
        this.isInfinite = false; // Enable limit untuk spek
    }
    
    @Override
    public void interact(Chef chef) {
        // Per SPEK: "Ingredient Storage (I): Menyediakan stok bahan mentah
        // dari satu jenis ingredient. Jumlah stok bahan mentah tak terbatas.
        // Station ini juga dapat digunakan untuk menaruh bahan atau merakit
        // hidangan seperti Assembly Station"
        
        // PRIORITY 1: SWAP - Chef holds item AND Station has item -> Swap them
        if (chef.hasItem() && heldItem != null) {
            Item chefItem = chef.getInventory();
            Item stationItem = heldItem;
            
            // Only swap if not doing assembly
            if (!(chefItem instanceof Plate) && !(stationItem instanceof Ingredient)) {
                chef.setInventory(stationItem);
                heldItem = chefItem;
                System.out.println("[INGREDIENT_STORAGE] Swap: Chef gave " + chefItem.getName() + 
                    ", took " + stationItem.getName());
                return;
            }
            
            // Otherwise do assembly
            handleAssembly(chef);
            return;
        }
        
        // PRIORITY 2: Pick up item from station
        if (heldItem != null && !chef.hasItem()) {
            chef.pickUp(heldItem);
            heldItem = null;
            return;
        }
        
        // PRIORITY 3: Place item on station
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            // Allow placing ingredients, dishes, or plates
            if (item instanceof Ingredient || item instanceof Dish || item instanceof Plate) {
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // PRIORITY 4: Get fresh ingredient from storage (jika tangan kosong dan tidak ada item di atas)
        if (!chef.hasItem() && heldItem == null) {
            Ingredient ingredient = createIngredient();
            chef.pickUp(ingredient);
            return;
        }
    }
    
    private void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        
        // ========== Assembly via Plate only ==========
        
        // KONDISI 1: "Piring bersih di tangan dan ingredient berada di [A], [C], atau [I] 
        // tanpa kitchen utensils, plating dilakukan dan diletakkan di [A], [C], atau [I]"
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                // Create new dish with ingredient
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                // HASIL: Piring+dish DILETAKKAN DI STATION (chef tidak memegang lagi)
                heldItem = plate; // Place plate with dish at station
                chef.setInventory(null);
                return;
            } else if (plate.hasDish()) {
                // Add ingredient to existing dish on plate
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    heldItem = null; // Remove ingredient from station
                    return;
                }
            }
        }
        
        // KONDISI 2: Ingredient in hand + Plate at station
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            Ingredient ing = (Ingredient) chefItem;
            Plate plate = (Plate) stationItem;
            
            // Case A: Plate is empty (create new dish)
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                chef.setInventory(null); // Remove ingredient from chef
                return;
            }
            
            // Case B: Plate already has incomplete dish (add to dish)
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    chef.setInventory(null); // Remove ingredient from chef
                    return;
                }
            }
        }
        
        // Remove utensil-based assembly
        
        // ========== Other Assembly Operations ==========
        
        // Remove direct ingredient addition or dish plate legacy beyond plate-only rules
    }
    
    // Removed legacy plate/dish bidirectional combination beyond plate-only rules
    
    public Ingredient createIngredient() {
        // Factory Pattern: Create ingredient based on type
        return new Ingredient(ingredientType);
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true; // Always can interact
    }
    
    public String getIngredientType() {
        return ingredientType.getDisplayName();
    }
}






