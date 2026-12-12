package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di UtenteDAO.
 */
public class JdbcUtenteDAO implements UtenteDAO {

    private static final String SQL_FIND_BY_EMAIL =
            "SELECT email, ruolo, nome, cognome, password, attivo, codice_identificativo, dettaglio "
                    + "FROM utenti WHERE LOWER(email) = ?";
    private static final String SQL_EXISTS_MATRICOLA =
            "SELECT 1 FROM utenti WHERE ruolo = ? AND UPPER(codice_identificativo) = ?";
    private static final String SQL_FIND_ALL_STUDENTI =
            "SELECT email, ruolo, nome, cognome, password, attivo, codice_identificativo, dettaglio "
                    + "FROM utenti WHERE ruolo = ?";
    private static final String SQL_UPDATE =
            "UPDATE utenti SET ruolo = ?, nome = ?, cognome = ?, password = ?, attivo = ?, "
                    + "codice_identificativo = ?, dettaglio = ? WHERE LOWER(email) = ?";
    private static final String SQL_INSERT =
            "INSERT INTO utenti (email, ruolo, nome, cognome, password, attivo, codice_identificativo, dettaglio) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private final DBConnectionManager connectionManager;

    public JdbcUtenteDAO(DBConnectionManager connectionManager) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
    }

    @Override
    public Utente findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email.trim().toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la ricerca dell'utente per email", e);
        }
    }

    @Override
    public boolean existsByMatricola(String matricola) {
        if (matricola == null || matricola.isBlank()) {
            return false;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_MATRICOLA)) {
            ps.setString(1, Studente.RUOLO);
            ps.setString(2, matricola.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la verifica della matricola", e);
        }
    }

    @Override
    public List<Studente> findAllStudenti() {
        Connection conn = connectionManager.getConnection();
        List<Studente> studenti = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL_STUDENTI)) {
            ps.setString(1, Studente.RUOLO);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    studenti.add((Studente) mapResultSet(rs));
                }
            }
            return studenti;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero degli studenti", e);
        }
    }

    @Override
    public void save(Utente utente) {
        Objects.requireNonNull(utente, "L'utente da salvare non puo' essere null");
        String identificativo = extractIdentificativo(utente);
        String dettaglio = extractDettaglio(utente);
        Connection conn = connectionManager.getConnection();
        try {
            if (!updateUtente(conn, utente, identificativo, dettaglio)) {
                insertUtente(conn, utente, identificativo, dettaglio);
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio dell'utente: " + utente.getEmail(), e);
        }
    }

    private static boolean updateUtente(Connection conn, Utente utente,
                                        String identificativo, String dettaglio) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, utente.determinaRuolo());
            ps.setString(2, utente.getNome());
            ps.setString(3, utente.getCognome());
            ps.setString(4, utente.getPassword());
            ps.setBoolean(5, utente.isAttivo());
            ps.setString(6, identificativo);
            ps.setString(7, dettaglio);
            ps.setString(8, utente.getEmail().toLowerCase(Locale.ROOT));
            return ps.executeUpdate() > 0;
        }
    }

    private static void insertUtente(Connection conn, Utente utente,
                                     String identificativo, String dettaglio) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, utente.getEmail().toLowerCase(Locale.ROOT));
            ps.setString(2, utente.determinaRuolo());
            ps.setString(3, utente.getNome());
            ps.setString(4, utente.getCognome());
            ps.setString(5, utente.getPassword());
            ps.setBoolean(6, utente.isAttivo());
            ps.setString(7, identificativo);
            ps.setString(8, dettaglio);
            ps.executeUpdate();
        }
    }

    private static String extractIdentificativo(Utente utente) {
        if (utente instanceof Studente studente) {
            return studente.getMatricola();
        }
        if (utente instanceof Gestore gestore) {
            return gestore.getCodiceOperatore();
        }
        throw new DAOException("Tipo di utente non supportato in JDBC: " + utente.getClass().getSimpleName());
    }

    private static String extractDettaglio(Utente utente) {
        if (utente instanceof Studente studente) {
            return studente.getUniversita();
        }
        if (utente instanceof Gestore gestore) {
            return gestore.getTelefonoServizio();
        }
        throw new DAOException("Tipo di utente non supportato in JDBC: " + utente.getClass().getSimpleName());
    }

    private static Utente mapResultSet(ResultSet rs) throws SQLException {
        String ruolo = rs.getString("ruolo").trim().toUpperCase(Locale.ROOT);
        String nome = rs.getString("nome");
        String cognome = rs.getString("cognome");
        String email = rs.getString("email");
        String password = rs.getString("password");
        boolean attivo = rs.getBoolean("attivo");
        String identificativo = rs.getString("codice_identificativo");
        String dettaglio = rs.getString("dettaglio");

        if (Studente.RUOLO.equals(ruolo)) {
            return new Studente(nome, cognome, email, password, identificativo, dettaglio, attivo);
        }
        if (Gestore.RUOLO.equals(ruolo)) {
            return new Gestore(nome, cognome, email, password, identificativo, dettaglio, attivo);
        }
        throw new DAOException("Ruolo utente non riconosciuto nel database: " + ruolo);
    }
}
