package it.studyhub.model.dao;

import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.dao.factory.JdbcDAOFactory;
import it.studyhub.model.dao.jdbc.DBConnectionManager;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.Comunicazione;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Recensione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import it.studyhub.model.domain.enumerations.TipoSconto;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di integrazione JDBC su H2 in modalita' MySQL, validando schema.sql, seed.sql,
 * DBConnectionManager Singleton e tutti i 4 Jdbc*DAO.
 *
 * @author Davide Viola
 */
class JdbcDAOTest {

    private static final String EMAIL_MARIO = "mario.rossi@uniroma2.it";
    private static final String CODICE_TV1 = "AULA-TV1";
    private static final String MATRICOLA_MARIO = "0312345";

    private UtenteDAO utenteDAO;
    private AulaStudioDAO aulaDAO;
    private CodiceScontoDAO codiceScontoDAO;
    private PrenotazioneDAO prenotazioneDAO;
    private RecensioneDAO recensioneDAO;
    private ComunicazioneDAO comunicazioneDAO;

    @BeforeEach
    void setUp() throws IOException, SQLException {
        DAOFactory.reset();
        DBConnectionManager.getInstance().closeConnection();

        String dbName = "studyhub_" + UUID.randomUUID().toString().replace("-", "");
        String jdbcUrl = "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        AppConfig.getInstance().setDbConfig(jdbcUrl, "sa", "");

        Connection conn = DBConnectionManager.getInstance().getConnection();
        executeSqlScript(conn, Path.of("database", "schema.sql"));
        executeSqlScript(conn, Path.of("database", "seed.sql"));

        DAOFactory.init(PersistenceMode.JDBC);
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
        DBConnectionManager.getInstance().closeConnection();
        DAOFactory.reset();
        AppConfig.getInstance().setPersistenceMode(PersistenceMode.DEMO);
    }

    @Test
    void dbConnectionManagerSingletonESeedSqlFunzionanoCorrettamente() {
        assertInstanceOf(JdbcDAOFactory.class, DAOFactory.getInstance());
        DBConnectionManager cm = DBConnectionManager.getInstance();
        assertSame(cm, DBConnectionManager.getInstance());
        assertSame(cm.getConnection(), cm.getConnection());

        Utente mario = utenteDAO.findByEmail(EMAIL_MARIO);
        Utente laura = utenteDAO.findByEmail("laura.bianchi@studyhub.it");
        assertInstanceOf(Studente.class, mario);
        assertInstanceOf(Gestore.class, laura);
        assertTrue(utenteDAO.existsByMatricola(MATRICOLA_MARIO));
        assertFalse(utenteDAO.existsByMatricola("9999999"));
        assertEquals(1, utenteDAO.findAllStudenti().size());

        assertEquals(2, aulaDAO.findAllAttive().size());
        assertEquals(2, aulaDAO.findByGestore("OP-01").size());
        assertNotNull(codiceScontoDAO.findByCodice("STUDY2"));
        assertNotNull(codiceScontoDAO.findByCodice("TORV20"));
    }

    @Test
    void jdbcUtenteEAulaStudioECodiceScontoSupportanoUpsertEQuery() {
        Studente nuovo = new Studente("Giulia", "Verdi", "giulia.verdi@uniroma2.it", "Pass123!",
                "0399999", "Tor Vergata");
        utenteDAO.save(nuovo);
        nuovo.setUniversita("Sapienza");
        utenteDAO.save(nuovo);

        Gestore nuovoGestore = new Gestore("Marco", "Neri", "marco.neri@studyhub.it", "Gest123!",
                "OP-02", "0672599999");
        utenteDAO.save(nuovoGestore);
        assertInstanceOf(Gestore.class, utenteDAO.findByEmail("marco.neri@studyhub.it"));

        Studente ricaricato = (Studente) utenteDAO.findByEmail("giulia.verdi@uniroma2.it");
        assertNotNull(ricaricato);
        assertEquals("Sapienza", ricaricato.getUniversita());
        assertEquals(2, utenteDAO.findAllStudenti().size());

        AulaStudio nuovaAula = new AulaStudio("AULA-NEW", "Nuova Aula", "Via Roma 10",
                15, 3.00, List.of());
        nuovaAula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(8, 0), LocalTime.of(12, 0), 1.2));
        nuovaAula.aggiungiOAggiornaPostazione(new Postazione("N1", "Zona A", "Presa"));
        nuovaAula.aggiungiOAggiornaServizioExtra(new ServizioExtra("EXT-NEW", "Cuffie", "Noise cancelling",
                2.0, TipoTariffaServizio.FISSA));
        aulaDAO.saveOrUpdate(nuovaAula);
        aulaDAO.associaGestore("OP-02", "AULA-NEW");
        assertEquals(1, aulaDAO.findByGestore("OP-02").size());

        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);
        assertNotNull(aula);
        aula.aggiornaConfigurazione("Aula TV Rinnovata", aula.getIndirizzo(), 35, 2.50, aula.getServiziInclusi());
        aula.aggiungiOAggiornaPostazione(new Postazione("D4", "Zona Silenziosa", "USB-C"));
        aulaDAO.saveOrUpdate(aula);
        aulaDAO.associaGestore("OP-01", CODICE_TV1);

        AulaStudio aggiornata = aulaDAO.findByCodice(CODICE_TV1);
        assertEquals("Aula TV Rinnovata", aggiornata.getNome());
        assertEquals(4, aggiornata.getPostazioni().size());

        CodiceSconto promo = new CodiceSconto("ESTATE10", "BUONO", TipoSconto.PERCENTUALE,
                10.0, null, LocalDate.of(2027, 9, 30), true);
        codiceScontoDAO.save(promo);
        codiceScontoDAO.save(promo);
        codiceScontoDAO.markAsUsed("ESTATE10");
        assertFalse(codiceScontoDAO.findByCodice("ESTATE10").isUtilizzabile());
    }

    @Test
    void jdbcPrenotazioneDAOSalvaRicostruisceEAggiornaStato() {
        Studente mario = (Studente) utenteDAO.findByEmail(EMAIL_MARIO);
        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);
        Postazione postazione = aula.getPostazioni().getFirst();
        FasciaOraria fascia = aula.getFasceOrarie().getFirst();

        Prenotazione p = new Prenotazione(mario, aula, postazione, LocalDate.of(2026, 9, 10), fascia);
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

        prenotazioneDAO.updateStato(codice, StatoPrenotazione.CANCELLATA);
        assertEquals(StatoPrenotazione.CANCELLATA, prenotazioneDAO.findByCodice(codice).getStato());

        Prenotazione bozza = new Prenotazione(mario, aula, aula.getPostazioni().get(1),
                LocalDate.of(2026, 9, 11), fascia);
        prenotazioneDAO.save(bozza);
        assertEquals(2, prenotazioneDAO.findByAula(CODICE_TV1).size());
    }

    @Test
    void dbConnectionManagerRiconnetteAlCambioUrlEGestisceErrore() {
        DBConnectionManager cm = DBConnectionManager.getInstance();
        Connection prima = cm.getConnection();

        String secondDb = "jdbc:h2:mem:studyhub_alt_" + UUID.randomUUID().toString().replace("-", "") + ";MODE=MySQL";
        AppConfig.getInstance().setDbConfig(secondDb, "sa", "");
        Connection seconda = cm.getConnection();
        assertNotEquals(prima, seconda);

        AppConfig.getInstance().setDbConfig("jdbc:invalid-driver://localhost/none", "sa", "");
        assertThrows(DAOException.class, cm::getConnection);
    }

    @Test
    void jdbcRecensioneEComunicazioneDAOPersistonoSuSql() {
        Studente mario = (Studente) utenteDAO.findByEmail(EMAIL_MARIO);
        Gestore laura = (Gestore) utenteDAO.findByEmail("laura.bianchi@studyhub.it");
        AulaStudio aula = aulaDAO.findByCodice(CODICE_TV1);

        Prenotazione p = new Prenotazione(mario, aula, aula.getPostazioni().getFirst(),
                LocalDate.of(2026, 9, 15), aula.getFasceOrarie().getFirst());
        String codice = p.attivaEGeneraCodice();
        prenotazioneDAO.save(p);

        Recensione rec = new Recensione(4, "Molto comoda", LocalDate.of(2026, 9, 16), mario, aula, p);
        recensioneDAO.save(rec);
        assertTrue(recensioneDAO.existsByPrenotazione(codice));
        assertFalse(recensioneDAO.existsByPrenotazione(" "));
        assertEquals(1, recensioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(recensioneDAO.findByAula(null).isEmpty());

        Comunicazione comAula = new Comunicazione("Avviso", "Chiusura", "AVVISO",
                LocalDateTime.now(ZoneId.systemDefault()), laura, aula);
        Comunicazione comGlob = new Comunicazione("Generale", "Orari", "INFO",
                LocalDateTime.now(ZoneId.systemDefault()), laura, null);
        comunicazioneDAO.save(comAula);
        comunicazioneDAO.save(comGlob);
        assertEquals(2, comunicazioneDAO.findAll().size());
        assertEquals(1, comunicazioneDAO.findByAula(CODICE_TV1).size());
        assertTrue(comunicazioneDAO.findByAula(" ").isEmpty());
    }

    @Test
    void jdbcDaoGestisceInputNullOVuotiSenzaErrori() {
        assertNull(utenteDAO.findByEmail(null));
        assertFalse(utenteDAO.existsByMatricola(" "));
        assertNull(aulaDAO.findByCodice(" "));
        assertTrue(aulaDAO.findByGestore(null).isEmpty());
        assertNull(codiceScontoDAO.findByCodice(""));
        assertNull(prenotazioneDAO.findByCodice(null));
        assertTrue(prenotazioneDAO.findByStudente(" ").isEmpty());
        assertTrue(prenotazioneDAO.findByAula("").isEmpty());

        codiceScontoDAO.markAsUsed(null);
        prenotazioneDAO.updateStato(" ", StatoPrenotazione.COMPLETATA);
        assertNull(prenotazioneDAO.findByCodice("SH-INESISTENTE"));
    }

    private static void executeSqlScript(Connection conn, Path scriptPath) throws IOException, SQLException {
        String content = Files.readString(scriptPath, StandardCharsets.UTF_8);
        StringBuilder cleaned = new StringBuilder();
        for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        for (String rawStmt : cleaned.toString().split(";")) {
            String sql = rawStmt.trim();
            if (!sql.isEmpty()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                }
            }
        }
    }
}
