package nimonscooked.model.item;

import nimonscooked.model.Recipe;

import java.util.ArrayList;
import java.util.List;

/**
Class untuk hidangan (hasil plating)
Dish merupakan kumpulan ingredient yang sudah disatukan di piring
*/

public class Dish extends Item implements Preparable{
    private List<Preparable> components;  // ingredient yang ada di dish
    private boolean isComplete;           // apakah dish sudah lengkap
    private Recipe targetRecipe;          // resep target dish (nullable) 

    public Dish() {
        this.components = new ArrayList<>();
        this.isComplete = false;
        this.targetRecipe = null;
        this.name = "Dish";
    }
    
    public boolean addComponent(Preparable ingredient) {
        // Cek duplikat ingredient berdasarkan jenisnya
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
    
    // Menandai dish sebagai lengkap (matang)
    public void markAsComplete() {
        this.isComplete = true;
    }
    
    // Mengatur resep target dish
    public void setRecipe(Recipe recipe) {
        this.targetRecipe = recipe;
        if (recipe != null) {
            this.name = recipe.getName();
        }
    }
    
    // Mengecek apakah dish sudah lengkap (matang)
    public boolean isComplete() {
        return isComplete;
    }
    
    // Menghapus ingredient tertentu dari dish
    public void removeComponent(Preparable ingredient) {
        components.remove(ingredient);
    }
    
    // Mengecek apakah dish sesuai dengan resep tertentu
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

    @Override
    public boolean canBeChopped() {
        return false; // Dishtidak bisa dicincang
    }
    
    @Override
    public boolean canBeCooked() {
        return !isComplete; // Dish bisa dimasak jika belum lengkap
    }
    
    @Override
    public boolean canBePlacedOnPlate() {
        return false; // Dish sudah di piring
    }
    
    @Override
    public void chop() {
        // Dish tidak bisa dicincang
    }
    
    @Override
    public void cook() {
        // Cooking logic dihandle di luar Dish
    }
    
    @Override
    public void burn() {
        // burn semua ingredient di dalam dish
        for (Preparable ingredient : components) {
            if (ingredient instanceof Ingredient) {
                ingredient.burn();
            }
        }
        // Menandai dish sebagai burned
        this.name = "Unknown Instance";
    }
    
    @Override
    public IngredientState getState() {
        // Jika ada ingredient yang BURNED, dish juga BURNED
        for (Preparable p : components) {
            if (p.getState() == IngredientState.BURNED) {
                return IngredientState.BURNED;
            }
        }
        return isComplete ? IngredientState.COOKED : IngredientState.RAW;
    }
    
    @Override
    public void setState(IngredientState state) {
        // Dish state diatur oleh isComplete flag, tidak bisa di-set langsung
        // Tetapi kita set state semua component sesuai state dish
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
        // Burned dishes selalu ditampilkan sebagai Unknown Instance
        for (Preparable p : components) {
            if (p.getState() == IngredientState.BURNED) {
                return "Unknown Instance (Burned)";
            }
        }
        // Jika dish memiliki nama spesifik dari resep, tampilkan nama tersebut
        if (name != null && !name.equals("Dish")) {
            return name;
        }
        
        // Menampilkan ringkasan ingredient di dalam dish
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