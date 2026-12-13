package it.studyhub.controller;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.CheckInBean;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.RecensioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.boundary.external.SimulatedEmailBoundary;
import it.studyhub.boundary.external.SimulatedPagamentoBoundary;
import it.studyhub.config.PersistenceMode;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.observer.PrenotazioneEventManager;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione sui Controller di gestione prenotazioni, recensioni
 * e sui 4 Controller dedicati al Gestore (VOPC 06-11).
 *
 * @author Davide Viola
 */
class StudentAndManagerControllersTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String PASS_MARIO = "Studente123!";
    private static final String EMAIL_LAURA = "laura.bianchi@studyhub.it";
    private static final String PASS_LAURA = "Gestore123!";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final LocalDate DATA_SESSIONE = LocalDate.now(ZoneId.systemDefault()).plusDays(3);

    private String sidMario;
    private String sidLaura;
    private SimulatedPagamentoBoundary pagamentoBoundary;
    private SimulatedEmailBoundary emailBoundary;
    private PrenotaPostazioneController prenotaController;
    private GestisciPrenotazioniController gestisciPrenController;
    private InserisciRecensioneController recensioneController;
    private GestisciAuleController gestisciAuleController;
    private InviaComunicazioniController comunicazioniController;
    private MonitoraPrenotazioniController monitoraController;
    private ValidaCheckInController checkInController;

    @BeforeEach
    void setUp() throws Exception {
        DAOFactory.reset();
        DAOFactory.init(PersistenceMode.DEMO);
        SessionManager.getInstance().chiudiTutteLeSessioni();
        PrenotazioneEventManager.getInstance().reset();

        LoginController loginController = new LoginController();
        sidMario = loginController.autenticaUtente(new CredenzialiBean(EMAIL_MARIO, PASS_MARIO)).sessionId();
        sidLaura = loginController.autenticaUtente(new CredenzialiBean(EMAIL_LAURA, PASS_LAURA)).sessionId();

        pagamentoBoundary = new SimulatedPagamentoBoundary();
        emailBoundary = new SimulatedEmailBoundary();
        prenotaController = new PrenotaPostazioneController(pagamentoBoundary);
        gestisciPrenController = new GestisciPrenotazioniController(pagamentoBoundary);
        recensioneController = new InserisciRecensioneController();
        gestisciAuleController = new GestisciAuleController();
        comunicazioniController = new InviaComunicazioniController(emailBoundary);
        monitoraController = new MonitoraPrenotazioniController();
        checkInController = new ValidaCheckInController();
    }

    @AfterEach
    void tearDown() {
        PrenotazioneEventManager.getInstance().reset();
        SessionManager.getInstance().chiudiTutteLeSessioni();
        DAOFactory.reset();
    }

    @Test
    void gestisciPrenotazioniConsultaDettaglioECancellaConStorno() throws Exception {
        String codice = creaPrenotazioneConfermata(DATA_SESSIONE);

        assertEquals(1, gestisciPrenController.recuperaPrenotazioniAttive(sidMario).size());
        assertTrue(gestisciPrenController.recuperaStoricoPrenotazioni(sidMario).isEmpty());

        DettaglioPrenotazioneBean dettaglio = gestisciPrenController.recuperaDettaglioPrenotazione(sidMario, codice);
        assertEquals(codice, dettaglio.getCodiceUnivoco());
        assertEquals("ATTIVA", dettaglio.getStato());

        LocalDateTime troppoTardi = LocalDateTime.of(DATA_SESSIONE, LocalTime.of(8, 0));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> gestisciPrenController.cancellaPrenotazione(sidMario, codice, troppoTardi));

        LocalDateTime inTempo = LocalDateTime.of(DATA_SESSIONE, LocalTime.of(6, 0));
        String esito = gestisciPrenController.cancellaPrenotazione(sidMario, codice, inTempo);
        assertTrue(esito.contains(codice));
        assertEquals(1, pagamentoBoundary.getStorniElaborati().size());
        assertTrue(gestisciPrenController.recuperaPrenotazioniAttive(sidMario).isEmpty());
        assertEquals(1, gestisciPrenController.recuperaStoricoPrenotazioni(sidMario).size());
    }

    @Test
    void checkInMonitoraggioERecensioneSeguonoCicloDiVitaCompleto() throws Exception {
        String codice = creaPrenotazioneConfermata(DATA_SESSIONE);

        List<DettaglioPrenotazioneBean> monitorate = monitoraController.recuperaPrenotazioniPerSede(sidLaura, CODICE_TV1);
        assertEquals(1, monitorate.size());
        assertEquals(codice, monitorate.getFirst().getCodiceUnivoco());

        RecensioneBean recPrima = new RecensioneBean(codice, 5, "Troppo presto");
        assertThrows(OperazioneNonConsentitaException.class,
                () -> recensioneController.pubblicaRecensione(sidMario, recPrima));

        LocalDateTime sessioneScaduta = LocalDateTime.of(DATA_SESSIONE, LocalTime.of(19, 0));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> checkInController.verificaEValidaCheckIn(sidLaura, codice, sessioneScaduta));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> checkInController.verificaEValidaCheckIn(sidLaura, "SH-INESISTENTE", sessioneScaduta));

        // Check-in valido anche prima o durante la sessione attiva (non scaduta)
        CheckInBean esitoCheckIn = checkInController.verificaEValidaCheckIn(sidLaura, codice);
        assertTrue(esitoCheckIn.accessoValidato());
        assertEquals("COMPLETATA", esitoCheckIn.stato());

        // Seconda validazione dello stesso codice deve fallire
        assertThrows(OperazioneNonConsentitaException.class,
                () -> checkInController.verificaEValidaCheckIn(sidLaura, codice));

        RecensioneBean recValida = new RecensioneBean(codice, 5, "Aula silenziosa e ben attrezzata");
        recensioneController.pubblicaRecensione(sidMario, recValida);
        assertEquals(1, recensioneController.recuperaRecensioniAula(sidMario, CODICE_TV1).size());
        assertThrows(OperazioneNonConsentitaException.class,
                () -> recensioneController.pubblicaRecensione(sidMario, recValida));
    }

    @Test
    void gestisciAuleEInviaComunicazioniGlobaliFunzionanoConFallbackOffline() throws Exception {
        assertEquals(2, gestisciAuleController.recuperaAuleGestite(sidLaura).size());

        AulaStudioBean nuova = new AulaStudioBean();
        nuova.setCodiceAula("AULA-EUR");
        nuova.setNome("Aula Studio EUR");
        nuova.setIndirizzo("Viale Europa 10, Roma");
        nuova.setCapienzaMassima(25);
        nuova.setTariffaOraria(2.50);
        nuova.setServiziInclusi(List.of("Wi-Fi", "Aria condizionata"));
        AulaStudioBean creata = gestisciAuleController.creaAulaStudio(sidLaura, nuova);
        assertEquals("AULA-EUR", creata.getCodiceAula());

        assertThrows(ValidazioneException.class, () -> gestisciAuleController.creaAulaStudio(sidLaura, nuova));

        nuova.setNome("Aula Studio EUR Plus");
        AulaStudioBean modificata = gestisciAuleController.modificaAulaStudio(sidLaura, nuova);
        assertEquals("Aula Studio EUR Plus", modificata.getNome());

        gestisciAuleController.aggiungiOAggiornaPostazione(
                sidLaura, "AULA-EUR", new PostazioneBean("E1", "Zona A", "Presa USB-C", "DISPONIBILE"));
        gestisciAuleController.aggiungiOAggiornaFasciaOraria(
                sidLaura, "AULA-EUR", new FasciaOrariaBean(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0));
        gestisciAuleController.aggiungiOAggiornaServizioExtra(
                sidLaura, "AULA-EUR", new ServizioExtraBean("EXT-E1", "Monitor", "4K", 4.0, "FISSA", true));
        gestisciAuleController.disattivaAulaStudio(sidLaura, "AULA-EUR");
        assertFalse(DAOFactory.getInstance().createAulaStudioDAO().findByCodice("AULA-EUR").isAttiva());

        ComunicazioneBean avviso = new ComunicazioneBean(
                CODICE_TV1, "Manutenzione straordinaria", "Chiusura ore 19", "AVVISO");
        assertEquals(1, comunicazioniController.pubblicaEInviaComunicazione(sidLaura, avviso));
        assertEquals(1, emailBoundary.getNotificheInviate().size());

        emailBoundary.setServizioDisponibile(false);
        ComunicazioneBean globale = new ComunicazioneBean(null, "Orari estivi", "Aperti fino alle 21", "INFO");
        assertEquals(1, comunicazioniController.pubblicaEInviaComunicazione(sidLaura, globale));
        assertEquals(1, emailBoundary.getCodaNotifiche().size());
        assertEquals(2, comunicazioniController.recuperaComunicazioni(sidMario).size());
    }

    @Test
    void gestisciAuleEComunicazioniValidanoInputErratiEAutorizzazioni() {
        assertThrows(ValidazioneException.class, () -> gestisciAuleController.creaAulaStudio(sidLaura, null));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> gestisciAuleController.recuperaAuleGestite(sidMario));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> gestisciAuleController.disattivaAulaStudio(sidLaura, "AULA-ALTRUI"));

        PostazioneBean postInvalida = new PostazioneBean("X1", "Z", "D", "STATO_ERRATO");
        assertThrows(ValidazioneException.class,
                () -> gestisciAuleController.aggiungiOAggiornaPostazione(sidLaura, CODICE_TV1, postInvalida));

        FasciaOrariaBean fasciaInvalida = new FasciaOrariaBean(LocalTime.of(14, 0), LocalTime.of(10, 0), 1.0);
        assertThrows(ValidazioneException.class,
                () -> gestisciAuleController.aggiungiOAggiornaFasciaOraria(sidLaura, CODICE_TV1, fasciaInvalida));

        ServizioExtraBean extraInvalido = new ServizioExtraBean("E1", "Test", "D", 2.0, "TIPO_ERRATO", true);
        assertThrows(ValidazioneException.class,
                () -> gestisciAuleController.aggiungiOAggiornaServizioExtra(sidLaura, CODICE_TV1, extraInvalido));

        assertThrows(ValidazioneException.class,
                () -> comunicazioniController.pubblicaEInviaComunicazione(sidLaura, null));
        assertThrows(ValidazioneException.class,
                () -> recensioneController.pubblicaRecensione(sidMario, null));
    }

    private String creaPrenotazioneConfermata(LocalDate data) throws Exception {
        PrenotazioneBean req = new PrenotazioneBean();
        req.setCodiceAula(CODICE_TV1);
        req.setDataSessione(data);
        req.setOraInizio(LocalTime.of(9, 0));
        req.setOraFine(LocalTime.of(13, 0));
        PrenotazioneBean bozza = prenotaController.verificaDisponibilitaEPreparaRiepilogo(sidMario, req);
        PagamentoBean pag = new PagamentoBean(bozza.getIdBozza(), bozza.getImportoTotale(), "CARTA", "TOK-1");
        return prenotaController.finalizzaPrenotazione(sidMario, pag).getCodiceUnivoco();
    }
}
