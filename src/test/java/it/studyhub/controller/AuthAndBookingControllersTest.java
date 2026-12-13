package it.studyhub.controller;

import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.RegistrazioneBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.external.SimulatedEmailBoundary;
import it.studyhub.boundary.external.SimulatedPagamentoBoundary;
import it.studyhub.config.PersistenceMode;
import it.studyhub.exception.AutenticazioneException;
import it.studyhub.exception.CodiceScontoNonValidoException;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.PagamentoException;
import it.studyhub.exception.PostazioneNonDisponibileException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.observer.EmailNotificaObserver;
import it.studyhub.observer.GestoreMonitorObserver;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.observer.TipoEvento;
import it.studyhub.session.SessionManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione sui Controller applicativi di autenticazione, registrazione
 * e flusso completo Prenota Postazione (VOPC 01-05) con Decorator e Observer.
 *
 * @author Davide Viola
 */
class AuthAndBookingControllersTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String PASS_MARIO = "Studente123!";
    private static final String EMAIL_LAURA = "laura.bianchi@studyhub.it";
    private static final String PASS_LAURA = "Gestore123!";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final LocalDate DATA_FUTURA = LocalDate.now(ZoneId.systemDefault()).plusDays(5);

    private LoginController loginController;
    private RegistrazioneController registrazioneController;
    private SimulatedPagamentoBoundary pagamentoBoundary;
    private SimulatedEmailBoundary emailBoundary;
    private PrenotaPostazioneController prenotaController;
    private RichiediServiziExtraController serviziController;
    private ApplicaCodiceScontoController scontoController;

    @BeforeEach
    void setUp() {
        DAOFactory.reset();
        DAOFactory.init(PersistenceMode.DEMO);
        SessionManager.getInstance().chiudiTutteLeSessioni();
        PrenotazioneEventManager.getInstance().reset();

        loginController = new LoginController();
        registrazioneController = new RegistrazioneController();
        pagamentoBoundary = new SimulatedPagamentoBoundary();
        emailBoundary = new SimulatedEmailBoundary();
        prenotaController = new PrenotaPostazioneController(pagamentoBoundary);
        serviziController = new RichiediServiziExtraController();
        scontoController = new ApplicaCodiceScontoController();
    }

    @AfterEach
    void tearDown() {
        PrenotazioneEventManager.getInstance().reset();
        SessionManager.getInstance().chiudiTutteLeSessioni();
        DAOFactory.reset();
    }

    @Test
    void registrazioneELoginGestisconoSuccessoDuplicatiELogout() throws Exception {
        RegistrazioneBean nuovo = new RegistrazioneBean(
                "Giulia", "Verdi", "giulia.verdi@uniroma2.it", "Giulia123!");
        registrazioneController.registraNuovoStudente(nuovo);

        assertThrows(ValidazioneException.class, () -> registrazioneController.registraNuovoStudente(null));
        assertThrows(ValidazioneException.class, () -> registrazioneController.registraNuovoStudente(nuovo));

        SessioneBean sessione = loginController.autenticaUtente(
                new CredenzialiBean("giulia.verdi@uniroma2.it", "Giulia123!"));
        assertTrue(sessione.autenticato());
        assertEquals("STUDENTE", sessione.ruoloAutenticato());

        CredenzialiBean errate = new CredenzialiBean("giulia.verdi@uniroma2.it", "Sbagliata");
        assertThrows(ValidazioneException.class, () -> loginController.autenticaUtente(null));
        assertThrows(AutenticazioneException.class, () -> loginController.autenticaUtente(errate));

        loginController.logout(sessione.sessionId());
        assertFalse(SessionManager.getInstance().sessioneValida(sessione.sessionId()));
    }

    @Test
    void flussoCompletoPrenotaPostazioneConServiziScontoPagamentoEObserver() throws Exception {
        PrenotazioneEventManager eventManager = PrenotazioneEventManager.getInstance();
        EmailNotificaObserver emailObserver = new EmailNotificaObserver(eventManager, emailBoundary);
        GestoreMonitorObserver gestoreObserver = new GestoreMonitorObserver(eventManager);
        eventManager.attach(emailObserver);
        eventManager.attach(gestoreObserver);

        SessioneBean sessione = loginController.autenticaUtente(new CredenzialiBean(EMAIL_MARIO, PASS_MARIO));
        String sid = sessione.sessionId();

        assertEquals(2, prenotaController.recuperaAuleDisponibili(sid).size());
        assertEquals(3, serviziController.recuperaServiziDisponibili(sid, CODICE_TV1).size());

        PrenotazioneBean bozza = prenotaController.verificaDisponibilitaEPreparaRiepilogo(sid, creaRichiestaValida());
        assertEquals(8.0, bozza.getImportoTotale());
        assertNotNull(bozza.getCodicePostazione());

        PrenotazioneBean conServizi = serviziController.aggiungiServiziAPrenotazione(
                sid, List.of("EXT-MON", "EXT-TAB"));
        assertEquals(17.0, conServizi.getImportoTotale());

        PrenotazioneBean conSconto = scontoController.validaEApplicaCodice(sid, "STUDY2");
        assertEquals(15.0, conSconto.getImportoTotale());
        assertEquals("STUDY2", conSconto.getCodiceScontoApplicato());

        PagamentoBean pagamentoRifiutato = new PagamentoBean(bozza.getIdBozza(), 15.0, "Carta di Credito / Debito", "FAIL-1");
        assertThrows(PagamentoException.class,
                () -> prenotaController.finalizzaPrenotazione(sid, pagamentoRifiutato));

        PagamentoBean pagamentoValido = new PagamentoBean(bozza.getIdBozza(), 15.0, "Carta di Credito / Debito", "CARD-****1234");
        PrenotazioneBean confermata = prenotaController.finalizzaPrenotazione(sid, pagamentoValido);
        assertNotNull(confermata.getCodiceUnivoco());
        assertEquals(15.0, confermata.getImportoTotale());
        assertEquals(1, emailBoundary.getNotificheInviate().size());
        assertEquals(TipoEvento.PRENOTAZIONE_CREATA, gestoreObserver.getUltimoStato().tipoEvento());
    }

    @Test
    void prenotazioneGestisceEsaurimentoPostiAnnullamentoErroriScontoERbac() throws Exception {
        SessioneBean sessioneMario = loginController.autenticaUtente(new CredenzialiBean(EMAIL_MARIO, PASS_MARIO));
        String sidMario = sessioneMario.sessionId();

        SessioneBean sessioneLaura = loginController.autenticaUtente(new CredenzialiBean(EMAIL_LAURA, PASS_LAURA));
        String sidLaura = sessioneLaura.sessionId();
        assertThrows(OperazioneNonConsentitaException.class, () -> prenotaController.recuperaAuleDisponibili(sidLaura));
        assertThrows(SessioneNonValidaException.class, () -> prenotaController.recuperaAuleDisponibili("INVALID-SID"));

        PrenotazioneBean dataPassata = creaRichiestaValida();
        dataPassata.setDataSessione(LocalDate.now(ZoneId.systemDefault()).minusDays(1));
        assertThrows(ValidazioneException.class,
                () -> prenotaController.verificaDisponibilitaEPreparaRiepilogo(sidMario, dataPassata));

        PrenotazioneBean fasciaTerminata = creaRichiestaValida();
        fasciaTerminata.setDataSessione(DATA_FUTURA);
        LocalDateTime dopoFineFascia = LocalDateTime.of(DATA_FUTURA, LocalTime.of(15, 0));
        assertThrows(ValidazioneException.class,
                () -> prenotaController.verificaDisponibilitaEPreparaRiepilogo(
                        sidMario, fasciaTerminata, dopoFineFascia));

        PrenotazioneBean bozza = prenotaController.verificaDisponibilitaEPreparaRiepilogo(
                sidMario, creaRichiestaValida(), null);
        assertNotNull(bozza.getIdBozza());
        assertThrows(CodiceScontoNonValidoException.class,
                () -> scontoController.validaEApplicaCodice(sidMario, "INESISTENTE"));
        List<String> servizioInesistente = List.of("NON-ESISTE");
        assertThrows(OperazioneNonConsentitaException.class,
                () -> serviziController.aggiungiServiziAPrenotazione(sidMario, servizioInesistente));

        prenotaController.annullaProcedura(sidMario);
        List<String> listaVuota = List.of();
        assertThrows(OperazioneNonConsentitaException.class,
                () -> scontoController.validaEApplicaCodice(sidMario, "STUDY2"));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> serviziController.aggiungiServiziAPrenotazione(sidMario, listaVuota));
        PagamentoBean pag = new PagamentoBean("B", 8.0, "CARTA", "T");
        assertThrows(OperazioneNonConsentitaException.class,
                () -> prenotaController.finalizzaPrenotazione(sidMario, pag));

        // Occupa tutte e 3 le postazioni dell'aula AULA-TV1 nella stessa fascia
        for (int i = 0; i < 3; i++) {
            prenotaController.verificaDisponibilitaEPreparaRiepilogo(sidMario, creaRichiestaValida());
            prenotaController.finalizzaPrenotazione(sidMario, pag);
        }
        PrenotazioneBean quartaRichiesta = creaRichiestaValida();
        assertThrows(PostazioneNonDisponibileException.class,
                () -> prenotaController.verificaDisponibilitaEPreparaRiepilogo(sidMario, quartaRichiesta));
    }

    private static PrenotazioneBean creaRichiestaValida() {
        PrenotazioneBean req = new PrenotazioneBean();
        req.setCodiceAula(CODICE_TV1);
        req.setDataSessione(DATA_FUTURA);
        req.setOraInizio(LocalTime.of(9, 0));
        req.setOraFine(LocalTime.of(13, 0));
        return req;
    }
}
