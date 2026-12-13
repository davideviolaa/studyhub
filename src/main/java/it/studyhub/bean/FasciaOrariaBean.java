package it.studyhub.bean;

import java.time.LocalTime;

public record FasciaOrariaBean(
        LocalTime oraInizio,
        LocalTime oraFine,
        double coefficienteTariffa) {
}
