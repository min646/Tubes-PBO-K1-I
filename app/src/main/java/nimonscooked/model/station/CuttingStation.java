package nimonscooked.model.station;

import nimonscooked.model.item.Preparable;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.KitchenUtensil;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.ChefAction;
import nimonscooked.util.GameConfig;

public class CuttingStation extends Station {
    private int cuttingProgress;    
    private int cuttingDuration;     
    private boolean isCutting;
    private boolean isPaused;        
    private Preparable itemBeingCut;
    private Chef usingChef;          // Chef yang sedang menggunakan station
    
    public CuttingStation(Position pos) {
        super(pos);
        this.stationType = "CUTTING_STATION";
        this.cuttingDuration = GameConfig.CUTTING_DURATION; // 3000ms
        this.cuttingProgress = 0;
        this.isCutting = false;
        this.isPaused = false;
        this.usingChef = null;
    }
    
    @Override
    public void interact(Chef chef) {
        // Case 1: Taruh ingredient untuk dipotong - LANGSUNG START CUTTING
        if (chef.hasItem() && heldItem == null) {
            Item item = chef.getInventory();
            
            if (item instanceof Ingredient) {
                Ingredient ing = (Ingredient) item;
                
                if (ing.canBeChopped() && ing.getState() == IngredientState.RAW) {
                    placeItem(item);
                    chef.setInventory(null);
                    
                    // LANGSUNG START CUTTING
                    startCutting(ing, chef);
                    System.out.println("[CUTTING] Auto-started cutting for " + chef.getId());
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
            chef.setInventory(heldItem);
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
    }
    
    public void updateProgress(double deltaTime) {
        if (!isCutting || isPaused) return; // Jangan lanjutkan jika paused
        
        cuttingProgress += (int) deltaTime;
        
        // Clamp to max
        if (cuttingProgress > cuttingDuration) {
            cuttingProgress = cuttingDuration;
        }
    }
    
    public void completeCutting() {
        if (itemBeingCut != null) {
            itemBeingCut.chop();
            itemBeingCut = null;
        }
        isCutting = false;
        isPaused = false;
        cuttingProgress = 0;
        if (usingChef != null) {
            usingChef.setCurrentAction(ChefAction.IDLE);
        }
        usingChef = null;
        System.out.println("[CUTTING] Cutting complete, chef can move now");
    }

    // Pause cutting (chef wants to move). Progress bar stays, progress frozen.
    public void pauseCutting(Chef chef) {
        if (isCutting && usingChef == chef && !isPaused) {
            isPaused = true;
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null; // release lock
            System.out.println("[CUTTING] Cutting paused at " + cuttingProgress + "ms");
        }
    }

    // Resume previously paused cutting when chef interacts again
    public void resumeCutting(Chef chef) {
        if (isCutting && isPaused && usingChef == null) {
            usingChef = chef;
            isPaused = false;
            chef.setCurrentAction(ChefAction.CUTTING);
            System.out.println("[CUTTING] Cutting resumed at " + cuttingProgress + "ms");
        }
    }
    
    private void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        
        // ========== Per SPEK - Assembly (Plating) Action - 3 KONDISI ==========
        
        // KONDISI 1: "Piring bersih di tangan dan ingredient berada di [A], [C], atau [I] 
        // tanpa kitchen utensils, plating dilakukan dan diletakkan di [A], [C], atau [I]"
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            Plate plate = (Plate) chefItem;
            Ingredient ing = (Ingredient) stationItem;
            
            if (plate.canPlate()) {
                Dish dish = new Dish();
                dish.addComponent(ing);
                plate.placeDish(dish);
                
                // HASIL: Piring+dish DILETAKKAN DI STATION (chef tidak memegang lagi)
                heldItem = plate; // Place plate with dish at station
                chef.setInventory(null);
                System.out.println("[CUTTING] Plated at station (Kondisi 1)");
                return;
            }
        }
        
        // KONDISI 2: "Piring bersih di tangan + ingredient berada di kitchen utensils,
        // plating dilakukan dan diletakkan di inventori chef"
        if (chefItem instanceof Plate && stationItem instanceof KitchenUtensil) {
            Plate plate = (Plate) chefItem;
            KitchenUtensil utensil = (KitchenUtensil) stationItem;
            
            if (plate.canPlate() && !utensil.isEmpty()) {
                Dish dish = new Dish();
                for (Preparable p : utensil.getContents()) {
                    dish.addComponent(p);
                }
                plate.placeDish(dish);
                utensil.clearContents();
                
                // HASIL: Piring+dish TETAP DI INVENTORY CHEF (chef still holds plate)
                System.out.println("[CUTTING] Plated in chef inventory (Kondisi 2)");
                return;
            }
        }
        
        // KONDISI 3: "Kitchen utensils berisi ingredient di tangan + piring bersih di station,
        // ingredients pindah ke piring, utensils kosong tetap di inventory"
        if (chefItem instanceof KitchenUtensil && stationItem instanceof Plate) {
            KitchenUtensil utensil = (KitchenUtensil) chefItem;
            Plate plate = (Plate) stationItem;
            
            if (plate.canPlate() && !utensil.isEmpty()) {
                Dish dish = new Dish();
                for (Preparable p : utensil.getContents()) {
                    dish.addComponent(p);
                }
                plate.placeDish(dish);
                utensil.clearContents();
                
                // HASIL: Plate+dish TETAP DI STATION, utensil kosong di chef inventory
                System.out.println("[CUTTING] Transferred to plate at station (Kondisi 3)");
                return;
            }
        }
        
        
        if (chefItem instanceof Plate && stationItem instanceof Dish) {
            Plate plate = (Plate) chefItem;
            Dish dish = (Dish) stationItem;
            
            if (plate.canPlate() && dish.isComplete()) {
                plate.placeDish(dish);
                heldItem = null;
                System.out.println("[CUTTING] Complete dish plated");
                return;
            }
        }
        
        // Ingredient + Dish = Add to dish
        if (chefItem instanceof Ingredient && stationItem instanceof Dish) {
            Ingredient ing = (Ingredient) chefItem;
            Dish dish = (Dish) stationItem;
            if (dish.addComponent(ing)) {
                chef.setInventory(null);
            }
            return;
        }
        
        if (stationItem instanceof Ingredient && chefItem instanceof Dish) {
            Ingredient ing = (Ingredient) stationItem;
            Dish dish = (Dish) chefItem;
            if (dish.addComponent(ing)) {
                heldItem = null;
            }
            return;
        }
        
        // Ingredient + Ingredient = Create new Dish
        if (chefItem instanceof Ingredient && stationItem instanceof Ingredient) {
            Ingredient ing1 = (Ingredient) chefItem;
            Ingredient ing2 = (Ingredient) stationItem;
            
            
            if (ing1.getState() == IngredientState.RAW && ing2.getState() == IngredientState.RAW) {
                System.out.println("[ASSEMBLY] Cannot combine RAW + RAW ingredients");
                return;
            }
            
            // Prevent combining ingredients with different states
            if (ing1.getState() != ing2.getState()) {
                System.out.println("[ASSEMBLY] Cannot combine ingredients with different states: " + 
                    ing1.getState() + " + " + ing2.getState());
                return;
            }
            
            Dish dish = new Dish();
            dish.addComponent(ing2); 
            dish.addComponent(ing1);
            
            heldItem = dish;
            chef.setInventory(null);
            return;
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true; 
    }
    
    public boolean isCutting() { return isCutting; }
    
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        if (!isCutting) return 0;
        return (cuttingProgress * 100) / cuttingDuration;
    }

    public boolean isPaused() { return isPaused; }
}