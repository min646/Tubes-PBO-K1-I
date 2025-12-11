package nimonscooked.model.item;

/**
 * Abstract class untuk semua item yang bisa dipegang chef.
 */
public abstract class Item {
    protected String name; // Nama item, misal "TOMAT"

    public Item() {
        this.name = "Item";
    }

    public Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // Clone item untuk duplikasi
    public abstract Item clone();

    // Mendapatkan informasi display untuk UI
    public abstract String getDisplayInfo();

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}