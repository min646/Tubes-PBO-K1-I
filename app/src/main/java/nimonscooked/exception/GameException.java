package nimonscooked.exception;


/**
 * General game exception
 */
public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }
    
    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}





