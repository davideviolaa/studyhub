package it.studyhub.model.dao.jdbc;

import it.studyhub.config.AppConfig;
import it.studyhub.exception.DAOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Singleton responsabile della gestione centralizzata della connessione JDBC
 * verso il database relazionale configurato in {@link AppConfig}.
 */
public final class DBConnectionManager {

    private Connection connection;
    private String activeUrl;

    private static final class Holder {
        private static final DBConnectionManager INSTANCE = new DBConnectionManager();
    }

    private DBConnectionManager() {
        // Costruttore privato per pattern Singleton
    }

    public static DBConnectionManager getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized Connection getConnection() {
        AppConfig config = AppConfig.getInstance();
        String configuredUrl = config.getDbUrl();
        try {
            if (connection != null && !connection.isClosed() && Objects.equals(activeUrl, configuredUrl)) {
                return connection;
            }
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            connection = DriverManager.getConnection(configuredUrl, config.getDbUser(), config.getDbPassword());
            activeUrl = configuredUrl;
            return connection;
        } catch (SQLException e) {
            connection = null;
            activeUrl = null;
            throw new DAOException("Impossibile stabilire la connessione JDBC verso: " + configuredUrl, e);
        }
    }

    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                throw new DAOException("Errore durante la chiusura della connessione JDBC", e);
            } finally {
                connection = null;
                activeUrl = null;
            }
        }
    }
}
