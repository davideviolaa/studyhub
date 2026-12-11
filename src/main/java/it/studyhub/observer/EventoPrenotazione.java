package it.studyhub.observer;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Payload immutabile degli eventi di prenotazione scambiato tra Subject e Observer
 * nel modello Pull thread-safe (Design Pattern GoF Observer).
 */
public record EventoPrenotazione(
        String codicePrenotazione,
        String codiceAula,
        String emailStudente,
        TipoEvento tipoEvento,
        double importo,
        LocalDateTime timestamp) {

    public EventoPrenotazione {
        Objects.requireNonNull(codicePrenotazione, "Il codice prenotazione non puo' essere null");
        Objects.requireNonNull(codiceAula, "Il codice aula non puo' essere null");
        Objects.requireNonNull(emailStudente, "L'email studente non puo' essere null");
        Objects.requireNonNull(tipoEvento, "Il tipo evento non puo' essere null");
        Objects.requireNonNull(timestamp, "Il timestamp non puo' essere null");
        importo = Math.round(importo * 100.0) / 100.0;
    }
}
