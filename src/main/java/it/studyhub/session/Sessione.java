package it.studyhub.session;

import it.studyhub.model.domain.Utente;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Rappresenta una singola sessione applicativa autenticata (NON Singleton:
 * ogni utente autenticato possiede la propria istanza di Sessione, gestita
 * dal Singleton SessionManager).
 */
public final class Sessione {

    private final String sessionId;
    private final Utente utente;
    private final LocalDateTime dataCreazione;
    private final AtomicBoolean valida;

    Sessione(String sessionId, Utente utente, LocalDateTime dataCreazione) {
        this.sessionId = Objects.requireNonNull(sessionId, "Il sessionId non puo' essere null");
        this.utente = Objects.requireNonNull(utente, "L'utente della sessione non puo' essere null");
        this.dataCreazione = Objects.requireNonNull(dataCreazione, "La data creazione non puo' essere null");
        this.valida = new AtomicBoolean(true);
    }

    public String getSessionId() {
        return sessionId;
    }

    public Utente getUtente() {
        return utente;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public boolean isValida() {
        return valida.get() && utente.isAttivo();
    }

    void invalida() {
        this.valida.set(false);
    }
}
