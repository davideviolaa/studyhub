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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' sulle regole di business delle principali Entity di dominio.
 */
class DomainModelTest {

    private Studente studente;
    private Gestore gestore;
    private AulaStudio aula;
    private FasciaOraria fasciaPomeriggio;
    private Postazione postazioneA1;
    private Postazione postazioneA2;

    @BeforeEach
    void setUp() {
        studente = new Studente("Mario", "Rossi", "mario.rossi@uniroma2.it", "Secret123!",
                "0312345", "Tor Vergata");
        gestore = new Gestore("Laura", "Bianchi", "laura.bianchi@studyhub.it", "Admin123!",
                "OP-01", "061234567");

        aula = new AulaStudio("AULA-TV1", "Aula Studio Tor Vergata", "Via del Politecnico 1",
                20, 2.00, List.of("Wi-Fi", "Prese elettriche"));
        fasciaPomeriggio = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(18, 0), 1.0);
        postazioneA1 = new Postazione("A1", "Zona Silenziosa", "Lampada LED");
        postazioneA2 = new Postazione("A2", "Zona Silenziosa", "Lampada LED", StatoPostazione.MANUTENZIONE);

        aula.aggiungiOAggiornaFasciaOraria(fasciaPomeriggio);
        aula.aggiungiOAggiornaPostazione(postazioneA1);
        aula.aggiungiOAggiornaPostazione(postazioneA2);
        gestore.registraAula(aula);
    }

    @Test
    void aulaStudioGestisceDisponibilitaEOccupazionePerSlot() {
        LocalDate data = LocalDate.of(2026, 6, 15);

        assertTrue(aula.verificaDisponibilita(data, fasciaPomeriggio));
        Postazione libera = aula.trovaPostazioneLibera(data, fasciaPomeriggio);
        assertEquals(postazioneA1, libera);

        aula.registraOccupazionePostazione(postazioneA1, data, fasciaPomeriggio);
        assertFalse(aula.verificaDisponibilita(data, fasciaPomeriggio));
        assertNull(aula.trovaPostazioneLibera(data, fasciaPomeriggio));

        aula.liberaOccupazionePostazione(postazioneA1, data, fasciaPomeriggio);
        assertTrue(aula.verificaDisponibilita(data, fasciaPomeriggio));
    }

    @Test
    void prenotazioneCicloDiVitaAttivazioneCheckInERecensione() {
        LocalDate data = LocalDate.of(2026, 6, 20);
        Prenotazione prenotazione = new Prenotazione(studente, aula, postazioneA1, data, fasciaPomeriggio);

        assertEquals(StatoPrenotazione.PROVVISORIA, prenotazione.getStato());
        assertEquals(8.00, prenotazione.calcolaImportoBase());
        assertNull(prenotazione.getCodiceUnivoco());

        String codice = prenotazione.attivaEGeneraCodice();
        assertNotNull(codice);
        assertTrue(codice.startsWith("SH-"));
        assertEquals(StatoPrenotazione.ATTIVA, prenotazione.getStato());

        // Fuori fascia oraria il check-in deve fallire
        assertFalse(prenotazione.validaIngresso(LocalDateTime.of(data, LocalTime.of(12, 30))));
        assertEquals(StatoPrenotazione.ATTIVA, prenotazione.getStato());

        // Entro fascia oraria il check-in completa la prenotazione
        assertTrue(prenotazione.validaIngresso(LocalDateTime.of(data, LocalTime.of(14, 15))));
        assertTrue(prenotazione.isCompletata());
        assertTrue(studente.haUsufruitoDi(prenotazione));

        Recensione recensione = new Recensione(5, "Ottima aula silenziosa", data, studente, aula, prenotazione);
        assertTrue(recensione.validaPunteggio());
        aula.aggiungiRecensione(recensione);
        assertEquals(5.0, aula.calcolaValutazioneMedia());
    }

    @Test
    void prenotazioneCancellazioneEntroTerminiLiberaPostazione() {
        LocalDate data = LocalDate.of(2026, 6, 25);
        Prenotazione prenotazione = new Prenotazione(studente, aula, postazioneA1, data, fasciaPomeriggio);
        prenotazione.attivaEGeneraCodice();
        aula.registraOccupazionePostazione(postazioneA1, data, fasciaPomeriggio);

        // 3 ore prima dell'inizio (14:00) -> annullabile
        assertTrue(prenotazione.isAnnullabileEntroTermini(LocalDateTime.of(data, LocalTime.of(11, 0))));
        // 1 ora prima dell'inizio -> oltre il termine
        assertFalse(prenotazione.isAnnullabileEntroTermini(LocalDateTime.of(data, LocalTime.of(13, 0))));

        prenotazione.annulla();
        assertEquals(StatoPrenotazione.CANCELLATA, prenotazione.getStato());
        assertTrue(aula.verificaDisponibilita(data, fasciaPomeriggio));
    }

    @Test
    void codiceScontoValidaConvenzioneUniversitariaEScadenza() {
        LocalDate oggi = LocalDate.of(2026, 6, 10);
        CodiceSconto convenzioneOk = new CodiceSconto("TORV20", "CONVENZIONE",
                TipoSconto.PERCENTUALE, 20.0, "Tor Vergata", oggi.plusDays(10), true);
        CodiceSconto altraUni = new CodiceSconto("SAP20", "CONVENZIONE",
                TipoSconto.PERCENTUALE, 20.0, "Sapienza", oggi.plusDays(10), true);
        CodiceSconto scaduto = new CodiceSconto("OLD10", "PROMO",
                TipoSconto.IMPORTO_FISSO, 2.0, null, oggi.minusDays(1), true);

        assertTrue(convenzioneOk.isValidoPer(oggi, studente));
        assertFalse(altraUni.isValidoPer(oggi, studente));
        assertFalse(scaduto.isValidoPer(oggi, studente));

        convenzioneOk.segnaComeUtilizzato();
        assertFalse(convenzioneOk.isValidoPer(oggi, studente));
    }

    @Test
    void servizioExtraDistinzioneTariffaFissaEOraria() {
        ServizioExtra monitor = new ServizioExtra("EXT-MON", "Monitor esterno", "24 pollici",
                3.00, TipoTariffaServizio.FISSA);
        ServizioExtra tablet = new ServizioExtra("EXT-TAB", "Noleggio tablet", "Tablet con penna",
                1.50, TipoTariffaServizio.ORARIA);

        assertFalse(monitor.isTariffaOraria());
        assertEquals(3.00, monitor.calcolaCostoPerDurata(4));

        assertTrue(tablet.isTariffaOraria());
        assertEquals(6.00, tablet.calcolaCostoPerDurata(4));
    }

    @Test
    void autenticazioneUtenteEGestioneAula() {
        assertTrue(studente.verificaCredenziali("MARIO.ROSSI@UNIROMA2.IT", "Secret123!"));
        assertFalse(studente.verificaCredenziali("mario.rossi@uniroma2.it", "WrongPass"));
        assertEquals("STUDENTE", studente.determinaRuolo());
        assertEquals("GESTORE", gestore.determinaRuolo());
        assertTrue(gestore.gestisceAula(aula));
    }
}
