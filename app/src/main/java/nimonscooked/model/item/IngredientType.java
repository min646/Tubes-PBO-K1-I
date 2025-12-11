package nimonscooked.model.item;

/**
Berbagai bahan yang ada di map D 
*/

public enum IngredientType {
<<<<<<< Updated upstream
    ADONAN,
    TOMAT,
    KEJU,
    SOSIS,
    AYAM
=======
    ADONAN("Adonan", true, true),
    TOMAT("Tomat", true, true),
    KEJU("Keju", true, true),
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
>>>>>>> Stashed changes
}
