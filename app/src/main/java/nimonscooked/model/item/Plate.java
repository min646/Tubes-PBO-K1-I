package nimonscooked.model.item;

import java.util.ArrayList;
import java.util.List;

/**
 * Class untuk merepresentasikan piring (Plate).
 */
public class Plate extends Item {
    private List<Item> contents;

    public Plate() {
        super("Plate");
        this.contents = new ArrayList<>();
    }

    public void addItem(Item item) {
        contents.add(item);
    }

    public List<Item> getContents() {
        return contents;
    }

    @Override
    public Item clone() {
        Plate clone = new Plate();
        for (Item item : contents) {
            clone.addItem(item.clone());
        }
        return clone;
    }

    @Override
    public String getDisplayInfo() {
        return name + " (" + contents.size() + " items)";
    }
}