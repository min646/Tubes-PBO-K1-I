package nimonscooked.model.item;


import java.util.HashSet;
import java.util.Set;

/**
 * Abstract base class for kitchen utensils (Plate, Oven)
 * Ref Spek: "Kitchen Utensils adalah wadah makanan untuk penyajian
 * atau untuk masak" (pot/pan not used in this game)
 */
public abstract class KitchenUtensil extends Item {
    protected Set<Preparable> contents;
    protected int maxCapacity;
    
    public KitchenUtensil() {
        super();
        this.contents = new HashSet<>();
        this.maxCapacity = 1;
    }
    
    public boolean isEmpty() {
        return contents.isEmpty();
    }
    
    public boolean isFull() {
        return contents.size() >= maxCapacity;
    }
    
    public void addContent(Preparable item) {
        if (isFull()) {
            throw new IllegalStateException("Utensil is full");
        }
        contents.add(item);
    }
    
    public void removeContent(Preparable item) {
        contents.remove(item);
    }
    
    public void clearContents() {
        contents.clear();
    }
    
    public Set<Preparable> getContents() {
        return new HashSet<>(contents);
    }
    
    public int getContentCount() {
        return contents.size();
    }
    
    public int getMaxCapacity() {
        return maxCapacity;
    }
}




