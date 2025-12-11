package nimonscooked;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashMap;
import java.util.Map;

import nimonscooked.controller.command.Command;

public class InputHandler {
    private Map<KeyCode, Command> keyBindings;
    
    public InputHandler() {
        this.keyBindings = new HashMap<>();
        loadDefaultBindings();
    }
    
    public void loadDefaultBindings() {
        //set by StageController
    }
    
    public void bindKey(KeyCode key, Command command) {
        keyBindings.put(key, command);
    }
    
    public void unbindKey(KeyCode key) {
        keyBindings.remove(key);
    }
    
    public Command getCommand(KeyCode key) {
        return keyBindings.get(key);
    }
    
    
    public void handleInput(KeyEvent event) {
        Command command = keyBindings.get(event.getCode());
        if (command != null) {
            command.execute();
        }
    }
    
    public void clearBindings() {
        keyBindings.clear();
    }
}
