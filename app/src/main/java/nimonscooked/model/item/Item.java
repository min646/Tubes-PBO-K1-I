package nimonscooked.model.item;

/**
Abstract class untuk semua item yang bisa dipegang chef
*/

public abstract class Item {
    protected String name;  // nama item, misal "TOMAT"

    public Item() {
        this.name = "Item";
    }

    public Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    
    // clone item untuk duplikasi
    public abstract Item clone();
    
    // mendapatkan informasi display untuk UI
    public abstract String getDisplayInfo();
    
    @Override
    public String toString() {
        return getDisplayInfo();
    }
}