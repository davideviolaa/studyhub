package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.ServizioExtra;

import java.util.Objects;

/**
 * ConcreteDecorator che aggiunge un servizio extra a tariffa oraria moltiplicato per la durata della fascia.
 */
public class ServizioExtraOrarioDecorator extends PrenotazioneDecorator {

    private final ServizioExtra servizio;
    private final int durataOre;

    public ServizioExtraOrarioDecorator(PrenotazioneComponent component, ServizioExtra servizio, int durataOre) {
        Objects.requireNonNull(servizio, "Il servizio extra non puo' essere null");
        if (durataOre <= 0) {
            throw new IllegalArgumentException("La durata in ore deve essere positiva");
        }
        super(component);
        this.servizio = servizio;
        this.durataOre = durataOre;
    }

    @Override
    public double calcolaImporto() {
        return arrotondaEuro(super.calcolaImporto() + servizio.calcolaCostoPerDurata(durataOre));
    }

    @Override
    public String getDescrizione() {
        return super.getDescrizione() + " + " + servizio.getNome() + " (" + durataOre + "h)";
    }
}
