package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.ServizioExtra;

import java.util.Objects;

/**
 * ConcreteDecorator che aggiunge un servizio extra a tariffa fissa (una tantum per sessione).
 */
public class ServizioExtraFissoDecorator extends PrenotazioneDecorator {

    private final ServizioExtra servizio;

    public ServizioExtraFissoDecorator(PrenotazioneComponent component, ServizioExtra servizio) {
        Objects.requireNonNull(servizio, "Il servizio extra non puo' essere null");
        super(component);
        this.servizio = servizio;
    }

    @Override
    public double calcolaImporto() {
        return arrotondaEuro(super.calcolaImporto() + servizio.calcolaCosto());
    }

    @Override
    public String getDescrizione() {
        return super.getDescrizione() + " + " + servizio.getNome();
    }
}
