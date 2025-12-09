package nimonscooked.model;

import nimonscooked.model.item.Dish;

/**
Class untuk order aktif di game
Order membungkus Recipe + waktu + skor
*/
public class Order {

    private int orderPosition;    // urutan order
    private Recipe recipe;        // resep yang diminta

    private int reward;           // skor jika berhasil
    private int penalty;          // penalti jika gagal

    private int timeLimit;        // batas waktu (detik)
    private long startTime;       // waktu order dibuat
    private boolean isCompleted;  // status order

    public Order(int position, Recipe recipe, int timeLimit) {
        this.orderPosition = position;
        this.recipe = recipe;
        this.reward = recipe.getReward();
        this.penalty = recipe.getPenalty();
        this.timeLimit = timeLimit;
        this.startTime = System.currentTimeMillis();
        this.isCompleted = false;
    }

    // mengecek apakah dish memenuhi order ini
    public boolean matches(Dish dish) {
        return recipe.matches(dish);
    }

    // mengecek apakah order sudah lewat batas waktu
    public boolean isExpired() {
        long elapsed =
            (System.currentTimeMillis() - startTime) / 1000;
        return elapsed >= timeLimit;
    }

    public int getReward() {
        return reward;
    }

    public int getPenalty() {
        return penalty;
    }
}
