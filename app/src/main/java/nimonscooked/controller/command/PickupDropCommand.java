package nimonscooked.controller.command;

import nimonscooked.model.Chef;
import nimonscooked.model.Stage;

public class PickupDropCommand implements Command{
    private Chef chef;
    private Stage stage;
    
    public PickupDropCommand(Chef chef, Stage stage) {
        this.chef = chef;
        this.stage = stage;
    }

    @Override
    public void execute() {
        // y
    }
}
