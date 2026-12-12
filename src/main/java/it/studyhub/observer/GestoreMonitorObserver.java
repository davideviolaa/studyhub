package it.studyhub.observer;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * ConcreteObserver (DP5) che realizza la notifica attiva multi-attore verso la
 * dashboard del Gestore (UC Monitora Prenotazioni) senza accoppiare i Controller
 * Studente alle Boundary del Gestore.
 */
public class GestoreMonitorObserver implements Observer {

    private final PrenotazioneEventManager subject;
    private final AtomicReference<EventoPrenotazione> ultimoStato = new AtomicReference<>();
    private final List<EventoPrenotazione> eventiRicevuti = new CopyOnWriteArrayList<>();
    private final Consumer<EventoPrenotazione> dashboardCallback;

    public GestoreMonitorObserver(PrenotazioneEventManager subject) {
        this(subject, null);
    }

    public GestoreMonitorObserver(PrenotazioneEventManager subject, Consumer<EventoPrenotazione> dashboardCallback) {
        this.subject = Objects.requireNonNull(subject, "Il subject PrenotazioneEventManager non puo' essere null");
        this.dashboardCallback = dashboardCallback;
    }

    @Override
    public void update() {
        EventoPrenotazione evento = subject.getState();
        if (evento == null) {
            return;
        }
        ultimoStato.set(evento);
        eventiRicevuti.add(evento);
        aggiornaDashboardGestore(evento);
    }

    public EventoPrenotazione getUltimoStato() {
        return ultimoStato.get();
    }

    public List<EventoPrenotazione> getEventiRicevuti() {
        return Collections.unmodifiableList(eventiRicevuti);
    }

    private void aggiornaDashboardGestore(EventoPrenotazione evento) {
        if (dashboardCallback != null) {
            dashboardCallback.accept(evento);
        }
    }
}
