package nimonscooked.model;

public enum StageStatus {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    SUCCESS("Stage Cleared"),
    FAIL("Stage Failed");

    private final String displayName;

    StageStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}