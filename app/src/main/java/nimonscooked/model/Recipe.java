package nimonscooked.model;

import java.util.ArrayList;
import java.util.List;

import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Preparable;

// Recipe.java
public class Recipe {
    private String name;
    private List<RecipeComponent> components;
    private int baseReward;
    private int basePenalty;
    
    public Recipe(String name, List<RecipeComponent> components) {
        this.name = name;
        this.components = components;
        this.baseReward = 120;
        this.basePenalty = 50;
    }
    
    public boolean matches(Dish dish) {
        List<Preparable> dishComponents = dish.getComponents();
        
        // Ref Spek: "Validasi kecocokan dish dengan order aktif"
        // Jumlah ingredients harus sama
        if (dishComponents.size() != components.size()) {
            return false;
        }
        
        // Buat copy list untuk tracking yang sudah dicocokkan
        List<Preparable> remainingDishComponents = new ArrayList<>(dishComponents);
        
        // Setiap RecipeComponent harus ada pasangannya
        for (RecipeComponent recipeComp : components) {
            boolean found = false;
            
            for (int i = 0; i < remainingDishComponents.size(); i++) {
                Preparable dishComp = remainingDishComponents.get(i);
                
                if (recipeComp.matches(dishComp)) {
                    remainingDishComponents.remove(i);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                return false; // Ada ingredient yang tidak cocok
            }
        }
        
        return true; // Semua cocok!
    }
    
    public boolean isValid(List<Preparable> ingredients) {
        // Helper untuk cek apakah ingredient list bisa jadi recipe ini
        return matches(createDishFromIngredients(ingredients));
    }
    
    private Dish createDishFromIngredients(List<Preparable> ingredients) {
        Dish dish = new Dish();
        for (Preparable ing : ingredients) {
            dish.addComponent(ing);
        }
        return dish;
    }
    
    // Getters
    public String getName() { return name; }
    public List<RecipeComponent> getComponents() { return components; }
    public int getReward() { return baseReward; }
    public int getPenalty() { return basePenalty; }
}




