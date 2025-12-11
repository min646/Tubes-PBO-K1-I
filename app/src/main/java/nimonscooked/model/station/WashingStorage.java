// WashingStorage.java
package nimonscooked.model.station;

import java.util.LinkedList;
import java.util.Queue;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Plate;

/**
 * WashingStorage (Utensil Rack) - Storage pasif untuk piring bersih hasil cucian
 * Station ini menerima piring bersih dari WashingStation secara otomatis
 * Chef bisa mengambil piring bersih dari sini
 */
public class WashingStorage extends Station {
    private Queue<Plate> cleanPlates;
    private int maxCapacity;
    
    public WashingStorage(Position pos) {
        super(pos);
        this.stationType = "WASHING_STORAGE";
        this.cleanPlates = new LinkedList<>();
        this.maxCapacity = 10; // Max tumpukan piring bersih
    }
    
    /**
     * Menerima piring bersih dari WashingStation (dipanggil otomatis)
     */
    public void receivePlate(Plate plate) {
        if (cleanPlates.size() < maxCapacity) {
            cleanPlates.add(plate);
            System.out.println("[WASHING_STORAGE] Clean plate received from WashingStation");
        } else {
            System.out.println("[WASHING_STORAGE] Storage full! Plate discarded.");
        }
    }
    
    @Override
    public void interact(Chef chef) {
        // Chef hanya bisa mengambil piring bersih (tidak bisa taruh)
        if (!chef.hasItem() && !cleanPlates.isEmpty()) {
            Plate cleanPlate = cleanPlates.poll();
            chef.pickUp(cleanPlate);
            System.out.println("[WASHING_STORAGE] Chef took clean plate");
        } else if (chef.hasItem()) {
            throw new InvalidInteractionException("Cannot place items in utensil rack, use WashingStation to wash");
        } else {
            throw new InvalidInteractionException("No clean plates available");
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        // Hanya bisa interact jika chef tidak pegang apa-apa DAN ada piring bersih
        return !chef.hasItem() && !cleanPlates.isEmpty();
    }
    
    public int getCleanPlateCount() {
        return cleanPlates.size();
    }
    
    public boolean isFull() {
        return cleanPlates.size() >= maxCapacity;
    }
    
    public boolean isEmpty() {
        return cleanPlates.isEmpty();
    }
}







