package nimonscooked.model.item;


import java.util.ArrayList;
import java.util.List;

import nimonscooked.model.Recipe;

public class Dish extends Item implements Preparable {
    private List<Preparable> components;
    private boolean isComplete;
    private Recipe targetRecipe;
    
    // ATURAN VALIDASI PIZZA:
    // 1. Semua bahan HARUS minimum CHOPPED sebelum memasak (tidak boleh RAW)
    // 2. Setelah memasak, semua bahan HARUS dalam state COOKED
    // 3. Hanya bahan yang sudah COOKED yang bisa jadi valid pizza
    // Jika ada bahan RAW saat cooking, dish otomatis jadi "Unknown" / Burnt
    
    public Dish() {
        this.components = new ArrayList<>();
        this.isComplete = false;
        this.targetRecipe = null;
        this.name = "Dish";
    }
    
    public boolean addComponent(Preparable ingredient) {
        // Prevent duplicate ingredient types
        for (Preparable existing : components) {
            if (existing.getIngredientType().equals(ingredient.getIngredientType())) {
                System.out.println("[DISH] Cannot add duplicate ingredient: " + 
                    ingredient.getIngredientType());
                return false;
            }
        }
        components.add(ingredient);
        return true;
    }
    
    public void markAsComplete() {
        this.isComplete = true;
    }
    
    public void setRecipe(Recipe recipe) {
        this.targetRecipe = recipe;
        if (recipe != null) {
            this.name = recipe.getName();
        }
    }
    
    public boolean isComplete() {
        return isComplete;
    }
    
    public void removeComponent(Preparable ingredient) {
        components.remove(ingredient);
    }
    
    public boolean matches(Recipe recipe) {
        return recipe.matches(this);
    }
    
    public List<Preparable> getComponents() {
        return new ArrayList<>(components);
    }
    
    public boolean isEmpty() {
        return components.isEmpty();
    }
    
    public int getComponentCount() {
        return components.size();
    }
    
    public boolean isReadyToServe() {
        // Dish siap disajikan jika sudah matang dan semua ingredient matang
        if (!isComplete || components.isEmpty()) {
            return false;
        }
        
        for (Preparable comp : components) {
            if (comp.getState() != IngredientState.COOKED) {
                return false;
            }
        }
        return true;
    }
    
    // Tentukan jenis pizza berdasarkan ingredient yang ada
    // PENTING: Semua ingredient HARUS dalam state COOKED untuk valid pizza
    public String getPizzaType() {
        if (components.isEmpty()) {
            return "unknown";
        }
        
        // Validasi: semua ingredient HARUS COOKED (tidak boleh RAW atau CHOPPED)
        for (Preparable comp : components) {
            if (comp.getState() != IngredientState.COOKED) {
                // Ada ingredient yang belum matang atau masih RAW - bukan pizza valid
                return "unknown";
            }
        }
        
        // Hitung ingredient yang ada
        int adonanCount = countIngredient("adonan");
        int tomatCount = countIngredient("tomat");
        int kejuCount = countIngredient("keju");
        int sosisCount = countIngredient("sosis");
        int ayamCount = countIngredient("ayam");
        
        // Identifikasi tipe pizza berdasarkan kombinasi ingredient
        if (adonanCount > 0 && tomatCount > 0 && kejuCount > 0) {
            if (sosisCount > 0 && ayamCount == 0 && components.size() == 4) {
                return "sosis";
            } else if (ayamCount > 0 && sosisCount == 0 && components.size() == 4) {
                return "ayam";
            } else if (sosisCount == 0 && ayamCount == 0 && components.size() == 3) {
                return "margherita";
            }
        }
        
        return "unknown";
    }
    
    // Helper: hitung jumlah ingredient dengan tipe tertentu
    private int countIngredient(String ingredientType) {
        int count = 0;
        for (Preparable comp : components) {
            if (comp.getIngredientType().equalsIgnoreCase(ingredientType)) {
                count++;
            }
        }
        return count;
    }
    
    // Validasi: cek apakah semua ingredient sudah minimal CHOPPED (tidak RAW)
    public boolean areAllIngredientsChoppedOrCooked() {
        for (Preparable comp : components) {
            // Ingredient harus minimal CHOPPED, tidak boleh RAW
            if (comp.getState() == IngredientState.RAW) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public Dish clone() {
        Dish copy = new Dish();
        for (Preparable p : components) {
            if (p instanceof Ingredient) {
                copy.addComponent(((Ingredient) p).clone());
            }
        }
        copy.isComplete = this.isComplete;
        copy.targetRecipe = this.targetRecipe;
        return copy;
    }
    
    // Implement Preparable interface methods
    @Override
    public boolean canBeChopped() {
        return false; // Dish cannot be chopped
    }
    
    @Override
    public boolean canBeCooked() {
        return !isComplete; // Dish can be cooked if not complete
    }
    
    @Override
    public boolean canBePlacedOnPlate() {
        return false; // Dish is already on a plate
    }
    
    @Override
    public void chop() {
        // Dish cannot be chopped
    }
    
    @Override
    public void cook() {
        // Cooking logic handled by CookingStation
    }
    
    @Override
    public void burn() {
        // Per SPEK: Burn all ingredients in dish
        for (Preparable ingredient : components) {
            if (ingredient instanceof Ingredient) {
                ingredient.burn();
            }
        }
        // Mark dish as unknown instance when burned
        this.name = "Unknown Instance";
    }
    
    @Override
    public IngredientState getState() {
        // If any component burned, treat dish as burned
        for (Preparable p : components) {
            if (p.getState() == IngredientState.BURNED) {
                return IngredientState.BURNED;
            }
        }
        return isComplete ? IngredientState.COOKED : IngredientState.RAW;
    }
    
    @Override
    public void setState(IngredientState state) {
        // Dish state managed by isComplete flag, not directly settable
        // But we need to implement interface - update all components instead
        for (Preparable component : components) {
            component.setState(state);
        }
    }
    
    @Override
    public String getIngredientType() {
        return "Dish";
    }
    
    @Override
    public String getDisplayInfo() {
        // Burned dishes always show unknown instance
        for (Preparable p : components) {
            if (p.getState() == IngredientState.BURNED) {
                return "Unknown Instance (Burned)";
            }
        }
        // If dish has a name (recipe assigned), show it (unless burned)
        if (name != null && !name.equals("Dish")) {
            return name;
        }
        
        // Otherwise show ingredients list
        StringBuilder sb = new StringBuilder("Dish (");
        sb.append(components.size()).append(" ingredients): ");
        
        for (int i = 0; i < components.size(); i++) {
            Preparable p = components.get(i);
            sb.append(p.getIngredientType())
              .append("(").append(p.getState().getDisplayName()).append(")");
            
            if (i < components.size() - 1) {
                sb.append(", ");
            }
        }
        
        return sb.toString();
    }
}




