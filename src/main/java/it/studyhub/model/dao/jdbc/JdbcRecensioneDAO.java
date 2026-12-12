package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Recensione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di RecensioneDAO.
 */
public class JdbcRecensioneDAO implements RecensioneDAO {

    private static final String SQL_INSERT =
            "INSERT INTO recensioni (codice_prenotazione, codice_aula, punteggio, commento, data_pubblicazione) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_FIND_BY_AULA =
            "SELECT codice_prenotazione, punteggio, commento, data_pubblicazione "
                    + "FROM recensioni WHERE UPPER(codice_aula) = ?";
    private static final String SQL_EXISTS_BY_PRENOTAZIONE =
            "SELECT 1 FROM recensioni WHERE UPPER(codice_prenotazione) = ?";

    private final DBConnectionManager connectionManager;
    private final PrenotazioneDAO prenotazioneDAO;

    public JdbcRecensioneDAO(DBConnectionManager connectionManager, PrenotazioneDAO prenotazioneDAO) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
        this.prenotazioneDAO = Objects.requireNonNull(prenotazioneDAO, "PrenotazioneDAO non puo' essere null");
    }

    @Override
    public void save(Recensione recensione) {
        Objects.requireNonNull(recensione, "La recensione da salvare non puo' essere null");
        String codicePren = recensione.getPrenotazione().getCodiceUnivoco();
        if (codicePren == null || codicePren.isBlank()) {
            throw new DAOException("Impossibile salvare una recensione senza codice prenotazione univoco");
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, codicePren.trim().toUpperCase(Locale.ROOT));
            ps.setString(2, recensione.getAulaStudio().getCodiceAula().toUpperCase(Locale.ROOT));
            ps.setInt(3, recensione.getPunteggio());
            ps.setString(4, recensione.getCommento());
            ps.setObject(5, recensione.getDataPubblicazione());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio della recensione", e);
        }
    }

    @Override
    public List<Recensione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        Connection conn = connectionManager.getConnection();
        List<Recensione> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_AULA)) {
            ps.setString(1, codiceAula.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(hydrateRecensione(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle recensioni dell'aula: " + codiceAula, e);
        }
    }

    @Override
    public boolean existsByPrenotazione(String codicePrenotazione) {
        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return false;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_BY_PRENOTAZIONE)) {
            ps.setString(1, codicePrenotazione.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la verifica esistenza recensione", e);
        }
    }

    private Recensione hydrateRecensione(ResultSet rs) throws SQLException {
        String codicePren = rs.getString("codice_prenotazione");
        Prenotazione prenotazione = prenotazioneDAO.findByCodice(codicePren);
        if (prenotazione == null) {
            throw new DAOException("Prenotazione non trovata per la recensione JDBC: " + codicePren);
        }
        return new Recensione(
                rs.getInt("punteggio"),
                rs.getString("commento"),
                rs.getObject("data_pubblicazione", LocalDate.class),
                prenotazione.getStudente(),
                prenotazione.getAulaStudio(),
                prenotazione
        );
    }
}
