package nimonscooked.model.station;


<<<<<<< Updated upstream
import java.util.ArrayList;
import java.util.List;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.model.item.IngredientState;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.item.Item;
=======
import java.util.HashSet;
import java.util.Set;
>>>>>>> Stashed changes

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;

// Oven.java
public class Oven extends KitchenUtensil implements CookingDevice {
    private Plate plateInOven; // Store plate with dish during cooking
    
    public Oven(CookingStation station) {
        this.maxCapacity = GameConfig.OVEN_CAPACITY;
        this.contents = new HashSet<>();
        this.name = "Oven";
    }
    
    @Override
    public boolean isPortable() {
        // Ref Spek: "Oven tidak portabel (diam di cooking station)"
        return false;
    }
    
    @Override
    public int capacity() {
        return GameConfig.OVEN_CAPACITY;
    }
    
    @Override
<<<<<<< Updated upstream
    public boolean canAccept(Preparable ingredient) {
        // Ref Spek Pizza: "Adonan (Chopped) + Tomat (Chopped) + Keju (Chopped)"
        // Oven hanya terima dish dengan minimal 3 ingredients yang sudah CHOPPED
        
        if (ingredient instanceof Dish) {
            Dish dish = (Dish) ingredient;
            
            if (dish.getComponentCount() < 3) {
                return false;
            }
            
            // Semua harus CHOPPED
            for (Preparable p : dish.getComponents()) {
                if (p.getState() != IngredientState.CHOPPED) {
                    return false;
                }
            }
            
            return true;
=======
    public boolean canAccept(Item item) {
        // New spec: Accept a Plate that has a Dish on it, regardless of ingredient count
        if (item instanceof Plate) {
            Plate plate = (Plate) item;
            return plate.hasDish();
>>>>>>> Stashed changes
        }
        return false;
    }
    
    @Override
<<<<<<< Updated upstream
    public void addIngredient(Preparable ingredient) {
        if (!canAccept(ingredient)) {
            throw new InvalidInteractionException("Oven requires complete pizza with CHOPPED ingredients");
        }
        
        // Store dish reference only (don't copy to contents)
        if (ingredient instanceof Dish) {
            Dish dish = (Dish) ingredient;
            this.dishInOven = dish;
            // Don't copy to contents - work with dish directly
            isOccupied = true;
=======
    public void addIngredient(Item item) {
        if (!canAccept(item)) {
            throw new InvalidInteractionException(
                "Oven requires a plate with a dish"
            );
>>>>>>> Stashed changes
        }
        // Store plate reference only (work with dish on plate directly)
        this.plateInOven = (Plate) item;
    }
    
    @Override
    public void startCooking() {
        if (plateInOven == null) {
            throw new InvalidInteractionException("Oven is empty");
        }
        
        // Cooking started by CookingStation
    }
    
    @Override
    public boolean isEmpty() {
        return plateInOven == null;
    }
    
    @Override
    public boolean isReady() {
        // Check if dish is complete and all ingredients are cooked
        if (plateInOven == null || !plateInOven.hasDish()) {
            System.out.println("[OVEN] isReady: dishInOven is null");
            return false;
        }
        Dish dishInOven = plateInOven.getDish();
        System.out.println("[OVEN] isReady check: dishInOven.isComplete()=" + dishInOven.isComplete());
        for (Preparable p : dishInOven.getComponents()) {
            System.out.println("  - " + p.getIngredientType() + " state: " + p.getState());
        }
        
        boolean ready = dishInOven.isComplete() && 
               dishInOven.getComponents().stream()
                   .allMatch(p -> p.getState() == IngredientState.COOKED);
        
        System.out.println("[OVEN] isReady result: " + ready);
        return ready;
    }
    
    @Override
    public Set<Preparable> getContents() {
        return new HashSet<>(contents);
    }
    
    public Plate extractPlate() {
        if (plateInOven == null) {
            throw new InvalidInteractionException("Oven is empty");
        }
        // Return the plate with dish (cooked or burned)
        Plate plate = plateInOven;
        // Clear oven state
        plateInOven = null;
        return plate;
    }
    public Plate getPlateInOven() {
        return plateInOven;
    }
    
    @Override
    public Item clone() {
        throw new UnsupportedOperationException("Oven cannot be cloned");
    }
    
    @Override
    public String getDisplayInfo() {
        return "Oven (plate=" + (plateInOven != null) + ")";
    }
}




