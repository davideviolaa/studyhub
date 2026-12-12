package it.studyhub.model.domain.decorator;

import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.enumerations.TipoSconto;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' per il Design Pattern GoF Decorator applicato al calcolo
 * dinamico dell'importo di una prenotazione (servizi fissi, orari e sconti).
 *
 * @author Davide Viola
 */
class PrenotazioneDecoratorTest {

    private Prenotazione prenotazione;
    private ServizioExtra monitorFisso;
    private ServizioExtra tabletOrario;

    @BeforeEach
    void setUp() {
        Studente studente = new Studente("Giulia", "Verdi", "giulia@uniroma2.it", "Pwd123!",
                "0399999", "Tor Vergata");
        AulaStudio aula = new AulaStudio("AULA-1", "Aula Centrale", "Via Roma 10",
                30, 2.00, List.of("Wi-Fi"));
        FasciaOraria fascia4Ore = new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(18, 0), 1.0);
        Postazione postazione = new Postazione("B3", "Finestra", "Presa USB-C");
        aula.aggiungiOAggiornaFasciaOraria(fascia4Ore);
        aula.aggiungiOAggiornaPostazione(postazione);

        prenotazione = new Prenotazione(studente, aula, postazione, LocalDate.of(2026, 7, 1), fascia4Ore);
        monitorFisso = new ServizioExtra("S-MON", "Monitor esterno", "HDMI 24\"",
                3.00, TipoTariffaServizio.FISSA);
        tabletOrario = new ServizioExtra("S-TAB", "Noleggio tablet", "Con pennino",
                1.50, TipoTariffaServizio.ORARIA);
    }

    @Test
    void composizioneFissaEScontoImportoFissoCoerenteConPrototipoUI() {
        // 4 ore * 2.00 = 8.00 + Monitor fisso 3.00 = 11.00 - Buono fisso 2.00 = 9.00
        CodiceSconto buonoFisso = new CodiceSconto("STUDY2", "BUONO",
                TipoSconto.IMPORTO_FISSO, 2.00, null, LocalDate.of(2026, 12, 31), true);

        prenotazione.applicaServizioExtra(monitorFisso);
        prenotazione.applicaCodiceSconto(buonoFisso);

        assertEquals(9.00, prenotazione.calcolaImportoTotale());
        String descrizione = prenotazione.getDescrizioneRiepilogo();
        assertTrue(descrizione.contains("Monitor esterno"));
        assertTrue(descrizione.contains("STUDY2"));
    }

    @Test
    void composizioneMultiplaFissaOrariaEScontoPercentuale() {
        // Base 8.00 + Monitor fisso 3.00 + Tablet orario (1.50 * 4 = 6.00) = 17.00
        // Sconto 10% su 17.00 = -1.70 -> 15.30
        CodiceSconto sconto10 = new CodiceSconto("UNI10", "CONVENZIONE",
                TipoSconto.PERCENTUALE, 10.0, "Tor Vergata", LocalDate.of(2026, 12, 31), true);

        PrenotazioneComponent comp = new PrenotazioneBase(prenotazione);
        comp = new ServizioExtraFissoDecorator(comp, monitorFisso);
        comp = new ServizioExtraOrarioDecorator(comp, tabletOrario, 4);
        comp = new CodiceScontoDecorator(comp, sconto10);

        assertEquals(15.30, comp.calcolaImporto());
    }

    @Test
    void scontoSuperioreAlSubtotaleAzzeraImportoSenzaValoriNegativi() {
        CodiceSconto buonoAlto = new CodiceSconto("FREE50", "PROMO",
                TipoSconto.IMPORTO_FISSO, 50.00, null, LocalDate.of(2026, 12, 31), true);

        prenotazione.applicaCodiceSconto(buonoAlto);
        assertEquals(0.00, prenotazione.calcolaImportoTotale());

        // Azzerare le personalizzazioni riporta alla tariffa base senza consumare il codice
        prenotazione.azzeraPersonalizzazioni();
        assertEquals(8.00, prenotazione.getImportoTotale());
        assertTrue(buonoAlto.isUtilizzabile());
    }

    @Test
    void prenotazioneApplicaServizioOrarioERifiutaDurataNonValida() {
        prenotazione.applicaServizioExtra(tabletOrario);
        assertEquals(14.00, prenotazione.calcolaImportoTotale());
        assertTrue(prenotazione.getDescrizioneRiepilogo().contains("4h"));

        PrenotazioneComponent base = new PrenotazioneBase(prenotazione);
        assertThrows(IllegalArgumentException.class,
                () -> new ServizioExtraOrarioDecorator(base, tabletOrario, 0));
    }
}
