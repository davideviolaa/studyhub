package it.studyhub.bean;

public record NotificaEmailBean(
        String destinatarioEmail,
        String oggetto,
        String corpoMessaggio,
        String codiceRiferimento) {
}
