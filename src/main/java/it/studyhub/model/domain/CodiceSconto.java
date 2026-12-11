package it.studyhub.model.domain;

import it.studyhub.model.domain.enumerations.TipoSconto;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta un codice promozionale o una convenzione universitaria.
 */
public class CodiceSconto {

    private static final double MAX_PERCENTUALE = 100.0;

    private final String codice;
    private final String tipologia;
    private final TipoSconto tipoSconto;
    private final double valoreSconto;
    private final String universitaConvenzionata;
    private final LocalDate dataScadenza;
    private boolean utilizzabile;

    public CodiceSconto(String codice, String tipologia, TipoSconto tipoSconto, double valoreSconto,
                        String universitaConvenzionata, LocalDate dataScadenza, boolean utilizzabile) {
        this.codice = Objects.requireNonNull(codice, "Il codice sconto non puo' essere null")
                .trim().toUpperCase(Locale.ROOT);
        this.tipologia = tipologia != null ? tipologia.trim() : "";
        this.tipoSconto = Objects.requireNonNull(tipoSconto, "Il tipo sconto non puo' essere null");
        validaValoreSconto(tipoSconto, valoreSconto);
        this.valoreSconto = arrotondaEuro(valoreSconto);
        this.universitaConvenzionata = (universitaConvenzionata == null || universitaConvenzionata.isBlank())
                ? null
                : universitaConvenzionata.trim();
        this.dataScadenza = Objects.requireNonNull(dataScadenza, "La data di scadenza non puo' essere null");
        this.utilizzabile = utilizzabile;
    }

    private static void validaValoreSconto(TipoSconto tipo, double valore) {
        if (valore <= 0.0) {
            throw new IllegalArgumentException("Il valore dello sconto deve essere positivo");
        }
        if (tipo == TipoSconto.PERCENTUALE && valore > MAX_PERCENTUALE) {
            throw new IllegalArgumentException("Uno sconto percentuale non puo' superare il 100%");
        }
    }

    public boolean isValidoPer(LocalDate dataCorrente, Studente studente) {
        if (!utilizzabile || dataCorrente == null || studente == null) {
            return false;
        }
        if (dataCorrente.isAfter(dataScadenza)) {
            return false;
        }
        return universitaConvenzionata == null || studente.verificaConvenzione(universitaConvenzionata);
    }

    public double calcolaRiduzione(double importo) {
        if (importo <= 0.0) {
            return 0.0;
        }
        double riduzione = (tipoSconto == TipoSconto.PERCENTUALE)
                ? importo * (valoreSconto / MAX_PERCENTUALE)
                : valoreSconto;
        return arrotondaEuro(Math.clamp(riduzione, 0.0, importo));
    }

    public void segnaComeUtilizzato() {
        this.utilizzabile = false;
    }

    private static double arrotondaEuro(double valore) {
        return Math.round(valore * 100.0) / 100.0;
    }

    public String getCodice() {
        return codice;
    }

    public String getTipologia() {
        return tipologia;
    }

    public TipoSconto getTipoSconto() {
        return tipoSconto;
    }

    public double getValoreSconto() {
        return valoreSconto;
    }

    public String getUniversitaConvenzionata() {
        return universitaConvenzionata;
    }

    public LocalDate getDataScadenza() {
        return dataScadenza;
    }

    public boolean isUtilizzabile() {
        return utilizzabile;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CodiceSconto that)) {
            return false;
        }
        return Objects.equals(codice, that.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
}
