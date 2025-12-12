package nimonscooked.model;

import java.util.ArrayList;
import java.util.List;

import nimonscooked.exception.GameException;
import nimonscooked.model.item.IngredientType;
import nimonscooked.model.station.AssemblyStation;
import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.IngredientStorage;
import nimonscooked.model.station.Oven;
import nimonscooked.model.station.PlateStorage;
import nimonscooked.model.station.ServingCounter;
import nimonscooked.model.station.TrashStation;
import nimonscooked.model.station.WashingStation;
import nimonscooked.model.station.WashingStorage;
import nimonscooked.util.GameConfig;

// Game.java
public class Game {
    private Stage currentStage;
    private List<StageResult> stageHistory;
    
    public Game() {
        this.stageHistory = new ArrayList<>();
    }
    
    public void startStage(String mapType) {
        try {
            Map map = createHardcodedMap();
            
            currentStage = new Stage(map);
            currentStage.initialize();
            
        } catch (Exception e) {
            throw new GameException("Failed to start stage: " + e.getMessage(), e);
        }
    }
    
    private Map createHardcodedMap() {
        Map map = new Map(14, 10, "D");
        
        // Initialize all tiles as FLOOR
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 14; x++) {
                Position pos = new Position(x, y);
                map.setTile(x, y, new Tile(pos, TileType.FLOOR));
            }
        }
        
        // Set walls (X) - based on new layout
        int[][] walls = {
            // Row 1
            {0,0},{12,0},{13,0},
            // Row 2
            {0,1},{12,1},{13,1},
            // Row 3
            {0,2},{13,2},
            // Row 4
            {0,3},{13,3},
            // Row 5
            {0,4},{13,4},
            // Row 6
            {0,5},{13,5},
            // Row 7
            {0,6},{1,6},{2,6},{3,6},{10,6},{11,6},{12,6},{13,6},
            // Row 8
            {0,7},{13,7},
            // Row 9
            {0,8},{1,8},{2,8},{3,8},{10,8},{11,8},{12,8},{13,8},
            // Row 10
            {0,9},{1,9},{2,9},{3,9},{10,9},{11,9},{12,9},{13,9}
        };
        for (int[] wall : walls) {
            map.setTile(wall[0], wall[1], new Tile(new Position(wall[0], wall[1]), TileType.WALL));
        }
        
        // Add stations
        // Row 1: A(1), T(2), A(3), C(4), A(5,6,7), C(8), A(9,10,11)
        map.setTile(1, 0, new Tile(new Position(1, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(1, 0)));
        map.setTile(2, 0, new Tile(new Position(2, 0), TileType.STATION));
        map.addStation(new TrashStation(new Position(2, 0)));
        map.setTile(3, 0, new Tile(new Position(3, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(3, 0)));
        map.setTile(4, 0, new Tile(new Position(4, 0), TileType.STATION));
        map.addStation(new CuttingStation(new Position(4, 0)));
        map.setTile(5, 0, new Tile(new Position(5, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(5, 0)));
        map.setTile(6, 0, new Tile(new Position(6, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(6, 0)));
        map.setTile(7, 0, new Tile(new Position(7, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(7, 0)));
        map.setTile(8, 0, new Tile(new Position(8, 0), TileType.STATION));
        map.addStation(new CuttingStation(new Position(8, 0)));
        map.setTile(9, 0, new Tile(new Position(9, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(9, 0)));
        map.setTile(10, 0, new Tile(new Position(10, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(10, 0)));
        map.setTile(11, 0, new Tile(new Position(11, 0), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(11, 0)));
        
        // Row 3: A(6), S(12)
        map.setTile(6, 2, new Tile(new Position(6, 2), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(6, 2)));
        map.setTile(12, 2, new Tile(new Position(12, 2), TileType.STATION));
        map.addStation(new ServingCounter(new Position(12, 2)));
        
        // Row 4: S(12)
        map.setTile(12, 3, new Tile(new Position(12, 3), TileType.STATION));
        map.addStation(new ServingCounter(new Position(12, 3)));
        
        // Row 5: W(1), U(2), A(3), I(4), A(5), I(6), A(7), I(8), A(9), I(10), A(11), P(12)
        // W = WashingStation di (1,4), U = WashingStorage di (2,4)
        map.setTile(1, 4, new Tile(new Position(1, 4), TileType.STATION));
        WashingStation washStation = new WashingStation(new Position(1, 4));
        map.addStation(washStation);
        
        map.setTile(2, 4, new Tile(new Position(2, 4), TileType.STATION));
        WashingStorage washStorage = new WashingStorage(new Position(2, 4));
        map.addStation(washStorage);
        
        // Link WashingStation ke WashingStorage
        washStation.setTargetStorage(washStorage);
        
        map.setTile(3, 4, new Tile(new Position(3, 4), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(3, 4)));
        map.setTile(4, 4, new Tile(new Position(4, 4), TileType.STATION));
        map.addStation(new IngredientStorage(new Position(4, 4), IngredientType.ADONAN));
        map.setTile(5, 4, new Tile(new Position(5, 4), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(5, 4)));
        map.setTile(6, 4, new Tile(new Position(6, 4), TileType.STATION));
        map.addStation(new IngredientStorage(new Position(6, 4), IngredientType.TOMAT));
        map.setTile(7, 4, new Tile(new Position(7, 4), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(7, 4)));
        map.setTile(8, 4, new Tile(new Position(8, 4), TileType.STATION));
        map.addStation(new IngredientStorage(new Position(8, 4), IngredientType.KEJU));
        map.setTile(9, 4, new Tile(new Position(9, 4), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(9, 4)));
        map.setTile(10, 4, new Tile(new Position(10, 4), TileType.STATION));
        map.addStation(new IngredientStorage(new Position(10, 4), IngredientType.SOSIS));
        map.setTile(11, 4, new Tile(new Position(11, 4), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(11, 4)));
        map.setTile(12, 4, new Tile(new Position(12, 4), TileType.STATION));
        map.addStation(new PlateStorage(new Position(12, 4), 3));
        
        // Row 7: A(6)
        map.setTile(6, 6, new Tile(new Position(6, 6), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(6, 6)));
        
        // Row 8: R(1), R(12)
        map.setTile(1, 7, new Tile(new Position(1, 7), TileType.STATION));
        CookingStation oven1 = new CookingStation(new Position(1, 7));
        oven1.setDevice(new Oven(oven1));
        map.addStation(oven1);
        
        map.setTile(12, 7, new Tile(new Position(12, 7), TileType.STATION));
        CookingStation oven2 = new CookingStation(new Position(12, 7));
        oven2.setDevice(new Oven(oven2));
        map.addStation(oven2);
        
        // Row 10: A(4,5), I(6), A(7,8,9)
        map.setTile(4, 9, new Tile(new Position(4, 9), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(4, 9)));
        map.setTile(5, 9, new Tile(new Position(5, 9), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(5, 9)));
        map.setTile(6, 9, new Tile(new Position(6, 9), TileType.STATION));
        map.addStation(new IngredientStorage(new Position(6, 9), IngredientType.AYAM));
        map.setTile(7, 9, new Tile(new Position(7, 9), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(7, 9)));
        map.setTile(8, 9, new Tile(new Position(8, 9), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(8, 9)));
        map.setTile(9, 9, new Tile(new Position(9, 9), TileType.STATION));
        map.addStation(new AssemblyStation(new Position(9, 9)));
        
        // set spawn point V(8,2) dan V(5,7)
        List<Position> spawnPoints = new ArrayList<>();
        spawnPoints.add(new Position(8, 2));
        spawnPoints.add(new Position(5, 7));
        map.setSpawnPoints(spawnPoints);
        
        return map;
    }
    
    public void pauseStage() {
        if (currentStage != null && currentStage.getStatus() == StageStatus.IN_PROGRESS) {
            currentStage.pause();
        }
    }
    
    public void resumeStage() {
        if (currentStage != null) {
            currentStage.resume();
        }
    }
    
    // Simpan hasil stage ke history (dipanggil saat game over)
    public void saveStageResult() {
        if (currentStage != null) {
            // tentukan final status berdasar score dan stage status
            StageStatus finalStatus = currentStage.getStatus();
            
            // If stage is still IN_PROGRESS or completed, check if score meets target
            if (finalStatus == StageStatus.IN_PROGRESS || finalStatus == StageStatus.SUCCESS) {
                if (currentStage.getScore() >= GameConfig.SCORE_PASS_THRESHOLD) {
                    finalStatus = StageStatus.SUCCESS;
                } else {
                    finalStatus = StageStatus.FAIL;
                }
            }
            
            StageResult result = new StageResult(
                currentStage.getMap().getMapType(),
                currentStage.getScore(),
                finalStatus
            );
            stageHistory.add(result);
        }
    }
    
    // Keluar dari stage (cleanup saja, result sudah di-save saat game over)
    public void exitToMenu() {
        currentStage = null;
    }
    
    // Getters
    public Stage getCurrentStage() { return currentStage; }
    public List<StageResult> getStageHistory() { return stageHistory; }
}