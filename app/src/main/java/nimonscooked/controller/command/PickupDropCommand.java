package nimonscooked.controller.command;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.Tile;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

/**
 * Command for picking up or dropping items
 */
public class PickupDropCommand implements Command {
    private Chef chef;
    private Stage stage;
    
    public PickupDropCommand(Chef chef, Stage stage) {
        this.chef = chef;
        this.stage = stage;
    }
    
    @Override
    public void execute() {
        Position frontPos = chef.getPosition()
            .getAdjacentPosition(chef.getDirection());
        
        Tile targetTile = stage.getMap().getTile(frontPos);
        
        if (targetTile == null) {
            return;
        }
        
        try {
            // Try to pick up item from floor
            if (targetTile.hasItem() && (!chef.hasItem() || canAutoPlate(targetTile.getItem()) || canSwap(targetTile.getItem()))) {
                Item floorItem = targetTile.getItem();
                Item swappedItem = chef.pickUp(floorItem);
                
                if (swappedItem != null) {
                    // Swap occurred - place old item on floor
                    targetTile.removeItem();
                    targetTile.placeItem(swappedItem);
                    stage.notifyObservers("ITEM_SWAPPED");
                } else {
                    // Normal pickup or merge
                    targetTile.removeItem();
                    stage.notifyObservers("ITEM_PICKED_UP");
                }
            }
            // Try to drop item to floor
            else if (chef.hasItem() && !targetTile.hasItem()) {
                if (targetTile.isWalkable()) {
                    chef.putDown(targetTile);
                    stage.notifyObservers("ITEM_DROPPED");
                }
            } else if (chef.hasItem() && targetTile.hasItem()) {
                // Better error message when tile is occupied
                System.out.println("Cannot place item - floor tile is occupied");
            }
        } catch (IllegalStateException e) {
            // Handle floor placement errors gracefully
            System.out.println("Floor interaction failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Pickup/Drop failed: " + e.getMessage());
        }
    }
    
    private boolean canAutoPlate(Item floorItem) {
        // Allow pick-up attempt even when holding something if
        // it can merge with the held item (plate or utensil).
        if (floorItem == null || !chef.hasItem()) return false;

        Item held = chef.getInventory();

        // Case 1: Holding a clean, empty plate and floor item is platable
        if (held instanceof Plate) {
            Plate plate = (Plate) held;
            if (!plate.canPlate()) return false;

            if (floorItem instanceof Ingredient) {
                Ingredient ing = (Ingredient) floorItem;
                // Only allow if ingredient is not RAW
                return ing.canBePlacedOnPlate();
            }
            if (floorItem instanceof Dish) {
                Dish dish = (Dish) floorItem;
                // Only allow complete (cooked) dish to be plated
                return dish.isComplete();
            }
            return false;
        }

        // Note: Generic utensil (pot/pan) merging removed for this game

        // Otherwise, do not allow combined pickup
        return false;
    }
    
    private boolean canSwap(Item floorItem) {
        if (floorItem == null || !chef.hasItem()) return false;
        
        Item held = chef.getInventory();
        
        // Allow swapping between ingredients
        return (held instanceof Ingredient && floorItem instanceof Ingredient);
    }
}




