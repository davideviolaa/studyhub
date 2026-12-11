package it.studyhub.model.domain;

import it.studyhub.model.domain.enumerations.TipoTariffaServizio;

import java.util.Locale;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta una dotazione o servizio extra prenotabile in un'aula studio.
 */
public class ServizioExtra {

    private final String codiceServizio;
    private String nome;
    private String descrizione;
    private double costoUnitario;
    private TipoTariffaServizio tipoTariffa;
    private boolean disponibile;

    public ServizioExtra(String codiceServizio, String nome, String descrizione,
                         double costoUnitario, TipoTariffaServizio tipoTariffa, boolean disponibile) {
        this.codiceServizio = Objects.requireNonNull(codiceServizio, "Il codice servizio non puo' essere null").trim();
        this.nome = Objects.requireNonNull(nome, "Il nome del servizio non puo' essere null").trim();
        this.descrizione = descrizione != null ? descrizione.trim() : "";
        if (costoUnitario < 0.0) {
            throw new IllegalArgumentException("Il costo unitario non puo' essere negativo");
        }
        this.costoUnitario = arrotondaEuro(costoUnitario);
        this.tipoTariffa = Objects.requireNonNull(tipoTariffa, "Il tipo tariffa non puo' essere null");
        this.disponibile = disponibile;
    }

    public ServizioExtra(String codiceServizio, String nome, String descrizione,
                         double costoUnitario, TipoTariffaServizio tipoTariffa) {
        this(codiceServizio, nome, descrizione, costoUnitario, tipoTariffa, true);
    }

    public double calcolaCosto() {
        return costoUnitario;
    }

    public double calcolaCostoPerDurata(int durataOre) {
        if (durataOre <= 0) {
            throw new IllegalArgumentException("La durata in ore deve essere positiva");
        }
        if (isTariffaOraria()) {
            return arrotondaEuro(costoUnitario * durataOre);
        }
        return costoUnitario;
    }

    public boolean isTariffaOraria() {
        return tipoTariffa == TipoTariffaServizio.ORARIA;
    }

    public boolean isDisponibile() {
        return disponibile;
    }

    public void aggiornaDisponibilita(boolean stato) {
        this.disponibile = stato;
    }

    public void aggiornaDettagli(String nuovoNome, String nuovaDescrizione,
                                 double nuovoCosto, TipoTariffaServizio nuovoTipoTariffa) {
        if (nuovoCosto < 0.0) {
            throw new IllegalArgumentException("Il costo unitario non puo' essere negativo");
        }
        this.nome = Objects.requireNonNull(nuovoNome, "Il nome non puo' essere null").trim();
        this.descrizione = nuovaDescrizione != null ? nuovaDescrizione.trim() : "";
        this.costoUnitario = arrotondaEuro(nuovoCosto);
        this.tipoTariffa = Objects.requireNonNull(nuovoTipoTariffa, "Il tipo tariffa non puo' essere null");
    }

    private static double arrotondaEuro(double valore) {
        return Math.round(valore * 100.0) / 100.0;
    }

    public String getCodiceServizio() {
        return codiceServizio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public TipoTariffaServizio getTipoTariffa() {
        return tipoTariffa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServizioExtra that)) {
            return false;
        }
        return codiceServizio.equalsIgnoreCase(that.codiceServizio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codiceServizio.toUpperCase(Locale.ROOT));
    }
}
