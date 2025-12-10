package nimonscooked.model;

public enum ChefAction {
    IDLE,           // Chef sedang tidak melakukan apa-apa
    MOVING,         // Chef sedang bergerak
    CUTTING,        // Chef sedang memotong (busy state)
    WASHING,        // Chef sedang mencuci piring (busy state)
    INTERACTING     // Chef sedang berinteraksi dengan station
}
