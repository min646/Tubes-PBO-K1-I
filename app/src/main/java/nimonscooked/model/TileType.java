package nimonscooked.model;

public enum TileType {
    FLOOR(true, "."),
    WALL(false, "X"),
    STATION(false, "S"),
    SPAWN_POINT(true, "V");

    private final boolean isWalkable;
    private final String symbol;

    TileType(boolean isWalkable, String symbol) {
        this.isWalkable = isWalkable;
        this.symbol = symbol;
    }

    public boolean isWalkable() {
        return isWalkable;
    }

    public String getSymbol() {
        return symbol;
    }
}