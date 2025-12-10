package nimonscooked.model.station;

import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.Chef;
import nimonscooked.model.Map;
import nimonscooked.model.Position;
import nimonscooked.model.ChefAction;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.GameException;
import nimonscooked.util.GameConfig;
import java.util.LinkedList;
import java.util.Queue;

public class WashingStation extends Station {
    private Queue<Plate> dirtyQueue;
    private int washingProgress;
    private int washingDuration;
    private boolean isWashing;
    private Chef usingChef; // Chef yang sedang mencuci (frozen)
    private Map map; // Reference to map for finding PlateStorage
    
    public WashingStation(Position pos) {
        super(pos);
        this.stationType = "WASHING_STATION";
        this.dirtyQueue = new LinkedList<>();
        this.washingDuration = GameConfig.WASHING_DURATION; // 2000ms
        this.washingProgress = 0;
        this.isWashing = false;
        this.usingChef = null;
    }
    
    public void setMap(Map map) {
        this.map = map;
    }
    
    @Override
    public void interact(Chef chef) {
        // Per SPEK: "Piring hanya bisa diambil 1 per 1"
        // Chef hanya bisa membawa 1 piring kotor pada satu waktu
        
        // Case 1: Chef taruh dirty plate
        if (chef.hasItem()) {
            Item item = chef.getInventory();
            
            // Handle single dirty plate only
            if (item instanceof Plate) {
                Plate plate = (Plate) item;
                
                if (plate.isDirty()) {
                    addDirtyPlate(plate);
                    chef.setInventory(null);
                    
                    // Auto-start washing
                    if (!isWashing && !dirtyQueue.isEmpty()) {
                        startWashing(chef);
                    }
                    return;
                } else {
                    throw new InvalidInteractionException("Only dirty plates can be washed");
                }
            }
            
            throw new InvalidInteractionException("Can only wash dirty plates");
        }
    }
    
    public void addDirtyPlate(Plate plate) {
        dirtyQueue.add(plate);
    }
    
    private PlateStorage findPlateStorage() {
        if (map == null) {
            throw new GameException("Map not set on WashingStation");
        }
        return (PlateStorage) map.getAllStations().stream()
            .filter(s -> s instanceof PlateStorage)
            .findFirst()
            .orElseThrow(() -> new GameException("PlateStorage not found"));
    }
    
    public void startWashing(Chef chef) {
        if (dirtyQueue.isEmpty()) {
            throw new InvalidInteractionException("No dirty plates to wash");
        }
        
        isWashing = true;
        washingProgress = 0;
        usingChef = chef; // Freeze chef while washing
    }
    
    public void updateProgress(double deltaTime) {
        if (!isWashing) return;
        
        washingProgress += (int) deltaTime;
        
        if (washingProgress > washingDuration) {
            washingProgress = washingDuration;
        }
    }
    
    public void completeWashing() {
        Plate plate = dirtyQueue.poll();
        if (plate != null) {
            plate.clean();
            // Return clean plate directly to PlateStorage
            PlateStorage plateStorage = findPlateStorage();
            plateStorage.returnCleanPlate(plate);
            System.out.println("[WASHING] Clean plate returned to PlateStorage");
        }
        
        Chef previousChef = usingChef; // Save before clearing
        
        isWashing = false;
        washingProgress = 0;
        usingChef = null; // Unfreeze chef
        
        // Auto-start next wash if there are more dirty plates
        if (!dirtyQueue.isEmpty() && previousChef != null) {
            startWashing(previousChef);
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        if (chef.hasItem()) {
            Item item = chef.getInventory();
            // Accept only single dirty plate (per SPEK: "Piring hanya bisa diambil 1 per 1")
            if (item instanceof Plate && ((Plate) item).isDirty()) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isWashing() { return isWashing; }
    public int getDirtyPlateCount() { return dirtyQueue.size(); }
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        if (!isWashing) return 0;
        return (washingProgress * 100) / washingDuration;
    }
}