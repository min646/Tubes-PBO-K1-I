package nimonscooked.model.station;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Item;

/**
 * Abstract base class for all interactive stations.
 */
public abstract class Station {
    protected Position position;
    protected Item heldItem;
    protected String stationType;
    
    public Station(Position position) {
        this.position = position;
        this.heldItem = null;
    }
    
    /**
     * Interact with this station
     * Ref Spek: "Pemain hanya dapat berinteraksi dengan station apabila
     * berdiri di petak yang berdekatan (adjacent cell)"
     */
    public abstract void interact(Chef chef);
    
    /**
     * Check if chef can interact with this station
     */
    public abstract boolean canInteract(Chef chef);
    
    /**
     * Place item on station
     */
    public void placeItem(Item item) {
        if (heldItem != null) {
            throw new IllegalStateException("Station already has an item");
        }
        this.heldItem = item;
    }
    
    /**
     * Take item from station
     */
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





