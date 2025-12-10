package nimonscooked.model;

import javafx.application.Platform;
import nimonscooked.model.item.Dish;
import nimonscooked.util.GameConfig;
/**
Class untuk order aktif di game
Order memiliki resep, skor, dan countdown timer
Timer berjalan di background thread
*/
public class Order {
    private int orderPosition;       // nomor urut order
    private Recipe recipe;           // resep yang diminta
    private int reward;              // skor jika berhasil
    private int penalty;             // penalti jika gagal
    private int timeLimit;           // total waktu (detik)
    private volatile int remainingTime; // sisa waktu (detik)
    private volatile boolean isCompleted; // order sudah selesai
    private volatile boolean isExpired;   // order kadaluarsa
    private volatile boolean isPaused;    // timer di-pause
    private Thread timerThread;           // thread countdown
    private Runnable onExpiredCallback;   // callback ketika expired

    public Order(int position, Recipe recipe) {
        this.orderPosition = position;
        this.recipe = recipe;
        this.reward = recipe.getReward();
        this.penalty = recipe.getPenalty();
        this.timeLimit = GameConfig.ORDER_TIME_LIMIT;
        this.remainingTime = timeLimit;
        this.isCompleted = false;
        this.isExpired = false;
        this.isPaused = false;
        this.timerThread = null;
        this.onExpiredCallback = null;
    }

    /**
    Memulai countdown timer di background thread
    Timer akan tick setiap 1 detik
    */
    public void startTimer(Runnable onExpiredCallback) {
        this.onExpiredCallback = onExpiredCallback;
        
        timerThread = new Thread(() -> {
            try {
                // Countdown dari timeLimit sampai 0
                while (remainingTime > 0 && !isCompleted && !Thread.currentThread().isInterrupted()) {
                    // Skip countdown jika paused
                    if (!isPaused) {
                        Thread.sleep(1000); // Tick setiap 1 detik
                        remainingTime--;
                        
                        // Update UI jika perlu (untuk smooth countdown display)
                        Platform.runLater(() -> {
                            // UI akan render remainingTime via getRemainingTime()
                        });
                    } else {
                        // Jika paused, sleep sebentar lalu cek lagi
                        Thread.sleep(100);
                    }
                }
                
                // Jika waktu habis (bukan karena completed)
                if (remainingTime <= 0 && !isCompleted) {
                    isExpired = true;
                    
                    // Trigger callback untuk handle expired order
                    if (onExpiredCallback != null) {
                        Platform.runLater(() -> {
                            onExpiredCallback.run();
                        });
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("[ORDER] Timer thread interrupted for: " + recipe.getName());
                Thread.currentThread().interrupt();
            }
        });
        
        timerThread.setName("OrderTimer-" + orderPosition);
        timerThread.setDaemon(true); // Daemon thread agar tidak block JVM shutdown
        timerThread.start();
    }
    
    // Stop timer thread (dipanggil ketika order completed atau cancelled)
    public void stopTimer() {
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
        }
    }
    
    // Pause timer countdown (dipanggil ketika game paused)
    public void pauseTimer() {
        this.isPaused = true;
    }

    // Resume timer countdown (dipanggil ketika game resumed)
    public void resumeTimer() {
        this.isPaused = false;
    }
    
    public boolean matches(Dish dish) {
        return recipe.matches(dish);
    }
    
    public void markCompleted() {
        this.isCompleted = true;
        stopTimer(); // Stop countdown ketika order selesai
    }
    
    // Setiap order memiliki time limit
    public boolean isExpired() {
        return isExpired;
    }

    // Diupdate secara real-time oleh timer thread
    public int getRemainingTime() {
        return Math.max(0, remainingTime);
    }

    public int getOrderPosition() { 
        return orderPosition; 
    }

    public Recipe getRecipe() { 
        return recipe; 
    }

    public String getRecipeName() { 
        return recipe.getName(); 
    }

    public int getReward() { 
        return reward; 
    }

    public int getPenalty() { 
        return penalty; 
    }

    public int getTimeLimit() { 
        return timeLimit; 
    }

    public boolean isCompleted() { 
        return isCompleted; 
    }
}
