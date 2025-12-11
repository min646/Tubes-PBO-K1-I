package nimonscooked.controller.command;


/**
 * Command Pattern Interface
 * Digunakan untuk encapsulate action yang bisa di-undo
 */
public interface Command {
    /**
     * Execute the command
     */
    void execute();
}




