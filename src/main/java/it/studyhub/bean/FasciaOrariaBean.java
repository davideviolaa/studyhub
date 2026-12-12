package it.studyhub.bean;

import java.time.LocalTime;

/**
 * Bean dati per una fascia oraria associata a un'aula studio.
 */
public record FasciaOrariaBean(
        LocalTime oraInizio,
        LocalTime oraFine,
        double coefficienteTariffa) {
}
