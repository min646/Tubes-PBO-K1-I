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

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class PlateStorage extends Station {
    private Stack<Plate> plateStack;  // SATU STACK: clean di bawah, dirty di atas
    private int maxCleanPlates;
    
    public PlateStorage(Position pos, int maxPlates) {
        super(pos);
        this.stationType = "PLATE_STORAGE";
        this.plateStack = new Stack<>();
        this.maxCleanPlates = maxPlates;
        
        // Ref Spek: "Pada awal permainan semua piring bersih akan berada
        // pada tumpukan stack"
        // Initialize dengan clean plates (push dari bawah ke atas)
        for (int i = 0; i < maxCleanPlates; i++) {
            plateStack.push(new Plate());
        }
    }
    
    @Override
    public void interact(Chef chef) {
        // Ref Spek: "Tidak dapat melakukan drop item apapun pada station ini"
        // Jadi HANYA bisa AMBIL, tidak bisa TARUH manual
        
        if (!chef.hasItem()) {
            // Try to take plates
            takePlates(chef);
        } else {
            throw new InvalidInteractionException(
                "Cannot place items on Plate Storage. Use Washing Station for dirty plates."
            );
        }
    }
    
    private void takePlates(Chef chef) {
        if (plateStack.isEmpty()) {
            throw new InvalidInteractionException("No plates available");
        }
        
        // Per SPEK yang benar: "Piring hanya bisa diambil 1 per 1"
        // (Baik piring bersih maupun kotor, SELALU 1 per 1)
        takeOnePlate(chef);
    }
    
    /**
     * Take ONE plate from top of stack (bisa bersih atau kotor)
     * Per SPEK: "Piring hanya bisa diambil 1 per 1"
     * 
     * Jika piring teratas kotor: ambil 1 piring kotor
     * Jika piring teratas bersih: ambil 1 piring bersih
     * 
     * Per SPEK: "Piring bersih dapat diambil apabila tidak ada piring kotor
     * yang berada di atas tumpukan"
     */
    private void takeOnePlate(Chef chef) {
        if (plateStack.isEmpty()) {
            throw new InvalidInteractionException("No plates available");
        }
        
        Plate plate = plateStack.peek();
        
        // Check: jika mau ambil clean plate tapi ada dirty di atas
        if (!plate.isDirty()) {
            // This is a clean plate at top, which means no dirty plates above
            // Safe to take
        }
        
        // Pop one plate (bisa clean atau dirty)
        Plate takenPlate = plateStack.pop();
        chef.setInventory(takenPlate);
        
        String plateType = takenPlate.isDirty() ? "dirty" : "clean";
        System.out.println("[PLATE_STORAGE] Chef took 1 " + plateType + " plate");
    }
    
    /**
     * Return dirty plate to top of stack
     * Ref Spek: "Piring kotor yang berasal dari serving akan langsung
     * dikirim ke bagian paling atas stack"
     * 
     * NOTE: This is called by ServingCounter after serving, NOT by interact()
     */
    public void returnDirtyPlate(Plate plate) {
        if (!plate.isDirty()) {
            throw new IllegalArgumentException("Plate must be dirty");
        }
        
        plateStack.push(plate);
    }
    
    /**
     * Return multiple dirty plates to top of stack
     */
    public void returnDirtyPlates(List<Plate> plates) {
        for (Plate plate : plates) {
            if (!plate.isDirty()) {
                throw new IllegalArgumentException("All plates must be dirty");
            }
            plateStack.push(plate);
        }
    }
    
    /**
     * Return clean plate to bottom of stack (after washing)
     * This requires special handling since stack only allows top access
     */
    public void returnCleanPlate(Plate plate) {
        if (plate.isDirty()) {
            throw new IllegalArgumentException("Plate must be clean");
        }
        
        // Pop all plates temporarily
        List<Plate> tempStack = new ArrayList<>();
        while (!plateStack.isEmpty()) {
            tempStack.add(plateStack.pop());
        }
        
        // Push clean plate first (will be at bottom)
        plateStack.push(plate);
        
        // Push back all other plates (dirty on top, clean below)
        for (int i = tempStack.size() - 1; i >= 0; i--) {
            plateStack.push(tempStack.get(i));
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        // Can only take plates (not place)
        if (chef.hasItem()) return false;
        return !plateStack.isEmpty();
    }
    
    // Getters
    public int getTotalPlateCount() {
        return plateStack.size();
    }
    
    public int getCleanPlateCount() {
        int count = 0;
        for (Plate plate : plateStack) {
            if (!plate.isDirty()) count++;
        }
        return count;
    }
    
    public int getDirtyPlateCount() {
        int count = 0;
        for (Plate plate : plateStack) {
            if (plate.isDirty()) count++;
        }
        return count;
    }
}
