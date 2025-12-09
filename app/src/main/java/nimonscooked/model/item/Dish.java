package nimonscooked.model.item;

import nimonscooked.model.Recipe;

import java.util.ArrayList;
import java.util.List;

/**
Class untuk hidangan (hasil plating)
Dish merupakan kumpulan ingredient yang sudah disatukan di piring
*/

public class Dish extends Item {
    private List<Preparable> components;  // ingredient yang ada di dish
    private boolean isCooked;             // udah dimasak di oven atau belum
    private Recipe targetRecipe;          // resep target (validasi)

    public Dish() {
        this("Dish");
    }

    public Dish(String name) {
        super(name);
        this.components = new ArrayList<>();
        this.isCooked = false;
        this.targetRecipe = null;
    }

    public Dish(String name, Recipe targetRecipe) {
        super(name);
        this.components = new ArrayList<>();
        this.isCooked = false;
        this.targetRecipe = targetRecipe;
    }

    // menambah ingredient ke dish
    public boolean addComponent(Preparable ingredient) {
        components.add(ingredient);
        return true;
    }

    // mengambil semua ingredient di dish
    public List<Preparable> getComponents() {
        return new ArrayList<>(components); 
    }

    // mengecek dish udah dimasak
    public boolean isCooked() {
        return isCooked;
    }

    public void setCooked(boolean cooked) {
        isCooked = cooked;
    }

    public Recipe getTargetRecipe() {
        return targetRecipe;
    }

    public void setTargetRecipe(Recipe targetRecipe) {
        this.targetRecipe = targetRecipe;
    }

    // mengecek apakah dish sudah complete sesuai target recipe 
    public boolean isComplete() {
        if (targetRecipe == null) {
            return !components.isEmpty() && isCooked;
        }
        return targetRecipe.matches(this);
    }

    // mengecek apakah dish ini punya ingredient tertentu 
    public boolean hasIngredient(IngredientType type) {
        for (Preparable component : components) {
            if (component instanceof Ingredient) {
                Ingredient ing = (Ingredient) component;
                if (ing.getType() == type) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(name);
        if (!components.isEmpty()) {
            sb.append(" [");
            for (int i = 0; i < components.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(components.get(i).toString());
            }
            sb.append("]");
        }
        if (isCooked) {
            sb.append(" (Cooked)");
        }
        return sb.toString();
    }
}