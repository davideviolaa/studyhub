package it.studyhub.model.domain;

import it.studyhub.model.domain.enumerations.StatoPostazione;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import it.studyhub.model.domain.enumerations.TipoSconto;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' completi sulle regole di business, validazioni ed edge case
 * di tutte le Entity di dominio di StudyHub.
 *
 * @author Davide Viola
 */
class DomainModelTest {

    private static final String UNI_TOR_VERGATA = "Tor Vergata";
    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String PASS_MARIO = "Secret123!";
    private static final LocalDate DATA_TEST = LocalDate.of(2026, 6, 15);

    private Studente studente;
    private Gestore gestore;
    private AulaStudio aula;
    private FasciaOraria fasciaMattina;
    private FasciaOraria fasciaPomeriggio;
    private Postazione postazioneA1;
    private Postazione postazioneA2;

    @BeforeEach
    void setUp() {
        studente = new Studente("Mario", "Rossi", EMAIL_MARIO, PASS_MARIO,
                "0312345", UNI_TOR_VERGATA);
        gestore = new Gestore("Laura", "Bianchi", "laura.bianchi@studyhub.it", "Admin123!",
                "OP-01", "061234567");

        aula = new AulaStudio("AULA-TV1", "Aula Studio Tor Vergata", "Via del Politecnico 1",
                20, 2.00, List.of("Wi-Fi", "Prese elettriche"));
        fasciaMattina = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0));
        fasciaPomeriggio = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(18, 0), 1.0);
        postazioneA1 = new Postazione("A1", "Zona Silenziosa", "Lampada LED");
        postazioneA2 = new Postazione("A2", "Zona Silenziosa", "", StatoPostazione.MANUTENZIONE);

        aula.aggiungiOAggiornaFasciaOraria(fasciaMattina);
        aula.aggiungiOAggiornaFasciaOraria(fasciaPomeriggio);
        aula.aggiungiOAggiornaPostazione(postazioneA1);
        aula.aggiungiOAggiornaPostazione(postazioneA2);
        gestore.registraAula(aula);
    }

    @Test
    void aulaStudioGestisceDisponibilitaOccupazioneEDisattivazione() {
        assertTrue(aula.verificaDisponibilita(DATA_TEST, fasciaPomeriggio));
        assertEquals(postazioneA1, aula.trovaPostazioneLibera(DATA_TEST, fasciaPomeriggio));

        aula.registraOccupazionePostazione(postazioneA1, DATA_TEST, fasciaPomeriggio);
        assertFalse(aula.verificaDisponibilita(DATA_TEST, fasciaPomeriggio));
        assertNull(aula.trovaPostazioneLibera(DATA_TEST, fasciaPomeriggio));

        aula.liberaOccupazionePostazione(postazioneA1, DATA_TEST, fasciaPomeriggio);
        aula.liberaOccupazionePostazione(null, DATA_TEST, fasciaPomeriggio);
        assertTrue(aula.verificaDisponibilita(DATA_TEST, fasciaPomeriggio));

        aula.disattiva();
        assertFalse(aula.isAttiva());
        assertNull(aula.trovaPostazioneLibera(DATA_TEST, fasciaPomeriggio));

        aula.attiva();
        assertTrue(aula.isAttiva());
        assertNull(aula.trovaPostazioneLibera(null, fasciaPomeriggio));

        Postazione estranea = new Postazione("Z9", "Esterna", "Base");
        assertFalse(aula.verificaAppartenenzaPostazione(estranea));
        assertThrows(IllegalArgumentException.class,
                () -> aula.registraOccupazionePostazione(estranea, DATA_TEST, fasciaPomeriggio));
    }

    @Test
    void aulaStudioAggiornaConfigurazioneEValidaParametri() {
        assertTrue(aula.getDettagliLogistici().contains("Aula Studio Tor Vergata"));
        assertEquals(0.0, aula.calcolaValutazioneMedia());
        assertEquals("AULA-TV1", aula.getCodiceAula());
        assertEquals("Via del Politecnico 1", aula.getIndirizzo());
        assertEquals(20, aula.getCapienzaMassima());
        assertEquals(2.00, aula.getTariffaOraria());
        assertEquals(2, aula.getServiziInclusi().size());

        aula.aggiornaConfigurazione("Aula Rinnovata", "Via Nuova 5", 30, 2.50, List.of("Wi-Fi 6"));
        assertEquals("Aula Rinnovata", aula.getNome());
        assertEquals(30, aula.getCapienzaMassima());
        assertEquals(2.50, aula.getTariffaOraria());

        List<String> listaVuota = List.of();
        assertThrows(IllegalArgumentException.class,
                () -> aula.aggiornaConfigurazione("X", "Y", 0, 1.0, listaVuota));
        assertThrows(IllegalArgumentException.class,
                () -> aula.aggiornaConfigurazione("X", "Y", 10, -1.0, listaVuota));
        assertThrows(IllegalArgumentException.class,
                () -> new AulaStudio("ERR", "Err", "Via", 0, 1.0, listaVuota));
        assertThrows(IllegalArgumentException.class,
                () -> new AulaStudio("ERR", "Err", "Via", 10, -2.0, listaVuota));
    }

    @Test
    void aulaStudioGestisceServiziExtraPostazioniEFasce() {
        ServizioExtra monitor = new ServizioExtra("EXT-1", "Monitor", "24\"", 3.0, TipoTariffaServizio.FISSA);
        ServizioExtra chiuso = new ServizioExtra("EXT-2", "Locker", "Piccolo", 1.5, TipoTariffaServizio.FISSA, false);
        aula.aggiungiOAggiornaServizioExtra(monitor);
        aula.aggiungiOAggiornaServizioExtra(chiuso);
        aula.aggiungiOAggiornaServizioExtra(monitor);
        assertEquals(2, aula.getServiziExtra().size());
        assertEquals(1, aula.recuperaServiziExtraDisponibili().size());

        aula.aggiungiOAggiornaPostazione(new Postazione("A1", "Finestra", "USB-C"));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.2));
        assertEquals(2, aula.getPostazioni().size());
        assertEquals(2, aula.getFasceOrarie().size());
    }

    @Test
    void aulaStudioOrdinaPrenotazioniCronologicamenteEEquals() {
        Prenotazione pPomeriggio = new Prenotazione(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio);
        Prenotazione pMattina = new Prenotazione(studente, aula, postazioneA1, DATA_TEST, fasciaMattina);
        aula.registraPrenotazione(pPomeriggio);
        aula.registraPrenotazione(pMattina);
        aula.registraPrenotazione(pMattina);

        List<Prenotazione> cronologiche = aula.recuperaPrenotazioniCronologiche();
        assertEquals(2, cronologiche.size());
        assertEquals(pMattina, cronologiche.get(0));
        assertEquals(pPomeriggio, cronologiche.get(1));

        AulaStudio uguale = new AulaStudio("aula-tv1", "Altra", "Ind", 5, 1.0, List.of());
        AulaStudio diversa = new AulaStudio("AULA-2", "Altra", "Ind", 5, 1.0, List.of());
        assertEquals(aula, uguale);
        assertEquals(aula.hashCode(), uguale.hashCode());
        assertNotEquals(diversa, aula);
    }

    @Test
    void prenotazioneBuilderERegoleStatoProvvisorio() {
        Prenotazione prenotazione = Prenotazione.builder(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio)
                .idBozza("BOZZA-001")
                .codiceUnivoco("")
                .stato(StatoPrenotazione.PROVVISORIA)
                .timestampCreazione(LocalDateTime.of(2026, 6, 10, 10, 0))
                .build();

        assertEquals("BOZZA-001", prenotazione.getIdBozza());
        assertNull(prenotazione.getCodiceUnivoco());
        assertTrue(prenotazione.verificaStato(StatoPrenotazione.PROVVISORIA));
        assertFalse(prenotazione.verificaStato(null));
        assertEquals(studente, prenotazione.getStudente());
        assertTrue(prenotazione.getServiziExtra().isEmpty());
        assertNull(prenotazione.getCodiceSconto());
        assertFalse(prenotazione.isAnnullabileEntroTermini(LocalDateTime.of(DATA_TEST, LocalTime.of(10, 0))));
        assertFalse(prenotazione.validaIngresso(LocalDateTime.of(DATA_TEST, LocalTime.of(15, 0))));

        ServizioExtra nonDisp = new ServizioExtra("NO", "NonDisp", "", 1.0, TipoTariffaServizio.FISSA, false);
        assertThrows(IllegalArgumentException.class, () -> prenotazione.applicaServizioExtra(nonDisp));

        Prenotazione stessaBozza = Prenotazione.builder(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio)
                .idBozza("BOZZA-001")
                .codiceUnivoco("SH-12345678")
                .build();
        Prenotazione altraBozza = Prenotazione.builder(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio)
                .idBozza("BOZZA-999")
                .build();
        assertEquals(prenotazione, stessaBozza);
        assertEquals(prenotazione.hashCode(), stessaBozza.hashCode());
        assertNotEquals(altraBozza, prenotazione);
    }

    @Test
    void prenotazioneAttivaBloccaModificheEValidaCheckIn() {
        Prenotazione prenotazione = new Prenotazione(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio);
        String codice = prenotazione.attivaEGeneraCodice();

        assertNotNull(codice);
        assertTrue(codice.startsWith("SH-"));
        assertFalse(prenotazione.isModificabile());

        ServizioExtra disp = new ServizioExtra("OK", "Monitor", "", 3.0, TipoTariffaServizio.FISSA);
        CodiceSconto sconto = new CodiceSconto("S10", "PROMO", TipoSconto.PERCENTUALE, 10.0, null,
                DATA_TEST.plusDays(10), true);
        assertThrows(IllegalStateException.class, () -> prenotazione.applicaServizioExtra(disp));
        assertThrows(IllegalStateException.class, () -> prenotazione.applicaCodiceSconto(sconto));
        assertThrows(IllegalStateException.class, prenotazione::azzeraPersonalizzazioni);
        assertThrows(IllegalStateException.class, prenotazione::attivaEGeneraCodice);

        assertFalse(prenotazione.validaIngresso(null));
        assertFalse(prenotazione.validaIngresso(LocalDateTime.of(DATA_TEST.plusDays(1), LocalTime.of(15, 0))));
        assertFalse(prenotazione.validaIngresso(LocalDateTime.of(DATA_TEST, LocalTime.of(12, 30))));

        assertTrue(prenotazione.validaIngresso(LocalDateTime.of(DATA_TEST, LocalTime.of(14, 15))));
        assertTrue(prenotazione.isCompletata());
        assertTrue(studente.haUsufruitoDi(prenotazione));
        assertFalse(studente.haUsufruitoDi(null));
        assertThrows(IllegalStateException.class, prenotazione::annulla);
    }

    @Test
    void recensioneValidaPunteggioEAggiornaMediaAula() {
        Prenotazione prenotazione = new Prenotazione(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio);
        prenotazione.attivaEGeneraCodice();
        prenotazione.validaIngresso(LocalDateTime.of(DATA_TEST, LocalTime.of(15, 0)));

        Recensione valida = new Recensione(5, "Ottima aula", DATA_TEST, studente, aula, prenotazione);
        Recensione fuoriRange = new Recensione(6, "Troppo", DATA_TEST, studente, aula, prenotazione);

        assertTrue(valida.validaPunteggio());
        assertFalse(fuoriRange.validaPunteggio());
        assertEquals("Ottima aula", valida.getCommento());
        assertEquals(DATA_TEST, valida.getDataPubblicazione());
        assertEquals(studente, valida.getStudente());
        assertEquals(aula, valida.getAulaStudio());
        assertEquals(prenotazione, valida.getPrenotazione());

        aula.aggiungiRecensione(valida);
        assertEquals(1, aula.getRecensioni().size());
        assertEquals(5.0, aula.calcolaValutazioneMedia());
    }

    @Test
    void prenotazioneCancellazioneEntroTerminiLiberaPostazione() {
        Prenotazione prenotazione = new Prenotazione(studente, aula, postazioneA1, DATA_TEST, fasciaPomeriggio);
        prenotazione.attivaEGeneraCodice();
        aula.registraOccupazionePostazione(postazioneA1, DATA_TEST, fasciaPomeriggio);

        assertTrue(prenotazione.isAnnullabileEntroTermini(LocalDateTime.of(DATA_TEST, LocalTime.of(11, 0))));
        assertFalse(prenotazione.isAnnullabileEntroTermini(LocalDateTime.of(DATA_TEST, LocalTime.of(13, 0))));
        assertFalse(prenotazione.isAnnullabileEntroTermini(null));

        prenotazione.annulla();
        assertEquals(StatoPrenotazione.CANCELLATA, prenotazione.getStato());
        assertTrue(aula.verificaDisponibilita(DATA_TEST, fasciaPomeriggio));
    }

    @Test
    void codiceScontoValidaConvenzioneScadenzaERiduzioni() {
        CodiceSconto convOk = new CodiceSconto("TORV20", "CONVENZIONE",
                TipoSconto.PERCENTUALE, 20.0, UNI_TOR_VERGATA, DATA_TEST.plusDays(10), true);
        CodiceSconto altraUni = new CodiceSconto("SAP20", "CONVENZIONE",
                TipoSconto.PERCENTUALE, 20.0, "Sapienza", DATA_TEST.plusDays(10), true);
        CodiceSconto scaduto = new CodiceSconto("OLD10", "PROMO",
                TipoSconto.IMPORTO_FISSO, 2.0, null, DATA_TEST.minusDays(1), true);

        assertTrue(convOk.isValidoPer(DATA_TEST, studente));
        assertFalse(convOk.isValidoPer(null, studente));
        assertFalse(convOk.isValidoPer(DATA_TEST, null));
        assertFalse(altraUni.isValidoPer(DATA_TEST, studente));
        assertFalse(scaduto.isValidoPer(DATA_TEST, studente));

        assertEquals(0.0, convOk.calcolaRiduzione(0.0));
        assertEquals(2.0, convOk.calcolaRiduzione(10.0));
        assertEquals("CONVENZIONE", convOk.getTipologia());
        assertEquals(TipoSconto.PERCENTUALE, convOk.getTipoSconto());
        assertEquals(20.0, convOk.getValoreSconto());
        assertEquals(UNI_TOR_VERGATA, convOk.getUniversitaConvenzionata());
        assertEquals(DATA_TEST.plusDays(10), convOk.getDataScadenza());

        CodiceSconto duplicato = new CodiceSconto("torv20", "ALTRO",
                TipoSconto.IMPORTO_FISSO, 1.0, null, DATA_TEST, true);
        assertEquals(convOk, duplicato);
        assertEquals(convOk.hashCode(), duplicato.hashCode());
        assertNotEquals(altraUni, convOk);

        convOk.segnaComeUtilizzato();
        assertFalse(convOk.isValidoPer(DATA_TEST, studente));

        assertThrows(IllegalArgumentException.class,
                () -> new CodiceSconto("BAD", "P", TipoSconto.IMPORTO_FISSO, 0.0, null, DATA_TEST, true));
        assertThrows(IllegalArgumentException.class,
                () -> new CodiceSconto("BAD", "P", TipoSconto.PERCENTUALE, 120.0, null, DATA_TEST, true));
    }

    @Test
    void servizioExtraCopreTariffeValidazioniEAggiornamenti() {
        ServizioExtra monitor = new ServizioExtra("EXT-MON", "Monitor esterno", "24 pollici",
                3.00, TipoTariffaServizio.FISSA);
        ServizioExtra tablet = new ServizioExtra("EXT-TAB", "Noleggio tablet", "Con penna",
                1.50, TipoTariffaServizio.ORARIA);

        assertEquals(3.00, monitor.calcolaCostoPerDurata(4));
        assertEquals(6.00, tablet.calcolaCostoPerDurata(4));
        assertThrows(IllegalArgumentException.class, () -> tablet.calcolaCostoPerDurata(0));
        assertThrows(IllegalArgumentException.class,
                () -> new ServizioExtra("ERR", "Err", "", -1.0, TipoTariffaServizio.FISSA));

        monitor.aggiornaDisponibilita(false);
        assertFalse(monitor.isDisponibile());
        monitor.aggiornaDettagli("Monitor 27\"", "4K", 4.50, TipoTariffaServizio.ORARIA);
        assertEquals("Monitor 27\"", monitor.getNome());
        assertEquals("4K", monitor.getDescrizione());
        assertEquals(4.50, monitor.getCostoUnitario());
        assertEquals(TipoTariffaServizio.ORARIA, monitor.getTipoTariffa());
        assertEquals("EXT-MON", monitor.getCodiceServizio());
        assertThrows(IllegalArgumentException.class,
                () -> monitor.aggiornaDettagli("Err", "", -2.0, TipoTariffaServizio.FISSA));

        ServizioExtra stessoCod = new ServizioExtra("ext-mon", "Altro", "", 1.0, TipoTariffaServizio.FISSA);
        assertEquals(monitor, stessoCod);
        assertEquals(monitor.hashCode(), stessoCod.hashCode());
        assertNotEquals(tablet, monitor);
    }

    @Test
    void postazioneCopreDescrizioneStatiEAggiornamenti() {
        assertTrue(postazioneA1.getDescrizionePostazione().contains("Lampada LED"));
        assertTrue(postazioneA2.getDescrizionePostazione().contains("A2"));
        assertEquals("Zona Silenziosa", postazioneA1.getZona());
        assertEquals("Lampada LED", postazioneA1.getDotazioneBase());
        assertEquals(StatoPostazione.DISPONIBILE, postazioneA1.getStato());

        postazioneA1.aggiornaDettagli("Finestra", "USB-C");
        postazioneA1.cambiaStato(StatoPostazione.DISATTIVATA);
        assertFalse(postazioneA1.isDisponibile());
        assertNotEquals(postazioneA2, postazioneA1);
    }

    @Test
    void fasciaOrariaCopreFormattazioneValidazioniECoefficiente() {
        assertEquals("14:00 - 18:00", fasciaPomeriggio.toString());
        assertEquals(LocalTime.of(18, 0), fasciaPomeriggio.getOraFine());
        assertFalse(fasciaPomeriggio.includeOrario(null));

        fasciaPomeriggio.setCoefficienteTariffa(1.5);
        assertEquals(1.5, fasciaPomeriggio.getCoefficienteTariffa());

        LocalTime h10 = LocalTime.of(10, 0);
        LocalTime h12 = LocalTime.of(12, 0);
        LocalTime h14 = LocalTime.of(14, 0);
        LocalTime h18 = LocalTime.of(18, 0);
        assertThrows(IllegalArgumentException.class, () -> fasciaPomeriggio.setCoefficienteTariffa(0.0));
        assertThrows(IllegalArgumentException.class, () -> new FasciaOraria(h18, h14, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new FasciaOraria(h10, h12, -1.0));
        assertNotEquals(fasciaMattina, fasciaPomeriggio);
    }

    @Test
    void studenteCopreCredenzialiSetterConvenzioneEEquals() {
        assertTrue(studente.verificaCredenziali("MARIO.ROSSI@UNIROMA2.IT", PASS_MARIO));
        assertFalse(studente.verificaCredenziali(EMAIL_MARIO, "WrongPass"));
        assertFalse(studente.verificaCredenziali(null, PASS_MARIO));
        assertFalse(studente.haEmail(null));
        assertTrue(studente.haMatricola("0312345"));
        assertFalse(studente.haMatricola(null));
        assertTrue(studente.verificaConvenzione(null));
        assertEquals("Mario Rossi", studente.getNominativo());
        assertEquals(EMAIL_MARIO, studente.getEmailContatto());
        assertEquals("Mario", studente.getNome());
        assertEquals("Rossi", studente.getCognome());
        assertEquals(PASS_MARIO, studente.getPassword());
        assertEquals("0312345", studente.getMatricola());
        assertEquals(UNI_TOR_VERGATA, studente.getUniversita());

        studente.setNome("Marco");
        studente.setCognome("Neri");
        studente.setEmail("marco.neri@uniroma2.it");
        studente.setPassword("NewPass9!");
        studente.setMatricola("0399999");
        studente.setUniversita("Sapienza");
        studente.setAttivo(false);
        assertFalse(studente.verificaCredenziali("marco.neri@uniroma2.it", "NewPass9!"));

        Studente cloneStudente = new Studente("Marco", "Neri", "marco.neri@uniroma2.it", "x", "0399999", "Sapienza");
        Studente altroStudente = new Studente("Altro", "Stud", "altro@uniroma2.it", "x", "0311111", "Sapienza");
        assertEquals(studente, cloneStudente);
        assertEquals(studente.hashCode(), cloneStudente.hashCode());
        assertNotEquals(gestore, studente);
        assertNotEquals(altroStudente, studente);
    }

    @Test
    void gestoreCopreGestioneAuleSetterEEquals() {
        assertTrue(gestore.gestisceAula(aula));
        assertFalse(gestore.gestisceAula(null));
        assertEquals(1, gestore.getAuleGestite().size());
        assertEquals("OP-01", gestore.getCodiceOperatore());
        assertEquals("061234567", gestore.getTelefonoServizio());

        gestore.setCodiceOperatore("OP-02");
        gestore.setTelefonoServizio("060000000");
        assertEquals("OP-02", gestore.getCodiceOperatore());
        assertEquals("060000000", gestore.getTelefonoServizio());

        Gestore cloneGestore = new Gestore("Laura", "Bianchi", "laura.bianchi@studyhub.it", "x", "OP-02", "");
        Gestore altroGestore = new Gestore("Altro", "Gest", "altro@studyhub.it", "x", "OP-99", "");
        assertEquals(gestore, cloneGestore);
        assertEquals(gestore.hashCode(), cloneGestore.hashCode());
        assertNotEquals(altroGestore, gestore);
    }

    @Test
    void comunicazioneValidaContenutoEFormattaNotificaGlobaleESingolaAula() {
        LocalDateTime invio = LocalDateTime.of(2026, 6, 12, 9, 30);

        Comunicazione perAula = new Comunicazione("Chiusura anticipata", "Alle ore 17:00", "AVVISO",
                invio, gestore, aula);
        assertTrue(perAula.validaContenuto());
        String testoAula = perAula.formattaTestoNotifica();
        assertTrue(testoAula.contains("Aula Studio Tor Vergata"));
        assertTrue(testoAula.contains("Chiusura anticipata"));
        assertEquals("Chiusura anticipata", perAula.getOggetto());
        assertEquals("Alle ore 17:00", perAula.getTestoMessaggio());
        assertEquals("AVVISO", perAula.getTipologiaAvviso());
        assertEquals(invio, perAula.getDataInvio());
        assertEquals(gestore, perAula.getMittente());
        assertEquals(aula, perAula.getAulaDestinataria());

        Comunicazione globale = new Comunicazione("Manutenzione", "Sito fermo alle 23", "SISTEMA",
                invio, gestore, null);
        assertTrue(globale.validaContenuto());
        assertTrue(globale.formattaTestoNotifica().contains("Tutte le sedi StudyHub"));

        Comunicazione vuota = new Comunicazione(" ", "Testo", "AVVISO", invio, gestore, null);
        assertFalse(vuota.validaContenuto());
    }
}
