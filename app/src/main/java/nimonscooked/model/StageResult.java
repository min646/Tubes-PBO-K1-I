package nimonscooked.model;

/**
 * Represents the result of a completed stage.
 */
public class StageResult {
    private String mapType;
    private int score;
    private StageStatus status;
    
    public StageResult(String mapType, int score, StageStatus status) {
        this.mapType = mapType;
        this.score = score;
        this.status = status;
    }
    
    public String getMapType() {
        return mapType;
    }
    
    public int getScore() {
        return score;
    }
    
    public StageStatus getStatus() {
        return status;
    }
    
    @Override
    public String toString() {
        return String.format("Stage %s: %s (Score: %d)", 
            mapType, status, score);
    }
}