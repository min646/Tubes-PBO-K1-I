package nimonscooked.model.item;

/**
State dari ingredient mulai dari kondisi mentah hingga gosong
*/

public enum IngredientState {
    RAW("Raw"),           // masih mentah
    CHOPPED("Chopped"),   // sudah dipotong
    COOKING("Cooking"),   // sedang proses dimasak
    COOKED("Cooked"),     // sudah selesai dimasak (mateng)
    BURNED("Burned");     // gosong
    
    private final String displayName;
    
    IngredientState(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}