package it.studyhub.bean;

import it.studyhub.controller.mapper.AulaStudioMapper;
import it.studyhub.controller.mapper.CodiceScontoMapper;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.controller.mapper.SessioneMapper;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.enumerations.TipoSconto;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;
import it.studyhub.session.SessionManager;
import it.studyhub.session.Sessione;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' sui 15 Bean di frontiera BCE e sui 4 Mapper Entity-to-Bean.
 *
 * @author Davide Viola
 */
class BeansAndMappersTest {

    private static final String EMAIL_VALIDA = "mario.rossi@uniroma2.it";
    private static final String PASS_VALIDA = "Secret123!";
    private static final String CODICE_AULA = "AULA-TV1";
    private static final LocalDate DATA_SESSIONE = LocalDate.of(2026, 7, 10);

    @Test
    void credenzialiERegistrazioneValidanoSintassi() {
        CredenzialiBean credOk = new CredenzialiBean(EMAIL_VALIDA, PASS_VALIDA);
        assertDoesNotThrow(credOk::validaSintassi);

        CredenzialiBean emailNull = new CredenzialiBean(null, PASS_VALIDA);
        CredenzialiBean emailInvalid = new CredenzialiBean("non-email", PASS_VALIDA);
        CredenzialiBean passVuota = new CredenzialiBean(EMAIL_VALIDA, "   ");
        assertThrows(ValidazioneException.class, emailNull::validaSintassi);
        assertThrows(ValidazioneException.class, emailInvalid::validaSintassi);
        assertThrows(ValidazioneException.class, passVuota::validaSintassi);

        RegistrazioneBean regOk = new RegistrazioneBean("Mario", "Rossi", EMAIL_VALIDA, PASS_VALIDA, "0312345", "Tor Vergata");
        assertDoesNotThrow(regOk::validaSintassi);

        RegistrazioneBean regNoNome = new RegistrazioneBean(" ", "Rossi", EMAIL_VALIDA, PASS_VALIDA, "0312345", "Tor Vergata");
        RegistrazioneBean regBadEmail = new RegistrazioneBean("Mario", "Rossi", "bad@", PASS_VALIDA, "0312345", "Tor Vergata");
        RegistrazioneBean regShortPass = new RegistrazioneBean("Mario", "Rossi", EMAIL_VALIDA, "123", "0312345", "Tor Vergata");
        RegistrazioneBean regNoUni = new RegistrazioneBean("Mario", "Rossi", EMAIL_VALIDA, PASS_VALIDA, "0312345", null);
        assertThrows(ValidazioneException.class, regNoNome::validaSintassi);
        assertThrows(ValidazioneException.class, regBadEmail::validaSintassi);
        assertThrows(ValidazioneException.class, regShortPass::validaSintassi);
        assertThrows(ValidazioneException.class, regNoUni::validaSintassi);
    }

    @Test
    void emailValidatorGestisceTuttiICasiLimite() {
        assertTrue(EmailValidator.isValid("mario.rossi@studenti.uniroma2.it"));
        assertFalse(EmailValidator.isValid(null));
        assertFalse(EmailValidator.isValid("   "));
        assertFalse(EmailValidator.isValid("mario rossi@uniroma2.it"));
        assertFalse(EmailValidator.isValid("@uniroma2.it"));
        assertFalse(EmailValidator.isValid("a@b@uniroma2.it"));
        assertFalse(EmailValidator.isValid("mario@"));
        assertFalse(EmailValidator.isValid("mario@uniroma2"));
        assertFalse(EmailValidator.isValid("mario@.uniroma2.it"));
        assertFalse(EmailValidator.isValid("mario@uniroma2."));
        assertFalse(EmailValidator.isValid("mario@uniroma2..it"));
    }

    @Test
    void pagamentoRecensioneComunicazioneValidanoSintassi() {
        PagamentoBean pagOk = new PagamentoBean("BOZZA-1", 10.0, "CARTA", "TOK-1");
        PagamentoBean pagZero = new PagamentoBean("BOZZA-2", 0.0, null, null);
        assertDoesNotThrow(pagOk::validaSintassi);
        assertDoesNotThrow(pagZero::validaSintassi);

        PagamentoBean pagNoRif = new PagamentoBean("", 10.0, "CARTA", null);
        PagamentoBean pagNeg = new PagamentoBean("BOZZA-1", -1.0, "CARTA", null);
        PagamentoBean pagNoMetodo = new PagamentoBean("BOZZA-1", 10.0, " ", null);
        assertThrows(ValidazioneException.class, pagNoRif::validaSintassi);
        assertThrows(ValidazioneException.class, pagNeg::validaSintassi);
        assertThrows(ValidazioneException.class, pagNoMetodo::validaSintassi);

        RecensioneBean recOk = new RecensioneBean("SH-12345678", 5, "Ottima aula");
        assertDoesNotThrow(recOk::validaSintassi);
        RecensioneBean recNoCod = new RecensioneBean(null, 4, "Ok");
        RecensioneBean recLow = new RecensioneBean("SH-1", 0, "Male");
        RecensioneBean recHigh = new RecensioneBean("SH-1", 6, "Troppo");
        assertThrows(ValidazioneException.class, recNoCod::validaSintassi);
        assertThrows(ValidazioneException.class, recLow::validaSintassi);
        assertThrows(ValidazioneException.class, recHigh::validaSintassi);

        ComunicazioneBean comOk = new ComunicazioneBean(CODICE_AULA, "Chiusura", "Manutenzione", "AVVISO");
        assertDoesNotThrow(comOk::validaSintassi);
        ComunicazioneBean comNoOgg = new ComunicazioneBean(CODICE_AULA, "", "Testo", "AVVISO");
        ComunicazioneBean comNoTesto = new ComunicazioneBean(CODICE_AULA, "Oggetto", null, "AVVISO");
        ComunicazioneBean comNoTipo = new ComunicazioneBean(CODICE_AULA, "Oggetto", "Testo", " ");
        assertThrows(ValidazioneException.class, comNoOgg::validaSintassi);
        assertThrows(ValidazioneException.class, comNoTesto::validaSintassi);
        assertThrows(ValidazioneException.class, comNoTipo::validaSintassi);
    }

    @Test
    void prenotazioneBeanValidaParametriEGestisceCopiaDifensiva() {
        PrenotazioneBean bean = new PrenotazioneBean();
        assertThrows(ValidazioneException.class, bean::validaParametriSelezione);

        bean.setCodiceAula(CODICE_AULA);
        assertThrows(ValidazioneException.class, bean::validaParametriSelezione);

        bean.setDataSessione(DATA_SESSIONE);
        bean.setOraInizio(LocalTime.of(13, 0));
        bean.setOraFine(LocalTime.of(9, 0));
        assertThrows(ValidazioneException.class, bean::validaParametriSelezione);

        bean.setOraInizio(LocalTime.of(9, 0));
        bean.setOraFine(LocalTime.of(13, 0));
        assertDoesNotThrow(bean::validaParametriSelezione);

        bean.setServiziExtraSelezionati(null);
        assertTrue(bean.getServiziExtraSelezionati().isEmpty());
        bean.setServiziExtraSelezionati(List.of("EXT-MON"));
        assertEquals(List.of("EXT-MON"), bean.getServiziExtraSelezionati());

        NotificaEmailBean notifica = new NotificaEmailBean(EMAIL_VALIDA, "Conferma", "Corpo", "SH-1");
        assertEquals("SH-1", notifica.codiceRiferimento());
    }

    @Test
    void aulaStudioBeanEAulaStudioMapperConvertonoCorrettamente() {
        AulaStudio aula = new AulaStudio(CODICE_AULA, "Aula TV", "Via Politecnico 1",
                30, 2.0, List.of("Wi-Fi", "Prese"));
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0);
        Postazione postazione = new Postazione("A1", "Zona Silenziosa", "Lampada");
        ServizioExtra extra = new ServizioExtra("EXT-MON", "Monitor", "24 pollici", 3.0, TipoTariffaServizio.FISSA);
        aula.aggiungiOAggiornaFasciaOraria(fascia);
        aula.aggiungiOAggiornaPostazione(postazione);
        aula.aggiungiOAggiornaServizioExtra(extra);

        AulaStudioBean bean = AulaStudioMapper.toBean(aula);
        assertEquals(CODICE_AULA, bean.getCodiceAula());
        assertEquals("Aula TV", bean.getNome());
        assertEquals("Via Politecnico 1", bean.getIndirizzo());
        assertEquals(30, bean.getCapienzaMassima());
        assertEquals(2.0, bean.getTariffaOraria());
        assertEquals(2, bean.getServiziInclusi().size());
        assertEquals(1, bean.getFasceOrarie().size());
        assertTrue(bean.isAttiva());

        bean.setServiziInclusi(null);
        bean.setFasceOrarie(null);
        assertTrue(bean.getServiziInclusi().isEmpty());
        assertTrue(bean.getFasceOrarie().isEmpty());

        assertTrue(AulaStudioMapper.toBeanList(null).isEmpty());
        assertEquals(1, AulaStudioMapper.toBeanList(List.of(aula)).size());

        PostazioneBean postBean = AulaStudioMapper.toPostazioneBean(postazione);
        ServizioExtraBean extraBean = AulaStudioMapper.toServizioExtraBean(extra);
        assertEquals("A1", postBean.codicePostazione());
        assertEquals("DISPONIBILE", postBean.stato());
        assertEquals("EXT-MON", extraBean.codiceServizio());
        assertEquals("FISSA", extraBean.tipoTariffa());
    }

    @Test
    void prenotazioneCodiceScontoESessioneMapperConvertonoCorrettamente() {
        Studente studente = new Studente("Mario", "Rossi", EMAIL_VALIDA, PASS_VALIDA, "0312345", "Tor Vergata");
        AulaStudio aula = new AulaStudio(CODICE_AULA, "Aula TV", "Via Politecnico 1", 30, 2.0, List.of("Wi-Fi"));
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0);
        Postazione postazione = new Postazione("A1", "Silenziosa", "Lampada");
        ServizioExtra extra = new ServizioExtra("EXT-MON", "Monitor", "24 pollici", 3.0, TipoTariffaServizio.FISSA);
        CodiceSconto sconto = new CodiceSconto("STUDY2", "BUONO", TipoSconto.IMPORTO_FISSO,
                2.0, null, LocalDate.of(2027, 12, 31), true);
        aula.aggiungiOAggiornaFasciaOraria(fascia);
        aula.aggiungiOAggiornaPostazione(postazione);
        aula.aggiungiOAggiornaServizioExtra(extra);

        Prenotazione p = new Prenotazione(studente, aula, postazione, DATA_SESSIONE, fascia);
        p.applicaServizioExtra(extra);
        p.applicaCodiceSconto(sconto);
        String codice = p.attivaEGeneraCodice();

        PrenotazioneBean pBean = PrenotazioneMapper.toBean(p);
        assertEquals(codice, pBean.getCodiceUnivoco());
        assertEquals(p.getIdBozza(), pBean.getIdBozza());
        assertEquals(CODICE_AULA, pBean.getCodiceAula());
        assertEquals(DATA_SESSIONE, pBean.getDataSessione());
        assertEquals(LocalTime.of(9, 0), pBean.getOraInizio());
        assertEquals(LocalTime.of(13, 0), pBean.getOraFine());
        assertEquals("A1", pBean.getCodicePostazione());
        assertEquals("STUDY2", pBean.getCodiceScontoApplicato());
        assertEquals(9.0, pBean.getImportoTotale());

        DettaglioPrenotazioneBean dettaglio = PrenotazioneMapper.toDettaglioBean(p);
        assertEquals("Mario Rossi", dettaglio.getNominativoStudente());
        assertEquals("ATTIVA", dettaglio.getStato());
        assertEquals("Aula TV", dettaglio.getNomeAula());
        assertEquals("Via Politecnico 1", dettaglio.getIndirizzoAula());
        assertEquals("09:00 - 13:00", dettaglio.getFasciaOraria());
        assertTrue(PrenotazioneMapper.toDettaglioList(null).isEmpty());
        assertEquals(1, PrenotazioneMapper.toDettaglioList(List.of(p)).size());

        CheckInBean checkIn = PrenotazioneMapper.toCheckInBean(p, true);
        assertTrue(checkIn.accessoValidato());
        assertEquals(codice, checkIn.codiceUnivoco());
    }

    @Test
    void codiceScontoMapperESessioneMapperGestisconoBeanESenzaSconto() {
        Studente studente = new Studente("Mario", "Rossi", EMAIL_VALIDA, PASS_VALIDA, "0312345", "Tor Vergata");
        AulaStudio aula = new AulaStudio(CODICE_AULA, "Aula TV", "Via Politecnico 1", 30, 2.0, List.of("Wi-Fi"));
        FasciaOraria fascia = new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0);
        Postazione postazione = new Postazione("A1", "Silenziosa", "Lampada");
        Prenotazione senzaSconto = new Prenotazione(studente, aula, postazione, DATA_SESSIONE, fascia);

        PrenotazioneBean bean = PrenotazioneMapper.toBean(senzaSconto);
        assertNull(bean.getCodiceScontoApplicato());

        CodiceSconto sconto = new CodiceSconto("TORV20", "CONVENZIONE", TipoSconto.PERCENTUALE,
                20.0, "Tor Vergata", LocalDate.of(2027, 12, 31), true);
        CodiceScontoBean scontoBean = CodiceScontoMapper.toBean(sconto, 1.6, true);
        assertEquals("TORV20", scontoBean.codiceInserito());
        assertEquals("PERCENTUALE", scontoBean.tipoSconto());
        assertEquals(1.6, scontoBean.valoreApplicato());
        assertTrue(scontoBean.valido());

        SessionManager sessionManager = SessionManager.getInstance();
        Sessione sessione = sessionManager.creaNuovaSessione(studente);
        SessioneBean sessioneBean = SessioneMapper.toBean(sessione);
        assertEquals(sessione.getSessionId(), sessioneBean.sessionId());
        assertEquals(EMAIL_VALIDA, sessioneBean.email());
        assertEquals("STUDENTE", sessioneBean.ruoloAutenticato());
        assertTrue(sessioneBean.autenticato());

        sessionManager.chiudiSessione(sessione.getSessionId());
        SessioneBean invalidata = SessioneMapper.toBean(sessione);
        assertFalse(invalidata.autenticato());
    }
}
