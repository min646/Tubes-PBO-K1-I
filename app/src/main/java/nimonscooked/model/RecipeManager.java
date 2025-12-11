package nimonscooked.model;

<<<<<<< Updated upstream
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;

=======
>>>>>>> Stashed changes
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nimonscooked.exception.InvalidRecipeException;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.IngredientState;

public class RecipeManager {
    private List<Recipe> recipes;
    private Random random;
    
    public RecipeManager() {
        this.recipes = new ArrayList<>();
        this.random = new Random();
        initializeHardcodedRecipes();
    }
    
    private void initializeHardcodedRecipes() {
        // Pizza Margherita: Adonan (Cooked) + Tomat (Cooked) + Keju (Cooked)
        List<RecipeComponent> margheritaComponents = new ArrayList<>();
        margheritaComponents.add(new RecipeComponent("Adonan", IngredientState.COOKED));
        margheritaComponents.add(new RecipeComponent("Tomat", IngredientState.COOKED));
        margheritaComponents.add(new RecipeComponent("Keju", IngredientState.COOKED));
        Recipe margherita = new Recipe("Pizza Margherita", margheritaComponents);
        recipes.add(margherita);
        
        // Pizza Sosis: Adonan (Cooked) + Tomat (Cooked) + Keju (Cooked) + Sosis (Cooked)
        List<RecipeComponent> sosisComponents = new ArrayList<>();
        sosisComponents.add(new RecipeComponent("Adonan", IngredientState.COOKED));
        sosisComponents.add(new RecipeComponent("Tomat", IngredientState.COOKED));
        sosisComponents.add(new RecipeComponent("Keju", IngredientState.COOKED));
        sosisComponents.add(new RecipeComponent("Sosis", IngredientState.COOKED));
        Recipe sosis = new Recipe("Pizza Sosis", sosisComponents);
        recipes.add(sosis);
        
        // Pizza Ayam: Adonan (Cooked) + Tomat (Cooked) + Keju (Cooked) + Ayam (Cooked)
        List<RecipeComponent> ayamComponents = new ArrayList<>();
        ayamComponents.add(new RecipeComponent("Adonan", IngredientState.COOKED));
        ayamComponents.add(new RecipeComponent("Tomat", IngredientState.COOKED));
        ayamComponents.add(new RecipeComponent("Keju", IngredientState.COOKED));
        ayamComponents.add(new RecipeComponent("Ayam", IngredientState.COOKED));
        Recipe ayam = new Recipe("Pizza Ayam", ayamComponents);
        recipes.add(ayam);
    }
    
    public Recipe getRandomRecipe() {
        if (recipes.isEmpty()) {
            throw new InvalidRecipeException("No recipes available");
        }
        
        return recipes.get(random.nextInt(recipes.size()));
    }
    
    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes);
    }
    
    public boolean validateDish(Dish dish, Recipe recipe) {
        return recipe.matches(dish);
    }
}
