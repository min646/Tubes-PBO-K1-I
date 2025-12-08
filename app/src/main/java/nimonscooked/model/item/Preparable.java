package nimonscooked.model.item;

/**
Interface untuk bahan yang bisa diproses
*/

public interface Preparable {
    // cek apakah bisa dipotong
    boolean canBeChopped();
    
    // cek apakah bisa dimasak
    boolean canBeCooked();
    
    // cek apakah bisa diletakkan di piring
    boolean canBePlacedOnPlate();
    
    // proses memotong
    void chop();
    
    // proses memasak
    void cook();
}
