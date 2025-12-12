package nimonscooked.model;

/**
 * Enum representing the status of a stage
 */
public enum StageStatus {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    SUCCESS("Success"),
    FAIL("Failed");
    
    private final String displayName;
    
    StageStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
