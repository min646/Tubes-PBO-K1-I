package nimonscooked.model.station;

import java.util.Set;

import nimonscooked.model.item.Item;
import nimonscooked.model.item.Preparable;

/**
 * Interface for cooking devices (Oven)
 */
 public interface CookingDevice {
     boolean isPortable();
     int capacity();
     boolean canAccept(Item item);
     void addIngredient(Item item);
     void startCooking();
     boolean isReady();
     Set<Preparable> getContents();
 }





