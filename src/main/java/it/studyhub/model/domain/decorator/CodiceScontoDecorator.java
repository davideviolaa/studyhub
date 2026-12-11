package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.CodiceSconto;

import java.util.Objects;

/**
 * ConcreteDecorator che applica un codice sconto (percentuale o importo fisso)
 * al subtotale corrente garantendo un importo finale non negativo.
 */
public class CodiceScontoDecorator extends PrenotazioneDecorator {

    private final CodiceSconto codiceSconto;

    public CodiceScontoDecorator(PrenotazioneComponent component, CodiceSconto codiceSconto) {
        Objects.requireNonNull(codiceSconto, "Il codice sconto non puo' essere null");
        super(component);
        this.codiceSconto = codiceSconto;
    }

    @Override
    public double calcolaImporto() {
        return applicaRiduzione(super.calcolaImporto());
    }

    private double applicaRiduzione(double subtotale) {
        double riduzione = codiceSconto.calcolaRiduzione(subtotale);
        return arrotondaEuro(Math.max(0.0, subtotale - riduzione));
    }

    @Override
    public String getDescrizione() {
        return super.getDescrizione() + " - Sconto " + codiceSconto.getCodice();
    }
}
