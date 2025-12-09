package nimonscooked.model.station;


import java.util.ArrayList;
import java.util.List;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.model.item.IngredientState;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.item.Item;

public class Oven extends KitchenUtensil implements CookingDevice {
    private CookingStation location;
    private boolean isOccupied;
    private Dish dishInOven; 
    
    public Oven(CookingStation station) {
        this.location = station;
        this.maxCapacity = GameConfig.OVEN_CAPACITY;
        this.contents = new ArrayList<>();
        this.isOccupied = false;
        this.name = "Oven";
    }
    
    @Override
    public boolean isPortable() {
        //Oven tidak portabel (diam di cooking station)
        return false;
    }
    
    @Override
    public int capacity() {
        return GameConfig.OVEN_CAPACITY;
    }
    
    @Override
    public boolean canAccept(Preparable ingredient) {
        // Ref Spek Pizza: "Adonan (Chopped) + Tomat (Chopped) + Keju (Chopped)"
        // Oven hanya terima dish dengan minimal 3 ingredients yang sudah CHOPPED
        
        if (ingredient instanceof Dish) {
            Dish dish = (Dish) ingredient;
            
            if (dish.getComponentCount() < 3) {
                return false;
            }
            
            // Semua harus CHOPPED
            for (Preparable p : dish.getComponents()) {
                if (p.getState() != IngredientState.CHOPPED) {
                    return false;
                }
            }
            
            return true;
        }
        
        return false;
    }
    
    @Override
    public void addIngredient(Preparable ingredient) {
        if (!canAccept(ingredient)) {
            throw new InvalidInteractionException("Oven requires complete pizza with CHOPPED ingredients");
        }
        
        // Store dish reference only (don't copy to contents)
        if (ingredient instanceof Dish) {
            Dish dish = (Dish) ingredient;
            this.dishInOven = dish;
            // Don't copy to contents - work with dish directly
            isOccupied = true;
        }
    }
    
    @Override
    public void startCooking() {
        if (dishInOven == null) {
            throw new InvalidInteractionException("Oven is empty");
        }
        
        // Cooking started by CookingStation
        isOccupied = true;
    }
    
    @Override
    public boolean isEmpty() {
        return dishInOven == null;
    }
    
    @Override
    public boolean isReady() {
        // Check if dish is complete and all ingredients are cooked
        if (dishInOven == null) {
            System.out.println("[OVEN] isReady: dishInOven is null");
            return false;
        }
        
        System.out.println("[OVEN] isReady check: dishInOven.isComplete()=" + dishInOven.isComplete());
        for (Preparable p : dishInOven.getComponents()) {
            System.out.println("  - " + p.getIngredientType() + " state: " + p.getState());
        }
        
        boolean ready = dishInOven.isComplete() && 
               dishInOven.getComponents().stream()
                   .allMatch(p -> p.getState() == IngredientState.COOKED);
        
        System.out.println("[OVEN] isReady result: " + ready);
        return ready;
    }
    
    @Override
    public List<Preparable> getContents() {
        return new ArrayList<>(contents);
    }
    
    public Dish extractDish() {
        if (!isReady()) {
            throw new InvalidInteractionException("Pizza not ready yet");
        }
        
        // Return the original dish (components already cooked in place)
        Dish dish = dishInOven;
        
        // Clear oven state
        isOccupied = false;
        dishInOven = null;
        
        return dish;
    }
    
    public void setLocation(CookingStation station) {
        this.location = station;
    }
    
    public Dish getDishInOven() {
        return dishInOven;
    }
    
    @Override
    public Item clone() {
        throw new UnsupportedOperationException("Oven cannot be cloned");
    }
    
    @Override
    public String getDisplayInfo() {
        return "Oven (" + contents.size() + "/" + GameConfig.OVEN_CAPACITY + ")";
    }
}
