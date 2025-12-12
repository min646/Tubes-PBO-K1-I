package nimonscooked.controller;

import nimonscooked.controller.command.DashCommand;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.StageStatus;
import nimonscooked.model.Tile;
import nimonscooked.model.item.Item;
import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.ServingCounter;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.WashingStation;
import nimonscooked.view.AudioManager;
import nimonscooked.view.StageView;

public class StageController {
    private Stage stage;
    private StageView stageView;
    
    // Use existing StageView passed from GameView to avoid duplicate instances
    public StageController(Stage stage, StageView stageView) {
        this.stage = stage;
        this.stageView = stageView;
    }
    
    public void handleMove(Direction dir) {
        Chef activeChef = stage.getActiveChef();
        
        // Cek apakah chef lagi pakai cutting station
        pauseIfUsingCuttingStation(activeChef);
        
        // Chef terkunci di washing station
        if (isChefStuckWashing(activeChef)) {
            return;
        }
        
        try {
            activeChef.move(dir, stage.getMap());
            stage.notifyObservers("CHEF_MOVED");
        } catch (InvalidMoveException e) {
            // Ga gerak, tapi bisa ubah arah
            if (activeChef.getDirection() != dir) {
                activeChef.setDirection(dir);
                stage.notifyObservers("CHEF_DIRECTION_CHANGED");
            }
        }
    }
    
    private void pauseIfUsingCuttingStation(Chef chef) {
        Position chefPos = chef.getPosition();
        
        for (Direction dir : Direction.values()) {
            Position adjacentPos = chefPos.getAdjacentPosition(dir);
            Station station = stage.getMap().getStationAt(adjacentPos);
            
            if (station instanceof CuttingStation) {
                CuttingStation cs = (CuttingStation) station;
                if (cs.isCutting() && cs.getUsingChef() == chef) {
                    cs.pauseCutting(chef);
                }
            } else if (station instanceof CookingStation) {
                // gerak
            } else if (station instanceof WashingStation) {
                // gerak
            }
        }
    }

    private boolean isChefStuckWashing(Chef chef) {
        Position chefPos = chef.getPosition();
        
        for (Direction dir : Direction.values()) {
            Position adjacentPos = chefPos.getAdjacentPosition(dir);
            Station station = stage.getMap().getStationAt(adjacentPos);
            
            if (station instanceof WashingStation) {
                WashingStation ws = (WashingStation) station;
                if (ws.isWashing() && ws.getUsingChef() == chef) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public void handleInteract() {
        Chef activeChef = stage.getActiveChef();
        Position chefPos = activeChef.getPosition();
        Direction dir = activeChef.getDirection();
        Position frontPos = chefPos.getAdjacentPosition(dir);
        
        Station station = stage.getMap().getStationAt(frontPos);
        
        if (station != null) {
            try {
                if (station.canInteract(activeChef)) {
                    if (station instanceof ServingCounter) {
                        ((ServingCounter) station).setStage(stage);
                    }
                    
                    station.interact(activeChef);
                    stage.notifyObservers("INTERACTION");
                }
            } catch (InvalidInteractionException e) {
                System.err.println("Interaksi gagal: " + e.getMessage());
            }
        } else {
            handleTileInteraction(frontPos, activeChef);
        }
    }
    
    private void handleTileInteraction(Position pos, Chef chef) {
        Tile targetTile = stage.getMap().getTile(pos);
        
        if (targetTile == null || !targetTile.isWalkable()) {
            return;  // Invalid tile
        }
        
        boolean chefHasItem = chef.hasItem();
        boolean tileHasItem = targetTile.hasItem();
        
        try {
            // Tuker
            if (chefHasItem && tileHasItem) {
                Item chefItem = chef.getInventory();
                Item tileItem = targetTile.getItem();
                
                chef.setInventory(tileItem);
                targetTile.removeItem();
                targetTile.placeItem(chefItem);
                
                System.out.println("[INTERACT] Swap: Chef gave " + chefItem.getName() + 
                    ", took " + tileItem.getName());
                stage.notifyObservers("ITEM_SWAPPED");
            }
            // Taruh
            else if (chefHasItem && !tileHasItem) {
                Item chefItem = chef.getInventory();
                targetTile.placeItem(chefItem);
                chef.setInventory(null);
                
                System.out.println("[INTERACT] Dropped " + chefItem.getName() + " to floor");
                stage.notifyObservers("ITEM_DROPPED");
            }
            // Ambil
            else if (!chefHasItem && tileHasItem) {
                Item tileItem = targetTile.getItem();
                chef.setInventory(tileItem);
                targetTile.removeItem();
                
                System.out.println("[INTERACT] Picked up " + tileItem.getName() + " from floor");
                stage.notifyObservers("ITEM_PICKED_UP");
            }
        } catch (IllegalStateException e) {
            System.err.println("[INTERACT] Error: " + e.getMessage());
        }
    }
    
    public void handlePickupDrop() {
        handleInteract();
    }
    
    public void handleSwitchChef() {
        stage.switchChef();
        stage.notifyObservers("CHEF_SWITCHED");
    }
    
    public void handleDash(Direction dir) {
        Chef activeChef = stage.getActiveChef();
        
        // Chef terkunci di washing station - tidak bisa dash
        if (isChefStuckWashing(activeChef)) {
            return;
        }
        
        DashCommand dashCommand = new DashCommand(stage, activeChef, dir);
        dashCommand.execute();
        
        AudioManager.getInstance().playSFX("dash.wav");
    }
    
    public void updateView() {
        stageView.render();
        stageView.updateOrders(stage.getActiveOrders());
        stageView.updateScore(stage.getScore());
        stageView.updateChefInfo(stage.getActiveChef());
    }
    
    public void showGameOver(StageStatus status) {
        stageView.showGameOver(status);
    }
    
    public StageView getStageView() {
        return stageView;
    }
}
