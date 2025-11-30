package nimonscooked.controller.command;

import nimonscooked.model.Stage;

public class SwitchChefCommand implements Command {
    private Stage stage;
    
    public SwitchChefCommand(Stage stage) {
        this.stage = stage;
    }
    
    @Override
    public void execute() {
        // y
    }
}
