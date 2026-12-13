package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.RegistrazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.config.PersistenceMode;
import it.studyhub.config.UiMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione headless-safe sulle 4 viste JavaFX (FXML Controller / Passive View),
 * verificando tutti i flussi Studente e Gestore e i callback dell'interfaccia DP2.
 *
 * @author Davide Viola
 */
class JavaFxViewsTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String PASS_MARIO = "Studente123!";
    private static final String EMAIL_LAURA = "laura.bianchi@studyhub.it";
    private static final String PASS_LAURA = "Gestore123!";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final LocalDate DATA_FUTURA = LocalDate.now(ZoneId.systemDefault()).plusDays(6);

    @BeforeEach
    void setUp() {
        AppContext.getInstance().initialize(PersistenceMode.DEMO, UiMode.JAVAFX);
        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(true);
    }

    @AfterEach
    void tearDown() {
        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(true);
        AppContext.getInstance().shutdown();
    }

    @Test
    void fxLoginViewGestisceRegistrazioneAccessoEErrori() {
        FXLoginView view = new FXLoginView(null);
        view.display();
        view.close();

        RegistrazioneBean nuovo = new RegistrazioneBean(
                "Luca", "Neri", "luca.neri@uniroma2.it", "Luca123!", "0388888", "Tor Vergata");
        assertTrue(view.eseguiRegistrazione(nuovo));
        assertFalse(view.eseguiRegistrazione(nuovo));

        assertNull(view.eseguiLogin(EMAIL_MARIO, "Sbagliata"));
        assertNotNull(view.getUltimoMessaggio());

        SessioneBean sessione = view.eseguiLogin(EMAIL_MARIO, PASS_MARIO);
        assertNotNull(sessione);
        assertEquals("STUDENTE", sessione.ruoloAutenticato());
    }

    @Test
    void fxPrenotazioneEGestionePrenotazioniCopronoFlussoStudenteCompleto() {
        FXLoginView loginView = new FXLoginView(null);
        loginView.eseguiLogin(EMAIL_MARIO, PASS_MARIO);

        FXPrenotazioneView prenView = new FXPrenotazioneView(null);
        prenView.display();
        prenView.close();
        assertEquals(2, prenView.caricaAule().size());

        PrenotazioneBean bozza = prenView.preparaRiepilogo(
                CODICE_TV1, DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertNotNull(bozza);
        assertNotNull(prenView.getBozzaCorrente());

        PrenotazioneBean conExtra = prenView.applicaServiziExtra(List.of("EXT-MON"));
        assertEquals(11.0, conExtra.getImportoTotale());

        PrenotazioneBean conSconto = prenView.applicaCodiceSconto("STUDY2");
        assertEquals(9.0, conSconto.getImportoTotale());

        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(false);
        PrenotazioneBean confermata = prenView.confermaPagamento("CARTA", "TOK-FX");
        assertNotNull(confermata);
        assertNotNull(confermata.getCodiceUnivoco());
        assertTrue(prenView.getUltimoMessaggio().contains("accodata"));

        prenView.annullaProcedura();

        FXGestionePrenotazioniView gestView = new FXGestionePrenotazioniView(null);
        gestView.display();
        gestView.close();
        gestView.caricaElenco();
        assertEquals(1, gestView.getAttiveCorrenti().size());

        DettaglioPrenotazioneBean det = gestView.caricaDettaglio(confermata.getCodiceUnivoco());
        assertNotNull(det);
        assertFalse(gestView.pubblicaRecensione(confermata.getCodiceUnivoco(), 5, "Troppo presto"));
        assertTrue(gestView.cancella(confermata.getCodiceUnivoco()));
        assertTrue(gestView.getAttiveCorrenti().isEmpty());
        assertEquals(1, gestView.getStoricoCorrente().size());
        assertEquals(1, FXGestionePrenotazioniView.formattaElenco(gestView.getStoricoCorrente()).size());
    }

    @Test
    void fxGestioneAuleCopreTutteLeOperazioniGestore() {
        FXLoginView loginView = new FXLoginView(null);
        loginView.eseguiLogin(EMAIL_LAURA, PASS_LAURA);

        FXGestioneAuleView view = new FXGestioneAuleView(null);
        view.display();
        view.close();
        assertEquals(2, view.caricaAuleGestite().size());

        AulaStudioBean aula = new AulaStudioBean();
        aula.setCodiceAula("AULA-FX");
        aula.setNome("Aula JavaFX");
        aula.setIndirizzo("Via FX 1");
        aula.setCapienzaMassima(25);
        aula.setTariffaOraria(2.0);
        assertTrue(view.creaAula(aula));
        assertFalse(view.creaAula(aula));

        assertTrue(view.aggiungiPostazione("AULA-FX", new PostazioneBean("F1", "Zona A", "USB", "DISPONIBILE")));
        assertTrue(view.aggiungiFascia("AULA-FX", new FasciaOrariaBean(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0)));
        assertTrue(view.aggiungiExtra("AULA-FX", new ServizioExtraBean("EXT-FX", "Monitor", "HD", 3.0, "FISSA", true)));
        assertTrue(view.disattivaAula("AULA-FX"));

        assertTrue(view.caricaMonitoraggio(CODICE_TV1).isEmpty());
        assertNull(view.eseguiCheckIn("SH-NON-ESISTE"));
        assertEquals(1, view.inviaComunicazione(new ComunicazioneBean(
                CODICE_TV1, "Avviso FX", "Testo avviso", "INFO")));
        assertNotNull(view.getUltimoMessaggio());
        view.eseguiLogout();
        assertNull(AppContext.getInstance().getSessioneCorrente());
    }

    @Test
    void fxViewsGestisconoSessioneAssenteErroriEFormattazione() {
        assertEquals(12, AbstractFxView.parseIntSafe("12", 0));
        assertEquals(-1, AbstractFxView.parseIntSafe("abc", -1));
        assertEquals(-1, AbstractFxView.parseIntSafe(null, -1));
        assertEquals(2.5, AbstractFxView.parseDoubleSafe("2,5", 0.0));
        assertEquals(-1.0, AbstractFxView.parseDoubleSafe("bad", -1.0));
        assertEquals(-1.0, AbstractFxView.parseDoubleSafe(null, -1.0));

        FXPrenotazioneView pren = new FXPrenotazioneView(null);
        assertTrue(pren.caricaAule().isEmpty());
        assertNull(pren.preparaRiepilogo(CODICE_TV1, DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(13, 0)));
        assertNull(pren.applicaServiziExtra(List.of("EXT-MON")));
        assertNull(pren.applicaCodiceSconto("STUDY2"));
        assertNull(pren.confermaPagamento("CARTA", "T"));
        pren.annullaProcedura();

        FXGestionePrenotazioniView gest = new FXGestionePrenotazioniView(null);
        gest.caricaElenco();
        assertNull(gest.caricaDettaglio("SH-1"));
        assertFalse(gest.cancella("SH-1"));
        assertFalse(gest.pubblicaRecensione("SH-1", 5, "Ok"));
    }

    @Test
    void fxGestioneAuleGestisceSessioneAssente() {
        FXGestioneAuleView aule = new FXGestioneAuleView(null);
        assertTrue(aule.caricaAuleGestite().isEmpty());
        assertFalse(aule.creaAula(new AulaStudioBean()));
        assertFalse(aule.aggiungiPostazione(CODICE_TV1, new PostazioneBean("P", "Z", "D", "DISPONIBILE")));
        assertFalse(aule.aggiungiFascia(CODICE_TV1, new FasciaOrariaBean(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0)));
        assertFalse(aule.aggiungiExtra(CODICE_TV1, new ServizioExtraBean("E", "N", "D", 1.0, "FISSA", true)));
        assertFalse(aule.disattivaAula(CODICE_TV1));
        assertTrue(aule.caricaMonitoraggio(CODICE_TV1).isEmpty());
        assertNull(aule.eseguiCheckIn("SH-1"));
        assertEquals(0, aule.inviaComunicazione(new ComunicazioneBean(null, "O", "T", "INFO")));
    }

    @Test
    void fxViewsGestisconoErroriDiDominioConSessioneAttiva() {
        FXLoginView login = new FXLoginView(null);
        login.eseguiLogin(EMAIL_MARIO, PASS_MARIO);

        FXPrenotazioneView pren = new FXPrenotazioneView(null);
        assertNull(pren.preparaRiepilogo("INESISTENTE", DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(13, 0)));
        assertNull(pren.applicaServiziExtra(List.of("EXT-MON")));
        assertNull(pren.applicaCodiceSconto("INVALIDO"));
        assertNull(pren.confermaPagamento("CARTA", "T"));

        FXGestionePrenotazioniView gest = new FXGestionePrenotazioniView(null);
        assertNull(gest.caricaDettaglio("SH-INESISTENTE"));
        assertFalse(gest.cancella("SH-INESISTENTE"));
        assertTrue(FXGestionePrenotazioniView.formattaComunicazione(
                new ComunicazioneBean(CODICE_TV1, "Oggetto", "Testo", "INFO")).contains("Oggetto"));

        login.eseguiLogin(EMAIL_LAURA, PASS_LAURA);
        FXGestioneAuleView aule = new FXGestioneAuleView(null);
        assertFalse(aule.aggiungiPostazione("AULA-NO", new PostazioneBean("P", "Z", "D", "DISPONIBILE")));
        assertFalse(aule.aggiungiFascia("AULA-NO", new FasciaOrariaBean(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0)));
        assertFalse(aule.aggiungiExtra("AULA-NO", new ServizioExtraBean("E", "N", "D", 1.0, "FISSA", true)));
        assertFalse(aule.disattivaAula("AULA-NO"));
        assertTrue(aule.caricaMonitoraggio("AULA-NO").isEmpty());
        assertEquals(0, aule.inviaComunicazione(null));
    }
}
