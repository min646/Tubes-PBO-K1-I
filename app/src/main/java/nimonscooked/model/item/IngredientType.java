package nimonscooked.model.item;


public enum IngredientType {

    ADONAN("Adonan", true, true),
    TOMAT("Tomat", true, true),
    KEJU("Keju", true, true),
    SOSIS("Sosis", true, true),
    AYAM("Ayam", true, true);
    
    private final String displayName;
    private final boolean canBeChopped;
    private final boolean canBeCooked;
    
    IngredientType(String displayName, boolean canChop, boolean canCook) {
        this.displayName = displayName;
        this.canBeChopped = canChop;
        this.canBeCooked = canCook;
    }
    
    public String getDisplayName() { return displayName; }
    public boolean canBeChopped() { return canBeChopped; }
    public boolean canBeCooked() { return canBeCooked; }
    
    public static IngredientType fromString(String name) {
        for (IngredientType type : values()) {
            if (type.displayName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ingredient: " + name);
    }
}




