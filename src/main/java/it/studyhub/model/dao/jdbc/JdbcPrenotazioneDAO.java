package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di PrenotazioneDAO con ricostruzione completa
 * dei riferimenti ad Entity di dominio.
 */
public class JdbcPrenotazioneDAO implements PrenotazioneDAO {

    private static final String SELECT_PRENOTAZIONE_COLS =
            "SELECT p.id_bozza, p.codice_univoco, p.email_studente, p.codice_aula, p.codice_postazione, "
                    + "p.data_sessione, p.ora_inizio, p.ora_fine, p.codice_sconto, p.importo_totale, "
                    + "p.stato, p.timestamp_creazione FROM prenotazioni p ";
    private static final String SQL_FIND_BY_CODICE =
            SELECT_PRENOTAZIONE_COLS + "WHERE UPPER(p.codice_univoco) = ?";
    private static final String SQL_FIND_BY_STUDENTE =
            SELECT_PRENOTAZIONE_COLS
                    + "INNER JOIN utenti u ON LOWER(p.email_studente) = LOWER(u.email) "
                    + "WHERE u.ruolo = ? AND UPPER(u.codice_identificativo) = ?";
    private static final String SQL_FIND_BY_AULA =
            SELECT_PRENOTAZIONE_COLS + "WHERE UPPER(p.codice_aula) = ?";

    private static final String SQL_UPDATE_PRENOTAZIONE =
            "UPDATE prenotazioni SET codice_univoco = ?, email_studente = ?, codice_aula = ?, "
                    + "codice_postazione = ?, data_sessione = ?, ora_inizio = ?, ora_fine = ?, "
                    + "codice_sconto = ?, importo_totale = ?, stato = ?, timestamp_creazione = ? "
                    + "WHERE id_bozza = ?";
    private static final String SQL_INSERT_PRENOTAZIONE =
            "INSERT INTO prenotazioni (id_bozza, codice_univoco, email_studente, codice_aula, codice_postazione, "
                    + "data_sessione, ora_inizio, ora_fine, codice_sconto, importo_totale, stato, timestamp_creazione) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_STATO =
            "UPDATE prenotazioni SET stato = ? WHERE UPPER(codice_univoco) = ?";

    private static final String SQL_SELECT_SERVIZI_EXTRA =
            "SELECT codice_servizio FROM prenotazione_servizi_extra WHERE id_bozza = ?";
    private static final String SQL_DELETE_SERVIZI_EXTRA =
            "DELETE FROM prenotazione_servizi_extra WHERE id_bozza = ?";
    private static final String SQL_INSERT_SERVIZIO_EXTRA =
            "INSERT INTO prenotazione_servizi_extra (id_bozza, codice_aula, codice_servizio) VALUES (?, ?, ?)";

    private final DBConnectionManager connectionManager;
    private final UtenteDAO utenteDAO;
    private final AulaStudioDAO aulaStudioDAO;
    private final CodiceScontoDAO codiceScontoDAO;

    public JdbcPrenotazioneDAO(DBConnectionManager connectionManager, UtenteDAO utenteDAO,
                               AulaStudioDAO aulaStudioDAO, CodiceScontoDAO codiceScontoDAO) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
        this.utenteDAO = Objects.requireNonNull(utenteDAO, "UtenteDAO non puo' essere null");
        this.aulaStudioDAO = Objects.requireNonNull(aulaStudioDAO, "AulaStudioDAO non puo' essere null");
        this.codiceScontoDAO = Objects.requireNonNull(codiceScontoDAO, "CodiceScontoDAO non puo' essere null");
    }

    @Override
    public Prenotazione findByCodice(String codiceUnivoco) {
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            return null;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CODICE)) {
            ps.setString(1, codiceUnivoco.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? hydratePrenotazione(conn, rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la ricerca della prenotazione: " + codiceUnivoco, e);
        }
    }

    @Override
    public List<Prenotazione> findByStudente(String matricola) {
        if (matricola == null || matricola.isBlank()) {
            return List.of();
        }
        Connection conn = connectionManager.getConnection();
        List<Prenotazione> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_STUDENTE)) {
            ps.setString(1, Studente.RUOLO);
            ps.setString(2, matricola.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(hydratePrenotazione(conn, rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle prenotazioni dello studente: " + matricola, e);
        }
    }

    @Override
    public List<Prenotazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        Connection conn = connectionManager.getConnection();
        List<Prenotazione> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_AULA)) {
            ps.setString(1, codiceAula.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(hydratePrenotazione(conn, rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle prenotazioni dell'aula: " + codiceAula, e);
        }
    }

    @Override
    public void save(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione da salvare non puo' essere null");
        Connection conn = connectionManager.getConnection();
        try {
            if (!updatePrenotazione(conn, prenotazione)) {
                insertPrenotazione(conn, prenotazione);
            }
            replaceServiziExtra(conn, prenotazione);
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio della prenotazione: " + prenotazione.getIdBozza(), e);
        }
    }

    @Override
    public void updateStato(String codiceUnivoco, StatoPrenotazione nuovoStato) {
        Objects.requireNonNull(nuovoStato, "Il nuovo stato non puo' essere null");
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            return;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATO)) {
            ps.setString(1, nuovoStato.name());
            ps.setString(2, codiceUnivoco.trim().toUpperCase(Locale.ROOT));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante l'aggiornamento stato della prenotazione: " + codiceUnivoco, e);
        }
    }

    private static boolean updatePrenotazione(Connection conn, Prenotazione p) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PRENOTAZIONE)) {
            setNullableString(ps, 1, p.getCodiceUnivoco());
            ps.setString(2, p.getStudente().getEmail());
            ps.setString(3, p.getAulaStudio().getCodiceAula());
            ps.setString(4, p.getPostazione().getCodicePostazione());
            ps.setObject(5, p.getDataSessione());
            ps.setObject(6, p.getFasciaOraria().getOraInizio());
            ps.setObject(7, p.getFasciaOraria().getOraFine());
            setNullableString(ps, 8, p.getCodiceSconto() != null ? p.getCodiceSconto().getCodice() : null);
            ps.setDouble(9, p.getImportoTotale());
            ps.setString(10, p.getStato().name());
            ps.setObject(11, p.getTimestampCreazione());
            ps.setString(12, p.getIdBozza());
            return ps.executeUpdate() > 0;
        }
    }

    private static void insertPrenotazione(Connection conn, Prenotazione p) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_PRENOTAZIONE)) {
            ps.setString(1, p.getIdBozza());
            setNullableString(ps, 2, p.getCodiceUnivoco());
            ps.setString(3, p.getStudente().getEmail());
            ps.setString(4, p.getAulaStudio().getCodiceAula());
            ps.setString(5, p.getPostazione().getCodicePostazione());
            ps.setObject(6, p.getDataSessione());
            ps.setObject(7, p.getFasciaOraria().getOraInizio());
            ps.setObject(8, p.getFasciaOraria().getOraFine());
            setNullableString(ps, 9, p.getCodiceSconto() != null ? p.getCodiceSconto().getCodice() : null);
            ps.setDouble(10, p.getImportoTotale());
            ps.setString(11, p.getStato().name());
            ps.setObject(12, p.getTimestampCreazione());
            ps.executeUpdate();
        }
    }

    private static void replaceServiziExtra(Connection conn, Prenotazione p) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_SERVIZI_EXTRA)) {
            ps.setString(1, p.getIdBozza());
            ps.executeUpdate();
        }
        if (p.getServiziExtra().isEmpty()) {
            return;
        }
        String codiceAula = p.getAulaStudio().getCodiceAula();
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_SERVIZIO_EXTRA)) {
            ps.setString(1, p.getIdBozza());
            ps.setString(2, codiceAula);
            for (ServizioExtra servizio : p.getServiziExtra()) {
                ps.setString(3, servizio.getCodiceServizio());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Prenotazione hydratePrenotazione(Connection conn, ResultSet rs) throws SQLException {
        String idBozza = rs.getString("id_bozza");
        String codiceUnivoco = rs.getString("codice_univoco");
        Studente studente = resolveStudente(rs.getString("email_studente"));
        AulaStudio aula = resolveAula(rs.getString("codice_aula"));
        Postazione postazione = resolvePostazione(aula, rs.getString("codice_postazione"));
        FasciaOraria fascia = resolveFascia(aula,
                rs.getObject("ora_inizio", LocalTime.class),
                rs.getObject("ora_fine", LocalTime.class));
        List<ServizioExtra> servizi = loadServiziExtraPrenotazione(conn, idBozza, aula);
        CodiceSconto sconto = resolveCodiceSconto(rs.getString("codice_sconto"));
        StatoPrenotazione stato = StatoPrenotazione.valueOf(rs.getString("stato").trim().toUpperCase(Locale.ROOT));

        Prenotazione prenotazione = Prenotazione.builder(
                        studente, aula, postazione, rs.getObject("data_sessione", LocalDate.class), fascia)
                .idBozza(idBozza)
                .codiceUnivoco(codiceUnivoco)
                .serviziExtra(servizi)
                .codiceSconto(sconto)
                .importoTotale(rs.getDouble("importo_totale"))
                .stato(stato)
                .timestampCreazione(rs.getObject("timestamp_creazione", LocalDateTime.class))
                .build();

        aula.registraPrenotazione(prenotazione);
        if (stato == StatoPrenotazione.ATTIVA) {
            aula.registraOccupazionePostazione(postazione, prenotazione.getDataSessione(), fascia);
        }
        return prenotazione;
    }

    private static List<ServizioExtra> loadServiziExtraPrenotazione(Connection conn, String idBozza,
                                                                    AulaStudio aula) throws SQLException {
        List<ServizioExtra> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_SERVIZI_EXTRA)) {
            ps.setString(1, idBozza);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String codiceServizio = rs.getString("codice_servizio");
                    for (ServizioExtra servizio : aula.getServiziExtra()) {
                        if (servizio.getCodiceServizio().equalsIgnoreCase(codiceServizio)) {
                            result.add(servizio);
                            break;
                        }
                    }
                }
            }
        }
        return result;
    }

    private Studente resolveStudente(String email) {
        Utente utente = utenteDAO.findByEmail(email);
        if (utente instanceof Studente studente) {
            return studente;
        }
        throw new DAOException("Studente non trovato nel database: " + email);
    }

    private AulaStudio resolveAula(String codiceAula) {
        AulaStudio aula = aulaStudioDAO.findByCodice(codiceAula);
        if (aula == null) {
            throw new DAOException("Aula studio non trovata nel database: " + codiceAula);
        }
        return aula;
    }

    private static Postazione resolvePostazione(AulaStudio aula, String codicePostazione) {
        for (Postazione p : aula.getPostazioni()) {
            if (p.getCodicePostazione().equalsIgnoreCase(codicePostazione.trim())) {
                return p;
            }
        }
        throw new DAOException("Postazione " + codicePostazione + " non trovata nell'aula " + aula.getCodiceAula());
    }

    private static FasciaOraria resolveFascia(AulaStudio aula, LocalTime oraInizio, LocalTime oraFine) {
        for (FasciaOraria f : aula.getFasceOrarie()) {
            if (f.getOraInizio().equals(oraInizio) && f.getOraFine().equals(oraFine)) {
                return f;
            }
        }
        return new FasciaOraria(oraInizio, oraFine);
    }

    private CodiceSconto resolveCodiceSconto(String codice) {
        if (codice == null || codice.isBlank()) {
            return null;
        }
        return codiceScontoDAO.findByCodice(codice);
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }
}
