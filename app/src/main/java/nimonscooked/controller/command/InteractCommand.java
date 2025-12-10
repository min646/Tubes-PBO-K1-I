package nimonscooked.controller.command;

import nimonscooked.model.Chef;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.station.Station;

public class InteractCommand implements Command{
    private Chef chef;
    private Stage stage;
    
    public InteractCommand(Chef chef, Stage stage) {
        this.chef = chef;
        this.stage = stage;
    }
    
    @Override
    public void execute() {
        //y
    }
}
