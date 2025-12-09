package nimonscooked.model.item;

/**
Class untuk bahan masakan
Implements Preparable karena bisa diproses (potong/masak)
*/

public class Ingredient extends Item implements Preparable {
    private IngredientType type;
    private IngredientState state;
    
    // untuk tracking waktu masak agar tidak gosong
    private long cookingStartTime;
    private static final long COOKING_DURATION = 12000; // 12 detik jadi COOKED
    private static final long BURNING_DURATION = 24000; // 24 detik jadi BURNED

    public Ingredient(IngredientType type) {
        super(type.name());
        this.type = type;
        this.state = IngredientState.RAW;
        this.cookingStartTime = 0;
    }

    // getter setter
    public IngredientType getType() {
        return type;
    }

    public IngredientState getState() {
        return state;
    }

    public void setState(IngredientState state) {
        this.state = state;
    }

    // implement Preparable interface
    @Override
    public boolean canBeChopped() {
        // semua ingredient di map D bisa dipotong kalau masih RAW
        return state == IngredientState.RAW;
    }

    @Override
    public boolean canBeCooked() {
        // di map D, semua ingredient hanya perlu dipotong
        // karena masaknya setelah jadi pizza (di oven)
        return false;
    }

    @Override
    public boolean canBePlacedOnPlate() {
        // ingredient bisa diletakkan di piring kalau udah CHOPPED
        return state == IngredientState.CHOPPED;
    }

    @Override
    public void chop() {
        if (canBeChopped()) {
            state = IngredientState.CHOPPED;
        }
    }

    @Override
    public void cook() {
        // tidak terpakai di map D, tapi tetap diimplementasi
        if (canBeCooked()) {
            state = IngredientState.COOKING;
            cookingStartTime = System.currentTimeMillis();
        }
    }

    // cek apakah sudah gosong
    public void updateCookingState() {
        if (state != IngredientState.COOKING) return;
        
        long elapsed = System.currentTimeMillis() - cookingStartTime;
        
        if (elapsed >= BURNING_DURATION) {
            state = IngredientState.BURNED;
        } else if (elapsed >= COOKING_DURATION) {
            state = IngredientState.COOKED;
        }
    }

    @Override
    public String toString() {
        return type.name() + " (" + state.name() + ")";
    }
}
