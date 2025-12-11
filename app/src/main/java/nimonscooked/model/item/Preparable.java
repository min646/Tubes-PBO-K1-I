package nimonscooked.model.item;


/**
 * Interface representing items that can be prepared (chopped, cooked, etc.)
 * Ref Spek: "Setiap ingredient harus dapat diproses (dipotong/dimasak)"
 */
public interface Preparable {
    /**
     * Check if this item can be chopped
     */
    boolean canBeChopped();
    
    /**
     * Check if this item can be cooked
     */
    boolean canBeCooked();
    
    /**
     * Check if this item can be placed on a plate
     */
    boolean canBePlacedOnPlate();
    
    /**
     * Chop this item
     */
    void chop();
    
    /**
     * Cook this item
     */
    void cook();
    
    /**
     * Burn this item (per SPEK: > 24 detik)
     */
    void burn();
    
    /**
     * Get current state of this ingredient
     */
    IngredientState getState();
    
    /**
     * Set state of this ingredient
     */
    void setState(IngredientState state);
    
    /**
     * Get ingredient type name
     */
    String getIngredientType();
}





