package nimonscooked.model;

/**
 * Enumeration for different types of tiles in the map.
 */
public enum TileType {
    FLOOR("Floor"),           // Walkable floor (.)
    WALL("Wall"),             // Wall/Obstacle (X)
    STATION("Station"),       // Tile with station (C, R, A, etc)
    SPAWN_POINT("Spawn");     // Chef spawn point (V)
    
    private final String displayName;
    
    TileType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if this tile type is walkable
     */
    public boolean isWalkable() {
        switch (this) {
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
    
    @Override
    public String toString() {
        return displayName;
    }
}