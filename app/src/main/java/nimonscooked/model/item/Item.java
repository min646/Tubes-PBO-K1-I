package nimonscooked.model.item;

/**
Abstract class untuk semua item yang bisa dipegang chef
*/

public abstract class Item {
    protected String name;  // nama item, misal "TOMAT"

    public Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    
    @Override
    public String toString() {
        return name;
    }
}