package nimonscooked.model.station;

import nimonscooked.model.Position;
import nimonscooked.model.Chef;
import nimonscooked.model.item.Item;

public abstract class Station {
    protected Position position;
    protected Item heldItem;
    protected String stationType;
    
    public Station(Position position) {
        this.position = position;
        this.heldItem = null;
    }

    //
    public abstract void interact(Chef chef);
    
    //
    public abstract boolean canInteract(Chef chef);

    //Meletakan item di station
    public void placeItem(Item item) {
        if (heldItem != null) {
            throw new IllegalStateException("Station already has an item");
        }
        this.heldItem = item;
    }

    //fungsi mengambil item di station
    public Item takeItem() {
        Item item = this.heldItem;
        this.heldItem = null;
        return item;
    }

    //Getter untuk class ini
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

