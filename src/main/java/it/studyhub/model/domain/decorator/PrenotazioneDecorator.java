package it.studyhub.model.domain.decorator;

import java.util.Objects;

/**
 * Decorator astratto del Design Pattern GoF Decorator per PrenotazioneComponent.
 */
public abstract class PrenotazioneDecorator implements PrenotazioneComponent {

    protected final PrenotazioneComponent component;

    protected PrenotazioneDecorator(PrenotazioneComponent component) {
        this.component = Objects.requireNonNull(component, "Il componente da decorare non puo' essere null");
    }

    @Override
    public double calcolaImporto() {
        return component.calcolaImporto();
    }

    @Override
    public String getDescrizione() {
        return component.getDescrizione();
    }

    protected static double arrotondaEuro(double valore) {
        return Math.round(valore * 100.0) / 100.0;
    }
}
