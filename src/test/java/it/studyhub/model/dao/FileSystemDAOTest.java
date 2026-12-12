package it.studyhub.model.dao;

import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.demo.DemoDataSeeder;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.dao.factory.FileSystemDAOFactory;
import it.studyhub.model.dao.fs.CsvUtils;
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
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione sulla persistenza FileSystem (CSV) e su CsvUtils.
 *
 * @author Davide Viola
 */
class FileSystemDAOTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final String MATRICOLA_MARIO = "0312345";

    @TempDir
    Path tempDir;

    private UtenteDAO utenteDAO;
    private AulaStudioDAO aulaDAO;
    private CodiceScontoDAO codiceScontoDAO;
    private PrenotazioneDAO prenotazioneDAO;
    private RecensioneDAO recensioneDAO;
    private ComunicazioneDAO comunicazioneDAO;

    @BeforeEach
    void setUp() {
        DAOFactory.reset();
        AppConfig.getInstance().setFsDataDir(tempDir.toString());
        DAOFactory.init(PersistenceMode.FILESYSTEM);
        DAOFactory factory = DAOFactory.getInstance();

        utenteDAO = factory.createUtenteDAO();
        aulaDAO = factory.createAulaStudioDAO();
        codiceScontoDAO = factory.createCodiceScontoDAO();
        prenotazioneDAO = factory.createPrenotazioneDAO();
        recensioneDAO = factory.createRecensioneDAO();
        comunicazioneDAO = factory.createComunicazioneDAO();
    }

    @AfterEach
    void tearDown() {
        DAOFactory.reset();
        AppConfig.getInstance().setPersistenceMode(PersistenceMode.DEMO);
    }

    @Test
    void csvUtilsGestisceEscapeSplittingEListe() {
        assertInstanceOf(FileSystemDAOFactory.class, DAOFactory.getInstance());
        String[] original = {"valore;con;punti", "barra\\singola", "riga1\nriga2", null};
        String formatted = CsvUtils.formatLine(original);
        String[] parsed = CsvUtils.parseLine(formatted);

        assertArrayEquals(new String[]{"valore;con;punti", "barra\\singola", "riga1 riga2", ""}, parsed);
        assertEquals("", CsvUtils.joinList(List.of()));
        assertEquals("", CsvUtils.joinList(null));
        assertEquals("A|B", CsvUtils.joinList(List.of("A", "B")));
        assertEquals(List.of("A", "B"), CsvUtils.splitList("A|B"));
        assertTrue(CsvUtils.splitList("  ").isEmpty());
        assertTrue(CsvUtils.readRows(tempDir.resolve("mancante.csv")).isEmpty());
    }

    @Test
    void fsUtenteEAulaStudioECodiceScontoPersistonoSuCsv() {
        DemoDataSeeder.seed(utenteDAO, aulaDAO, codiceScontoDAO);

        Utente mario = utenteDAO.findByEmail(EMAIL_MARIO);
        Utente laura = utenteDAO.findByEmail("laura.bianchi@studyhub.it");
        assertInstanceOf(Studente.class, mario);
        assertInstanceOf(Gestore.class, laura);
        assertTrue(utenteDAO.existsByMatricola(MATRICOLA_MARIO));
        assertFalse(utenteDAO.existsByMatricola("0000000"));
        assertEquals(1, utenteDAO.findAllStudenti().size());

        mario.setNome("Mario Aggiornato");
        utenteDAO.save(mario);
        assertEquals("Mario Aggiornato", utenteDAO.findByEmail(EMAIL_MARIO).getNome());

        assertEquals(2, aulaDAO.findAllAttive().size());
        assertEquals(2, aulaDAO.findByGestore("OP-01").size());
        aulaDAO.associaGestore("OP-01", CODICE_TV1);
        assertEquals(2, aulaDAO.findByGestore("OP-01").size());

        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);
        assertNotNull(aula);
        assertEquals(3, aula.getPostazioni().size());
        assertEquals(2, aula.getFasceOrarie().size());
        assertEquals(3, aula.getServiziExtra().size());

        aula.disattiva();
        aulaDAO.saveOrUpdate(aula);
        assertEquals(1, aulaDAO.findAllAttive().size());

        codiceScontoDAO.markAsUsed("STUDY2");
        CodiceSconto usato = codiceScontoDAO.findByCodice("STUDY2");
        assertNotNull(usato);
        assertFalse(usato.isUtilizzabile());
        codiceScontoDAO.save(usato);
        assertFalse(codiceScontoDAO.findByCodice("STUDY2").isUtilizzabile());
    }

    @Test
    void fsPrenotazioneDAOPersisteRicostruisceEAggiornaStato() {
        DemoDataSeeder.seed(utenteDAO, aulaDAO, codiceScontoDAO);

        Studente mario = (Studente) utenteDAO.findByEmail(EMAIL_MARIO);
        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);
        Postazione postazione = aula.getPostazioni().getFirst();
        FasciaOraria fascia = aula.getFasceOrarie().getFirst();

        Prenotazione p = new Prenotazione(mario, aula, postazione, LocalDate.of(2026, 8, 20), fascia);
        p.applicaServizioExtra(aula.getServiziExtra().getFirst());
        p.applicaCodiceSconto(codiceScontoDAO.findByCodice("STUDY2"));
        String codice = p.attivaEGeneraCodice();

        prenotazioneDAO.save(p);
        prenotazioneDAO.save(p);

        Prenotazione ricaricata = prenotazioneDAO.findByCodice(codice);
        assertNotNull(ricaricata);
        assertEquals(codice, ricaricata.getCodiceUnivoco());
        assertEquals(9.0, ricaricata.getImportoTotale());
        assertEquals(1, ricaricata.getServiziExtra().size());
        assertEquals("STUDY2", ricaricata.getCodiceSconto().getCodice());
        assertEquals(1, prenotazioneDAO.findByStudente(MATRICOLA_MARIO).size());
        assertEquals(1, prenotazioneDAO.findByAula(CODICE_TV1).size());

        prenotazioneDAO.updateStato(codice, StatoPrenotazione.COMPLETATA);
        assertEquals(StatoPrenotazione.COMPLETATA, prenotazioneDAO.findByCodice(codice).getStato());

        Prenotazione bozza = new Prenotazione(mario, aula, aula.getPostazioni().get(1),
                LocalDate.of(2026, 8, 21), fascia);
        prenotazioneDAO.save(bozza);
        prenotazioneDAO.save(bozza);
        assertEquals(2, prenotazioneDAO.findByAula(CODICE_TV1).size());
    }

    @Test
    void fsDaoGestisceInputVuotiEFileCorrotti() throws IOException {
        assertNull(utenteDAO.findByEmail(" "));
        assertFalse(utenteDAO.existsByMatricola(null));
        assertNull(aulaDAO.findByCodice(null));
        assertTrue(aulaDAO.findByGestore("").isEmpty());
        assertNull(codiceScontoDAO.findByCodice(" "));
        assertNull(prenotazioneDAO.findByCodice(" "));
        assertTrue(prenotazioneDAO.findByStudente("").isEmpty());
        assertTrue(prenotazioneDAO.findByAula(null).isEmpty());
        codiceScontoDAO.markAsUsed("");
        prenotazioneDAO.updateStato("", StatoPrenotazione.CANCELLATA);

        Path utentiCorrotto = tempDir.resolve("utenti.csv");
        Files.writeString(utentiCorrotto,
                "header\nRUOLO_IGNOTO;A;B;bad@uni.it;pw;true;ID;DET\n",
                StandardCharsets.UTF_8);
        assertThrows(DAOException.class, () -> utenteDAO.findByEmail("bad@uni.it"));

        Path scontiCorrotto = tempDir.resolve("codici_sconto.csv");
        Files.writeString(scontiCorrotto,
                "header\nBAD;BUONO;INVALIDO;2.0;;2027-01-01;true\n",
                StandardCharsets.UTF_8);
        assertThrows(DAOException.class, () -> codiceScontoDAO.findByCodice("BAD"));
    }

    @Test
    void fsRecensioneEComunicazioneDAOPersistonoSuCsv() {
        DemoDataSeeder.seed(utenteDAO, aulaDAO, codiceScontoDAO);
        Studente mario = (Studente) utenteDAO.findByEmail(EMAIL_MARIO);
        Gestore laura = (Gestore) utenteDAO.findByEmail("laura.bianchi@studyhub.it");
        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);

        Prenotazione p = new Prenotazione(mario, aula, aula.getPostazioni().getFirst(),
                LocalDate.of(2026, 8, 22), aula.getFasceOrarie().getFirst());
        String codice = p.attivaEGeneraCodice();
        prenotazioneDAO.save(p);

        Recensione rec = new Recensione(5, "Ottima", LocalDate.of(2026, 8, 23), mario, aula, p);
        recensioneDAO.save(rec);
        assertTrue(recensioneDAO.existsByPrenotazione(codice));
        assertFalse(recensioneDAO.existsByPrenotazione(" "));
        assertEquals(1, recensioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(recensioneDAO.findByAula(" ").isEmpty());

        Comunicazione comAula = new Comunicazione("Avviso", "Testo", "INFO",
                LocalDateTime.now(ZoneId.systemDefault()), laura, aula);
        Comunicazione comGlob = new Comunicazione("Globale", "Testo2", "INFO",
                LocalDateTime.now(ZoneId.systemDefault()), laura, null);
        comunicazioneDAO.save(comAula);
        comunicazioneDAO.save(comGlob);
        assertEquals(2, comunicazioneDAO.findAll().size());
        assertEquals(1, comunicazioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(comunicazioneDAO.findByAula("").isEmpty());
    }
}
