package nimonscooked.model.station;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Item;

public abstract class Station {
    protected Position position;
    protected Item heldItem;
    protected String stationType;

    public Station(Position position) {
        this.position = position;
        this.heldItem = null;
    }

    // Method untuk update logika station (Polymorphism)
    public abstract void update(double deltaTime);

    // Method untuk interaksi dengan chef
    public abstract void interact(Chef chef);

    // Method untuk mengecek apakah chef bisa berinteraksi dengan station
    public abstract boolean canInteract(Chef chef);

    // Meletakkan item di station
    public void placeItem(Item item) {
        if (heldItem != null) {
            throw new IllegalStateException("Station already has an item");
        }
        this.heldItem = item;
    }

    // Mengambil item dari station
    public Item takeItem() {
        Item item = this.heldItem;
        this.heldItem = null;
        return item;
    }

    // Getter untuk posisi station
    public Position getPosition() {
        return position;
    }

    // Mengecek apakah station memiliki item
    public boolean hasItem() {
        return heldItem != null;
    }

    // Getter untuk item yang ada di station
    public Item getItem() {
        return heldItem;
    }

    // Getter untuk tipe station
    public String getStationType() {
        return stationType;
    }

    @Override
    public String toString() {
        return stationType + " at " + position;
    }
}