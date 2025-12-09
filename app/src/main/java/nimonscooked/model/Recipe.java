package nimonscooked.model;

import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.item.Preparable;

import java.util.ArrayList;
import java.util.List;

/**
Class untuk resep
Mendefinisikan nama dish dan data ingredient yang diperlukan
Contoh resep Pizza Margherita:
- Adonan (CHOPPED)
- Tomat (CHOPPED)
- Keju (CHOPPED)
[lalu dimasak di oven]
*/

public class Recipe {
    private String name;
    private List<RecipeComponent> components;
    private boolean needsCooking;  // perlu dimasak di oven atau tidak

    public Recipe(String name, boolean needsCooking) {
        this.name = name;
        this.components = new ArrayList<>();
        this.needsCooking = needsCooking;
    }

    // menambah komponen ke resep
    public void addComponent(IngredientType type, IngredientState state) {
        components.add(new RecipeComponent(type, state));
    }

    public String getName() {
        return name;
    }

    public List<RecipeComponent> getComponents() {
        return new ArrayList<>(components);
    }

    public boolean needsCooking() {
        return needsCooking;
    }

    // memvalidasi apakah dish sesuai resep 
    public boolean matches(Dish dish) {
        List<Preparable> dishComponents = dish.getComponents();
        
        // jumlah ingredient harus sama
        if (dishComponents.size() != components.size()) {
            return false;
        }

        // cek setiap komponen resep ada di dish atau tidak
        List<RecipeComponent> remainingComponents = new ArrayList<>(components);
        
        for (Preparable preparable : dishComponents) {
            if (!(preparable instanceof Ingredient)) {
                return false;
            }
            
            Ingredient ingredient = (Ingredient) preparable;
            boolean found = false;
            
            for (int i = 0; i < remainingComponents.size(); i++) {
                RecipeComponent component = remainingComponents.get(i);
                if (component.matches(ingredient)) {
                    remainingComponents.remove(i);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                return false;
            }
        }

        // kalau resep perlu dimasak, cek apakah dish sudah dimasak
        if (needsCooking && !dish.isCooked()) {
            return false;
        }

        return remainingComponents.isEmpty();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(name + ": ");
        for (int i = 0; i < components.size(); i++) {
            if (i > 0) sb.append(" + ");
            sb.append(components.get(i).toString());
        }
        if (needsCooking) {
            sb.append(" [Cook in Oven]");
        }
        return sb.toString();
    }
}
