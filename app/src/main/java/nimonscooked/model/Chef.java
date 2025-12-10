package nimonscooked.model;

import java.util.logging.Logger;

import nimonscooked.model.item.Item;

public class Chef {
    private static final Logger LOGGER = Logger.getLogger(Chef.class.getName());

    private final String id;
    private final String name;
    private Position position;
    private Direction direction;
    private Item inventory;
    private ChefAction currentAction;
    private boolean isActive;

    public Chef(String id, String name, Position startPos) {
        this.id = id;
        this.name = name;
        this.position = startPos;
        this.direction = Direction.RIGHT;
        this.inventory = null;
        this.currentAction = ChefAction.IDLE;
        this.isActive = false;
    }

    public void move(Direction dir, Map map) {
        this.direction = dir; // Selalu hadap ke arah tombol
        Position nextPos = position.getAdjacentPosition(dir);

        if (map.isWalkable(nextPos)) {
            this.position = nextPos;
            this.currentAction = ChefAction.MOVING;
        } else {
            LOGGER.fine(name + " bumped wall");
        }
    }

    public void setInventory(Item item) {
        this.inventory = item;
    }

    public Item getInventory() { return inventory; }

    public boolean hasItem() { return inventory != null; }

    public void setActive(boolean active) {
        this.isActive = active;
        if (!active) {
            // Jika jadi tidak aktif, chef akan berhenti jalan
            this.currentAction = ChefAction.IDLE;
        }
    }

    public boolean isActive() { return isActive; }

    public void setCurrentAction(ChefAction action) {
        this.currentAction = action;
    }

    public boolean isBusy() {
        // Logika Busy State
        return currentAction == ChefAction.CUTTING || currentAction == ChefAction.WASHING || currentAction == ChefAction.INTERACTING;
    }

    public Position getPosition() { return position; }
    public Direction getDirection() { return direction; }
    public String getName() { return name; }
    public String getId() { return id; }
}