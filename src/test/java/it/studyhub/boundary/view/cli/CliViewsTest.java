package it.studyhub.boundary.view.cli;

import it.studyhub.app.AppContext;
import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.factory.CliViewFactory;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.config.PersistenceMode;
import it.studyhub.config.UiMode;
import it.studyhub.controller.LoginController;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione end-to-end sull'intera interfaccia CLI (Studente e Gestore).
 *
 * @author Davide Viola
 */
class CliViewsTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String PASS_MARIO = "Studente123!";
    private static final String EMAIL_LAURA = "laura.bianchi@studyhub.it";
    private static final String PASS_LAURA = "Gestore123!";
    private static final String DATA_FUTURA = LocalDate.now(ZoneId.systemDefault()).plusDays(4).toString();

    @BeforeEach
    void setUp() {
        AppContext.getInstance().initialize(PersistenceMode.DEMO, UiMode.CLI);
        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(true);
    }

    @AfterEach
    void tearDown() {
        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(true);
        CliViewFactory.setSharedIo(null);
        AppContext.getInstance().shutdown();
    }

    @Test
    void cliIoLeggeTipiNumericiEGestisceErroriEEof() {
        StringWriter sw = new StringWriter();
        CliIo io = new CliIo(new BufferedReader(new StringReader("42\nnon-int\n3,50\nbad\n")),
                new PrintWriter(sw, true));
        assertEquals(42, io.readInt("n: ", 0));
        assertEquals(-1, io.readInt("n: ", -1));
        assertEquals(3.50, io.readDouble("d: ", 0.0));
        assertEquals(9.0, io.readDouble("d: ", 9.0));
        assertEquals("", io.readLine("eof: "));
        assertTrue(io.isEof());
    }

    @Test
    void cliLoginRegistrazioneEPrenotazioneCompletaFunzionanoEndToEnd() {
        String script = String.join("\n",
                "9",                                        // scelta non valida
                "2",                                        // Registrati
                "Giulia", "Verdi", "giulia.verdi@uniroma2.it", "Giulia123!",
                "1", EMAIL_MARIO, "PasswordSbagliata",      // login fallito
                "1", EMAIL_MARIO, PASS_MARIO,               // login riuscito
                "1",                                        // Prenota Postazione
                "AULA-TV1", DATA_FUTURA, "09:00", "13:00",  // selezione parametri
                "1", "EXT-MON",                             // aggiungi servizio extra
                "2", "STUDY2",                              // applica codice sconto
                "3", "1", "Mario Rossi", "4111111111111234", "12/28", "123", // carta di credito
                "3",                                        // comunicazioni (vuote)
                "0",                                        // logout
                "0"                                         // esci
        ) + "\n";

        StringWriter output = new StringWriter();
        CliIo io = new CliIo(new BufferedReader(new StringReader(script)), new PrintWriter(output, true));
        CliViewFactory.setSharedIo(io);
        ViewFactory.init(UiMode.CLI);
        AppContext.getInstance().getEmailBoundary().setServizioDisponibile(false);

        ViewFactory.getInstance().createLoginView().display();

        String text = output.toString();
        assertTrue(text.contains("Registrazione completata"));
        assertTrue(text.contains("Autenticazione fallita"));
        assertTrue(text.contains("PRENOTAZIONE CONFERMATA"));
        assertTrue(text.contains("AVVISO EMAIL"));
        assertEquals(1, DAOFactory.getInstance().createPrenotazioneDAO().findByStudente(EMAIL_MARIO).size());
    }

    @Test
    void cliGestionePrenotazioniERecensioniGestisceElencoDettaglioCancellazione() throws Exception {
        SessioneBean sessione = new LoginController()
                .autenticaUtente(new CredenzialiBean(EMAIL_MARIO, PASS_MARIO));
        AppContext.getInstance().setSessioneCorrente(sessione);

        String prenotaScript = String.join("\n",
                "AULA-TV1", DATA_FUTURA, "14:00", "18:00",
                "3", "2", EMAIL_MARIO
        ) + "\n";
        StringWriter prenotaOut = new StringWriter();
        CliIo ioPren = new CliIo(new BufferedReader(new StringReader(prenotaScript)), new PrintWriter(prenotaOut, true));
        new CliPrenotazioneView(ioPren).display();

        List<Prenotazione> lista = DAOFactory.getInstance().createPrenotazioneDAO().findByStudente(EMAIL_MARIO);
        String codice = lista.getFirst().getCodiceUnivoco();

        String gestioneScript = String.join("\n",
                "1",
                "2", codice,
                "4", codice, "5", "Non completata",
                "3", codice,
                "5", "AULA-TV1",
                "0"
        ) + "\n";
        StringWriter out = new StringWriter();
        CliIo io = new CliIo(new BufferedReader(new StringReader(gestioneScript)), new PrintWriter(out, true));
        new CliGestionePrenotazioniView(io).display();

        String text = out.toString();
        assertTrue(text.contains("PRENOTAZIONI ATTIVE"));
        assertTrue(text.contains(codice));
        assertTrue(text.contains("cancellata correttamente"));
        assertEquals(StatoPrenotazione.CANCELLATA,
                DAOFactory.getInstance().createPrenotazioneDAO().findByCodice(codice).getStato());
    }

    @Test
    void cliAreaGestoreCopreAuleConfigurazioneMonitoraggioCheckInEComunicazioni() {
        String script = String.join("\n",
                "1", EMAIL_LAURA, PASS_LAURA,
                "1",                                                        // aule gestite
                "2", "AULA-CLI", "Aula CLI", "Via Test 1", "20", "2.50",    // crea aula
                "3", "AULA-CLI", "1", "P1", "Zona A", "Lampada", "DISPONIBILE",
                "3", "AULA-CLI", "2", "09:00", "13:00", "1.0",
                "3", "AULA-CLI", "3", "EXT-P", "Lampada", "LED", "1.0", "FISSA",
                "3", "AULA-CLI", "4",                                       // disattiva aula
                "4", "AULA-TV1",                                            // monitora prenotazioni
                "5", "SH-INESISTENTE",                                      // check-in errato
                "6", "AULA-TV1", "INFO", "Avviso CLI", "Messaggio di test", // invia comunicazione
                "0",                                                        // logout gestore
                "0"                                                         // esci
        ) + "\n";

        StringWriter output = new StringWriter();
        CliIo io = new CliIo(new BufferedReader(new StringReader(script)), new PrintWriter(output, true));
        CliViewFactory.setSharedIo(io);
        ViewFactory.init(UiMode.CLI);

        ViewFactory.getInstance().createLoginView().display();

        String text = output.toString();
        assertTrue(text.contains("AULE GESTITE"));
        assertTrue(text.contains("Aula creata: AULA-CLI"));
        assertTrue(text.contains("Postazione P1 configurata"));
        assertTrue(text.contains("Fascia oraria configurata"));
        assertTrue(text.contains("Servizio extra EXT-P configurato"));
        assertTrue(text.contains("PRENOTAZIONI CRONOLOGICHE"));
        assertTrue(text.contains("Comunicazione pubblicata"));
    }

    @Test
    void cliGestisceAnnullamentoDateErrateSenzaSessioneEComunicazioniPopolate() throws Exception {
        StringWriter noSessOut = new StringWriter();
        CliIo noSessIo = new CliIo(new BufferedReader(new StringReader("")), new PrintWriter(noSessOut, true));
        new CliPrenotazioneView(noSessIo).display();
        new CliGestionePrenotazioniView(noSessIo).display();
        new CliGestioneAuleView(noSessIo).display();
        assertTrue(noSessOut.toString().contains("ERRORE"));

        SessioneBean sessione = new LoginController().autenticaUtente(new CredenzialiBean(EMAIL_MARIO, PASS_MARIO));
        AppContext.getInstance().setSessioneCorrente(sessione);

        String errDateScript = "AULA-TV1\ndata-errata\n09:00\n13:00\n";
        StringWriter errOut = new StringWriter();
        new CliPrenotazioneView(new CliIo(new BufferedReader(new StringReader(errDateScript)),
                new PrintWriter(errOut, true))).display();
        assertTrue(errOut.toString().contains("Formato data o orario non valido"));

        String cancelScript = String.join("\n",
                "AULA-TV1", DATA_FUTURA, "09:00", "13:00",
                "2", "CODICE-BAD",
                "3", "PAYPAL", "",
                "3", "2", "email-non-valida",
                "3", "1", "", "4111111111111234", "12/28", "123",
                "3", "1", "Mario", "123", "12/28", "123",
                "3", "1", "Mario", "4111111111111234", "", "123",
                "3", "1", "Mario", "4111111111111234", "12/28", "1",
                "0"
        ) + "\n";
        StringWriter cancelOut = new StringWriter();
        new CliPrenotazioneView(new CliIo(new BufferedReader(new StringReader(cancelScript)),
                new PrintWriter(cancelOut, true))).display();
        assertTrue(cancelOut.toString().contains("annullata"));
    }
}
