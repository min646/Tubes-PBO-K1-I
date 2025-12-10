package nimonscooked.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import nimonscooked.model.station.CookingStation;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.WashingStation;
import nimonscooked.util.GameConfig;
import nimonscooked.util.Observable;
import nimonscooked.util.Observer;

public class Stage implements Observable {
    private static final Logger LOGGER = Logger.getLogger(Stage.class.getName());

    // Core Components
    private final Map map;
    private final List<Chef> chefs;
    private Chef activeChef;

    // Order System
    private final Queue<Order> orderQueue;
    // Menggunakan CopyOnWriteArrayList agar thread-safe saat diakses
    // oleh Game Loop (Main Thread) dan Order Timer (Background Thread) secara bersamaan.
    private final List<Order> activeOrders;
    private final RecipeManager recipeManager;
    private int orderCounter;
    private long lastOrderSpawnTime;

    // Game State
    private int score;
    private int consecutiveFailures;
    private final int maxConsecutiveFailures;
    private StageStatus status;
    private final int stageDuration;

    // Time & Pause Logic
    private long startTime;
    private boolean isPaused;
    private long pausedTime;
    private long pauseStartTime;
    private boolean gameOverNotified;

    // Observers
    private final List<Observer> observers;

    public Stage(Map map) {
        this.map = map;
        this.chefs = new ArrayList<>();
        this.orderQueue = new LinkedList<>();
        this.activeOrders = new CopyOnWriteArrayList<>();
        this.observers = new ArrayList<>();
        this.recipeManager = new RecipeManager();
        this.score = 0;
        this.consecutiveFailures = 0;
        this.maxConsecutiveFailures = GameConfig.MAX_CONSECUTIVE_FAILURES;
        this.status = StageStatus.NOT_STARTED;
        this.stageDuration = GameConfig.STAGE_DURATION_SECONDS;
        this.orderCounter = 0;
        this.lastOrderSpawnTime = 0;
        this.isPaused = false;
        this.pausedTime = 0;
        this.gameOverNotified = false;
    }

    public void initialize() {
        List<Position> spawnPoints = map.getSpawnPoints();

        // Fallback position jika spawn point belum tersedia di map
        Position p1 = spawnPoints.size() > 0 ? spawnPoints.get(0) : new Position(1, 1);
        Position p2 = spawnPoints.size() > 1 ? spawnPoints.get(1) : new Position(1, 2);

        chefs.add(new Chef("C1", "Chef Kebin", p1));
        chefs.add(new Chef("C2", "Chef Stewart", p2));
        activeChef = chefs.get(0);
        activeChef.setActive(true);
        status = StageStatus.IN_PROGRESS;
        startTime = System.currentTimeMillis();
        lastOrderSpawnTime = startTime;

        // Spawn order pertama saat inisialisasi
        generateNewOrder();
        if (!orderQueue.isEmpty()) {
            activateOrder(orderQueue.poll());
        }

        notifyObservers("STAGE_INITIALIZED");
    }
    /**
     * Memindahkan order dari queue ke active list dan menyalakan timernya.
     */
    private void activateOrder(Order order) {
        activeOrders.add(order);

        // Callback saat timer order habis (dipanggil dari Thread Order)
        order.startTimer(() -> {
            handleOrderExpired(order);
        });

        notifyObservers("NEW_ORDER");
        LOGGER.info("Order Activated: " + order.getRecipeName());
    }

    /**
     * Handler untuk order yang expired via timer thread.
     */
    private void handleOrderExpired(Order order) {
        if (activeOrders.contains(order)) {
            LOGGER.info("Order Expired via Timer: " + order.getRecipeName());
            activeOrders.remove(order);
            handleFailedOrder(order);
            notifyObservers("ORDER_EXPIRED");
        }
    }

    public void update(double deltaTime) {
        if (status != StageStatus.IN_PROGRESS || isPaused) return;

        // Update progress setiap station
        for (Station station : map.getAllStations()) {
            if (station instanceof CuttingStation) {
                ((CuttingStation) station).updateProgress(deltaTime);
            } else if (station instanceof CookingStation) {
                ((CookingStation) station).updateProgress(deltaTime);
            } else if (station instanceof WashingStation) {
                ((WashingStation) station).updateProgress(deltaTime);
            }
        }

        // Spawn Order Baru secara berkala
        long currentTime = System.currentTimeMillis();
        long effectiveTime = currentTime - pausedTime;

        if (effectiveTime - lastOrderSpawnTime >= GameConfig.ORDER_SPAWN_INTERVAL) {
            if (activeOrders.size() < GameConfig.MAX_ACTIVE_ORDERS) {
                generateNewOrder();
                if (!orderQueue.isEmpty()) {
                    activateOrder(orderQueue.poll());
                }
                lastOrderSpawnTime = effectiveTime;
            }
        }

        checkGameOver();
    }

    public void generateNewOrder() {
        Recipe recipe = recipeManager.getRandomRecipe();
        Order order = new Order(++orderCounter, recipe);
        orderQueue.add(order);
    }

    public void handleFailedOrder(Order order) {
        consecutiveFailures++;
        if (order != null) {
            score -= order.getPenalty();
            order.stopTimer(); // Pastikan thread timer mati agar tidak leak
        }

        LOGGER.warning("Order Failed! Penalty: " + (order != null ? order.getPenalty() : 0));
        notifyObservers("ORDER_FAILED");
        checkGameOver();
    }

    public void handleCompletedOrder(Order order) {
        if (activeOrders.contains(order)) {
            order.markCompleted(); // Stop timer internal order
            activeOrders.remove(order);
            score += order.getReward();
            consecutiveFailures = 0; // Reset streak kegagalan
            notifyObservers("ORDER_COMPLETED");
        }
    }

    public void checkGameOver() {
        if (gameOverNotified) return;

        // Kondisi 1: Waktu Habis
        if (getRemainingTime() <= 0) {
            stopAllTimers();
            if (score >= GameConfig.SCORE_PASS_THRESHOLD) {
                status = StageStatus.SUCCESS;
                notifyObservers("GAME_OVER_SUCCESS");
            } else {
                status = StageStatus.FAIL;
                notifyObservers("GAME_OVER_FAIL");
            }
            gameOverNotified = true;
            return;
        }

        // Kondisi 2: Terlalu Banyak Gagal Berturut-turut
        if (consecutiveFailures >= maxConsecutiveFailures) {
            stopAllTimers();
            status = StageStatus.FAIL;
            LOGGER.severe("Game Over: Too many failed orders.");
            notifyObservers("GAME_OVER_FAIL");
            gameOverNotified = true;
        }
    }

    private void stopAllTimers() {
        for (Order o : activeOrders) {
            o.stopTimer();
        }
    }

    public void pause() {
        if (!isPaused) {
            isPaused = true;
            pauseStartTime = System.currentTimeMillis();

            // Pause semua timer order agar sinkron
            for (Order o : activeOrders) {
                o.pauseTimer();
            }
            LOGGER.info("Game Paused");
        }
    }

    public void resume() {
        if (isPaused) {
            isPaused = false;
            pausedTime += (System.currentTimeMillis() - pauseStartTime);

            // Resume semua timer order
            for (Order o : activeOrders) {
                o.resumeTimer();
            }
            LOGGER.info("Game Resumed");
        }
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void switchChef() {
        activeChef.setActive(false);
        int currentIndex = chefs.indexOf(activeChef);
        int nextIndex = (currentIndex + 1) % chefs.size();
        activeChef = chefs.get(nextIndex);
        activeChef.setActive(true);
        notifyObservers("CHEF_SWITCHED");
    }

    public int getRemainingTime() {
        if (startTime == 0) return stageDuration;
        long elapsed = (System.currentTimeMillis() - startTime - pausedTime) / 1000;
        int remaining = stageDuration - (int) elapsed;
        return Math.max(0, remaining);
    }

    @Override
    public void addObserver(Observer o) { observers.add(o); }
    @Override
    public void removeObserver(Observer o) { observers.remove(o); }
    @Override
    public void notifyObservers(Object arg) {
        for (Observer o : observers) o.update(this, arg);
    }

    public void addScore(int points) {
        this.score += points;
    }

    public int getConsecutiveFailures() {
        return consecutiveFailures;
    }

    public void resetConsecutiveFailures() {
        this.consecutiveFailures = 0;
    }

    public Map getMap() { return map; }
    public List<Chef> getChefs() { return chefs; }
    public Chef getActiveChef() { return activeChef; }
    public int getScore() { return score; }
    public StageStatus getStatus() { return status; }
    public List<Order> getActiveOrders() { return activeOrders; }
}