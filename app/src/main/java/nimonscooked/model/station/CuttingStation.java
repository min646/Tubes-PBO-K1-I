package nimonscooked.model.station;

import javafx.application.Platform;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
import nimonscooked.model.Position;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.view.AudioManager;

public class CuttingStation extends Station {
    private boolean isCutting;
    private boolean isPaused;
    private boolean isGamePaused;
    private Preparable itemBeingCut;
    private Chef usingChef;          // Chef yang sedang menggunakan station
    private Thread cuttingThread;    // Thread untuk cutting process
    private int cuttingProgress;     // Progress 0-100
    
    public CuttingStation(Position pos) {
        super(pos);
        this.stationType = "CUTTING_STATION";
        this.isCutting = false;
        this.isPaused = false;
        this.isGamePaused = false;
        this.itemBeingCut = null;
        this.usingChef = null;
        this.cuttingThread = null;
    }
    
    @Override
    public void interact(Chef chef) {
        if (chef.hasItem() && heldItem != null) {
            Item chefItem = chef.getInventory();
            Item stationItem = heldItem;
            
            if (!isCutting) {
                chef.setInventory(stationItem);
                heldItem = chefItem;
                System.out.println("[CUTTING] Swap: Chef gave " + chefItem.getName() + 
                    ", took " + stationItem.getName());
                return;
            }
        }
        
        // Cutting
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            if (item instanceof Ingredient) {
                Ingredient ing = (Ingredient) item;
                
                if (ing.canBeChopped() && ing.getState() == IngredientState.RAW) {
                    placeItem(item);
                    chef.setInventory(null);
                    
                    // LANGSUNG START CUTTING
                    startCutting(ing, chef);
                    System.out.println("[CUTTING] Cutting for " + chef.getId());
                    return;
                }
            }
            
            // Allow placing any item (for assembly)
            if (item instanceof Ingredient || item instanceof Dish || item instanceof Plate) {
                placeItem(item);
                chef.setInventory(null);
                return;
            }
        }
        
        // Resume paused cutting if chef interacts again & station still cutting
        if (isCutting && isPaused) {
            resumeCutting(chef);
            return;
        }
        
        // Case 2: Ambil ingredient/dish/plate yang sudah selesai
        if (heldItem != null && !isCutting && chef.getInventory() == null) {
            chef.pickUp(heldItem);
            heldItem = null;
            usingChef = null;
            return;
        }
        
        // Case 3: Assembly function (Cutting Station juga bisa assembly)
        if (chef.hasItem() && heldItem != null && !isCutting) {
            handleAssembly(chef);
        }
    }
    
    public void startCutting(Preparable ingredient, Chef chef) {
        this.itemBeingCut = ingredient;
        this.isCutting = true;
        this.isPaused = false;
        this.cuttingProgress = 0;
        this.usingChef = chef;
        chef.setCurrentAction(ChefAction.CUTTING);
        
        AudioManager.getInstance().playSFX("cutting-sound.wav");
        
        // Jalankan cutting di thread terpisah
        cuttingThread = new Thread(() -> {
            try {
                long totalDuration = GameConfig.CUTTING_DURATION;
                long tickInterval = 100;  // Update setiap 100ms
                int totalTicks = (int) (totalDuration / tickInterval);
                
                for (int tick = 0; tick <= totalTicks; tick++) {
                    if (!isCutting) break;
                    
                    while (isPaused) {
                        Thread.sleep(50);
                        if (!isCutting) break;
                    }

                    while (isGamePaused) {
                        Thread.sleep(50);
                        if (!isCutting) break;
                    }
                    
                    if (!isCutting) break;
                    
                    // Hitung progress
                    int progress = (totalTicks > 0) ? (int) ((tick * 100) / totalTicks) : 100;
                    cuttingProgress = progress;
                    
                    // Update UI
                    Platform.runLater(() -> {});
                    
                    if (tick < totalTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                Platform.runLater(() -> {
                    completeCutting();
                });
            } catch (InterruptedException e) {
                System.out.println("[CUTTING] Cutting thread interrupted");
                Thread.currentThread().interrupt();
            }
        });
        
        cuttingThread.setName("CuttingThread");
        cuttingThread.start();
    }
    
    public void completeCutting() {
        if (itemBeingCut != null) {
            itemBeingCut.chop();
            itemBeingCut = null;
        }
        isCutting = false;
        isPaused = false;
        if (usingChef != null) {
            usingChef.setCurrentAction(ChefAction.IDLE);
        }
        usingChef = null;
        
        // Play cutting complete sound
        AudioManager.getInstance().playSFX("cutting-sound.wav");
        System.out.println("[CUTTING] Cutting complete, chef can move now");
    }

    // Pause cutting (chef wants to move). Thread tetap berjalan.
    public void pauseCutting(Chef chef) {
        if (isCutting && usingChef == chef && !isPaused) {
            isPaused = true;
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null; // release lock
            System.out.println("[CUTTING] Cutting paused");
        }
    }

    // Resume previously paused cutting when chef interacts again
    public void resumeCutting(Chef chef) {
        if (isCutting && isPaused && usingChef == null) {
            usingChef = chef;
            isPaused = false;
            chef.setCurrentAction(ChefAction.CUTTING);
            AudioManager.getInstance().playSFX("cutting-sounds.wav");
            System.out.println("[CUTTING] Cutting resumed (thread still running)");
        }
    }
    
    public void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                heldItem = plate;
                chef.setInventory(null);
                System.out.println("[CUTTING] Plated at station (new dish)");
                return;
            } else if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    heldItem = null;
                    System.out.println("[CUTTING] Added ingredient to dish on plate");
                    return;
                }
            }
        }
        
        // Ingredient dibawa dan piring di station
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            Ingredient ing = (Ingredient) chefItem;
            Plate plate = (Plate) stationItem;
            
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                chef.setInventory(null);
                System.out.println("[CUTTING] Created dish on plate at station with ingredient from hand");
                return;
            }
            
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    chef.setInventory(null);
                    System.out.println("[CUTTING] Added ingredient to dish on plate at station");
                    return;
                }
            }
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true; 
    }
    
    public boolean isCutting() { return isCutting; }
    
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        return cuttingProgress;
    }

    public boolean isPaused() { return isPaused; }
    
    public void setGamePaused(boolean paused) {
        this.isGamePaused = paused;
    }
    
    public boolean isGamePaused() {
        return isGamePaused;
    }
}