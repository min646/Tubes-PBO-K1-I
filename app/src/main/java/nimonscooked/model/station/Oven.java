package nimonscooked.model.station;


import java.util.HashSet;
import java.util.Set;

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
    private Plate plateInOven; // simpan piring dengan dish saat memasak
    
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
    public boolean canAccept(Item item) {
        // accept piring yang punya dish, terserah berapa bahan
        if (item instanceof Plate) {
            Plate plate = (Plate) item;
            return plate.hasDish();
        }
        return false;
    }
    
    @Override
    public void addIngredient(Item item) {
        if (!canAccept(item)) {
            throw new InvalidInteractionException(
                "Oven requires a plate with a dish"
            );
        }
        // simpan referensi piring aja (kerjakan dish di piring langsung)
        this.plateInOven = (Plate) item;
    }
    
    @Override
    public void startCooking() {
        if (plateInOven == null) {
            throw new InvalidInteractionException("Oven is empty");
        }
        
        // memasak diatur CookingStation
    }
    
    @Override
    public boolean isEmpty() {
        return plateInOven == null;
    }
    
    @Override
    public boolean isReady() {
        // cek apakah dish lengkap dan semua bahan sudah matang
        if (plateInOven == null || !plateInOven.hasDish()) {
            return false;
        }
        Dish dishInOven = plateInOven.getDish();
        
        boolean ready = dishInOven.isComplete() && 
               dishInOven.getComponents().stream()
                   .allMatch(p -> p.getState() == IngredientState.COOKED);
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
        // return piring dengan dish (matang atau gosong)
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




