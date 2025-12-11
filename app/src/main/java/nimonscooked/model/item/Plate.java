package nimonscooked.model.item;

import java.util.HashSet;

/**
Class untuk piring bersih maupun kotor
Piring kotor bisa ditumpuk (stack)
*/
import java.util.HashSet;
import nimonscooked.exception.InvalidInteractionException;

public class Plate extends KitchenUtensil {
    private boolean isDirty;   // piring kotor atau bersih
    private Dish dishOnPlate;  // dish yang ada di piring (nullable)

    public Plate() {
<<<<<<< Updated upstream
        super("Plate", 1);
=======
        this.isDirty = false;
        this.dishOnPlate = null;
        this.name = "Plate";
        this.maxCapacity = 1;
        this.contents = new HashSet<>();
    }
    
    public void makeDirty() {
        // Plate jadi kotor setelah dish di-serve
        this.isDirty = true;
        this.dishOnPlate = null;
    }
    
    public void clean() {
        // Plate kotor ga bisa digunakan untuk plating
>>>>>>> Stashed changes
        this.isDirty = false;
        this.dishOnPlate = null;
        this.contents = new HashSet<>();
    }

    public boolean isDirty() {
        return isDirty;
    }

    public Dish getDishOnPlate() {
        return dishOnPlate;
    }

    // mengecek apakah bisa diplating (piring harus bersih dan kosong)
    public boolean canPlate() {
        return !isDirty && dishOnPlate == null;
    }

    // meletakkan dish di piring
    public void placeDish(Dish dish) {
        if (!canPlate()) {
            throw new InvalidInteractionException("Cannot plate: plate is dirty or occupied");
        }
        this.dishOnPlate = dish;
    }

    // mengambil dish dari piring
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