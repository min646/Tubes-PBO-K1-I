package nimonscooked.model.item;

import java.util.HashSet;
import java.util.Set;

/**
 * Abstract class untuk kitchen utensils
 */

public abstract class KitchenUtensil extends Item {
    protected Set<Preparable> contents;  // ingredient yang ada di dalam
    protected int maxCapacity; 

<<<<<<< Updated upstream
    public KitchenUtensil(String name, int maxCapacity) {
        super(name);
        this.contents = new ArrayList<>();
        this.maxCapacity = maxCapacity;
=======
    public KitchenUtensil() {
        super();
        this.contents = new HashSet<>();
        this.maxCapacity = 1;
>>>>>>> Stashed changes
    }

    // mengecek apakah penuh
    public boolean isFull() {
        return contents.size() >= maxCapacity;
    }

    // mengecek apakah kosong
    public boolean isEmpty() {
        return contents.isEmpty();
    }

    // menambahkan item
    public void addContent(Preparable item) {
        if (isFull()) {
            throw new IllegalStateException("Utensil is full");
        }
        contents.add(item);
    }

    // menghapus item tertentu
    public void removeContent(Preparable item) {
        contents.remove(item);
    }

    // membersihkan semua isi
    public void clearContents() {
        contents.clear();
    }

    public Set<Preparable> getContents() {
        return new HashSet<>(contents);
    }
    // mengecek jumlah ingredient
    public int getContentCount() {
        return contents.size();
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}