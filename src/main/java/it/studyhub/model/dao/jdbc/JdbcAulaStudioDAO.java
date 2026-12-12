package it.studyhub.model.dao.jdbc;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.enumerations.StatoPostazione;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione JDBC di AulaStudioDAO e dei relativi aggregati relazionali.
 */
public class JdbcAulaStudioDAO implements AulaStudioDAO {

    private static final String SELECT_AULA_COLS =
            "SELECT codice_aula, nome, indirizzo, capienza_massima, tariffa_oraria, servizi_inclusi, attiva ";
    private static final String SQL_FIND_ALL_ATTIVE = SELECT_AULA_COLS + "FROM aule_studio WHERE attiva = TRUE";
    private static final String SQL_FIND_BY_CODICE = SELECT_AULA_COLS + "FROM aule_studio WHERE UPPER(codice_aula) = ?";
    private static final String SQL_FIND_BY_GESTORE =
            "SELECT a.codice_aula, a.nome, a.indirizzo, a.capienza_massima, a.tariffa_oraria, "
                    + "a.servizi_inclusi, a.attiva FROM aule_studio a "
                    + "INNER JOIN gestore_aule g ON a.codice_aula = g.codice_aula "
                    + "WHERE UPPER(g.codice_operatore) = ?";

    private static final String SQL_UPDATE_AULA =
            "UPDATE aule_studio SET nome = ?, indirizzo = ?, capienza_massima = ?, tariffa_oraria = ?, "
                    + "servizi_inclusi = ?, attiva = ? WHERE UPPER(codice_aula) = ?";
    private static final String SQL_INSERT_AULA =
            "INSERT INTO aule_studio (codice_aula, nome, indirizzo, capienza_massima, tariffa_oraria, "
                    + "servizi_inclusi, attiva) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_POSTAZIONI =
            "SELECT codice_postazione, zona, dotazione_base, stato FROM postazioni WHERE UPPER(codice_aula) = ?";
    private static final String SQL_UPDATE_POSTAZIONE =
            "UPDATE postazioni SET zona = ?, dotazione_base = ?, stato = ? "
                    + "WHERE UPPER(codice_aula) = ? AND UPPER(codice_postazione) = ?";
    private static final String SQL_INSERT_POSTAZIONE =
            "INSERT INTO postazioni (codice_aula, codice_postazione, zona, dotazione_base, stato) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_FASCE =
            "SELECT ora_inizio, ora_fine, coefficiente_tariffa FROM fasce_orarie WHERE UPPER(codice_aula) = ?";
    private static final String SQL_UPDATE_FASCIA =
            "UPDATE fasce_orarie SET coefficiente_tariffa = ? "
                    + "WHERE UPPER(codice_aula) = ? AND ora_inizio = ? AND ora_fine = ?";
    private static final String SQL_INSERT_FASCIA =
            "INSERT INTO fasce_orarie (codice_aula, ora_inizio, ora_fine, coefficiente_tariffa) "
                    + "VALUES (?, ?, ?, ?)";

    private static final String SQL_SELECT_SERVIZI =
            "SELECT codice_servizio, nome, descrizione, costo_unitario, tipo_tariffa, disponibile "
                    + "FROM servizi_extra WHERE UPPER(codice_aula) = ?";
    private static final String SQL_UPDATE_SERVIZIO =
            "UPDATE servizi_extra SET nome = ?, descrizione = ?, costo_unitario = ?, tipo_tariffa = ?, disponibile = ? "
                    + "WHERE UPPER(codice_aula) = ? AND UPPER(codice_servizio) = ?";
    private static final String SQL_INSERT_SERVIZIO =
            "INSERT INTO servizi_extra (codice_aula, codice_servizio, nome, descrizione, costo_unitario, "
                    + "tipo_tariffa, disponibile) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_EXISTS_GESTORE_AULA =
            "SELECT 1 FROM gestore_aule WHERE UPPER(codice_operatore) = ? AND UPPER(codice_aula) = ?";
    private static final String SQL_INSERT_GESTORE_AULA =
            "INSERT INTO gestore_aule (codice_operatore, codice_aula) VALUES (?, ?)";

    private final DBConnectionManager connectionManager;

    public JdbcAulaStudioDAO(DBConnectionManager connectionManager) {
        this.connectionManager = Objects.requireNonNull(connectionManager, "DBConnectionManager non puo' essere null");
    }

    @Override
    public List<AulaStudio> findAllAttive() {
        Connection conn = connectionManager.getConnection();
        List<AulaStudio> aule = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL_ATTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                aule.add(mapAndHydrateAula(conn, rs));
            }
            return aule;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle aule attive", e);
        }
    }

    @Override
    public AulaStudio findByCodice(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return null;
        }
        Connection conn = connectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CODICE)) {
            ps.setString(1, codiceAula.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAndHydrateAula(conn, rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante la ricerca dell'aula: " + codiceAula, e);
        }
    }

    @Override
    public List<AulaStudio> findByGestore(String codiceOperatore) {
        if (codiceOperatore == null || codiceOperatore.isBlank()) {
            return List.of();
        }
        Connection conn = connectionManager.getConnection();
        List<AulaStudio> aule = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_GESTORE)) {
            ps.setString(1, codiceOperatore.trim().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aule.add(mapAndHydrateAula(conn, rs));
                }
            }
            return aule;
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il recupero delle aule del gestore: " + codiceOperatore, e);
        }
    }

    @Override
    public void saveOrUpdate(AulaStudio aula) {
        Objects.requireNonNull(aula, "L'aula studio da salvare non puo' essere null");
        Connection conn = connectionManager.getConnection();
        try {
            upsertAula(conn, aula);
            upsertPostazioni(conn, aula);
            upsertFasceOrarie(conn, aula);
            upsertServiziExtra(conn, aula);
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante il salvataggio dell'aula studio: " + aula.getCodiceAula(), e);
        }
    }

    @Override
    public void associaGestore(String codiceOperatore, String codiceAula) {
        Objects.requireNonNull(codiceOperatore, "Il codice operatore non puo' essere null");
        Objects.requireNonNull(codiceAula, "Il codice aula non puo' essere null");
        String op = codiceOperatore.trim().toUpperCase(Locale.ROOT);
        String aula = codiceAula.trim().toUpperCase(Locale.ROOT);
        Connection conn = connectionManager.getConnection();
        try {
            if (existsGestoreAula(conn, op, aula)) {
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_GESTORE_AULA)) {
                ps.setString(1, op);
                ps.setString(2, aula);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DAOException("Errore JDBC durante l'associazione gestore-aula", e);
        }
    }

    private static boolean existsGestoreAula(Connection conn, String op, String aula) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_GESTORE_AULA)) {
            ps.setString(1, op);
            ps.setString(2, aula);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void upsertAula(Connection conn, AulaStudio aula) throws SQLException {
        String codice = aula.getCodiceAula().toUpperCase(Locale.ROOT);
        String serviziInclusi = String.join("|", aula.getServiziInclusi());
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_AULA)) {
            ps.setString(1, aula.getNome());
            ps.setString(2, aula.getIndirizzo());
            ps.setInt(3, aula.getCapienzaMassima());
            ps.setDouble(4, aula.getTariffaOraria());
            ps.setString(5, serviziInclusi);
            ps.setBoolean(6, aula.isAttiva());
            ps.setString(7, codice);
            if (ps.executeUpdate() > 0) {
                return;
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_AULA)) {
            ps.setString(1, codice);
            ps.setString(2, aula.getNome());
            ps.setString(3, aula.getIndirizzo());
            ps.setInt(4, aula.getCapienzaMassima());
            ps.setDouble(5, aula.getTariffaOraria());
            ps.setString(6, serviziInclusi);
            ps.setBoolean(7, aula.isAttiva());
            ps.executeUpdate();
        }
    }

    private static void upsertPostazioni(Connection conn, AulaStudio aula) throws SQLException {
        String codiceAula = aula.getCodiceAula().toUpperCase(Locale.ROOT);
        try (PreparedStatement updatePs = conn.prepareStatement(SQL_UPDATE_POSTAZIONE);
             PreparedStatement insertPs = conn.prepareStatement(SQL_INSERT_POSTAZIONE)) {
            updatePs.setString(4, codiceAula);
            insertPs.setString(1, codiceAula);
            for (Postazione p : aula.getPostazioni()) {
                updatePs.setString(1, p.getZona());
                updatePs.setString(2, p.getDotazioneBase());
                updatePs.setString(3, p.getStato().name());
                updatePs.setString(5, p.getCodicePostazione().toUpperCase(Locale.ROOT));
                if (updatePs.executeUpdate() == 0) {
                    insertPs.setString(2, p.getCodicePostazione());
                    insertPs.setString(3, p.getZona());
                    insertPs.setString(4, p.getDotazioneBase());
                    insertPs.setString(5, p.getStato().name());
                    insertPs.executeUpdate();
                }
            }
        }
    }

    private static void upsertFasceOrarie(Connection conn, AulaStudio aula) throws SQLException {
        String codiceAula = aula.getCodiceAula().toUpperCase(Locale.ROOT);
        try (PreparedStatement updatePs = conn.prepareStatement(SQL_UPDATE_FASCIA);
             PreparedStatement insertPs = conn.prepareStatement(SQL_INSERT_FASCIA)) {
            updatePs.setString(2, codiceAula);
            insertPs.setString(1, codiceAula);
            for (FasciaOraria f : aula.getFasceOrarie()) {
                updatePs.setDouble(1, f.getCoefficienteTariffa());
                updatePs.setObject(3, f.getOraInizio());
                updatePs.setObject(4, f.getOraFine());
                if (updatePs.executeUpdate() == 0) {
                    insertPs.setObject(2, f.getOraInizio());
                    insertPs.setObject(3, f.getOraFine());
                    insertPs.setDouble(4, f.getCoefficienteTariffa());
                    insertPs.executeUpdate();
                }
            }
        }
    }

    private static void upsertServiziExtra(Connection conn, AulaStudio aula) throws SQLException {
        String codiceAula = aula.getCodiceAula().toUpperCase(Locale.ROOT);
        try (PreparedStatement updatePs = conn.prepareStatement(SQL_UPDATE_SERVIZIO);
             PreparedStatement insertPs = conn.prepareStatement(SQL_INSERT_SERVIZIO)) {
            updatePs.setString(6, codiceAula);
            insertPs.setString(1, codiceAula);
            for (ServizioExtra s : aula.getServiziExtra()) {
                updatePs.setString(1, s.getNome());
                updatePs.setString(2, s.getDescrizione());
                updatePs.setDouble(3, s.getCostoUnitario());
                updatePs.setString(4, s.getTipoTariffa().name());
                updatePs.setBoolean(5, s.isDisponibile());
                updatePs.setString(7, s.getCodiceServizio().toUpperCase(Locale.ROOT));
                if (updatePs.executeUpdate() == 0) {
                    insertPs.setString(2, s.getCodiceServizio());
                    insertPs.setString(3, s.getNome());
                    insertPs.setString(4, s.getDescrizione());
                    insertPs.setDouble(5, s.getCostoUnitario());
                    insertPs.setString(6, s.getTipoTariffa().name());
                    insertPs.setBoolean(7, s.isDisponibile());
                    insertPs.executeUpdate();
                }
            }
        }
    }

    private static AulaStudio mapAndHydrateAula(Connection conn, ResultSet rs) throws SQLException {
        AulaStudio aula = new AulaStudio(
                rs.getString("codice_aula"),
                rs.getString("nome"),
                rs.getString("indirizzo"),
                rs.getInt("capienza_massima"),
                rs.getDouble("tariffa_oraria"),
                splitServiziInclusi(rs.getString("servizi_inclusi")),
                rs.getBoolean("attiva")
        );
        loadPostazioni(conn, aula);
        loadFasceOrarie(conn, aula);
        loadServiziExtra(conn, aula);
        return aula;
    }

    private static void loadPostazioni(Connection conn, AulaStudio aula) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_POSTAZIONI)) {
            ps.setString(1, aula.getCodiceAula().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aula.aggiungiOAggiornaPostazione(new Postazione(
                            rs.getString("codice_postazione"),
                            rs.getString("zona"),
                            rs.getString("dotazione_base"),
                            StatoPostazione.valueOf(rs.getString("stato").trim().toUpperCase(Locale.ROOT))
                    ));
                }
            }
        }
    }

    private static void loadFasceOrarie(Connection conn, AulaStudio aula) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_FASCE)) {
            ps.setString(1, aula.getCodiceAula().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(
                            rs.getObject("ora_inizio", LocalTime.class),
                            rs.getObject("ora_fine", LocalTime.class),
                            rs.getDouble("coefficiente_tariffa")
                    ));
                }
            }
        }
    }

    private static void loadServiziExtra(Connection conn, AulaStudio aula) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT_SERVIZI)) {
            ps.setString(1, aula.getCodiceAula().toUpperCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aula.aggiungiOAggiornaServizioExtra(new ServizioExtra(
                            rs.getString("codice_servizio"),
                            rs.getString("nome"),
                            rs.getString("descrizione"),
                            rs.getDouble("costo_unitario"),
                            TipoTariffaServizio.valueOf(rs.getString("tipo_tariffa").trim().toUpperCase(Locale.ROOT)),
                            rs.getBoolean("disponibile")
                    ));
                }
            }
        }
    }

    private static List<String> splitServiziInclusi(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.split("\\|");
        List<String> list = new ArrayList<>(parts.length);
        for (String part : parts) {
            if (!part.isBlank()) {
                list.add(part.trim());
            }
        }
        return list;
    }
}
