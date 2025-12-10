package nimonscooked.model.item;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class untuk kitchen utensils
 */

public abstract class KitchenUtensil extends Item {
    protected List<Preparable> contents;  // ingredient yang ada di dalam
    protected int maxCapacity; 

    public KitchenUtensil() {
        super("KitchenUtensil");
        this.contents = new ArrayList<>();
        this.maxCapacity = 10;
    }

    public KitchenUtensil(String name, int maxCapacity) {
        super(name);
        this.contents = new ArrayList<>();
        this.maxCapacity = maxCapacity;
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
        if (!isFull()) {
            contents.add(item);
        }
    }

    // menghapus item tertentu
    public void removeContent(Preparable item) {
        contents.remove(item);
    }

    // membersihkan semua isi
    public void clearContents() {
        contents.clear();
    }

    public List<Preparable> getContents() {
        return new ArrayList<>(contents);   // return copy
    }
    // mengecek jumlah ingredient
    public int getContentCount() {
        return contents.size();
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    @Override
    public String toString() {
        if (contents.isEmpty()) {
            return name + " (Empty)";
        }
        return name + " [" + contents.size() + "/" + maxCapacity + " items]";
    }
}