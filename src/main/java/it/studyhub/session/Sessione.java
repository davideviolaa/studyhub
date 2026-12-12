package it.studyhub.session;

import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Utente;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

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
    private final AtomicReference<Prenotazione> bozzaPrenotazione;

    Sessione(String sessionId, Utente utente, LocalDateTime dataCreazione) {
        this.sessionId = Objects.requireNonNull(sessionId, "Il sessionId non puo' essere null");
        this.utente = Objects.requireNonNull(utente, "L'utente della sessione non puo' essere null");
        this.dataCreazione = Objects.requireNonNull(dataCreazione, "La data creazione non puo' essere null");
        this.valida = new AtomicBoolean(true);
        this.bozzaPrenotazione = new AtomicReference<>();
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

    public Prenotazione getBozzaPrenotazione() {
        return bozzaPrenotazione.get();
    }

    public void setBozzaPrenotazione(Prenotazione bozza) {
        this.bozzaPrenotazione.set(bozza);
    }

    public void pulisciBozzaPrenotazione() {
        this.bozzaPrenotazione.set(null);
    }

    void invalida() {
        this.valida.set(false);
        this.bozzaPrenotazione.set(null);
    }
}
