package it.studyhub.observer;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * ConcreteSubject Singleton del Design Pattern GoF Observer (modello Pull thread-safe).
 * Consente la notifica attiva disaccoppiata verso la dashboard del Gestore e il
 * servizio Email senza accoppiare i Controller alle Boundary di altri attori.
 */
public final class PrenotazioneEventManager extends Subject {

    private final AtomicReference<EventoPrenotazione> ultimoEvento = new AtomicReference<>();

    private static final class Holder {
        private static final PrenotazioneEventManager INSTANCE = new PrenotazioneEventManager();
    }

    private PrenotazioneEventManager() {
        // Costruttore privato per il pattern Singleton
    }

    public static PrenotazioneEventManager getInstance() {
        return Holder.INSTANCE;
    }

    public EventoPrenotazione getState() {
        return ultimoEvento.get();
    }

    public synchronized void pubblicaEvento(EventoPrenotazione evento) {
        ultimoEvento.set(Objects.requireNonNull(evento, "L'evento da pubblicare non puo' essere null"));
        notifyObservers();
    }

    public synchronized void reset() {
        ultimoEvento.set(null);
        clearObservers();
    }
}
