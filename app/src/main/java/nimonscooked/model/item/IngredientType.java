package nimonscooked.model.item;

/**
Berbagai bahan yang ada di map D 
*/

public enum IngredientType {
    ADONAN("Adonan", true, false),
    TOMAT("Tomat", true, false),
    KEJU("Keju", false, false),
    SOSIS("Sosis", true, true),
    AYAM("Ayam", true, true);

    private final String displayName;
    private final boolean canChop;
    private final boolean canCook;

    IngredientType(String displayName, boolean canChop, boolean canCook) {
        this.displayName = displayName;
        this.canChop = canChop;
        this.canCook = canCook;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canBeChopped() {
        return canChop;
    }

    public boolean canBeCooked() {
        return canCook;
    }
}
