package it.studyhub.bean;

public record CheckInBean(
        String codiceUnivoco,
        String nominativoStudente,
        String codicePostazione,
        String fasciaOraria,
        String stato,
        boolean accessoValidato) {
}
