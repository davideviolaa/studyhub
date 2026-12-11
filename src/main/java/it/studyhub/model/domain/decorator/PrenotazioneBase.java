package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.Prenotazione;

import java.util.Objects;

/**
 * ConcreteComponent del Design Pattern Decorator: rappresenta la prenotazione base
 * priva di servizi extra e codici sconto.
 */
public class PrenotazioneBase implements PrenotazioneComponent {

    private final Prenotazione prenotazione;

    public PrenotazioneBase(Prenotazione prenotazione) {
        this.prenotazione = Objects.requireNonNull(prenotazione, "La prenotazione base non puo' essere null");
    }

    @Override
    public double calcolaImporto() {
        return prenotazione.calcolaImportoBase();
    }

    @Override
    public String getDescrizione() {
        return "Postazione " + prenotazione.getPostazione().getCodicePostazione()
                + " presso " + prenotazione.getAulaStudio().getNome()
                + " (" + prenotazione.getFasciaOraria().formattaIntervallo() + ")";
    }
}
