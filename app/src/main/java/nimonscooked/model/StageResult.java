package nimonscooked.model;

/**
 * Immutable data class untuk menyimpan hasil akhir dari sebuah Stage.
 * Digunakan untuk passing data ke Result Screen.
 */
public class StageResult {
    private final String mapType;
    private final int totalScore;
    private final int ordersServed;
    private final int ordersFailed;
    private final StageStatus status;

    public StageResult(String mapType, int totalScore, int ordersServed, int ordersFailed, StageStatus status) {
        this.mapType = mapType;
        this.totalScore = totalScore;
        this.ordersServed = ordersServed;
        this.ordersFailed = ordersFailed;
        this.status = status;
    }

    public String getMapType() { return mapType; }
    public int getTotalScore() { return totalScore; }
    public int getOrdersServed() { return ordersServed; }
    public int getOrdersFailed() { return ordersFailed; }
    public StageStatus getStatus() { return status; }

    public boolean isWin() {
        return status == StageStatus.SUCCESS;
    }

    @Override
    public String toString() {
        return String.format("Stage %s: %s (Score: %d, Served: %d, Failed: %d)", 
            mapType, status, totalScore, ordersServed, ordersFailed);
    }
}