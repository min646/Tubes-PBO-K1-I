package nimonscooked.model.station;

import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.Chef;
import nimonscooked.model.Map;
import nimonscooked.model.Stage;
import nimonscooked.model.Position;
import nimonscooked.model.ChefAction;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.GameException;
import nimonscooked.util.GameConfig;


public class TrashStation extends Station {
    
    public TrashStation(Position pos) {
        super(pos);
        this.stationType = "TRASH_STATION";
    }
    
    @Override
    public void interact(Chef chef) {
        if (!chef.hasItem()) {
            throw new InvalidInteractionException("Nothing to dispose");
        }
        
        Item item = chef.getInventory();
        
        // LOGIKA BARU: Handle Plate dengan benar
        if (item instanceof Plate) {
            Plate plate = (Plate) item;
            
            // Jika plate ada dish/makanan, buang isinya dan jadikan plate kotor
            if (plate.hasDish()) {
                // Hapus dish dari plate
                plate.removeDish();
                // Ubah status plate menjadi DIRTY (bekas pakai buang makanan)
                plate.makeDirty();
                // PENTING: Plate TETAP di inventory chef (sekarang kotor dan kosong)
                System.out.println("[TRASH] Dish disposed, plate now dirty and remains in chef's hand");
            } 
            // Jika plate kosong/sudah kotor, tidak bisa dibuang
            else {
                throw new InvalidInteractionException("Empty or dirty plates cannot be trashed. Wash them at WashingStation");
            }
        }
        // Per SPEK: "Jika item adalah kitchen utensils, hanya isinya saja yang dihapus"
        else if (item instanceof KitchenUtensil) {
            KitchenUtensil utensil = (KitchenUtensil) item;
            utensil.clearContents();
            
            // IMPORTANT: Utensil TETAP di inventory chef (kosong)
            // DO NOT call chef.setInventory(null) here!
            System.out.println("[TRASH] Kitchen utensil cleared, remains in inventory");
        } else {
            // Ingredient/Dish tanpa piring dibuang sepenuhnya
            chef.setInventory(null);
            System.out.println("[TRASH] Item disposed");
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return chef.hasItem();
    }
}