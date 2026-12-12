package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.enumerations.TipoSconto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di CodiceScontoDAO.
 */
public class JdbcCodiceScontoDAO implements CodiceScontoDAO {

    private static final String SQL_FIND_BY_CODICE =
            "SELECT codice, tipologia, tipo_sconto, valore_sconto, universita_convenzionata, "
                    + "data_scadenza, utilizzabile FROM codici_sconto WHERE UPPER(codice) = ?";
    private static final String SQL_UPDATE =
            "UPDATE codici_sconto SET tipologia = ?, tipo_sconto = ?, valore_sconto = ?, "
                    + "universita_convenzionata = ?, data_scadenza = ?, utilizzabile = ? WHERE UPPER(codice) = ?";
    private static final String SQL_INSERT =
            "INSERT INTO codici_sconto (codice, tipologia, tipo_sconto, valore_sconto, "
                    + "universita_convenzionata, data_scadenza, utilizzabile) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_MARK_USED =
            "UPDATE codici_sconto SET utilizzabile = FALSE WHERE UPPER(codice) = ?";

    private final DBConnectionManager connectionManager;

    public JdbcCodiceScontoDAO(DBConnectionManager connectionManager) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
    }

    @Override
    public CodiceSconto findByCodice(String codice) {
        if (codice == null || codice.isBlank()) {
            return null;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CODICE)) {
            ps.setString(1, codice.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la ricerca del codice sconto: " + codice, e);
        }
    }

    @Override
    public void save(CodiceSconto codiceSconto) {
        Objects.requireNonNull(codiceSconto, "Il codice sconto da salvare non puo' essere null");
        Connection conn = connectionManager.getConnection();
        try {
            if (!updateCodice(conn, codiceSconto)) {
                insertCodice(conn, codiceSconto);
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio del codice sconto: " + codiceSconto.getCodice(), e);
        }
    }

    @Override
    public void markAsUsed(String codice) {
        if (codice == null || codice.isBlank()) {
            return;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_MARK_USED)) {
            ps.setString(1, codice.trim().toUpperCase(Locale.ROOT));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante l'aggiornamento del codice sconto: " + codice, e);
        }
    }

    private static boolean updateCodice(Connection conn, CodiceSconto sconto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, sconto.getTipologia());
            ps.setString(2, sconto.getTipoSconto().name());
            ps.setDouble(3, sconto.getValoreSconto());
            setNullableString(ps, 4, sconto.getUniversitaConvenzionata());
            ps.setObject(5, sconto.getDataScadenza());
            ps.setBoolean(6, sconto.isUtilizzabile());
            ps.setString(7, sconto.getCodice().toUpperCase(Locale.ROOT));
            return ps.executeUpdate() > 0;
        }
    }

    private static void insertCodice(Connection conn, CodiceSconto sconto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, sconto.getCodice().toUpperCase(Locale.ROOT));
            ps.setString(2, sconto.getTipologia());
            ps.setString(3, sconto.getTipoSconto().name());
            ps.setDouble(4, sconto.getValoreSconto());
            setNullableString(ps, 5, sconto.getUniversitaConvenzionata());
            ps.setObject(6, sconto.getDataScadenza());
            ps.setBoolean(7, sconto.isUtilizzabile());
            ps.executeUpdate();
        }
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static CodiceSconto mapResultSet(ResultSet rs) throws SQLException {
        return new CodiceSconto(
                rs.getString("codice"),
                rs.getString("tipologia"),
                TipoSconto.valueOf(rs.getString("tipo_sconto").trim().toUpperCase(Locale.ROOT)),
                rs.getDouble("valore_sconto"),
                rs.getString("universita_convenzionata"),
                rs.getObject("data_scadenza", LocalDate.class),
                rs.getBoolean("utilizzabile")
        );
    }
}
