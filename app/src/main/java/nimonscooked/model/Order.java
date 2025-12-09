package nimonscooked.model;

import javafx.application.Platform;
import nimonscooked.model.item.Dish;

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
    }

    /**
     * Memulai countdown timer di background thread
     * Timer akan tick setiap 1 detik
     */
    public void startTimer(Runnable onExpiredCallback) {
        this.onExpiredCallback = onExpiredCallback;

        timerThread = new Thread(() -> {
            try {
                while (remainingTime > 0 && !isCompleted) {

                    // jika game di-pause, timer ikut berhenti
                    if (isPaused) {
                        Thread.sleep(100);
                        continue;
                    }

                    Thread.sleep(1000); // tick 1 detik
                    remainingTime--;
                }

                // waktu habis dan order belum selesai
                if (remainingTime <= 0 && !isCompleted) {
                    isExpired = true;

                    if (onExpiredCallback != null) {
                        Platform.runLater(onExpiredCallback);
                    }
                }

            } catch (InterruptedException e) {
                // thread dihentikan secara normal (order selesai)
                Thread.currentThread().interrupt();
            }
        });

        timerThread.setName("OrderTimer-" + orderPosition);
        timerThread.setDaemon(true);
        timerThread.start();
    }

    /**
    Menghentikan timer (dipanggil saat order selesai)
    */
    public void stopTimer() {
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
        }
    }

    /**
    Pause countdown timer
    */
    public void pauseTimer() {
        this.isPaused = true;
    }

    /**
    Resume countdown timer
    */
    public void resumeTimer() {
        this.isPaused = false;
    }

    /**
    Mengecek apakah dish cocok dengan resep order
    */
    public boolean matches(Dish dish) {
        return recipe.matches(dish);
    }

    /**
    Menandai order sebagai selesai
    */
    public synchronized boolean markCompleted() {
        if (isCompleted || isExpired) {
            return false;
        }

        isCompleted = true;
        stopTimer();
        return true;
    }

    /**
    Mengecek apakah order sudah kadaluarsa
    */
    public boolean isExpired() {
        return isExpired;
    }

    /**
    Mendapatkan sisa waktu order (detik)
    */
    public int getRemainingTime() {
        return Math.max(0, remainingTime);
    }

    // getter
    public int getOrderPosition() { return orderPosition; }
    public Recipe getRecipe() { return recipe; }
    public String getRecipeName() { return recipe.getName(); }
    public int getReward() { return reward; }
    public int getPenalty() { return penalty; }
    public int getTimeLimit() { return timeLimit; }
    public boolean isCompleted() { return isCompleted; }
}
