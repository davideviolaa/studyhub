package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.Prenotazione;

import java.util.Objects;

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
