package nimonscooked.model;

import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Preparable;

public class RecipeComponent {
    private String ingredientName;
    private IngredientState requiredState;
    
    public RecipeComponent(String ingredientName, IngredientState requiredState) {
        this.ingredientName = ingredientName;
        this.requiredState = requiredState;
    }
    
    public boolean matches(Preparable ingredient) {
        // Cek tipe ingredient dan state-nya
        if (!ingredient.getIngredientType().equalsIgnoreCase(ingredientName)) {
            return false;
        }
        
        return ingredient.getState() == requiredState;
    }
    
    // Getters
    public String getIngredientName() { return ingredientName; }
    public IngredientState getRequiredState() { return requiredState; }
}




