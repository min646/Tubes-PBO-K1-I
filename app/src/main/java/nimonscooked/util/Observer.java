package nimonscooked.util;


/**
 * Observer Pattern - Observer interface
 */
public interface Observer {
    /**
     * Called when the observed object changes
     * 
     * @param o The observable object
     * @param arg Additional argument (event type, data, etc)
     */
    void update(Observable o, Object arg);
}




