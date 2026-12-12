package it.studyhub.bean;

/**
 * Bean di output per il caso d'uso Valida Check-In.
 */
public record CheckInBean(
        String codiceUnivoco,
        String nominativoStudente,
        String codicePostazione,
        String fasciaOraria,
        String stato,
        boolean accessoValidato) {
}
