// Chef.java
package nimonscooked.model;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

// Chef yang bergerak, pegang item, dan interaksi dengan station
public class Chef {
    // Identitas chef
    private String id;
    private String name;
    // Posisi dan arah hadap
    private Position position;
    private Direction direction;
    // Inventory chef
    private Item inventory;
    // Status dan aksi
    private boolean isActive;
    private ChefAction currentAction;

    public Chef(String id, String name, Position position) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.direction = Direction.DOWN;
        this.inventory = null;
        this.isActive = false;
        this.currentAction = ChefAction.IDLE;
    }

    // Gerakkan chef ke arah yang ditentukan
    public void move(Direction dir, Map map) throws InvalidMoveException {
        Position targetPos = position.getAdjacentPosition(dir);

        if (!canMove(targetPos, map)) {
            throw new InvalidMoveException("Cannot move to " + targetPos);
        }

        // Update posisi dan arah secara bersamaan
        this.position = targetPos;
        this.direction = dir;
    }

    // Cek posisi target bisa dilewati atau tidak
    public boolean canMove(Position target, Map map) {
        // Chef tidak dapat bergerak ke: dinding, station, atau chef lain
        if (!map.isValidPosition(target)) {
            return false;
        }

        if (!map.isWalkable(target)) {
            return false;
        }

        return true;
    }

    // Ambil atau tukar item dari tangan
    public Item pickUp(Item item) {
        if (inventory == null) {
            // Tangan kosong, langsung ambil
            inventory = item;
            return null;
        }

        // Tukar ingredient dengan ingredient
        if (inventory instanceof Ingredient && item instanceof Ingredient) {
            Item swapped = inventory;
            inventory = item;
            return swapped;
        }

        // Coba auto-plating jika pegang piring
        if (inventory instanceof Plate) {
            return tryAutoPlating((Plate) inventory, item);
        }

        // Tidak bisa ambil - tangan penuh
        throw new InvalidInteractionException("Inventory penuh");
    }

    // Coba otomatis plating ingredient/dish ke piring
    private Item tryAutoPlating(Plate plate, Item item) {
        if (!plate.canPlate()) {
            return null;
        }

        // Auto-plate ingredient yang sudah dimasak/dipotong
        if (item instanceof Ingredient) {
            Ingredient ing = (Ingredient) item;
            if (ing.getState() == IngredientState.RAW) {
                return null;
            }

            Dish dish = new Dish();
            dish.addComponent(ing);
            plate.placeDish(dish);
            return null;
        }

        // Auto-plate dish yang sudah matang
        if (item instanceof Dish) {
            Dish dish = (Dish) item;
            if (!dish.isComplete()) {
                throw new InvalidInteractionException("Dish belum matang");
            }

            plate.placeDish(dish);
            return null;
        }

        return null;
    }

    // Letakkan item di lantai
    public void putDown(Tile targetTile) {
        if (inventory == null) {
            throw new InvalidInteractionException("Tidak ada item untuk diletakkan");
        }

        targetTile.placeItem(inventory);
        inventory = null;
    }

    // Toggle chef aktif atau tidak
    public void switchActive() {
        isActive = !isActive;
    }

    // ===== GETTERS & SETTERS =====

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public Item getInventory() {
        return inventory;
    }

    public boolean hasItem() {
        return inventory != null;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isBusy() {
        return currentAction == ChefAction.CUTTING || currentAction == ChefAction.WASHING;
    }

    public void setPosition(Position pos) {
        this.position = pos;
    }

    public void setDirection(Direction dir) {
        this.direction = dir;
    }
    public void setInventory(Item item) { this.inventory = item; }
    public void setCurrentAction(ChefAction action) { this.currentAction = action; }
}