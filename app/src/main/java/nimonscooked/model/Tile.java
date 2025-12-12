package nimonscooked.model;

import nimonscooked.model.item.Item;
/**
 * Represents a single cell in the map grid.
 */
public class Tile {
    private Position position;
    private TileType type;
    private Item itemOnTile;
    
    public Tile(Position position, TileType type) {
        this.position = position;
        this.type = type;
        this.itemOnTile = null;
    }
    
    /**
     * Check if this tile can be walked on
     * Ref Spek: "Chef tidak dapat bergerak ke petak berisi dinding atau station"
     */
    public boolean isWalkable() {
        switch (type) {
            case FLOOR:
            case SPAWN_POINT:
                return true;
            case WALL:
            case STATION:
                return false;
            default:
                return false;
        }
    }
    
    /**
     * Place item on this tile
     */
    public void placeItem(Item item) {
        if (!isWalkable()) {
            throw new IllegalStateException("Cannot place item on non-walkable tile");
        }
        if (itemOnTile != null) {
            throw new IllegalStateException("Tile already has an item");
        }
        
        this.itemOnTile = item;
    }
    
    /**
     * Remove item from this tile
     */
    public Item removeItem() {
        Item item = this.itemOnTile;
        this.itemOnTile = null;
        return item;
    }
    
    // Getters
    public Item getItem() {
        return itemOnTile;
    }
    
    public boolean hasItem() {
        return itemOnTile != null;
    }
    
    public Position getPosition() {
        return position;
    }
    
    public TileType getType() {
        return type;
    }
    
    public void setType(TileType type) {
        this.type = type;
    }
    
    @Override
    public String toString() {
        return type.toString() + " at " + position;
    }
}