package nimonscooked.model.station;

import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientType;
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
import java.util.ArrayList;
import java.util.List;

public class IngredientStorage extends Station {
    private IngredientType ingredientType;
    
    public IngredientStorage(Position pos, IngredientType type) {
        super(pos);
        this.ingredientType = type;
        this.stationType = "INGREDIENT_STORAGE";
    }
    
    @Override
    public void interact(Chef chef) {
        // Per SPEK: "Ingredient Storage (I): Menyediakan stok bahan mentah
        // dari satu jenis ingredient. Jumlah stok bahan mentah tak terbatas.
        // Station ini juga dapat digunakan untuk menaruh bahan atau merakit
        // hidangan seperti Assembly Station"
        
        // Ref Spek: "Jika di Ingredient Storage terdapat item di atasnya,
        // yang diambil terlebih dahulu adalah item di atasnya sebelum dapat
        // mengambil ingredient yang ada di dalam storage"
        
        // Case 1: Assembly function (plate + ingredient)
        if (chef.hasItem() && heldItem != null) {
            handleAssembly(chef);
            return;
        }
        
        // Case 2: Ada item di atas storage - ambil dulu
        if (heldItem != null && !chef.hasItem()) {
            chef.setInventory(heldItem);
            heldItem = null;
            return;
        }
        
        // Case 3: Chef taruh item di atas storage
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            // Allow placing ingredients, dishes, or plates
            if (item instanceof Ingredient || item instanceof Dish || item instanceof Plate) {
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // Case 4: Ambil ingredient dari storage (jika tangan kosong dan tidak ada item di atas)
        if (!chef.hasItem() && heldItem == null) {
            Ingredient ingredient = createIngredient();
            chef.setInventory(ingredient);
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
                Dish dish = plate.getDishOnPlate();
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
                Dish dish = plate.getDishOnPlate();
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