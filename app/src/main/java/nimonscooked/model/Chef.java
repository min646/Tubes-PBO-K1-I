// Chef.java
package nimonscooked.model;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.item.Dish;
import nimonscooked.model.item.Ingredient;
import nimonscooked.model.item.IngredientState;
import nimonscooked.model.item.Item;
import nimonscooked.model.item.Plate;

public class Chef {
    private String id;
    private String name;
    private Position position;
    private Direction direction;
    private Item inventory;
    private boolean isActive;
    private ChefAction currentAction;  // Per SPEK: atribut currentAction
    
    public Chef(String id, String name, Position position) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.direction = Direction.DOWN;
        this.inventory = null;
        this.isActive = false;
        this.currentAction = ChefAction.IDLE;
    }
    
    public void move(Direction dir, Map map) throws InvalidMoveException {
        Position targetPos = position.getAdjacentPosition(dir);
        
        if (!canMove(targetPos, map)) {
            throw new InvalidMoveException(
                "Cannot move to " + targetPos + ": tile not walkable"
            );
        }
        
        // Update position and direction atomically
        this.position = targetPos;
        this.direction = dir;
    }
    
    public boolean canMove(Position target, Map map) {
        // Ref Spek: "Chef tidak dapat bergerak ke petak berisi dinding,
        // station, atau chef lain"
        
        // Check bounds
        if (!map.isValidPosition(target)) {
            return false;
        }
        
        // Check if walkable (not wall, not station)
        if (!map.isWalkable(target)) {
            return false;
        }
        
        // Check if another chef is there (from stage's chef list)
        // This will be checked by StageController before calling move
        
        return true;
    }
    
    public Item pickUp(Item item) {
        // Chef hanya dapat memegang satu item dalam satu waktu
        
        if (inventory == null) {
            // Ambil item jika tangan kosong
            inventory = item;
            return null;
        }
        
        // Tukar ingredient dengan ingredient
        if (inventory instanceof Ingredient && item instanceof Ingredient) {
            Item swappedItem = inventory;
            inventory = item;
            return swappedItem;
        }
        
        // Auto-plating: plate kosong ambil ingredient atau dish yang sudah jadi
        if (inventory instanceof Plate) {
            return attemptAutoPlating((Plate) inventory, item);
        }
        
        // Tidak bisa ambil item - tangan sudah penuh
        throw new InvalidInteractionException("Cannot pick up: inventory full");
    }
    
    // Method helper: coba auto-plating ingredient/dish ke plate kosong
    private Item attemptAutoPlating(Plate plate, Item item) {
        if (!plate.canPlate()) {
            return null; // Plate tidak kosong atau kotor
        }
        
        if (item instanceof Ingredient) {
            Ingredient ing = (Ingredient) item;
            // Hanya auto-plate ingredient yang sudah dimasak/dipotong
            if (ing.getState() == IngredientState.RAW) {
                return null;
            }
            
            Dish dish = new Dish();
            dish.addComponent(ing);
            plate.placeDish(dish);
            return null;
        }
        
        if (item instanceof Dish) {
            Dish dish = (Dish) item;
            // Hanya bisa plate dish yang sudah matang
            if (!dish.isComplete()) {
                throw new InvalidInteractionException("Cannot plate incomplete dish - must cook first");
            }
            
            plate.placeDish(dish);
            return null;
        }
        
        return null;
    }
    
    public void putDown(Tile targetTile) {
        if (inventory == null) {
            throw new InvalidInteractionException("Nothing to put down");
        }
        
        targetTile.placeItem(inventory);
        inventory = null;
    }
    
    public void switchActive() {
        isActive = !isActive;
    }
    
    // Getters & Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public Position getPosition() { return position; }
    public Direction getDirection() { return direction; }
    public Item getInventory() { return inventory; }
    public boolean hasItem() { return inventory != null; }
    public boolean isActive() { return isActive; }
    public boolean isBusy() { 
        return currentAction == ChefAction.CUTTING || 
               currentAction == ChefAction.WASHING; 
    }
    
    public void setPosition(Position pos) { this.position = pos; }
    public void setDirection(Direction dir) { this.direction = dir; }
    public void setInventory(Item item) { this.inventory = item; }
    public void setCurrentAction(ChefAction action) { this.currentAction = action; }
}