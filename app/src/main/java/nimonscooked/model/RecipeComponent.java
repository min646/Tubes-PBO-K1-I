package nimonscooked.model;

import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;

/**
Class untuk komponen resep
Mendefinisikan ingredient dan state-nya 
*/

public class RecipeComponent {
    private IngredientType ingredientType;
    private IngredientState requiredState;

    public RecipeComponent(IngredientType ingredientType, IngredientState requiredState) {
        this.ingredientType = ingredientType;
        this.requiredState = requiredState;
    }

    public IngredientType getIngredientType() {
        return ingredientType;
    }

    public IngredientState getRequiredState() {
        return requiredState;
    }

    // mengecek apakah ingredient ini sesuai requirement
    public boolean matches(Ingredient ingredient) {
        return ingredient.getType() == ingredientType 
            && ingredient.getState() == requiredState;
    }

    @Override
    public String toString() {
        return ingredientType.name() + " (" + requiredState.name() + ")";
    }
}