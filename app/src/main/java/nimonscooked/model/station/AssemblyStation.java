// AssemblyStation.java
package nimonscooked.model.station;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

public class AssemblyStation extends Station {
    
    public AssemblyStation(Position pos) {
        super(pos);
        this.stationType = "ASSEMBLY_STATION";
    }
    
    @Override
    public void interact(Chef chef) {
        // Ref Spek: "Assembly Station (A): Menyediakan permukaan kosong
        // untuk menaruh dan merakit bahan atau hidangan"
        
        // Case 1: Assembly first (ingredient in hand + plate at station)
        if (chef.hasItem() && heldItem != null) {
            assemble(chef, this);
            return;
        }
        
        // Case 2: Taruh ingredient/dish/plate pertama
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
        
        // Case 3: Ambil dish/ingredient/plate
        if (!chef.hasItem() && heldItem != null) {
            chef.pickUp(heldItem);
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
                station.takeItem(); // Remove ingredient
                station.placeItem(plate); // Place plate with dish
                chef.setInventory(null);
                return;
            } else if (plate.hasDish()) {
                // Add ingredient to existing dish on plate
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    station.takeItem(); // Remove ingredient from station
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
        
        // Remove utensil-related assembly (pot/pan not used)
        
        // ========== Other Assembly Operations ==========
        
        // Remove direct ingredient merging: must use Plate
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






