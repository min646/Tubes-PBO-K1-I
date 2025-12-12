// IngredientStorage.java
package nimonscooked.model.station;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

public class IngredientStorage extends Station {
    private IngredientType ingredientType;
    
    public IngredientStorage(Position pos, IngredientType type) {
        super(pos);
        this.stationType = "INGREDIENT_STORAGE";
        this.ingredientType = type;
    }
    
    @Override
    public void interact(Chef chef) {
        // Ref Spek: "Jika di Ingredient Storage terdapat item di atasnya,
        // yang diambil terlebih dahulu adalah item di atasnya sebelum dapat
        // mengambil ingredient yang ada di dalam storage"
        
        // Jika chef punya item dan station punya item, lakukan Swap (jika bukan assembly)
        if (chef.hasItem() && heldItem != null && !canAssemble(chef.getInventory(), heldItem)) {
            swapItems(chef);
            return;
        }
        
        // Coba assembly (gabung Plate + Ingredient)
        if (chef.hasItem() && heldItem != null) {
            handleAssembly(chef);
            return;
        }
        
        // Ada item di atas storage - ambil dulu
        if (heldItem != null && !chef.hasItem()) {
            chef.pickUp(heldItem);
            heldItem = null;
            return;
        }
        
        // Chef taruh item di atas storage
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            // boleh letakkan bahan, hidangan, atau piring
            if (item instanceof Ingredient || item instanceof Dish || item instanceof Plate) {
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // Ambil ingredient dari storage (jika tangan kosong dan tidak ada item di atas)
        if (!chef.hasItem() && heldItem == null) {
            Ingredient ingredient = createIngredient();
            chef.pickUp(ingredient);
            return;
        }
    }
    
    // Tukar item antara chef dan station
    private void swapItems(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        chef.setInventory(stationItem);
        heldItem = chefItem;
    }
    
    // Cek apakah kedua item bisa di-assemble
    private boolean canAssemble(Item chefItem, Item stationItem) {
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) return true;
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) return true;
        return false;
    }
    
    private void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        
        // ========== Assembly via Plate only ==========
        
        // KONDISI 1: "Piring bersih di tangan dan ingredient berada di [A], [C], atau [I] 
        // tanpa kitchen utensils, plating dilakukan dan diletakkan di [A], [C], atau [I]"
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                // buat hidangan baru dengan bahan
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                // HASIL: Piring+dish DILETAKKAN DI STATION (chef tidak memegang lagi)
                heldItem = plate; // letakkan piring dengan hidangan di station
                chef.setInventory(null);
                return;
            } else if (plate.hasDish()) {
                // tambah bahan ke hidangan di piring
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    heldItem = null; // ambil bahan dari station
                    return;
                }
            }
        }
        
        // kondisi 2: bahan di tangan + piring di station
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            Ingredient ing = (Ingredient) chefItem;
            Plate plate = (Plate) stationItem;
            
            // kasus a: piring kosong (buat hidangan baru)
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                chef.setInventory(null); // ambil bahan dari chef
                return;
            }
            
            // kasus b: piring punya hidangan belum lengkap (tambah ke hidangan)
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    chef.setInventory(null); // ambil bahan dari chef
                    return;
                }
            }
        }
        
        // hapus assembly berbasis peralatan
        
        // ========== Other Assembly Operations ==========
        
        // hapus penambahan langsung atau legacy piring di luar aturan piring saja
    }
    
    // dihapus legacy kombinasi piring/hidangan dua arah di luar aturan piring saja
    
    public Ingredient createIngredient() {
        // Factory Pattern: Create ingredient based on type
        return new Ingredient(ingredientType);
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true; // selalu bisa interaksi
    }
    
    public String getIngredientType() {
        return ingredientType.getDisplayName();
    }
}