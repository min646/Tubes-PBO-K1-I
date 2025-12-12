package nimonscooked.model.station;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Item;

// abstract base class untuk semua interactive station
public abstract class Station {
    protected Position position;
    protected Item heldItem;
    protected String stationType;
    
    public Station(Position position) {
        this.position = position;
        this.heldItem = null;
    }
    
    // interaksi dengan station ini
// Ref Spek: "Pemain hanya dapat berinteraksi dengan station apabila
// berdiri di petak yang berdekatan (adjacent cell)"
    public abstract void interact(Chef chef);
    
    // cek apakah chef bisa interaksi dengan station ini
    public abstract boolean canInteract(Chef chef);
    
    // Place item on station
    public void placeItem(Item item) {
        if (heldItem != null) {
            throw new IllegalStateException("Station already has an item");
        }
        this.heldItem = item;
    }
    
    // Take item from station
    public Item takeItem() {
        Item item = this.heldItem;
        this.heldItem = null;
        return item;
    }
    
    // Getters
    public Position getPosition() {
        return position;
    }
    
    public boolean hasItem() {
        return heldItem != null;
    }
    
    public Item getItem() {
        return heldItem;
    }
    
    public String getStationType() {
        return stationType;
    }
    
    @Override
    public String toString() {
        return stationType + " at " + position;
    }
}





