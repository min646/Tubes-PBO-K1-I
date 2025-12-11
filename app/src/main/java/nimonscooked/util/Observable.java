package nimonscooked.util;


/**
 * Observer Pattern - Observable interface
 */
public interface Observable {
    /**
     * Add an observer
     */
    void addObserver(Observer o);
    
    /**
     * Remove an observer
     */
    void removeObserver(Observer o);
    
    /**
     * Notify all observers of a change
     */
    void notifyObservers(Object arg);
}




