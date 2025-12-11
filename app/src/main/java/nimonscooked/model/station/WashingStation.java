// WashingStation.java
package nimonscooked.model.station;

import javafx.application.Platform;
import java.util.LinkedList;
import java.util.Queue;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;
import nimonscooked.model.station.WashingStorage;
import nimonscooked.util.GameConfig;

/**
 * WashingStation - Tempat mencuci piring kotor
 * Setelah selesai mencuci (3 detik), piring bersih otomatis dikirim ke WashingStorage
 * CONCURRENCY: Washing dijalankan di thread terpisah (bukan game loop)
 */
public class WashingStation extends Station {
    private Queue<Plate> dirtyQueue;
    private boolean isWashing;
    private Chef usingChef; // Chef yang sedang mencuci (frozen)
    private WashingStorage targetStorage; // Target WashingStorage untuk hasil cucian
    private Thread washingThread;   // Thread untuk washing process
    private int washingProgress;    // Progress 0-100 (diupdate dalam thread loop)
    
    public WashingStation(Position pos) {
        super(pos);
        this.stationType = "WASHING_STATION";
        this.dirtyQueue = new LinkedList<>();
        this.isWashing = false;
        this.usingChef = null;
        this.targetStorage = null;
        this.washingThread = null;
    }
    
    /**
     * Link ke WashingStorage untuk mengirim hasil cucian
     */
    public void setTargetStorage(WashingStorage storage) {
        this.targetStorage = storage;
    }
    
    @Override
    public void interact(Chef chef) {
        // Per SPEK: WashingStation hanya untuk taruh dirty plate, bukan ambil clean plate
        // Clean plate diambil di WashingStorage
        
        // Chef taruh dirty plate
        if (chef.hasItem()) {
            Item item = chef.getInventory();
            
            // Handle single dirty plate only
            if (item instanceof Plate) {
                Plate plate = (Plate) item;
                
                if (plate.isDirty()) {
                    addDirtyPlate(plate);
                    chef.setInventory(null);
                    
                    // Auto-start washing
                    if (!isWashing && !dirtyQueue.isEmpty()) {
                        startWashing(chef);
                    }
                    return;
                } else {
                    throw new InvalidInteractionException("Only dirty plates can be washed");
                }
            }
            
            throw new InvalidInteractionException("Can only wash dirty plates");
        } else {
            throw new InvalidInteractionException("WashingStation is for washing dirty plates. Get clean plates from Utensil Rack");
        }
    }
    
    public void addDirtyPlate(Plate plate) {
        dirtyQueue.add(plate);
    }
    
    public void startWashing(Chef chef) {
        if (dirtyQueue.isEmpty()) {
            throw new InvalidInteractionException("No dirty plates to wash");
        }
        
        isWashing = true;
        washingProgress = 0;
        usingChef = chef; // Freeze chef while washing
        
        // CONCURRENCY: Jalankan washing di thread terpisah dengan smooth progress
        washingThread = new Thread(() -> {
            try {
                long totalDuration = GameConfig.WASHING_DURATION;  // 3000ms
                long tickInterval = 100;  // Update setiap 100ms
                int totalTicks = (int) (totalDuration / tickInterval);
                
                // Loop dengan progress incremental
                for (int tick = 0; tick <= totalTicks; tick++) {
                    if (!isWashing) break;  // Stop if interrupted
                    
                    // Hitung progress (0-100)
                    int progress = (totalTicks > 0) ? (int) ((tick * 100) / totalTicks) : 100;
                    washingProgress = progress;  // Update field untuk dibaca render loop
                    
                    // Update UI dari thread dengan Platform.runLater
                    Platform.runLater(() -> {
                        // Progress bar akan di-render di StageView memanggil getProgress()
                    });
                    
                    // Tidur 100ms sebelum tick berikutnya
                    if (tick < totalTicks) {
                        Thread.sleep(tickInterval);
                    }
                }
                
                // Setelah loop selesai, panggil completion logic
                Platform.runLater(() -> {
                    completeWashing();
                });
            } catch (InterruptedException e) {
                System.out.println("[WASHING] Washing thread interrupted");
                Thread.currentThread().interrupt();
            }
        });
        
        washingThread.setName("WashingThread");
        washingThread.start();
    }
    
    public void updateProgress(double deltaTime) {
        // Tidak perlu lagi - progress dihandle oleh thread
    }
    
    public void completeWashing() {
        Plate plate = dirtyQueue.poll();
        if (plate != null) {
            plate.clean();
            
            // PERUBAHAN UTAMA: Kirim ke WashingStorage, bukan simpan di cleanQueue
            if (targetStorage != null && !targetStorage.isFull()) {
                targetStorage.receivePlate(plate);
                System.out.println("[WASHING] Clean plate sent to Utensil Rack");
            } else {
                // Fallback jika storage penuh atau tidak ada
                System.out.println("[WASHING] WARNING: Utensil Rack full or not linked! Plate lost.");
            }
        }
        
        Chef previousChef = usingChef; // Save before clearing
        
        isWashing = false;
        usingChef = null; // Unfreeze chef
        
        // Auto-start next wash if there are more dirty plates
        if (!dirtyQueue.isEmpty() && previousChef != null) {
            startWashing(previousChef);
        }
    }
    
    @Override
    public boolean canInteract(Chef chef) {
        // Hanya bisa taruh dirty plate (tidak bisa ambil)
        if (chef.hasItem()) {
            Item item = chef.getInventory();
            // Accept only single dirty plate
            if (item instanceof Plate && ((Plate) item).isDirty()) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isWashing() { return isWashing; }
    public int getDirtyPlateCount() { return dirtyQueue.size(); }
    public Chef getUsingChef() { return usingChef; }
    
    public int getProgress() {
        // Return actual washing progress yang diupdate oleh thread loop (0-100)
        // Ini dipanggil setiap frame oleh render untuk smooth progress bar animation
        return washingProgress;
    }
}






