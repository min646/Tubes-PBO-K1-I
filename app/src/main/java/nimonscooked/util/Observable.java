package nimonscooked.util;

public interface Observable {
    void addObserver(Observer o);
    
    void removeObserver(Observer o);

    void notifyObservers(Object arg);
}
