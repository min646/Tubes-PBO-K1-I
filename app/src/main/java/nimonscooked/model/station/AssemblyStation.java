package nimonscooked.model.station;

import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.ChefAction;
import nimonscooked.util.GameConfig;

public class AssemblyStation extends Station {
    
    public AssemblyStation(Position pos) {
        super(pos);
        this.stationType = "ASSEMBLY_STATION";
    }
    
    @Override
    public void interact(Chef chef) {
        // Assembly Station (A): Menyediakan permukaan kosong
        // untuk menaruh dan merakit bahan atau hidangan"
        
        // Case 1: Taruh ingredient pertama (ANY STATE now allowed)
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            if (item instanceof Ingredient) {
                // Accept ingredient in any state (RAW, CHOPPED, COOKED)
                placeItem(item);
                chef.setInventory(null);
                return;
            } else if (item instanceof Dish) {
                placeItem(item);
                chef.setInventory(null);
                return;
            } else if (item instanceof Plate) {
                // Accept plates too
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // Case 2: Tambah ingredient ke dish yang ada
        if (chef.hasItem() && heldItem != null) {
            assemble(chef, this);
            return;
        }
        
        // Case 3: Ambil dish/ingredient/plate
        if (!chef.hasItem() && heldItem != null) {
            chef.setInventory(heldItem);
            heldItem = null;
            return;
        }
    }
    
    public void assemble(Chef chef, Station station) {
        Item chefItem = chef.getInventory();
        Item stationItem = station.getItem();
        
        // Handle Dish + Plate combination (either direction)
        if (tryPlateDishCombination(chef, chefItem, stationItem, station)) {
            return;
        }
        
        // ========== Per SPEK - Assembly (Plating) Action - 3 KONDISI ==========
        
        // KONDISI 1: "Piring bersih di tangan dan ingredient berada di [A], [C], atau [I] 
        // tanpa kitchen utensils, plating dilakukan dan diletakkan di [A], [C], atau [I]"
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                // HASIL: Piring+dish DILETAKKAN DI STATION (chef tidak memegang lagi)
                station.takeItem(); // Remove ingredient
                station.placeItem(plate); // Place plate with dish
                chef.setInventory(null);
                System.out.println("[ASSEMBLY] Plated at station (Kondisi 1)");
                return;
            }
        }
        
        // KONDISI 2: "Piring bersih di tangan + ingredient berada di kitchen utensils,
        // plating dilakukan dan diletakkan di inventori chef"
        if (chefItem instanceof Plate && stationItem instanceof KitchenUtensil) {
            Plate plate = (Plate) chefItem;
            KitchenUtensil utensil = (KitchenUtensil) stationItem;
            
            if (plate.canPlate() && !utensil.isEmpty()) {
                Dish dish = new Dish();
                for (Preparable p : utensil.getContents()) {
                    dish.addComponent(p);
                }
                plate.placeDish(dish);
                utensil.clearContents();
                
                // HASIL: Piring+dish TETAP DI INVENTORY CHEF (chef still holds plate)
                // No setInventory(null) here!
                System.out.println("[ASSEMBLY] Plated in chef inventory (Kondisi 2)");
                return;
            }
        }
        
        // KONDISI 3: "Kitchen utensils berisi ingredient di tangan + piring bersih di station,
        // ingredients pindah ke piring, utensils kosong tetap di inventory"
        if (chefItem instanceof KitchenUtensil && stationItem instanceof Plate) {
            KitchenUtensil utensil = (KitchenUtensil) chefItem;
            Plate plate = (Plate) stationItem;
            
            if (plate.canPlate() && !utensil.isEmpty()) {
                Dish dish = new Dish();
                for (Preparable p : utensil.getContents()) {
                    dish.addComponent(p);
                }
                plate.placeDish(dish);
                utensil.clearContents();
                
                // HASIL: Plate+dish TETAP DI STATION, utensil kosong di chef inventory
                System.out.println("[ASSEMBLY] Transferred to plate at station (Kondisi 3)");
                return;
            }
        }
        
        // ========== Other Assembly Operations ==========
        
        // Gabungkan ingredient ke dish yang ada (any state allowed)
        if (chefItem instanceof Ingredient && stationItem instanceof Dish) {
            Ingredient ing = (Ingredient) chefItem;
            Dish dish = (Dish) stationItem;
            if (dish.addComponent(ing)) {
                chef.setInventory(null);
            }
            return;
        }
        
        // NEW: Ingredient + Ingredient = Create new Dish
        if (chefItem instanceof Ingredient && stationItem instanceof Ingredient) {
            Ingredient ing1 = (Ingredient) chefItem;
            Ingredient ing2 = (Ingredient) stationItem;
            
            // Prevent RAW + RAW combination
            if (ing1.getState() == IngredientState.RAW && ing2.getState() == IngredientState.RAW) {
                System.out.println("[ASSEMBLY] Cannot combine RAW + RAW ingredients");
                return;
            }
            
            // Prevent combining ingredients with different states
            if (ing1.getState() != ing2.getState()) {
                System.out.println("[ASSEMBLY] Cannot combine ingredients with different states: " + 
                    ing1.getState() + " + " + ing2.getState());
                return;
            }
            
            // Create new dish with both ingredients
            Dish newDish = new Dish();
            newDish.addComponent(ing2); // Station ingredient first
            newDish.addComponent(ing1); // Then chef ingredient
            
            // Replace station item with new dish
            station.takeItem();
            station.placeItem(newDish);
            chef.setInventory(null);
            return;
        }
    }
    
    // Helper method to handle Plate + Dish combination in both directions
    private boolean tryPlateDishCombination(Chef chef, Item chefItem, Item stationItem, Station station) {
        // Case 1: Chef has plate, station has complete dish
        if (chefItem instanceof Plate && stationItem instanceof Dish) {
            Plate plate = (Plate) chefItem;
            Dish dish = (Dish) stationItem;
            
            if (plate.canPlate() && dish.isComplete()) {
                plate.placeDish(dish);
                station.takeItem();
                System.out.println("[ASSEMBLY] Dish placed on plate");
                return true;
            }
        }
        
        // Case 2: Chef has complete dish, station has plate
        if (chefItem instanceof Dish && stationItem instanceof Plate) {
            Dish dish = (Dish) chefItem;
            Plate plate = (Plate) stationItem;
            
            if (plate.canPlate() && dish.isComplete()) {
                plate.placeDish(dish);
                chef.setInventory(plate); // Chef now holds plate with dish
                station.takeItem();
                System.out.println("[ASSEMBLY] Dish placed on plate");
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true;
    }
}