package it.studyhub.boundary.external;

import it.studyhub.bean.NotificaEmailBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.exception.PagamentoException;
import it.studyhub.observer.EmailNotificaObserver;
import it.studyhub.observer.EventoPrenotazione;
import it.studyhub.observer.GestoreMonitorObserver;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.observer.TipoEvento;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' per le Boundary esterne simulate (Pagamento/Email) e i ConcreteObserver (DP5).
 *
 * @author Davide Viola
 */
class ExternalBoundariesAndObserversTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String CODICE_PREN = "SH-TEST0001";

    @AfterEach
    void tearDown() {
        PrenotazioneEventManager.getInstance().reset();
    }

    @Test
    void simulatedPagamentoBoundaryGestisceSuccessiRifiutiEStorni() throws PagamentoException {
        SimulatedPagamentoBoundary gateway = new SimulatedPagamentoBoundary();
        PagamentoBean valido = new PagamentoBean("BOZZA-1", 10.0, "CARTA", "TOK-OK");
        assertTrue(gateway.elaboraPagamento(valido));
        assertEquals(1, gateway.getPagamentiElaborati().size());

        PagamentoBean cartaRifiutata = new PagamentoBean("BOZZA-2", 10.0, "RIFIUTATA", "TOK-1");
        PagamentoBean tokenFail = new PagamentoBean("BOZZA-3", 10.0, "CARTA", "FAIL-99");
        PagamentoBean invalido = new PagamentoBean("", 10.0, "CARTA", "TOK-2");
        assertThrows(PagamentoException.class, () -> gateway.elaboraPagamento(null));
        assertThrows(PagamentoException.class, () -> gateway.elaboraPagamento(cartaRifiutata));
        assertThrows(PagamentoException.class, () -> gateway.elaboraPagamento(tokenFail));
        assertThrows(PagamentoException.class, () -> gateway.elaboraPagamento(invalido));

        assertTrue(gateway.elaboraStorno(valido));
        assertEquals(1, gateway.getStorniElaborati().size());

        gateway.setForzaRifiuto(true);
        assertThrows(PagamentoException.class, () -> gateway.elaboraPagamento(valido));
        assertThrows(PagamentoException.class, () -> gateway.elaboraStorno(valido));
    }

    @Test
    void simulatedEmailBoundaryAccodaERitentaInvioAlRipristino() {
        SimulatedEmailBoundary email = new SimulatedEmailBoundary();
        NotificaEmailBean notifica = new NotificaEmailBean(EMAIL_MARIO, "Conferma", "Testo", CODICE_PREN);

        assertTrue(email.isServizioDisponibile());
        assertTrue(email.inviaConfermaPrenotazione(notifica));
        assertTrue(email.inviaNotificaCancellazione(notifica));
        assertTrue(email.inviaAvvisoGlobale(notifica));
        assertEquals(3, email.getNotificheInviate().size());

        email.setServizioDisponibile(false);
        assertFalse(email.inviaConfermaPrenotazione(notifica));
        email.accodaNotificaEmail(notifica);
        assertEquals(1, email.getCodaNotifiche().size());
        assertEquals(0, email.ritentaInvioCoda());

        email.setServizioDisponibile(true);
        assertEquals(1, email.ritentaInvioCoda());
        assertTrue(email.getCodaNotifiche().isEmpty());
        assertEquals(4, email.getNotificheInviate().size());
    }

    @Test
    void concreteObserversReagisconoAgliEventiPrenotazioneEAccodanoSeEmailOffline() {
        PrenotazioneEventManager manager = PrenotazioneEventManager.getInstance();
        SimulatedEmailBoundary email = new SimulatedEmailBoundary();
        EmailNotificaObserver emailObserver = new EmailNotificaObserver(manager, email);
        List<EventoPrenotazione> dashboardFeed = new ArrayList<>();
        GestoreMonitorObserver gestoreObserver = new GestoreMonitorObserver(manager, dashboardFeed::add);

        manager.attach(emailObserver);
        manager.attach(gestoreObserver);

        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        EventoPrenotazione creata = new EventoPrenotazione(
                CODICE_PREN, "AULA-TV1", EMAIL_MARIO, TipoEvento.PRENOTAZIONE_CREATA, 9.0, now);
        manager.pubblicaEvento(creata);

        assertFalse(emailObserver.isUltimaNotificaAccodata());
        assertEquals(1, email.getNotificheInviate().size());
        assertEquals(creata, gestoreObserver.getUltimoStato());
        assertEquals(1, dashboardFeed.size());

        email.setServizioDisponibile(false);
        EventoPrenotazione cancellata = new EventoPrenotazione(
                CODICE_PREN, "AULA-TV1", EMAIL_MARIO, TipoEvento.PRENOTAZIONE_CANCELLATA, 9.0, now);
        manager.pubblicaEvento(cancellata);

        assertTrue(emailObserver.isUltimaNotificaAccodata());
        assertEquals(1, email.getCodaNotifiche().size());

        EventoPrenotazione checkIn = new EventoPrenotazione(
                CODICE_PREN, "AULA-TV1", EMAIL_MARIO, TipoEvento.CHECKIN_VALIDATO, 9.0, now);
        manager.pubblicaEvento(checkIn);
        assertEquals(1, email.getCodaNotifiche().size());
        assertEquals(3, gestoreObserver.getEventiRicevuti().size());
    }
}
