package nimonscooked.model;

import java.util.ArrayList;
import java.util.List;

import nimonscooked.model.station.Station;

/**
 * Represents the game map (grid 14x10)
 * Ref Spek: "Semua map dirancang dengan dimensi yang sama 14 x 10"
 */
public class Map {
    private int width;
    private int height;
    private Tile[][] tiles;
    private List<Station> stations;
    private String mapType;
    private List<Position> spawnPoints;
    
    public Map(int width, int height, String mapType) {
        this.width = width;
        this.height = height;
        this.mapType = mapType;
        this.tiles = new Tile[width][height];
        this.stations = new ArrayList<>();
        this.spawnPoints = new ArrayList<>();
    }
    
    /**
     * Get tile at position
     */
    public Tile getTile(int x, int y) {
        if (!isValidPosition(x, y)) {
            return null;
        }
        return tiles[x][y];
    }
    
    public Tile getTile(Position pos) {
        return getTile(pos.getX(), pos.getY());
    }
    
    /**
     * Set tile at position
     */
    public void setTile(int x, int y, Tile tile) {
        if (isValidPosition(x, y)) {
            tiles[x][y] = tile;
        }
    }
    
    /**
     * Check if position is walkable
     * Ref Spek: "Chef tidak dapat bergerak ke petak berisi dinding atau station"
     */
    public boolean isWalkable(Position pos) {
        if (!isValidPosition(pos)) {
            return false;
        }
        
        Tile tile = getTile(pos);
        return tile != null && tile.isWalkable();
    }
    
    /**
     * Get station at position
     */
    public Station getStationAt(Position pos) {
        for (Station station : stations) {
            if (station.getPosition().equals(pos)) {
                return station;
            }
        }
        return null;
    }
    
    /**
     * Check if position is valid (within bounds)
     */
    public boolean isValidPosition(Position pos) {
        return isValidPosition(pos.getX(), pos.getY());
    }
    
    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
    
    /**
     * Add station to map
     */
    public void addStation(Station station) {
        stations.add(station);
    }
    
    /**
     * Get all stations
     */
    public List<Station> getAllStations() {
        return new ArrayList<>(stations);
    }
    
    /**
     * Set spawn points for chefs
     */
    public void setSpawnPoints(List<Position> spawnPoints) {
        this.spawnPoints = new ArrayList<>(spawnPoints);
    }
    
    // Getters
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getMapType() { return mapType; }
    public List<Position> getSpawnPoints() { return new ArrayList<>(spawnPoints); }
}