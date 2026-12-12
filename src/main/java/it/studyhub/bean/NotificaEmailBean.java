package it.studyhub.bean;

/**
 * Bean dati per le notifiche email inviate o accodate verso API Email.
 */
public record NotificaEmailBean(
        String destinatarioEmail,
        String oggetto,
        String corpoMessaggio,
        String codiceRiferimento) {
}
