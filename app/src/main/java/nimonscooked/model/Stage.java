// Stage.java
package nimonscooked.model;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.WashingStation;
import nimonscooked.util.GameConfig;
import nimonscooked.util.Observable;
import nimonscooked.util.Observer;

// Atur logika game untuk satu stage/level
public class Stage implements Observable {
    // State game
    private final Map map;
    private final List<Chef> chefs;
    private Chef activeChef;
    private final Queue<Order> orderQueue;
    private final List<Order> activeOrders;
    private final RecipeManager recipeManager;
    private final List<Observer> observers;
    
    // Aturan game
    private final int maxConsecutiveFailures;
    private final int stageDuration;
    
    // Progress game
    private int orderCounter;
    private int score;
    private int consecutiveFailures;
    private StageStatus status;
    private long startTime;
    private long lastOrderSpawnTime;
    
    // State pause
    private boolean isPaused;
    private long pausedTime;
    private long pauseStartTime;
    
    // Notifikasi
    private boolean gameOverNotified;
    
    public Stage(Map map) {
        this.map = map;
        this.chefs = new LinkedList<>();
        this.orderQueue = new LinkedList<>();
        this.activeOrders = new LinkedList<>();
        this.observers = new LinkedList<>();
        this.score = 0;
        this.consecutiveFailures = 0;
        this.maxConsecutiveFailures = GameConfig.MAX_CONSECUTIVE_FAILURES;
        this.status = StageStatus.NOT_STARTED;
        this.stageDuration = GameConfig.STAGE_DURATION_SECONDS;
        this.recipeManager = new RecipeManager();
        this.orderCounter = 0;
        this.lastOrderSpawnTime = 0;
        this.isPaused = false;
        this.pausedTime = 0;
        this.gameOverNotified = false;
    }
    
    // Setup stage: spawn chef, setup observer, buat order pertama
    public void initialize() {
        // Spawn chefs at spawn points
        List<Position> spawnPoints = map.getSpawnPoints();
        
        chefs.add(new Chef("chef1", "Chef Kebin", spawnPoints.get(0)));
        chefs.add(new Chef("chef2", "Chef Stewart", spawnPoints.get(1)));
        
        // Set first chef as active
        activeChef = chefs.get(0);
        activeChef.switchActive();
        
        // Generate first order immediately
        generateNewOrder();
        if (!orderQueue.isEmpty()) {
            activeOrders.add(orderQueue.poll());
        }
        
        // Set status dan start time
        status = StageStatus.IN_PROGRESS;
        startTime = System.currentTimeMillis();
        lastOrderSpawnTime = startTime;
        
        notifyObservers("STAGE_INITIALIZED");
    }
    
    // Bikin order baru dengan random recipe
    public void generateNewOrder() {
        Recipe recipe = recipeManager.getRandomRecipe();
        int orderPos = ++orderCounter;
        Order order = new Order(orderPos, recipe);
        
        // Callback saat order expired
        order.startTimer(() -> handleOrderExpired(order));
        
        orderQueue.add(order);
    }
    
    
    // Observer pattern implementation
    
    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }
    
    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }
    
    @Override
    public void notifyObservers(Object arg) {
        for (Observer observer : observers) {
            observer.update(this, arg);
        }
    }
    
    // Game loop utama
    
    // Update game state setiap frame
    public void update(double deltaTime) {
        if (status != StageStatus.IN_PROGRESS || isPaused) {
            return;
        }
        
        // Update progress di semua station
        updateStationProgress();
        
        // Spawn order baru sesuai schedule
        spawnNewOrders();
        
        // Cek kondisi game over
        checkGameOver();
    }
    
    // Cek progress di semua station (cutting, cooking, washing)
    private void updateStationProgress() {
        for (Station station : map.getAllStations()) {
            if (station instanceof CuttingStation cs) {
                updateCuttingProgress(cs);
            } else if (station instanceof CookingStation cs) {
                updateCookingProgress(cs);
            } else if (station instanceof WashingStation ws) {
                updateWashingProgress(ws);
            }
        }
    }
    
    // Cek apakah cutting selesai
    private void updateCuttingProgress(CuttingStation cs) {
        if (cs.isCutting() && cs.getProgress() >= 100) {
            cs.completeCutting();
            notifyObservers("CUTTING_COMPLETE");
        }
    }
    
    // Cek apakah cooking selesai
    private void updateCookingProgress(CookingStation cs) {
        if (cs.isCooking() && cs.getProgress() >= 100) {
            cs.completeCooking();
            notifyObservers("COOKING_COMPLETE");
        }
    }
    
    // Cek apakah washing selesai
    private void updateWashingProgress(WashingStation ws) {
        if (ws.isWashing() && ws.getProgress() >= 100) {
            ws.completeWashing();
            notifyObservers("WASHING_COMPLETE");
        }
    }
    
    // Bikin order baru sesuai jadwal dan tempat kosong
    private void spawnNewOrders() {
        long currentTime = System.currentTimeMillis();
        boolean canSpawnByInterval = (currentTime - lastOrderSpawnTime) >= GameConfig.ORDER_SPAWN_INTERVAL;
        
        // cek ketat: pastikan jumlah active orders tidak melebihi max
        int currentActiveCount = activeOrders.size();
        boolean hasSpaceForOrder = currentActiveCount < GameConfig.MAX_ACTIVE_ORDERS;
        
        // spawn dari schedule interval hanya jika masih ada space
        if (canSpawnByInterval && hasSpaceForOrder) {
            generateNewOrder();
            Order newOrder = orderQueue.poll();
            if (newOrder != null && activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS) {
                activeOrders.add(newOrder);
                notifyObservers("NEW_ORDER");
                lastOrderSpawnTime = currentTime;
            }
        }
        
        // spawn dari queue jika masih ada space (double check)
        while (activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS && !orderQueue.isEmpty()) {
            Order queuedOrder = orderQueue.poll();
            if (queuedOrder != null) {
                activeOrders.add(queuedOrder);
                notifyObservers("NEW_ORDER");
            }
        }
    }    
    // Penanganan order
    
    // Order timeout, hitung sebagai gagal tanpa ganggu state lain (seperti chef inventory)
    private void handleOrderExpired(Order expiredOrder) {
        // gunakan iterator untuk remove order dengan aman
        Iterator<Order> iterator = activeOrders.iterator();
        boolean wasRemoved = false;
        
        while (iterator.hasNext()) {
            Order order = iterator.next();
            if (order == expiredOrder) {
                iterator.remove(); // aman, tidak ganggu chef atau item lain
                wasRemoved = true;
                break;
            }
        }
        
        // hanya proses jika order memang ada di active list
        if (wasRemoved) {
            handleFailedOrder(expiredOrder);
            
            // spawn order baru hanya jika masih ada space
            if (activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS) {
                generateNewOrder();
            }
            
            notifyObservers("ORDER_EXPIRED");
        }
    }
    
    // Tukar chef yang aktif sekarang
    public void switchChef() {
        activeChef.switchActive();
        
        int currentIndex = chefs.indexOf(activeChef);
        int nextIndex = (currentIndex + 1) % chefs.size();
        
        activeChef = chefs.get(nextIndex);
        activeChef.switchActive();
        
        notifyObservers("CHEF_SWITCHED");
    }
    
    // Tambah poin pemain
    public void addScore(int points) {
        this.score += points;
        notifyObservers("SCORE_UPDATED");
    }
    
    // Reset counter gagal berturut-turut
    public void resetConsecutiveFailures() {
        this.consecutiveFailures = 0;
    }
    
    // Order gagal: tambah counter gagal dan kurangi score
    public void handleFailedOrder(Order order) {
        consecutiveFailures++;
        
        // potong poin karena penalty
        if (order != null) {
            score -= order.getPenalty();
        }
        
        notifyObservers("ORDER_FAILED");
        checkGameOver();
    }
    
    // Logika game over
    
    // Cek game sudah selesai atau tidak (timeout atau terlalu banyak gagal)
    public void checkGameOver() {
        if (gameOverNotified) {
            return;
        }
        
        // Kondisi 1: Waktu habis
        if (isTimeUp()) {
            handleTimeUp();
            return;
        }
        
        // Kondisi 2: Terlalu banyak failure berturut-turut
        if (consecutiveFailures >= maxConsecutiveFailures) {
            handleTooManyFailures();
        }
    }
    
    // Cek waktu sudah habis atau belum
    private boolean isTimeUp() {
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        return elapsed >= stageDuration;
    }
    
    // Waktu habis, lihat score untuk pass atau fail
    private void handleTimeUp() {
        if (score >= GameConfig.SCORE_PASS_THRESHOLD) {
            status = StageStatus.SUCCESS;
            gameOverNotified = true;
            notifyObservers("GAME_OVER_SUCCESS");
        } else {
            status = StageStatus.FAIL;
            gameOverNotified = true;
            notifyObservers("GAME_OVER_FAIL");
        }
    }
    
    // Terlalu banyak gagal berturut-turut, game over
    private void handleTooManyFailures() {
        status = StageStatus.FAIL;
        gameOverNotified = true;
        notifyObservers("GAME_OVER_FAIL");
    }
    
    // Hitung sisa waktu (detik)
    public int getRemainingTime() {
        if (startTime == 0) {
            return stageDuration;
        }
        
        // Hitung total pause time termasuk pause aktif sekarang
        long totalPausedTime = pausedTime;
        if (isPaused && pauseStartTime > 0) {
            totalPausedTime += (System.currentTimeMillis() - pauseStartTime);
        }
        
        long elapsed = (System.currentTimeMillis() - startTime - totalPausedTime) / 1000;
        int remaining = stageDuration - (int) elapsed;
        return Math.max(0, remaining);
    }
    
    // Pause dan resume game
    
    // Pause semua order timer dan station
    public void pause() {
        if (!isPaused) {
            isPaused = true;
            pauseStartTime = System.currentTimeMillis();
            
            // pause order timers
            for (Order order : activeOrders) {
                order.pauseTimer();
            }
            for (Order order : orderQueue) {
                order.pauseTimer();
            }
            
            // Pause cutting stations
            for (Station station : map.getAllStations()) {
                if (station instanceof CuttingStation cs) {
                    cs.setGamePaused(true);
                }
            }
        }
    }
    
    // Stop semua background thread sebelum exit game
    public void stopAllThreads() {
        // Stop semua order timer threads
        for (Order order : activeOrders) {
            order.stopTimer();
        }
        for (Order order : orderQueue) {
            order.stopTimer();
        }
        
        // Stop cutting station threads
        for (Station station : map.getAllStations()) {
            if (station instanceof CuttingStation cs) {
                cs.stopCutting();
            } else if (station instanceof CookingStation cs) {
                cs.stopCooking();
            } else if (station instanceof WashingStation ws) {
                ws.stopWashing();
            }
        }
    }
    
    // Resume semua order timer dan station
    public void resume() {
        if (isPaused) {
            isPaused = false;
            pausedTime += (System.currentTimeMillis() - pauseStartTime);
            
            // resume order timers
            for (Order order : activeOrders) {
                order.resumeTimer();
            }
            for (Order order : orderQueue) {
                order.resumeTimer();
            }
            
            // Resume cutting stations
            for (Station station : map.getAllStations()) {
                if (station instanceof CuttingStation cs) {
                    cs.setGamePaused(false);
                }
            }
        }
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    // Getter methods
    
    public Map getMap() {
        return map;
    }
    
    public List<Chef> getChefs() {
        return chefs;
    }
    
    public Chef getActiveChef() {
        return activeChef;
    }
    
    public List<Order> getActiveOrders() {
        return activeOrders;
    }
    
    public int getScore() {
        return score;
    }
    
    public StageStatus getStatus() {
        return status;
    }
}