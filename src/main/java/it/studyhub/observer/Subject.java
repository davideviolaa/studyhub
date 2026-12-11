package it.studyhub.observer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Classe astratta Subject del Design Pattern GoF Observer, implementata in modo
 * thread-safe tramite {@link CopyOnWriteArrayList}.
 */
public abstract class Subject {

    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    public void attach(Observer observer) {
        Objects.requireNonNull(observer, "L'observer non puo' essere null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(Observer observer) {
        if (observer != null) {
            observers.remove(observer);
        }
    }

    protected void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }

    protected void clearObservers() {
        observers.clear();
    }
}
