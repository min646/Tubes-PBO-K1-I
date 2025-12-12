package nimonscooked.model.station;


import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import nimonscooked.exception.GameException;
import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Map;
import nimonscooked.model.Order;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.station.PlateStorage;
import nimonscooked.util.GameConfig;

public class ServingCounter extends Station {
    private Stage stage;
    private static final ScheduledExecutorService scheduler = 
        Executors.newScheduledThreadPool(1);
    
    public ServingCounter(Position pos) {
        super(pos);
        this.stationType = "SERVING_COUNTER";
    }
    
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    
    // ServingCounter.java - UPDATED PER SPEK
    @Override
    public void interact(Chef chef) {
        if (!chef.hasItem()) {
            throw new InvalidInteractionException("Nothing to serve");
        }
        
        Item item = chef.getInventory();
        
        if (!(item instanceof Plate)) {
            throw new InvalidInteractionException("Must serve on a plate");
        }
        
        Plate plate = (Plate) item;
        
        if (!plate.hasDish()) {
            throw new InvalidInteractionException("Plate is empty");
        }
        
        Dish dish = plate.getDish();
        
        if (stage == null) {
            throw new GameException("ServingCounter: stage not set");
        }
        
        serve(dish, stage);
        
        // chef tidak lagi memegang piring
        chef.setInventory(null);
        
        // Per SPEK: "Kembalikan piring ke bagian paling atas dari Plate Storage 
        // dengan kondisi kotor 10 detik setelah dish disajikan"
        scheduleDirtyPlateReturn(plate);
    }
    
    private void scheduleDirtyPlateReturn(Plate plate) {
        // Schedule dirty plate return after 10 seconds
        scheduler.schedule(() -> {
            try {
                plate.makeDirty();
                PlateStorage plateStorage = findPlateStorage(stage.getMap());
                plateStorage.returnDirtyPlate(plate);
            } catch (Exception e) {
                System.err.println("[SERVING] Error returning dirty plate: " + e.getMessage());
            }
        }, GameConfig.DIRTY_PLATE_RETURN_DELAY, TimeUnit.MILLISECONDS);
    }

    private PlateStorage findPlateStorage(Map map) {
        return (PlateStorage) map.getAllStations().stream()
            .filter(s -> s instanceof PlateStorage)
            .findFirst()
            .orElseThrow(() -> new GameException("PlateStorage not found"));
    }
    
    public void serve(Dish dish, Stage stage) {
        boolean matched = validateOrder(dish, stage);
        
        if (matched) {
            // Order completed successfully
            stage.notifyObservers("ORDER_COMPLETED");
        } else {
            // Ref Spek: "Jika tidak ada yang cocok, berikan penalti"
            // Deduct penalty score
            int penalty = 50; // base penalty untuk order salah
            stage.addScore(-penalty);
            stage.handleFailedOrder(null);
            stage.notifyObservers("ORDER_FAILED");
        }
    }
    
    public boolean validateOrder(Dish dish, Stage stage) {
        // Ref Spek: "Jika ada dua order yang sama lalu salah satu diselesaikan,
        // selesaikan yang paling awal masuk"
        
        List<Order> orders = stage.getActiveOrders();
        
        // gunakan iterator untuk menghapus order dengan aman saat looping
        Iterator<Order> iterator = orders.iterator();
        while (iterator.hasNext()) {
            Order order = iterator.next();
            if (order.matches(dish)) {
                // order berhasil diselesaikan
                order.markCompleted();
                iterator.remove(); // aman dari ConcurrentModificationException
                stage.addScore(order.getReward());
                stage.resetConsecutiveFailures();
                
                // spawn order baru hanya jika belum mencapai max
                if (orders.size() < GameConfig.MAX_ACTIVE_ORDERS) {
                    stage.generateNewOrder();
                }
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        if (!chef.hasItem()) return false;
        
        Item item = chef.getInventory();
        if (!(item instanceof Plate)) return false;
        
        Plate plate = (Plate) item;
        return plate.hasDish();
    }
}




