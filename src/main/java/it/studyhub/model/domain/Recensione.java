package it.studyhub.model.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta la recensione di uno Studente su un'aula studio fruita.
 */
public class Recensione {

    public static final int PUNTEGGIO_MIN = 1;
    public static final int PUNTEGGIO_MAX = 5;

    private final int punteggio;
    private final String commento;
    private final LocalDate dataPubblicazione;
    private final Studente studente;
    private final AulaStudio aulaStudio;
    private final Prenotazione prenotazione;

    public Recensione(int punteggio, String commento, LocalDate dataPubblicazione,
                      Studente studente, AulaStudio aulaStudio, Prenotazione prenotazione) {
        this.punteggio = punteggio;
        this.commento = commento != null ? commento.trim() : "";
        this.dataPubblicazione = Objects.requireNonNull(dataPubblicazione, "La data pubblicazione non puo' essere null");
        this.studente = Objects.requireNonNull(studente, "Lo studente non puo' essere null");
        this.aulaStudio = Objects.requireNonNull(aulaStudio, "L'aula studio non puo' essere null");
        this.prenotazione = Objects.requireNonNull(prenotazione, "La prenotazione non puo' essere null");
    }

    public boolean validaPunteggio() {
        return punteggio >= PUNTEGGIO_MIN && punteggio <= PUNTEGGIO_MAX;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public String getCommento() {
        return commento;
    }

    public LocalDate getDataPubblicazione() {
        return dataPubblicazione;
    }

    public Studente getStudente() {
        return studente;
    }

    public AulaStudio getAulaStudio() {
        return aulaStudio;
    }

    public Prenotazione getPrenotazione() {
        return prenotazione;
    }
}
