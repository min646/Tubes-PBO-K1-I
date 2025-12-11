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
    private boolean isPaused;        // cutting paused (progress preserved, no advancement)
    private boolean isGamePaused;    // game paused state
    private Preparable itemBeingCut;
    private Chef usingChef;          // Chef yang sedang menggunakan station
    private Thread cuttingThread;    // Thread untuk cutting process
    private int cuttingProgress;     // Progress 0-100 (diupdate dalam thread loop)
    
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
        // PRIORITY 1: SWAP - Chef holds item AND Station has item -> Swap them
        if (chef.hasItem() && heldItem != null) {
            Item chefItem = chef.getInventory();
            Item stationItem = heldItem;
            
            // Only swap if station is not actively cutting
            if (!isCutting) {
                chef.setInventory(stationItem);
                heldItem = chefItem;
                System.out.println("[CUTTING] Swap: Chef gave " + chefItem.getName() + 
                    ", took " + stationItem.getName());
                return;
            }
        }
        
        // PRIORITY 2: Place item for cutting - Chef holds item AND Station is empty
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            if (item instanceof Ingredient) {
                Ingredient ing = (Ingredient) item;
                
                if (ing.canBeChopped() && ing.getState() == IngredientState.RAW) {
                    placeItem(item);
                    chef.setInventory(null);
                    
                    // LANGSUNG START CUTTING
                    startCutting(ing, chef);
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
        
        // PRIORITY 3: Resume paused cutting if chef interacts again & station still cutting
        if (isCutting && isPaused) {
            resumeCutting(chef);
            return;
        }
        
        // PRIORITY 4: Pick up item - Station has item AND Chef empty AND no active cutting
        if (heldItem != null && !isCutting && chef.getInventory() == null) {
            chef.pickUp(heldItem);
            heldItem = null;
            usingChef = null;
            return;
        }
        
        // PRIORITY 5: Assembly function (plate-only)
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
        
        // Play cutting start sound
        AudioManager.getInstance().playSFX("cutting-sound.wav");
        
        // CONCURRENCY: Jalankan cutting di thread terpisah dengan smooth progress
        cuttingThread = new Thread(() -> {
            try {
                long totalDuration = GameConfig.CUTTING_DURATION;  // 3000ms
                long tickInterval = 100;  // Update setiap 100ms
                int totalTicks = (int) (totalDuration / tickInterval);
                
                // Loop dengan progress incremental
                for (int tick = 0; tick <= totalTicks; tick++) {
                    if (!isCutting) break;  // Stop if interrupted
                    
                    // Wait while game is paused
                    while (isGamePaused) {
                        Thread.sleep(50);  // Check every 50ms
                        if (!isCutting) break;  // Exit if cutting was cancelled during pause
                    }
                    
                    if (!isCutting) break;  // Double check after pause
                    
                    // Hitung progress (0-100)
                    int progress = (totalTicks > 0) ? (int) ((tick * 100) / totalTicks) : 100;
                    cuttingProgress = progress;  // Update field untuk dibaca render loop
                    
                    // Update UI dari thread dengan Platform.runLater
                    Platform.runLater(() -> {
                        // Progress bar akan di-render di StageView memanggil getProgress()
                    });
                    
                    // Tidur 100ms sebelum tick berikutnya
                    if (tick < totalTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah loop selesai, panggil completion logic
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
    
    public void updateProgress(double deltaTime) {
        // Tidak perlu lagi - progress dihandle oleh thread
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
            System.out.println("[CUTTING] Cutting paused (thread continues in background)");
        }
    }

    // Resume previously paused cutting when chef interacts again
    public void resumeCutting(Chef chef) {
        if (isCutting && isPaused && usingChef == null) {
            usingChef = chef;
            isPaused = false;
            chef.setCurrentAction(ChefAction.CUTTING);
            // Play cutting resume sound
            AudioManager.getInstance().playSFX("cutting-sounds.wav");
            System.out.println("[CUTTING] Cutting resumed (thread still running)");
        }
    }
    
    public void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        
        // ========== Assembly via Plate only ==========
        
        // KONDISI 1: Plate in hand + Ingredient at station
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                // Create new dish with first ingredient
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                heldItem = plate; // Place plate with dish at station
                chef.setInventory(null);
                System.out.println("[CUTTING] Plated at station (new dish)");
                return;
            } else if (plate.hasDish()) {
                // Add ingredient to existing dish on plate
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    heldItem = null; // Remove ingredient from station
                    System.out.println("[CUTTING] Added ingredient to dish on plate");
                    return;
                }
            }
        }
        
        // KONDISI 2: Ingredient in hand + Plate at station
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            Ingredient ing = (Ingredient) chefItem;
            Plate plate = (Plate) stationItem;
            
            // Case A: Plate is empty (create new dish)
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                chef.setInventory(null); // Remove ingredient from chef
                System.out.println("[CUTTING] Created dish on plate at station with ingredient from hand");
                return;
            }
            
            // Case B: Plate already has incomplete dish (add to dish)
            if (plate.hasDish()) {
                Dish dish = plate.getDish();
                if (!dish.isComplete()) {
                    dish.addComponent(ing);
                    chef.setInventory(null); // Remove ingredient from chef
                    System.out.println("[CUTTING] Added ingredient to dish on plate at station");
                    return;
                }
            }
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true; // Always can interact with cutting station
    }
    
    public boolean isCutting() { return isCutting; }
    
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        // Return actual progress yang diupdate oleh thread loop (0-100)
        // Ini dipanggil setiap frame oleh render untuk smooth progress bar animation
        return cuttingProgress;
    }

    public boolean isPaused() { return isPaused; }
    
    // Methods untuk game pause/resume
    public void setGamePaused(boolean paused) {
        this.isGamePaused = paused;
    }
    
    public boolean isGamePaused() {
        return isGamePaused;
    }
}




