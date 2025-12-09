package nimonscooked.model.station;

import java.util.List;
import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Ingredient;

public interface CookingDevice {

    boolean isPortable();
    int capacity();
    boolean canAccept(Ingredient ingredient);

    void addIngredient(Ingredient ingredient);
    void startCooking(); 
    boolean isReady();
    List<Preparable> getContents();
}