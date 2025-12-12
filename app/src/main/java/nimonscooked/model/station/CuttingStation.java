package nimonscooked.model.station;

import javafx.application.Platform;
import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
import nimonscooked.model.Position;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.item.Preparable;
import nimonscooked.util.GameConfig;
import nimonscooked.view.AudioManager;

// Stasiun potong untuk memproses bahan makanan dari RAW menjadi CHOPPED
public class CuttingStation extends Station {
    // Device yang digunakan
    private boolean isCutting;
    private boolean isPaused;
    private boolean isGamePaused;
    private Preparable itemBeingCut;
    // Status cutting saat ini
    private Chef usingChef;
    private Thread cuttingThread;
    private int cuttingProgress;

    public CuttingStation(Position pos) {
        super(pos);
        this.stationType = "CUTTING_STATION";
        this.isCutting = false;
        this.isPaused = false;
        this.isGamePaused = false;
        this.itemBeingCut = null;
        this.usingChef = null;
        this.cuttingThread = null;
    }

    @Override
    public void interact(Chef chef) {
        // Jika chef punya item dan station punya item, tukar
        if (chef.hasItem() && heldItem != null && !isCutting) {
            swapItems(chef);
            return;
        }

        // Chef meletakkan bahan untuk dipotong
        if (chef.hasItem() && heldItem == null) {
            if (tryStartCutting(chef)) {
                return;
            }
            // Atau hanya letakkan item (untuk assembly kemudian)
            if (canPlaceItem(chef.getInventory())) {
                placeItem(chef.getInventory());
                chef.setInventory(null);
                return;
            }
        }

        // Chef melanjutkan potong yang tertunda
        if (isCutting && isPaused && usingChef == null) {
            resumeCutting(chef);
            return;
        }

        // Chef mengambil bahan yang sudah potong
        if (heldItem != null && !isCutting && !chef.hasItem()) {
            chef.pickUp(heldItem);
            heldItem = null;
            return;
        }

        // Assembly: gabung bahan dengan piring
        if (chef.hasItem() && heldItem != null && !isCutting) {
            handleAssembly(chef);
        }
    }

    // Tukar item antara chef dan station
    private void swapItems(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;
        chef.setInventory(stationItem);
        heldItem = chefItem;
    }

    // Coba mulai potong jika bahan valid
    private boolean tryStartCutting(Chef chef) {
        Item item = chef.getInventory();

        if (item instanceof Ingredient) {
            Ingredient ing = (Ingredient) item;
            if (ing.canBeChopped() && ing.getState() == IngredientState.RAW) {
                placeItem(item);
                chef.setInventory(null);
                startCutting(ing, chef);
                return true;
            }
        }
        return false;
    }

    // Cek apakah item bisa diletakkan di station
    private boolean canPlaceItem(Item item) {
        return item instanceof Ingredient || item instanceof Dish || item instanceof Plate;
    }
    
    // Mulai proses potong dalam thread terpisah
    public void startCutting(Preparable ingredient, Chef chef) {
        this.itemBeingCut = ingredient;
        this.isCutting = true;
        this.isPaused = false;
        this.cuttingProgress = 0;
        this.usingChef = chef;
        chef.setCurrentAction(ChefAction.CUTTING);

        AudioManager.getInstance().playSFX("cutting-sound.wav");

        // Jalankan dalam thread agar tidak memblokir game loop
        cuttingThread = new Thread(this::runCuttingProcess);
        cuttingThread.setName("CuttingThread");
        cuttingThread.start();
    }

    // Loop proses potong: tunggu hingga selesai atau di-interrupt
    private void runCuttingProcess() {
        try {
            long totalDuration = GameConfig.CUTTING_DURATION;
            long tickInterval = 100;
            int totalTicks = (int) (totalDuration / tickInterval);

            for (int tick = 0; tick <= totalTicks; tick++) {
                if (!isCutting) break;

                // Tunggu jika chef pergi dari station
                while (isPaused && isCutting) {
                    Thread.sleep(50);
                }

                // Tunggu jika game di-pause
                while (isGamePaused && isCutting) {
                    Thread.sleep(50);
                }

                if (!isCutting) break;

                // Hitung progress potong (0-100%)
                cuttingProgress = totalTicks > 0 ? (tick * 100) / totalTicks : 100;

                if (tick < totalTicks) {
                    Thread.sleep(tickInterval);
                }
            }

            // Potong selesai, update UI di main thread
            Platform.runLater(this::completeCutting);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Selesaikan potong dan update state bahan
    public void completeCutting() {
        if (itemBeingCut != null) {
            itemBeingCut.chop();
            itemBeingCut = null;
        }
        isCutting = false;
        isPaused = false;

        if (usingChef != null) {
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null;
        }

        AudioManager.getInstance().playSFX("cutting-sound.wav");
    }

    // Pause potong saat chef pergi dari station
    public void pauseCutting(Chef chef) {
        if (isCutting && usingChef == chef && !isPaused) {
            isPaused = true;
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null;
        }
    }

    // Lanjutkan potong yang tertunda
    public void resumeCutting(Chef chef) {
        if (isCutting && isPaused && usingChef == null) {
            usingChef = chef;
            isPaused = false;
            chef.setCurrentAction(ChefAction.CUTTING);
            AudioManager.getInstance().playSFX("cutting-sound.wav");
        }
    }
    
    // Stop cutting thread saat game exit
    public void stopCutting() {
        isCutting = false;
        if (cuttingThread != null && cuttingThread.isAlive()) {
            cuttingThread.interrupt();
        }
        if (usingChef != null) {
            usingChef.setCurrentAction(ChefAction.IDLE);
            usingChef = null;
        }
    }

    // Gabungkan bahan mentah dengan piring untuk buat hidangan
    public void handleAssembly(Chef chef) {
        Item chefItem = chef.getInventory();
        Item stationItem = heldItem;

        // Chef bawa piring, station punya bahan
        if (chefItem instanceof Plate && stationItem instanceof Ingredient) {
            handleAssemblyWithPlate((Plate) chefItem, (Ingredient) stationItem, chef);
            return;
        }

        // Chef bawa bahan, station punya piring
        if (chefItem instanceof Ingredient && stationItem instanceof Plate) {
            handleAssemblyWithIngredient((Ingredient) chefItem, (Plate) stationItem, chef);
        }
    }

    // Gabung piring (tangan) dengan bahan (station)
    private void handleAssemblyWithPlate(Plate plate, Ingredient ing, Chef chef) {
        if (plate.canPlate()) {
            // Buat hidangan baru
            Dish dish = new Dish();
            dish.addComponent(ing);
            plate.placeDish(dish);
            heldItem = plate;
            chef.setInventory(null);
        } else if (plate.hasDish()) {
            // Tambah ke hidangan yang sudah ada
            Dish dish = plate.getDish();
            if (!dish.isComplete()) {
                dish.addComponent(ing);
                heldItem = null;
            }
        }
    }

    // Gabung bahan (tangan) dengan piring (station)
    private void handleAssemblyWithIngredient(Ingredient ing, Plate plate, Chef chef) {
        if (plate.canPlate()) {
            // Buat hidangan baru
            Dish dish = new Dish();
            dish.addComponent(ing);
            plate.placeDish(dish);
            chef.setInventory(null);
        } else if (plate.hasDish()) {
            // Tambah ke hidangan yang sudah ada
            Dish dish = plate.getDish();
            if (!dish.isComplete()) {
                dish.addComponent(ing);
                chef.setInventory(null);
            }
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        return true;
    }

    public boolean isCutting() {
        return isCutting;
    }

    public Chef getUsingChef() {
        return usingChef;
    }

    public int getProgress() {
        return cuttingProgress;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void setGamePaused(boolean paused) {
        this.isGamePaused = paused;
    }

    public boolean isGamePaused() {
        return isGamePaused;
    }
}