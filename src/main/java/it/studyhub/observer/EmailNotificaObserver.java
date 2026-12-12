package it.studyhub.observer;

import it.studyhub.bean.NotificaEmailBean;
import it.studyhub.boundary.external.APIEmailBoundary;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ConcreteObserver (DP5) che reagisce agli eventi di prenotazione inviando
 * notifiche email tramite {@link APIEmailBoundary} o accodandole in caso
 * di indisponibilita' del servizio esterno (estensione 11a).
 */
public class EmailNotificaObserver implements Observer {

    private final PrenotazioneEventManager subject;
    private final APIEmailBoundary emailBoundary;
    private final AtomicBoolean ultimaNotificaAccodata = new AtomicBoolean(false);

    public EmailNotificaObserver(PrenotazioneEventManager subject, APIEmailBoundary emailBoundary) {
        this.subject = Objects.requireNonNull(subject, "Il subject PrenotazioneEventManager non puo' essere null");
        this.emailBoundary = Objects.requireNonNull(emailBoundary, "APIEmailBoundary non puo' essere null");
    }

    @Override
    public void update() {
        EventoPrenotazione evento = subject.getState();
        if (evento == null || evento.tipoEvento() == TipoEvento.CHECKIN_VALIDATO) {
            return;
        }
        NotificaEmailBean notifica = preparaNotificaEmail(evento);
        boolean inviata = evento.tipoEvento() == TipoEvento.PRENOTAZIONE_CREATA
                ? emailBoundary.inviaConfermaPrenotazione(notifica)
                : emailBoundary.inviaNotificaCancellazione(notifica);

        if (inviata) {
            ultimaNotificaAccodata.set(false);
        } else {
            accodaNotificaSeNonDisponibile(notifica);
        }
    }

    public boolean isUltimaNotificaAccodata() {
        return ultimaNotificaAccodata.get();
    }

    private static NotificaEmailBean preparaNotificaEmail(EventoPrenotazione evento) {
        String importoFormattato = String.format(Locale.ROOT, "%.2f", evento.importo());
        if (evento.tipoEvento() == TipoEvento.PRENOTAZIONE_CREATA) {
            return new NotificaEmailBean(
                    evento.emailStudente(),
                    "Conferma prenotazione StudyHub " + evento.codicePrenotazione(),
                    "Prenotazione confermata per l'aula " + evento.codiceAula()
                            + ". Codice di accesso: " + evento.codicePrenotazione()
                            + " (Importo: EUR " + importoFormattato + ").",
                    evento.codicePrenotazione()
            );
        }
        return new NotificaEmailBean(
                evento.emailStudente(),
                "Cancellazione prenotazione StudyHub " + evento.codicePrenotazione(),
                "La prenotazione " + evento.codicePrenotazione() + " presso l'aula " + evento.codiceAula()
                        + " e' stata annullata (Importo stornato: EUR " + importoFormattato + ").",
                evento.codicePrenotazione()
        );
    }

    private void accodaNotificaSeNonDisponibile(NotificaEmailBean notifica) {
        emailBoundary.accodaNotificaEmail(notifica);
        ultimaNotificaAccodata.set(true);
    }
}
