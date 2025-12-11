package nimonscooked.model.item;


import java.util.HashSet;

import nimonscooked.exception.InvalidInteractionException;

public class Plate extends KitchenUtensil {
    private boolean isDirty;
    private Dish dishOnPlate;
    
    public Plate() {
        this.isDirty = false;
        this.dishOnPlate = null;
        this.name = "Plate";
        this.maxCapacity = 1;
        this.contents = new HashSet<>();
    }
    
    public void makeDirty() {
        // Ref Spek: "Plate menjadi kotor setelah dish di-serve"
        this.isDirty = true;
        this.dishOnPlate = null;
    }
    
    public void clean() {
        // Ref Spek: "Plate kotor tidak dapat digunakan untuk plating
        // sebelum dicuci di Sink"
        this.isDirty = false;
        this.dishOnPlate = null;
    }
    
    public boolean isDirty() {
        return isDirty;
    }
    
    public boolean canPlate() {
        return !isDirty && dishOnPlate == null;
    }
    
    public void placeDish(Dish dish) {
        if (!canPlate()) {
            throw new InvalidInteractionException("Cannot plate: plate is dirty or occupied");
        }
        this.dishOnPlate = dish;
    }
    
    public Dish removeDish() {
        Dish dish = this.dishOnPlate;
        this.dishOnPlate = null;
        return dish;
    }
    
    public Dish getDish() {
        return dishOnPlate;
    }
    
    public boolean hasDish() {
        return dishOnPlate != null;
    }
    
    @Override
    public Plate clone() {
        Plate copy = new Plate();
        copy.isDirty = this.isDirty;
        if (this.dishOnPlate != null) {
            copy.dishOnPlate = this.dishOnPlate.clone();
        }
        return copy;
    }
    
    @Override
    public String getDisplayInfo() {
        if (isDirty) return "Dirty Plate";
        if (dishOnPlate != null) return "Plate with " + dishOnPlate.getDisplayInfo();
        return "Clean Plate";
    }
}




