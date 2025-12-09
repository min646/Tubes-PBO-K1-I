package nimonscooked.model;

import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
Class untuk mengelola seluruh resep di game
Menyimpan data resep dan menyediakan resep secara random
*/
public class RecipeManager {

    private List<Recipe> recipes;    // semua resep yang tersedia
    private Random random;            // untuk random order

    public RecipeManager() {
        recipes = new ArrayList<>();
        random = new Random();
        initializeHardcodedRecipes();
    }

    // inisialisasi data resep pizza (map D)
    private void initializeHardcodedRecipes() {

        // Pizza Margherita
        List<RecipeComponent> margherita = new ArrayList<>();
        margherita.add(new RecipeComponent(
                IngredientType.ADONAN, IngredientState.COOKED));
        margherita.add(new RecipeComponent(
                IngredientType.TOMAT, IngredientState.COOKED));
        margherita.add(new RecipeComponent(
                IngredientType.KEJU, IngredientState.COOKED));
        recipes.add(new Recipe("Pizza Margherita", margherita));

        // Pizza Sosis
        List<RecipeComponent> sosis = new ArrayList<>();
        sosis.add(new RecipeComponent(
                IngredientType.ADONAN, IngredientState.COOKED));
        sosis.add(new RecipeComponent(
                IngredientType.TOMAT, IngredientState.COOKED));
        sosis.add(new RecipeComponent(
                IngredientType.KEJU, IngredientState.COOKED));
        sosis.add(new RecipeComponent(
                IngredientType.SOSIS, IngredientState.COOKED));
        recipes.add(new Recipe("Pizza Sosis", sosis));

        // Pizza Ayam
        List<RecipeComponent> ayam = new ArrayList<>();
        ayam.add(new RecipeComponent(
                IngredientType.ADONAN, IngredientState.COOKED));
        ayam.add(new RecipeComponent(
                IngredientType.TOMAT, IngredientState.COOKED));
        ayam.add(new RecipeComponent(
                IngredientType.KEJU, IngredientState.COOKED));
        ayam.add(new RecipeComponent(
                IngredientType.AYAM, IngredientState.COOKED));
        recipes.add(new Recipe("Pizza Ayam", ayam));
    }

    // mengambil satu resep secara acak untuk order baru
    public Recipe getRandomRecipe() {
        return recipes.get(random.nextInt(recipes.size()));
    }

    // validasi dish terhadap resep tertentu
    public boolean validateDish(Dish dish, Recipe recipe) {
        return recipe.matches(dish);
    }
}
