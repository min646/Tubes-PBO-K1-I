package nimonscooked.model;

import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.item.Preparable;

/**
Class untuk komponen resep
Mendefinisikan ingredient dan state-nya 
*/

public class RecipeComponent {
    private String ingredientName;
    private IngredientState requiredState;

    public RecipeComponent(String ingredientName, IngredientState requiredState) {
        this.ingredientName = ingredientName;
        this.requiredState = requiredState;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public IngredientState getRequiredState() {
        return requiredState;
    }

    // mengecek apakah ingredient ini sesuai requirement
    public boolean matches(Preparable ingredient) {
        if (!ingredient.getIngredientType().equalsIgnoreCase(ingredientName)) {
            return false;
        }
        return ingredient.getState() == requiredState;
    }
}