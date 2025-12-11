package nimonscooked.model.item;


/**
 * Enum representing ingredient processing states
 * Ref Spek: "Setiap ingredient harus berada dalam salah satu state"
 */
public enum IngredientState {
    RAW("Raw"),           // Mentah
    CHOPPED("Chopped"),   // Sudah dipotong
    COOKING("Cooking"),   // Sedang dimasak
    COOKED("Cooked"),     // Sudah dimasak
    BURNED("Burned");     // Hangus
    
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




