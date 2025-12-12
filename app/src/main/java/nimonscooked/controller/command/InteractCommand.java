package nimonscooked.controller.command;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.Tile;
import nimonscooked.model.item.Item;
import nimonscooked.model.station.Station;

// command untuk chef interaksi dengan station
public class InteractCommand implements Command {
    private Chef chef;
    private Stage stage;
    
    public InteractCommand(Chef chef, Stage stage) {
        this.chef = chef;
        this.stage = stage;
    }
    
    @Override
    public void execute() {
        // Get position in front of chef
        Position frontPos = chef.getPosition()
            .getAdjacentPosition(chef.getDirection());
        
        // cek station di posisi itu
        Station station = stage.getMap().getStationAt(frontPos);
        
        if (station != null && station.canInteract(chef)) {
            // Station exists: delegate to station interaction logic
            station.interact(chef);
            stage.notifyObservers("INTERACTION");
        } else {
            // No station: handle tile-based interaction (floor drop/pickup with swap support)
            handleTileInteraction(frontPos);
        }
    }
    
    // Handle interaction with floor tiles (when no station is present)
// Logic:
// - Chef holds item + Tile empty -> Drop item to tile
// - Chef empty + Tile has item -> Pick up item from tile
// - Chef holds item + Tile has item -> Swap items
    private void handleTileInteraction(Position pos) {
        Tile targetTile = stage.getMap().getTile(pos);
        
        if (targetTile == null || !targetTile.isWalkable()) {
            return;  // Invalid tile
        }
        
        boolean chefHasItem = chef.hasItem();
        boolean tileHasItem = targetTile.hasItem();
        
        // kasus 1: SWAP - chef pegang item DAN tile punya item -> tukar
        if (chefHasItem && tileHasItem) {
            Item chefItem = chef.getInventory();
            Item tileItem = targetTile.getItem();
            
            chef.setInventory(tileItem);
            targetTile.removeItem();
            targetTile.placeItem(chefItem);
            
            stage.notifyObservers("ITEM_SWAPPED");
        }
        // kasus 2: DROP - chef pegang item DAN tile kosong -> letakkan item
        else if (chefHasItem && !tileHasItem) {
            Item chefItem = chef.getInventory();
            targetTile.placeItem(chefItem);
            chef.setInventory(null);
            
            System.out.println("[INTERACT] Dropped " + chefItem.getName() + " to floor");
            stage.notifyObservers("ITEM_DROPPED");
        }
        // kasus 3: PICKUP - chef kosong DAN tile punya item -> ambil item
        else if (!chefHasItem && tileHasItem) {
            Item tileItem = targetTile.getItem();
            chef.setInventory(tileItem);
            targetTile.removeItem();
            
            System.out.println("[INTERACT] Picked up " + tileItem.getName() + " from floor");
            stage.notifyObservers("ITEM_PICKED_UP");
        }
    }
    
}




