package nimonscooked.controller.command;

import java.util.HashMap;

import nimonscooked.exception.InvalidInteractionException;
import nimonscooked.model.Chef;
import nimonscooked.model.ChefAction;
import nimonscooked.model.Direction;
import nimonscooked.model.Map;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.util.GameConfig;

/**
 * Bonus: Dash command
 * Allows the active chef to dash forward multiple tiles with cooldown.
 */
public class DashCommand implements Command {
    private final Stage stage;
    private final Chef chef;
    private final Direction direction;

    // Per-chef cooldown tracking
    private static final java.util.Map<String, Long> lastDashTime = new HashMap<>();

    public DashCommand(Stage stage, Chef chef, Direction direction) {
        this.stage = stage;
        this.chef = chef;
        this.direction = direction;
    }

    @Override
    public void execute() {
        // Validate active chef
        if (chef == null || !chef.isActive()) {
            throw new InvalidInteractionException("Dash requires an active chef");
        }
        
        long now = System.currentTimeMillis();
        long last = lastDashTime.getOrDefault(chef.getId(), 0L);
        long cooldown = GameConfig.DASH_COOLDOWN_MS;
        if (now - last < cooldown) {
            long remaining = cooldown - (now - last);
            System.out.println("[DASH] On cooldown: " + remaining + "ms remaining");
            return; // ignore dash if still cooling down
        }
        
        Map map = stage.getMap();
        int maxSteps = GameConfig.DASH_DISTANCE;
        int stepsTaken = 0;
        
        Position current = chef.getPosition();
        for (int i = 0; i < maxSteps; i++) {
            Position next = current.getAdjacentPosition(direction);
            // Stop if out of bounds or not walkable
            if (!map.isValidPosition(next) || !chef.canMove(next, map)) {
                break;
            }
            current = next;
            stepsTaken++;
        }
        
        if (stepsTaken == 0) {
            System.out.println("[DASH] No valid tiles ahead");
            return;
        }
        
        // Apply movement atomically to final valid position
        chef.setPosition(current);
        chef.setDirection(direction);
        lastDashTime.put(chef.getId(), now);
        
        // Optional: set a brief action state to indicate dashing (visual feedback)
        chef.setCurrentAction(ChefAction.IDLE); // keep consistent with movement model
        
        System.out.println("[DASH] Chef " + chef.getId() + " dashed " + stepsTaken + " tiles to " + current);
        stage.notifyObservers("CHEF_MOVED");
    }
}





