package nimonscooked.model.item;

/**
Class untuk piring bersih maupun kotor
Piring kotor bisa ditumpuk (stack)
*/

public class Plate extends Item {
    private boolean isDirty;   // piring kotor atau bersih
    private Dish dishOnPlate;  // dish yang ada di piring (nullable)

    public Plate() {
        super("Plate");
        this.isDirty = false;
        this.dishOnPlate = null;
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
        if (canPlate()) {
            this.dishOnPlate = dish;
        }
    }

    // mengambil dish dari piring
    public Dish removeDish() {
        Dish dish = this.dishOnPlate;
        this.dishOnPlate = null;
        return dish;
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
    public String toString() {
        if (dishOnPlate != null) {
            return "Plate with " + dishOnPlate.getName();
        }
        return isDirty ? "Plate (Dirty)" : "Plate (Clean)";
    }
}