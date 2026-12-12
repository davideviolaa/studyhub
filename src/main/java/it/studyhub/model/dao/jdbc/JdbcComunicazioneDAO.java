package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Comunicazione;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di ComunicazioneDAO.
 */
public class JdbcComunicazioneDAO implements ComunicazioneDAO {

    private static final String SELECT_COLS =
            "SELECT email_mittente, codice_aula, tipologia_avviso, oggetto, testo_messaggio, data_invio "
                    + "FROM comunicazioni ";
    private static final String SQL_INSERT =
            "INSERT INTO comunicazioni (email_mittente, codice_aula, tipologia_avviso, oggetto, testo_messaggio, data_invio) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_FIND_ALL = SELECT_COLS + "ORDER BY data_invio DESC";
    private static final String SQL_FIND_BY_AULA = SELECT_COLS + "WHERE UPPER(codice_aula) = ? ORDER BY data_invio DESC";

    private final DBConnectionManager connectionManager;
    private final UtenteDAO utenteDAO;
    private final AulaStudioDAO aulaStudioDAO;

    public JdbcComunicazioneDAO(DBConnectionManager connectionManager, UtenteDAO utenteDAO,
                                AulaStudioDAO aulaStudioDAO) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
        this.utenteDAO = Objects.requireNonNull(utenteDAO, "UtenteDAO non puo' essere null");
        this.aulaStudioDAO = Objects.requireNonNull(aulaStudioDAO, "AulaStudioDAO non puo' essere null");
    }

    @Override
    public void save(Comunicazione comunicazione) {
        Objects.requireNonNull(comunicazione, "La comunicazione da salvare non puo' essere null");
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, comunicazione.getMittente().getEmail());
            if (comunicazione.getAulaDestinataria() != null) {
                ps.setString(2, comunicazione.getAulaDestinataria().getCodiceAula());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, comunicazione.getTipologiaAvviso());
            ps.setString(4, comunicazione.getOggetto());
            ps.setString(5, comunicazione.getTestoMessaggio());
            ps.setObject(6, comunicazione.getDataInvio());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio della comunicazione", e);
        }
    }

    @Override
    public List<Comunicazione> findAll() {
        Connection conn = connectionManager.getConnection();
        List<Comunicazione> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(hydrateComunicazione(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle comunicazioni", e);
        }
    }

    @Override
    public List<Comunicazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        Connection conn = connectionManager.getConnection();
        List<Comunicazione> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_AULA)) {
            ps.setString(1, codiceAula.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(hydrateComunicazione(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle comunicazioni per aula: " + codiceAula, e);
        }
    }

    private Comunicazione hydrateComunicazione(ResultSet rs) throws SQLException {
        String emailMittente = rs.getString("email_mittente");
        Utente utente = utenteDAO.findByEmail(emailMittente);
        if (!(utente instanceof Gestore mittente)) {
            throw new DAOException("Gestore mittente non trovato nel database: " + emailMittente);
        }
        String codiceAula = rs.getString("codice_aula");
        AulaStudio aula = (codiceAula == null || codiceAula.isBlank()) ? null : aulaStudioDAO.findByCodice(codiceAula);
        return new Comunicazione(
                rs.getString("oggetto"),
                rs.getString("testo_messaggio"),
                rs.getString("tipologia_avviso"),
                rs.getObject("data_invio", LocalDateTime.class),
                mittente,
                aula
        );
    }
}
