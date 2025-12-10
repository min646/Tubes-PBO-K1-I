package nimonscooked.model;

import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Preparable;
import java.util.ArrayList;
import java.util.List;

/**
Class untuk resep
Mendefinisikan aturan lengkap sebuah hidangan
*/
public class Recipe {
    private String name;                              // nama hidangan
    private List<RecipeComponent> components;         // daftar syarat ingredient
    private int baseReward;                           // skor dasar jika berhasil
    private int basePenalty;                          // penalti jika gagal

    public Recipe(String name, List<RecipeComponent> components) {
        this.name = name;
        this.components = components;
        this.baseReward = 120;
        this.basePenalty = 50;
    }

    // mengecek apakah sebuah dish sesuai dengan resep ini
    public boolean matches(Dish dish) {
        List<Preparable> dishComponents = dish.getComponents();

        // jumlah ingredient harus sama
        if (dishComponents.size() != components.size()) {
            return false;
        }

        // copy list agar tidak merusak dish asli
        List<Preparable> remaining = new ArrayList<>(dishComponents);

        // setiap komponen resep harus terpenuhi
        for (RecipeComponent rc : components) {
            boolean found = false;

            for (int i = 0; i < remaining.size(); i++) {
                if (rc.matches(remaining.get(i))) {
                    remaining.remove(i); // ingredient sudah terpakai
                    found = true;
                    break;
                }
            }

            // ada syarat resep yang tidak terpenuhi
            if (!found) return false;
        }
        return true;
    }

    private Dish createDishFromIngredients(List<Preparable> ingredients) {
        Dish dish = new Dish();
        for (Preparable ing : ingredients) {
            dish.addComponent(ing);
        }
        return dish;
    }

    public String getName() {
        return name;
    }

    public List<RecipeComponent> getComponents() {
        return components; 
    }

    public int getReward() {
        return baseReward;
    }

    public int getPenalty() {
        return basePenalty;
    }
}
