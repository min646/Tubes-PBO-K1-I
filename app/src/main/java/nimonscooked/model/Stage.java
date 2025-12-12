// Stage.java
package nimonscooked.model;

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

public class Stage implements Observable {
    private final Map map;
    private final List<Chef> chefs;
    private Chef activeChef;
    private final Queue<Order> orderQueue;
    private final List<Order> activeOrders;
    private final RecipeManager recipeManager;
    private final List<Observer> observers;
    private final int maxConsecutiveFailures;
    private final int stageDuration;
    private int orderCounter; // Incrementing order number per SPEK (sequential)
    private int score;
    private int consecutiveFailures;
    private StageStatus status;
    private long startTime;
    private long lastOrderSpawnTime;
    private boolean isPaused;
    private long pausedTime; // Total time spent paused
    private long pauseStartTime;
    private boolean gameOverNotified; // Prevent duplicate game over notifications
    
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
    
    public void initialize() {
        // Spawn chefs at spawn points
        List<Position> spawnPoints = map.getSpawnPoints();
        System.out.println("[INIT] Spawn points: " + spawnPoints);
        
        chefs.add(new Chef("chef1", "Chef Kebin", spawnPoints.get(0)));
        chefs.add(new Chef("chef2", "Chef Stewart", spawnPoints.get(1)));
        
        System.out.println("[INIT] Chef 1 spawned at " + spawnPoints.get(0));
        System.out.println("[INIT] Chef 2 spawned at " + spawnPoints.get(1));
        
        // Set first chef as active
        activeChef = chefs.get(0);
        activeChef.switchActive();
        
        System.out.println("[INIT] Active chef: " + activeChef.getId());
        
        // Generate first order immediately
        generateNewOrder();
        if (!orderQueue.isEmpty()) {
            activeOrders.add(orderQueue.poll());
        }
        
        // Set status and start time
        status = StageStatus.IN_PROGRESS;
        startTime = System.currentTimeMillis();
        lastOrderSpawnTime = startTime;
        
        notifyObservers("STAGE_INITIALIZED");
    }
    
    public void generateNewOrder() {
        Recipe recipe = recipeManager.getRandomRecipe();
        int orderPos = ++orderCounter; // Sequential numbering
        Order order = new Order(orderPos, recipe);
        
        // Start timer thread dengan callback untuk handle expiration
        order.startTimer(() -> {
            handleOrderExpired(order);
        });
        
        orderQueue.add(order);
    }
    
    // Observer pattern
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

        // Stage.java (continued)
    public void update(double deltaTime) {
        if (status != StageStatus.IN_PROGRESS) return;
        if (isPaused) return; // Skip all updates when paused
        
        // Per SPEK: Check for expired orders
        checkExpiredOrders();
        
        // Update all stations with progress (cutting, cooking, washing)
        for (Station station : map.getAllStations()) {
            switch (station) {
                case CuttingStation cs -> {
                    if (cs.isCutting() && cs.getProgress() >= 100) {
                        cs.completeCutting();
                        notifyObservers("CUTTING_COMPLETE");
                    }
                }
                case CookingStation cs -> {
                    if (cs.isCooking() && cs.getProgress() >= 100) {
                        cs.completeCooking();
                        notifyObservers("COOKING_COMPLETE");
                    }
                }
                case WashingStation ws -> {
                    if (ws.isWashing() && ws.getProgress() >= 100) {
                        ws.completeWashing();
                        notifyObservers("WASHING_COMPLETE");
                    }
                }
                default -> {}
            }
        }
        
        // Spawn new orders periodically (every 15s) up to MAX_ACTIVE_ORDERS
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastOrderSpawnTime >= GameConfig.ORDER_SPAWN_INTERVAL) {
            if (activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS) {
                generateNewOrder();
                if (!orderQueue.isEmpty()) {
                    activeOrders.add(orderQueue.poll());
                    notifyObservers("NEW_ORDER");
                    System.out.println("[ORDER] New order spawned (" + activeOrders.size() + "/" + GameConfig.MAX_ACTIVE_ORDERS + ")");
                }
                lastOrderSpawnTime = currentTime;
            }
        }
        
        // Also spawn from queue if space available and queue has orders
        if (activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS && !orderQueue.isEmpty()) {
            activeOrders.add(orderQueue.poll());
            notifyObservers("NEW_ORDER");
        }
        
        // Check game over conditions
        checkGameOver();
    }
    
    /**
     * Per SPEK: Check for expired orders and handle them
     * "Setiap satu order berhasil diselesaikan, akan muncul satu order baru.
     * Order terus bermunculan hingga permainan berakhir."
     * 
     * CATATAN: Dengan threading, expired check sekarang dihandle oleh timer callback
     * Method ini tetap ada untuk backward compatibility dan manual checking jika perlu
     */
    private void checkExpiredOrders() {
        // Dengan timer thread, expiration akan dihandle via callback
        // Tidak perlu lagi loop check manual - timer akan auto-trigger handleOrderExpired
    }
    
    /**
     * Handle ketika order expired (dipanggil oleh timer thread callback)
     */
    private void handleOrderExpired(Order expiredOrder) {
        System.out.println("[ORDER] Expired (via timer): " + expiredOrder.getRecipeName());
        
        // Remove dari active orders jika ada
        if (activeOrders.contains(expiredOrder)) {
            activeOrders.remove(expiredOrder);
            handleFailedOrder(expiredOrder);
            generateNewOrder(); // Queue next order
            notifyObservers("ORDER_EXPIRED");
        }
    }

    // Stage.java (continued)
    public void switchChef() {
        // Ref Spek: "Pemain mengendalikan dua Chef dalam satu level, namun hanya
        // satu Chef yang aktif dan dapat digerakkan pada satu waktu"
        
        activeChef.switchActive(); // Deactivate current
        
        int currentIndex = chefs.indexOf(activeChef);
        int nextIndex = (currentIndex + 1) % chefs.size();
        
        activeChef = chefs.get(nextIndex);
        activeChef.switchActive(); // Activate next
        
        System.out.println("[SWITCH] Switched to " + activeChef.getId() + " (" + activeChef.getName() + ") at " + activeChef.getPosition() + " facing " + activeChef.getDirection());
        
        notifyObservers("CHEF_SWITCHED");
    }

    // Stage.java (continued)
    public void addScore(int points) {
        this.score += points;
        notifyObservers("SCORE_UPDATED");
    }

    public void resetConsecutiveFailures() {
        this.consecutiveFailures = 0;
    }

    public void handleFailedOrder(Order order) {
        // Ref Spek: "Jika tidak ada yang cocok, berikan penalti"
        consecutiveFailures++;
        
        // Deduct penalty from score (optional)
        if (order != null) {
            score -= order.getPenalty();
        }
        // Note: Score can go negative from penalties
        
        notifyObservers("ORDER_FAILED");
        
        // Check game over
        checkGameOver();
    }

    public void checkGameOver() {
        // Prevent duplicate notifications
        if (gameOverNotified) {
            return;
        }
        
        // Per SPEK: Stage Over Condition 1: Time's Up!!!
        // "Timer Countdown mencapai 0"
        long elapsed = (System.currentTimeMillis() - startTime) / 1000; // seconds
        
        if (elapsed >= stageDuration) {
            // Time's up - evaluate pass/fail
            if (score >= GameConfig.SCORE_PASS_THRESHOLD) {
                status = StageStatus.SUCCESS;
                System.out.println("[GAME OVER] Time's up! PASSED with score: " + score);
                gameOverNotified = true;
                notifyObservers("GAME_OVER_SUCCESS");
            } else {
                status = StageStatus.FAIL;
                System.out.println("[GAME OVER] Time's up! FAILED with score: " + score);
                gameOverNotified = true;
                notifyObservers("GAME_OVER_FAIL");
            }
            return;
        }
        
        // Per SPEK: Stage Over Condition 2: Too Many Failed Orders
        // "Trigger: Player gagal menyelesaikan X orders berturut-turut (misal: 5)
        // Action: Stage langsung berakhir dengan status FAIL"
        
        if (consecutiveFailures >= maxConsecutiveFailures) {
            status = StageStatus.FAIL;
            System.out.println("[GAME OVER] Too many consecutive failures: " + consecutiveFailures);
            gameOverNotified = true;
            notifyObservers("GAME_OVER_FAIL");
        }
    }
    
    /**
     * Get remaining time in seconds
     */
    public int getRemainingTime() {
        if (startTime == 0) return stageDuration;
        
        // Calculate total paused time including current pause if active
        long totalPausedTime = pausedTime;
        if (isPaused && pauseStartTime > 0) {
            totalPausedTime += (System.currentTimeMillis() - pauseStartTime);
        }
        
        long elapsed = (System.currentTimeMillis() - startTime - totalPausedTime) / 1000;
        int remaining = stageDuration - (int) elapsed;
        return Math.max(0, remaining);
    }
    
    // Pause/Resume methods
    public void pause() {
        if (!isPaused) {
            isPaused = true;
            pauseStartTime = System.currentTimeMillis();
            
            // Pause semua order timers
            for (Order order : activeOrders) {
                order.pauseTimer();
            }
            for (Order order : orderQueue) {
                order.pauseTimer();
            }
            
            // Pause semua cutting stations
            for (Station station : map.getAllStations()) {
                if (station instanceof CuttingStation cs) {
                    cs.setGamePaused(true);
                }
            }
            
            System.out.println("[STAGE] Paused (including " + (activeOrders.size() + orderQueue.size()) + " order timers and cutting stations)");
        }
    }
    
    public void resume() {
        if (isPaused) {
            isPaused = false;
            pausedTime += (System.currentTimeMillis() - pauseStartTime);
            
            // Resume semua order timers
            for (Order order : activeOrders) {
                order.resumeTimer();
            }
            for (Order order : orderQueue) {
                order.resumeTimer();
            }
            
            // Resume semua cutting stations
            for (Station station : map.getAllStations()) {
                if (station instanceof CuttingStation cs) {
                    cs.setGamePaused(false);
                }
            }
            
            System.out.println("[STAGE] Resumed (including order timers and cutting stations), total paused time: " + pausedTime + "ms");
        }
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    // Getters
    public Map getMap() { return map; }
    public List<Chef> getChefs() { return chefs; }
    public Chef getActiveChef() { return activeChef; }
    public List<Order> getActiveOrders() { return activeOrders; }
    public int getScore() { return score; }
    public StageStatus getStatus() { return status; }
}