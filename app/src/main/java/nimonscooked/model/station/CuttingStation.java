package nimonscooked.model.station;

import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.Position;
import nimonscooked.util.GameConfig;

public class CuttingStation extends Station {
    private int cuttingProgress; // Progress dalam milidetik
    private boolean isCutting;

    public CuttingStation(Position pos) {
        super(pos);
        this.stationType = "CUTTING_STATION";
        this.cuttingProgress = 0;
        this.isCutting = false;
    }

    @Override
    public void update(double deltaTime) {
        if (isCutting && heldItem instanceof Ingredient) {
            Ingredient ingredient = (Ingredient) heldItem;

            // Tambahkan progress jika bahan masih RAW
            if (ingredient.getState() == IngredientState.RAW) {
                cuttingProgress += deltaTime;

                // Jika progress penuh, ubah state bahan jadi CHOPPED
                if (cuttingProgress >= GameConfig.CUTTING_DURATION) {
                    ingredient.setState(IngredientState.CHOPPED);
                    cuttingProgress = 0;
                    isCutting = false;
                    System.out.println("[CUTTING] Ingredient chopped!");
                }
            }
        }
    }

    @Override
    public void interact(Chef chef) {
        // Jika chef membawa bahan dan station kosong, mulai proses cutting
        if (chef.hasItem() && heldItem == null) {
            if (chef.getInventory() instanceof Ingredient ingredient && ingredient.getState() == IngredientState.RAW) {
                placeItem(ingredient);
                chef.setInventory(null);
                isCutting = true;
                System.out.println("[CUTTING] Cutting started for ingredient.");
            }
        }
        // Jika proses selesai, chef bisa mengambil bahan
        else if (!isCutting && heldItem != null && chef.getInventory() == null) {
            chef.pickUp(takeItem());
            System.out.println("[CUTTING] Ingredient picked up by chef.");
        }
    }

    @Override
    public boolean canInteract(Chef chef) {
        return true;
    }
}