package nimonscooked.controller;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import nimonscooked.controller.command.Command;

/**
 * Handles keyboard input and maps to commands (Command Pattern).
 */
public class InputHandler {
    private final Map<KeyCode, Command> keyBindings;

    public InputHandler() {
        this.keyBindings = new HashMap<>();
        loadDefaultBindings();
    }

    /**
     * Load default key bindings. StageController will set these at runtime.
     */
    public void loadDefaultBindings() {
        // W, A, S, D - Movement
        // C - Pickup/Drop
        // V - Interact
        // TAB - Switch Chef
        // ESC - Pause
    }

    /** Bind a key to a command. */
    public void bindKey(KeyCode key, Command command) {
        keyBindings.put(key, command);
    }

    /** Unbind a key. */
    public void unbindKey(KeyCode key) {
        keyBindings.remove(key);
    }

    /** Get command for a key. */
    public Command getCommand(KeyCode key) {
        return keyBindings.get(key);
    }

    /** Handle input event by executing the bound command. */
    public void handleInput(KeyEvent event) {
        Command command = keyBindings.get(event.getCode());
        if (command != null) {
            command.execute();
        }
    }

    /** Clear all bindings. */
    public void clearBindings() {
        keyBindings.clear();
    }
}

