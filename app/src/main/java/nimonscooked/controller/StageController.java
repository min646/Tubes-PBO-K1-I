package nimonscooked.controller;

import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.*;
import nimonscooked.model.item.Item;
import nimonscooked.view.StageView;

/**
 * Stage Controller - manages interactions during active gameplay
 * Handles chef actions: move, interact, pickup/drop, dash, switch
 * Includes workarounds for Chef API gaps (no pickUp/putDown/setDirection/canMove)
 */
public class StageController {
    private Stage stage;
    private StageView stageView;
    private Chef activeChef;
    private Direction lastFacingDirection = Direction.DOWN;
    private long lastDashTime = 0;
    private static final long DASH_COOLDOWN = 500; // ms
    
    public StageController(Stage stage, StageView stageView) {
        this.stage = stage;
        this.stageView = stageView;
        this.activeChef = stage.getActiveChef();
    }
    
    /**
     * Handle chef movement in a direction
     */
    public void handleMove(Direction direction) {
        try {
            // Store the direction for future actions even if move fails
            lastFacingDirection = direction;
            
            // Attempt movement on the stage - Chef.move requires Direction and Map
            activeChef.move(direction, stage.getMap());
            
        } catch (InvalidMoveException e) {
            // Movement blocked - just update facing direction
            lastFacingDirection = direction;
        }
    }
    
    /**
     * Handle picking up or dropping items
     * Workaround for missing Chef.pickUp() and Chef.putDown() methods
     */
    public void handlePickupDrop() {
        Position chefPos = activeChef.getPosition();
        Map map = stage.getMap();
        Tile currentTile = map.getTile(chefPos);
        
        if (currentTile == null) {
            return;
        }
        
        if (activeChef.getInventory() == null) {
            // Try to pick up item from current tile
            if (currentTile.hasItem()) {
                try {
                    // WORKAROUND: Use removeItem then setInventory for pickup
                    Item item = currentTile.removeItem();
                    activeChef.setInventory(item);
                    
                    // Update action state
                    activeChef.setCurrentAction(ChefAction.INTERACTING);
                    
                } catch (Exception e) {
                    System.err.println("Error picking up item: " + e.getMessage());
                }
            }
        } else {
            // Try to put down item on current tile
            try {
                // WORKAROUND: Drop current inventory to tile
                Item item = activeChef.getInventory();
                if (item != null) {
                    currentTile.placeItem(item);
                    activeChef.setInventory(null);
                    
                    // Update action state
                    activeChef.setCurrentAction(ChefAction.INTERACTING);
                }
            } catch (Exception e) {
                System.err.println("Error dropping item: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handle interaction with current tile station
     */
    public void handleInteract() {
        try {
            Position chefPos = activeChef.getPosition();
            Map map = stage.getMap();
            Tile currentTile = map.getTile(chefPos);
            
            if (currentTile == null) {
                return;
            }
            
            // Update action state - station interaction is handled by Stage update cycle
            activeChef.setCurrentAction(ChefAction.INTERACTING);
            
        } catch (Exception e) {
            System.err.println("Error interacting: " + e.getMessage());
        }
    }
    
    /**
     * Handle dashing - move 2 tiles in direction with cooldown
     */
    public void handleDash(Direction direction) {
        long currentTime = System.currentTimeMillis();
        
        // Check dash cooldown
        if (currentTime - lastDashTime < DASH_COOLDOWN) {
            return;
        }
        
        try {
            Map map = stage.getMap();
            // Dash is essentially moving twice in same direction
            activeChef.move(direction, map);
            
            try {
                activeChef.move(direction, map);
            } catch (InvalidMoveException e) {
                // One move is enough
            }
            
            // Mark dash action
            activeChef.setCurrentAction(ChefAction.MOVING);
            lastDashTime = currentTime;
            
        } catch (InvalidMoveException e) {
            // Dash blocked - that's ok
        }
    }
    
    /**
     * Handle switching to other chef
     */
    public void handleSwitchChef() {
        try {
            stage.switchChef();
            activeChef = stage.getActiveChef();
        } catch (Exception e) {
            System.err.println("Error switching chef: " + e.getMessage());
        }
    }
    
    /**
     * Update view to reflect current game state
     */
    public void updateView() {
        if (stageView != null) {
            stageView.render();
        }
    }
    
    // Getters
    public Stage getStage() { return stage; }
    public StageView getStageView() { return stageView; }
    public Chef getActiveChef() { return activeChef; }
    public Direction getLastFacingDirection() { return lastFacingDirection; }
}
