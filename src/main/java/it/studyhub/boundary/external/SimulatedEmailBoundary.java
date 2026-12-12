package it.studyhub.boundary.external;

import it.studyhub.bean.NotificaEmailBean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Implementazione simulata di {@link APIEmailBoundary} con coda di recupero
 * per gestire l'indisponibilita' temporanea del servizio email (estensione 11a).
 */
public class SimulatedEmailBoundary implements APIEmailBoundary {

    private final AtomicBoolean servizioDisponibile = new AtomicBoolean(true);
    private final List<NotificaEmailBean> notificheInviate = new CopyOnWriteArrayList<>();
    private final List<NotificaEmailBean> codaNotifiche = new CopyOnWriteArrayList<>();

    @Override
    public boolean inviaConfermaPrenotazione(NotificaEmailBean bean) {
        return inviaONega(bean);
    }

    @Override
    public boolean inviaNotificaCancellazione(NotificaEmailBean bean) {
        return inviaONega(bean);
    }

    @Override
    public boolean inviaAvvisoGlobale(NotificaEmailBean bean) {
        return inviaONega(bean);
    }

    @Override
    public void accodaNotificaEmail(NotificaEmailBean bean) {
        Objects.requireNonNull(bean, "La notifica email da accodare non puo' essere null");
        codaNotifiche.add(bean);
    }

    @Override
    public List<NotificaEmailBean> getNotificheInviate() {
        return Collections.unmodifiableList(notificheInviate);
    }

    @Override
    public List<NotificaEmailBean> getCodaNotifiche() {
        return Collections.unmodifiableList(codaNotifiche);
    }

    public void setServizioDisponibile(boolean disponibile) {
        this.servizioDisponibile.set(disponibile);
    }

    public boolean isServizioDisponibile() {
        return servizioDisponibile.get();
    }

    /**
     * Tenta il reinvio di tutte le notifiche accodate quando il servizio torna disponibile.
     *
     * @return numero di notifiche inviate con successo dalla coda
     */
    public int ritentaInvioCoda() {
        if (!servizioDisponibile.get() || codaNotifiche.isEmpty()) {
            return 0;
        }
        List<NotificaEmailBean> pendenti = new ArrayList<>(codaNotifiche);
        codaNotifiche.clear();
        int inviate = 0;
        for (NotificaEmailBean notifica : pendenti) {
            if (inviaONega(notifica)) {
                inviate++;
            } else {
                codaNotifiche.add(notifica);
            }
        }
        return inviate;
    }

    private boolean inviaONega(NotificaEmailBean bean) {
        Objects.requireNonNull(bean, "La notifica email non puo' essere null");
        if (!servizioDisponibile.get()) {
            return false;
        }
        notificheInviate.add(bean);
        return true;
    }
}
