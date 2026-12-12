package it.studyhub.boundary.external;

import it.studyhub.bean.NotificaEmailBean;

import java.util.List;

/**
 * Boundary verso il sistema esterno API Email per l'invio di conferme,
 * cancellazioni, comunicazioni globali e accodamento in caso di indisponibilita'.
 */
public interface APIEmailBoundary {

    boolean inviaConfermaPrenotazione(NotificaEmailBean bean);

    boolean inviaNotificaCancellazione(NotificaEmailBean bean);

    boolean inviaAvvisoGlobale(NotificaEmailBean bean);

    void accodaNotificaEmail(NotificaEmailBean bean);

    List<NotificaEmailBean> getNotificheInviate();

    List<NotificaEmailBean> getCodaNotifiche();
}
