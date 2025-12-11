package nimonscooked.model.station;

import nimonscooked.model.item.Plate;
import nimonscooked.model.Position;
import nimonscooked.util.GameConfig;

public class WashingStation extends Station {
    private int washingProgress; // Progress dalam milidetik
    private boolean isWashing;

    public WashingStation(Position pos) {
        super(pos);
        this.stationType = "WASHING_STATION";
        this.washingProgress = 0;
        this.isWashing = false;
    }

    @Override
    public void update(double deltaTime) {
        if (isWashing && heldItem instanceof Plate) {
            Plate plate = (Plate) heldItem;

            // Tambahkan progress jika piring kotor
            if (!plate.isClean()) {
                washingProgress += deltaTime;

                // Jika progress penuh, ubah state piring jadi bersih
                if (washingProgress >= GameConfig.WASHING_DURATION) {
                    plate.clean();
                    washingProgress = 0;
                    isWashing = false;
                    System.out.println("[WASHING] Plate cleaned!");
                }
            }
        }
    }

    @Override
    public void interact(Chef chef) {
        // Jika chef membawa piring kotor dan station kosong, mulai proses washing
        if (chef.hasItem() && heldItem == null) {
            if (chef.getInventory() instanceof Plate plate && !plate.isClean()) {
                placeItem(plate);
                chef.setInventory(null);
                isWashing = true;
                System.out.println("[WASHING] Washing started for plate.");
            }
        }
        // Jika proses selesai, chef bisa mengambil piring
        else if (!isWashing && heldItem != null && chef.getInventory() == null) {
            chef.pickUp(takeItem());
            System.out.println("[WASHING] Plate picked up by chef.");
        }
    }

    @Override
    public boolean canInteract(Chef chef) {
        return true;
    }
}