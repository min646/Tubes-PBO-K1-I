package nimonscooked.model;

import nimonscooked.model.station.Station;
import nimonscooked.util.GameConfig;
import java.util.ArrayList;
import java.util.List;


public class Map {
    private final int width;
    private final int height;
    private final String mapType;

    // Ubin Fisik (Lantai/Tembok)
    private final Tile[][] tiles;

    // Stationgrid buat memetakan (x,y) langsung ke station (ngaruh ke getstationat biar lebih cpt)
    private final Station[][] stationGrid;
    private final List<Station> stations;

    private List<Position> spawnPoints;
 
    public Map(String mapType) {
        this.width = GameConfig.GRID_WIDTH;
        this.height = GameConfig.GRID_HEIGHT;
        this.mapType = mapType;
        this.tiles = new Tile[width][height];
        this.stationGrid = new Station[width][height];
        this.stations = new ArrayList<>();
        this.spawnPoints = new ArrayList<>();
        initializeGrid();
    }

    private void initializeGrid() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Default semua lantai kosong
                tiles[x][y] = new Tile(new Position(x, y), TileType.FLOOR);
                // Grid station kosong (null) secara default
                stationGrid[x][y] = null;
            }
        }
    }

    public Tile getTile(int x, int y) {
        if (!isValidCoordinate(x, y)) return null;
        return tiles[x][y];
    }

    public Tile getTile(Position pos) {
        return getTile(pos.getX(), pos.getY());
    }

    public boolean isWalkable(Position pos) {
        Tile tile = getTile(pos);
        // Cek tile ada dan tipe-nya walkable
        return tile != null && tile.isWalkable();
    }

    // Menambahkan station ke dalam Map.
    public void addStation(Station station) {
        stations.add(station);

        Position pos = station.getPosition();
        if (isValidCoordinate(pos.getX(), pos.getY())) {
            int x = pos.getX();
            int y = pos.getY();

            stationGrid[x][y] = station;
            tiles[x][y] = new Tile(pos, TileType.STATION);
        }
    }

    // Mengambil station di posisi tertentu
    public Station getStationAt(Position pos) {
        int x = pos.getX();
        int y = pos.getY();

        if (!isValidCoordinate(x, y)) {
            return null;
        }
        return stationGrid[x][y];
    }

    // Utilities

    public boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public List<Station> getAllStations() {
        return new ArrayList<>(stations); // Return copy biar aman
    }

    public void setSpawnPoints(List<Position> spawnPoints) {
        this.spawnPoints = new ArrayList<>(spawnPoints);
    }

    public List<Position> getSpawnPoints() {
        return new ArrayList<>(spawnPoints);
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getMapType() { return mapType; }
}