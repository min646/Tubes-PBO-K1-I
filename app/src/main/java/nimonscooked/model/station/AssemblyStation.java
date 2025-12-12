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
        // Jika chef punya item dan station punya item, lakukan Swap
        if (chef.hasItem() && heldItem != null && !canAssemble(chef.getInventory(), heldItem)) {
            swapItems(chef);
            return;
        }

        // Coba assembly (gabung Plate + Ingredient atau Dish + Plate)
        if (chef.hasItem() && heldItem != null) {
            assemble(chef, this);
            return;
        }

        // Chef meletakkan item (jika station kosong)
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            if (item instanceof Ingredient || item instanceof Dish || item instanceof Plate) {
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // Chef mengambil item dari station
        if (!chef.hasItem() && heldItem != null) {
            chef.pickUp(heldItem);
            heldItem = null;
            return;
        }
    }
    
    // Tukar item antara chef dan station
    private void swapItems(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        chef.setInventory(stationItem);
        heldItem = chefItem;
    }
    
    // Cek apakah kedua item bisa di-assemble
    private boolean canAssemble(Item chefItem, Item stationItem) {
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) return true;
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) return true;
        if (chefItem instanceof Plate && stationItem instanceof Dish) return true;
        if (chefItem instanceof Dish && stationItem instanceof Plate) return true;
        return false;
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
                station.takeItem(); // ambil bahan
                station.placeItem(plate); // Place plate with dish
                chef.setInventory(null);
                return;
            } else if (plate.hasDish()) {
                // Add ingredient to existing dish on plate
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    station.takeItem(); // ambil bahan dari station
                    return;
                }
            }
        }
        
        // KONDISI 2: Ingredient in hand + Plate at station
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            Ingredient ing = (Ingredient) chefItem;
            Plate plate = (Plate) stationItem;
            
            // kasus a: piring kosong (buat hidangan baru)
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                chef.setInventory(null); // ambil bahan dari chef
                return;
            }
            
            // kasus b: piring punya hidangan belum lengkap (tambah ke hidangan)
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    chef.setInventory(null); // ambil bahan dari chef
                    return;
                }
            }
        }
        
        // hapus assembly berbasis peralatan (pot/pan tidak dipakai)
        
        // ========== Other Assembly Operations ==========
        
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