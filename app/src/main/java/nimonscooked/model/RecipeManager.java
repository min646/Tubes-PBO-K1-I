package nimonscooked.model;

import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.item.Dish;
import nimonscooked.exception.InvalidRecipeException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
Class untuk mengelola seluruh resep di game
Menyimpan data resep dan menyediakan resep secara random
*/
public class RecipeManager {
    private List<Recipe> recipes;    // semua resep yang tersedia
    private Random random;           // untuk random order

    public RecipeManager() {
        this.recipes = new ArrayList<>();
        this.random = new Random();
        initializeHardcodedRecipes();
    }

    // inisialisasi data resep pizza (map D)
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
    
    // mendapatkan resep secara random
    public Recipe getRandomRecipe() {
        if (recipes.isEmpty()) {
            throw new InvalidRecipeException("No recipes available");
        }
        return recipes.get(random.nextInt(recipes.size()));
    }
    
    // mendapatkan semua resep
    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes);
    }
    
    // validasi apakah sebuah dish sesuai dengan resep
    public boolean validateDish(Dish dish, Recipe recipe) {
        return recipe.matches(dish);
    }
}
