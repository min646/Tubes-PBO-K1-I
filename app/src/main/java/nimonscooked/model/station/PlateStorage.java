package nimonscooked.model.station;


import java.util.List;
import java.util.Stack;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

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
        // Per SPEK yang direvisi:
        // - PlateStorage: ambil clean plate di awal game, terima dirty plate dari serving
        // - WashingStation: tempat cuci dan mengambil clean plate hasil cucian
        
        if (!chef.hasItem()) {
            // Try to take clean plates only
            takePlates(chef);
        } else {
            // Accept dirty plates from serving
            Item item = chef.getInventory();
            if (item instanceof Plate && ((Plate) item).isDirty()) {
                Plate dirtyPlate = (Plate) item;
                returnDirtyPlate(dirtyPlate);
                chef.setInventory(null);
                System.out.println("[PLATE_STORAGE] Dirty plate stored");
            } else {
                throw new InvalidInteractionException(
                    "Plate Storage only accepts dirty plates. Use Washing Station for clean plates."
                );
            }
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
        chef.pickUp(takenPlate);
        
        String plateType = takenPlate.isDirty() ? "dirty" : "clean";
        System.out.println("[PLATE_STORAGE] Chef took 1 " + plateType + " plate");
    }
    
    /**
     * Return dirty plate to top of stack
     * Ref Spek: "Piring kotor yang berasal dari serving akan langsung
     * dikirim ke bagian paling atas stack"
     * 
     * This is called by interact() when chef places dirty plate OR
     * by ServingCounter after serving automatically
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
    
    @Override
    public boolean canInteract(Chef chef) {
        // Can take any plate (clean or dirty) OR place dirty plates
        if (!chef.hasItem()) {
            // Can take plate if stack is not empty
            return !plateStack.isEmpty();
        }
        
        if (chef.hasItem()) {
            Item item = chef.getInventory();
            // Can place dirty plates
            return item instanceof Plate && ((Plate) item).isDirty();
        }
        
        return false;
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





