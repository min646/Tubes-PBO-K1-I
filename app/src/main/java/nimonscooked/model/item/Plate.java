package nimonscooked.model.item;

import java.util.HashSet;

/**
Class untuk piring bersih maupun kotor
Piring kotor bisa ditumpuk (stack)
*/

public class Plate extends Item {
    private boolean isDirty;   // piring kotor atau bersih
    private Dish dishOnPlate;  // dish yang ada di piring (nullable)

    public Plate() {
        super("Plate", 1);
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
            throw new IllegalStateException("Cannot plate: plate is dirty or occupied");
        }
        this.dishOnPlate = dish;
    }

    // mengambil dish dari piring
    public Dish removeDish() {
        Dish dish = this.dishOnPlate;
        this.dishOnPlate = null;
        return dish;
    }

    public boolean hasDish() {
        return dishOnPlate != null;
    }

    // piring jadi kotor (setelah serving)
    public void makeDirty() {
        this.isDirty = true;
        this.dishOnPlate = null;  // dish sudah diserve, piring kosong tapi kotor
    }

    // mencuci piring jadi bersih
    public void clean() {
        this.isDirty = false;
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