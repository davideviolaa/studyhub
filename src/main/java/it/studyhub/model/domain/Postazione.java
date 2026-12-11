package it.studyhub.model.domain;

import it.studyhub.model.domain.enumerations.StatoPostazione;

import java.util.Locale;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta una singola postazione individuale in un'aula studio.
 */
public class Postazione {

    private final String codicePostazione;
    private String zona;
    private String dotazioneBase;
    private StatoPostazione stato;

    public Postazione(String codicePostazione, String zona, String dotazioneBase, StatoPostazione stato) {
        this.codicePostazione = Objects.requireNonNull(codicePostazione, "Il codice postazione non puo' essere null").trim();
        this.zona = zona != null ? zona.trim() : "";
        this.dotazioneBase = dotazioneBase != null ? dotazioneBase.trim() : "";
        this.stato = Objects.requireNonNull(stato, "Lo stato della postazione non puo' essere null");
    }

    public Postazione(String codicePostazione, String zona, String dotazioneBase) {
        this(codicePostazione, zona, dotazioneBase, StatoPostazione.DISPONIBILE);
    }

    public boolean isDisponibile() {
        return stato == StatoPostazione.DISPONIBILE;
    }

    public String getDescrizionePostazione() {
        if (dotazioneBase.isEmpty()) {
            return codicePostazione + " (" + zona + ")";
        }
        return codicePostazione + " (" + zona + " - " + dotazioneBase + ")";
    }

    public void cambiaStato(StatoPostazione nuovoStato) {
        this.stato = Objects.requireNonNull(nuovoStato, "Il nuovo stato non puo' essere null");
    }

    public void aggiornaDettagli(String nuovaZona, String nuovaDotazioneBase) {
        this.zona = nuovaZona != null ? nuovaZona.trim() : "";
        this.dotazioneBase = nuovaDotazioneBase != null ? nuovaDotazioneBase.trim() : "";
    }

    public String getCodicePostazione() {
        return codicePostazione;
    }

    public String getZona() {
        return zona;
    }

    public String getDotazioneBase() {
        return dotazioneBase;
    }

    public StatoPostazione getStato() {
        return stato;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Postazione that)) {
            return false;
        }
        return codicePostazione.equalsIgnoreCase(that.codicePostazione);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codicePostazione.toUpperCase(Locale.ROOT));
    }
}
