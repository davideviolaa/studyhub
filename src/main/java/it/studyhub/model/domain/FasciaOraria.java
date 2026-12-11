package it.studyhub.model.domain;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta una fascia oraria prenotabile di un'aula studio.
 */
public class FasciaOraria {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private double coefficienteTariffa;

    public FasciaOraria(LocalTime oraInizio, LocalTime oraFine, double coefficienteTariffa) {
        Objects.requireNonNull(oraInizio, "L'ora di inizio non puo' essere null");
        Objects.requireNonNull(oraFine, "L'ora di fine non puo' essere null");
        if (!oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException("L'ora di fine deve essere successiva all'ora di inizio");
        }
        if (coefficienteTariffa <= 0.0) {
            throw new IllegalArgumentException("Il coefficiente tariffa deve essere positivo");
        }
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.coefficienteTariffa = coefficienteTariffa;
    }

    public FasciaOraria(LocalTime oraInizio, LocalTime oraFine) {
        this(oraInizio, oraFine, 1.0);
    }

    public int calcolaDurataOre() {
        long minuti = Duration.between(oraInizio, oraFine).toMinutes();
        return (int) Math.max(1L, Math.round(minuti / 60.0));
    }

    public boolean includeOrario(LocalTime orario) {
        if (orario == null) {
            return false;
        }
        return !orario.isBefore(oraInizio) && !orario.isAfter(oraFine);
    }

    public String formattaIntervallo() {
        return oraInizio.format(TIME_FORMAT) + " - " + oraFine.format(TIME_FORMAT);
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public double getCoefficienteTariffa() {
        return coefficienteTariffa;
    }

    public void setCoefficienteTariffa(double coefficienteTariffa) {
        if (coefficienteTariffa <= 0.0) {
            throw new IllegalArgumentException("Il coefficiente tariffa deve essere positivo");
        }
        this.coefficienteTariffa = coefficienteTariffa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FasciaOraria that)) {
            return false;
        }
        return Objects.equals(oraInizio, that.oraInizio) && Objects.equals(oraFine, that.oraFine);
    }

    @Override
    public int hashCode() {
        return Objects.hash(oraInizio, oraFine);
    }

    @Override
    public String toString() {
        return formattaIntervallo();
    }
}
