
/**
 * Command for chef movement
 */
package nimonscooked.controller.command;

import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Map;

public class MoveCommand implements Command {
    private Chef chef;
    private Direction direction;
    private Map map;
    
    public MoveCommand(Chef chef, Direction direction, Map map) {
        this.chef = chef;
        this.direction = direction;
        this.map = map;
    }
    
    @Override
    public void execute() {
        try {
            chef.move(direction, map);
        } catch (InvalidMoveException e) {
            System.err.println("Invalid move: " + e.getMessage());
        }
    }
}






