// Ingredient.java
package nimonscooked.model.item;

import nimonscooked.exception.InvalidInteractionException;

public class Ingredient extends Item implements Preparable {
    private IngredientType type;
    private IngredientState state;
    
    public Ingredient(IngredientType type) {
        this.type = type;
        this.state = IngredientState.RAW;
        this.name = type.getDisplayName();
    }
    
    @Override
    public boolean canBeChopped() {
        // Ref Spek Map D: "Adonan, Tomat, Keju, Sosis, Ayam (perlu dipotong)"
        return type.canBeChopped() && state == IngredientState.RAW;
    }
    
    @Override
    public boolean canBeCooked() {
        // Ref Spek Map D: Pizza harus dimasak SETELAH assembly
        // Individual ingredient tidak bisa dimasak langsung
        // (kecuali untuk map lain seperti pasta/burger)
        return type.canBeCooked() && (state == IngredientState.CHOPPED || state == IngredientState.COOKING);
    }
    
    @Override
    public boolean canBePlacedOnPlate() {
        // Bisa di-plate jika bukan RAW
        return state != IngredientState.RAW;
    }
    
    @Override
    public void chop() {
        if (!canBeChopped()) {
            throw new InvalidInteractionException(
                "Cannot chop " + name + " in state " + state
            );
        }
        state = IngredientState.CHOPPED;
    }
    
    @Override
    public void cook() {
        if (!canBeCooked()) {
            throw new InvalidInteractionException(
                "Cannot cook " + name + " in state " + state
            );
        }
        state = IngredientState.COOKED;
    }
    
    @Override
    public void burn() {
        // Per SPEK: Bahan yang telah dimasak > 24 detik otomatis BURNED
        state = IngredientState.BURNED;
        // Rename to unknown instance for burned visuals
        this.name = "Unknown Instance";
    }
    
    @Override
    public IngredientState getState() {
        return state;
    }
    
    public void setState(IngredientState state) {
        this.state = state;
    }
    
    @Override
    public String getIngredientType() {
        return type.getDisplayName();
    }
    
    @Override
    public Ingredient clone() {
        Ingredient copy = new Ingredient(this.type);
        copy.setState(this.state);
        return copy;
    }
    
    @Override
    public String getDisplayInfo() {
        if (state == IngredientState.BURNED) {
            return "Unknown Instance (Burned)";
        }
        return name + " (" + state.getDisplayName() + ")";
    }
}






