/**
 * Command for switching active chef
 * Ref Spek: "Pemain mengendalikan dua Chef dalam satu level, namun hanya
 * satu Chef yang aktif dan dapat digerakkan pada satu waktu"
 */
package nimonscooked.controller.command;

import nimonscooked.model.Stage;

public class SwitchChefCommand implements Command {
    private Stage stage;
    
    public SwitchChefCommand(Stage stage) {
        this.stage = stage;
    }
    
    @Override
    public void execute() {
        stage.switchChef();
    }
}






