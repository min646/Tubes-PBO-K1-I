package nimonscooked.model.station;

import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.Position;
import nimonscooked.util.GameConfig;

public class CookingStation extends Station {
    private int cookingProgress; // Progress dalam milidetik
    private boolean isCooking;

    public CookingStation(Position pos) {
        super(pos);
        this.stationType = "COOKING_STATION";
        this.cookingProgress = 0;
        this.isCooking = false;
    }

    @Override
    public void update(double deltaTime) {
        if (isCooking && heldItem instanceof Ingredient) {
            Ingredient ingredient = (Ingredient) heldItem;

            // Tambahkan progress jika bahan masih RAW atau COOKED
            if (ingredient.getState() == IngredientState.RAW || ingredient.getState() == IngredientState.COOKED) {
                cookingProgress += deltaTime;

                // Jika progress mencapai durasi masak, ubah state bahan jadi COOKED
                if (cookingProgress >= GameConfig.COOKING_DURATION && cookingProgress < GameConfig.BURN_DURATION) {
                    ingredient.setState(IngredientState.COOKED);
                    System.out.println("[COOKING] Ingredient cooked!");
                }

                // Jika progress melebihi durasi gosong, ubah state bahan jadi BURNT
                if (cookingProgress >= GameConfig.BURN_DURATION) {
                    ingredient.setState(IngredientState.BURNT);
                    isCooking = false;
                    cookingProgress = 0;
                    System.out.println("[COOKING] Ingredient burnt!");
                }
            }
        }
    }

    @Override
    public void interact(Chef chef) {
        // Jika chef membawa bahan dan station kosong, mulai proses cooking
        if (chef.hasItem() && heldItem == null) {
            if (chef.getInventory() instanceof Ingredient ingredient && ingredient.getState() == IngredientState.RAW) {
                placeItem(ingredient);
                chef.setInventory(null);
                isCooking = true;
                System.out.println("[COOKING] Cooking started for ingredient.");
            }
        }
        // Jika proses selesai, chef bisa mengambil bahan
        else if (!isCooking && heldItem != null && chef.getInventory() == null) {
            chef.pickUp(takeItem());
            System.out.println("[COOKING] Ingredient picked up by chef.");
        }
    }

    @Override
    public boolean canInteract(Chef chef) {
        return true;
    }
}