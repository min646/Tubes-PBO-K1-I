package nimonscooked.model.item;

import java.util.List;

/**
 * Class untuk merepresentasikan makanan jadi (Dish).
 */
public class Dish extends Item {
    private List<Ingredient> ingredients;

    public Dish(String name, List<Ingredient> ingredients) {
        super(name);
        this.ingredients = ingredients;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    /**
     * Memvalidasi apakah dish ini sesuai dengan resep.
     */
    public boolean matches(Recipe recipe) {
        return recipe.matches(this);
    }

    @Override
    public Item clone() {
        // Clone semua ingredients
        List<Ingredient> clonedIngredients = ingredients.stream()
            .map(Ingredient::clone)
            .map(i -> (Ingredient) i)
            .toList();
        return new Dish(this.name, clonedIngredients);
    }

    @Override
    public String getDisplayInfo() {
        return name + " (" + ingredients.size() + " ingredients)";
    }
}