package nimonscooked.model.item;

/**
State dari ingredient mulai dari kondisi mentah hingga gosong
*/

public enum IngredientState {
    RAW,        // masih mentah
    CHOPPED,    // sudah dipotong
    COOKING,    // sedang proses dimasak
    COOKED,     // sudah selesai dimasak (mateng)
    BURNED      // gosong
}
