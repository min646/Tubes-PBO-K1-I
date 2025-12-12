package nimonscooked.model;

// Enum untuk tipe tile di map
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
    
    // Cek apakah tile type bisa dilalui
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