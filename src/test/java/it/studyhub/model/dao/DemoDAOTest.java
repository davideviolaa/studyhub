package it.studyhub.model.dao;

import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.dao.factory.DemoDAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.Comunicazione;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Recensione;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione sui DAO in-memory (DEMO), sul DemoDataSeeder e sul pattern DAOFactory.
 *
 * @author Davide Viola
 */
class DemoDAOTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final String MATRICOLA_MARIO = "0312345";

    private DAOFactory factory;

    @BeforeEach
    void setUp() {
        DAOFactory.reset();
        AppConfig.getInstance().setPersistenceMode(PersistenceMode.DEMO);
        factory = DAOFactory.getInstance();
    }

    @AfterEach
    void tearDown() {
        DAOFactory.reset();
    }

    @Test
    void daoFactoryRestituisceSingletonDemoPrePopolato() {
        assertInstanceOf(DemoDAOFactory.class, factory);
        assertSame(factory, DAOFactory.getInstance());

        UtenteDAO utenteDAO = factory.createUtenteDAO();
        Utente mario = utenteDAO.findByEmail(EMAIL_MARIO);
        Utente laura = utenteDAO.findByEmail("laura.bianchi@studyhub.it");

        assertInstanceOf(Studente.class, mario);
        assertNotNull(laura);
        assertTrue(utenteDAO.existsByMatricola(MATRICOLA_MARIO));
        assertFalse(utenteDAO.existsByMatricola("9999999"));
        assertFalse(utenteDAO.existsByMatricola("  "));
        assertNull(utenteDAO.findByEmail(null));
        assertEquals(1, utenteDAO.findAllStudenti().size());
    }

    @Test
    void demoAulaStudioECodiceScontoSupportanoQueryEAggiornamenti() {
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        assertEquals(2, aulaDAO.findAllAttive().size());
        assertEquals(2, aulaDAO.findByGestore("op-01").size());
        assertTrue(aulaDAO.findByGestore(" ").isEmpty());
        assertNull(aulaDAO.findByCodice(" "));

        AulaStudio aulaTv = aulaDAO.findByCodice(CODICE_TV1);
        assertNotNull(aulaTv);
        assertEquals(3, aulaTv.getPostazioni().size());
        assertEquals(3, aulaTv.getServiziExtra().size());

        CodiceScontoDAO scontoDAO = factory.createCodiceScontoDAO();
        assertNull(scontoDAO.findByCodice(""));
        CodiceSconto study2 = scontoDAO.findByCodice("study2");
        assertNotNull(study2);
        assertTrue(study2.isUtilizzabile());

        scontoDAO.markAsUsed("STUDY2");
        assertFalse(scontoDAO.findByCodice("STUDY2").isUtilizzabile());
    }

    @Test
    void demoPrenotazioneDAOSalvaCercaEAggiornaStatoPreservandoDati() {
        UtenteDAO utenteDAO = factory.createUtenteDAO();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        CodiceScontoDAO scontoDAO = factory.createCodiceScontoDAO();
        PrenotazioneDAO prenotazioneDAO = factory.createPrenotazioneDAO();

        Studente mario = (Studente) utenteDAO.findByEmail(EMAIL_MARIO);
        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);
        Postazione postazione = aula.getPostazioni().getFirst();
        FasciaOraria fascia = aula.getFasceOrarie().getFirst();

        Prenotazione prenotazione = new Prenotazione(mario, aula, postazione, LocalDate.of(2026, 7, 15), fascia);
        prenotazione.applicaServizioExtra(aula.getServiziExtra().getFirst());
        prenotazione.applicaCodiceSconto(scontoDAO.findByCodice("STUDY2"));
        String codice = prenotazione.attivaEGeneraCodice();

        prenotazioneDAO.save(prenotazione);

        assertNull(prenotazioneDAO.findByCodice(" "));
        assertTrue(prenotazioneDAO.findByStudente(null).isEmpty());
        assertTrue(prenotazioneDAO.findByAula("").isEmpty());

        Prenotazione trovata = prenotazioneDAO.findByCodice(codice);
        assertNotNull(trovata);
        assertEquals(9.0, trovata.getImportoTotale());
        assertEquals(1, prenotazioneDAO.findByStudente(MATRICOLA_MARIO).size());
        assertEquals(1, prenotazioneDAO.findByAula(CODICE_TV1).size());

        prenotazioneDAO.updateStato(codice, StatoPrenotazione.COMPLETATA);
        prenotazioneDAO.updateStato("INESISTENTE", StatoPrenotazione.CANCELLATA);

        Prenotazione completata = prenotazioneDAO.findByCodice(codice);
        assertEquals(StatoPrenotazione.COMPLETATA, completata.getStato());
        assertEquals(1, completata.getServiziExtra().size());
        assertEquals("STUDY2", completata.getCodiceSconto().getCodice());
        assertEquals(9.0, completata.getImportoTotale());
        List<Prenotazione> elenco = prenotazioneDAO.findByStudente(MATRICOLA_MARIO);
        assertEquals(1, elenco.size());
    }

    @Test
    void demoRecensioneEComunicazioneDAOSupportanoQueryECasiVuoti() {
        RecensioneDAO recensioneDAO = factory.createRecensioneDAO();
        ComunicazioneDAO comunicazioneDAO = factory.createComunicazioneDAO();
        Studente mario = (Studente) factory.createUtenteDAO().findByEmail(EMAIL_MARIO);
        Gestore laura = (Gestore) factory.createUtenteDAO().findByEmail("laura.bianchi@studyhub.it");
        AulaStudio aula = factory.createAulaStudioDAO().findByCodice(CODICE_TV1);

        Prenotazione p = new Prenotazione(mario, aula, aula.getPostazioni().getFirst(),
                LocalDate.of(2026, 7, 16), aula.getFasceOrarie().getFirst());
        String codice = p.attivaEGeneraCodice();

        recensioneDAO.save(new Recensione(5, "Eccellente", LocalDate.of(2026, 7, 17), mario, aula, p));
        assertTrue(recensioneDAO.existsByPrenotazione(codice));
        assertFalse(recensioneDAO.existsByPrenotazione(" "));
        assertEquals(1, recensioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(recensioneDAO.findByAula(null).isEmpty());

        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        comunicazioneDAO.save(new Comunicazione("Avviso", "Testo", "INFO", now, laura, aula));
        comunicazioneDAO.save(new Comunicazione("Globale", "Testo2", "INFO", now, laura, null));
        assertEquals(2, comunicazioneDAO.findAll().size());
        assertEquals(1, comunicazioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(comunicazioneDAO.findByAula(" ").isEmpty());
    }
}
