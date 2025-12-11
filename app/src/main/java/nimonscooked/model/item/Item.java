package nimonscooked.model.item;


/**
 * Abstract base class for all items in the game
 * Ref Spek: "Item merupakan objek-objek fisik yang dapat diambil,
 * dipindahkan, dan digunakan oleh chef"
 */
public abstract class Item {
    protected String name;
    
    public Item() {
        this.name = "Item";
    }
    
    public Item(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    /**
     * Clone this item (for duplication)
     */
    public abstract Item clone();
    
    /**
     * Get display information for UI
     */
    public abstract String getDisplayInfo();
    
    @Override
    public String toString() {
        return getDisplayInfo();
    }
}




