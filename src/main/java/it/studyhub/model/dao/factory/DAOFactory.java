package it.studyhub.model.dao.factory;

import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.dao.UtenteDAO;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Abstract Factory + Singleton per l'accesso disaccoppiato alla persistenza
 * (modalita' DEMO, FILESYSTEM e JDBC).
 */
public abstract class DAOFactory {

    private static final AtomicReference<DAOFactory> INSTANCE = new AtomicReference<>();

    protected DAOFactory() {
        // Sottoclassi concrete della famiglia Abstract Factory
    }

    public static void init(PersistenceMode mode) {
        Objects.requireNonNull(mode, "La modalita' di persistenza non puo' essere null");
        INSTANCE.set(createFactoryForMode(mode));
    }

    public static DAOFactory getInstance() {
        DAOFactory current = INSTANCE.get();
        if (current != null) {
            return current;
        }
        return INSTANCE.updateAndGet(existing -> existing != null
                ? existing
                : createFactoryForMode(AppConfig.getInstance().getPersistenceMode()));
    }

    public static void reset() {
        INSTANCE.set(null);
    }

    private static DAOFactory createFactoryForMode(PersistenceMode mode) {
        return switch (mode) {
            case DEMO -> new DemoDAOFactory();
            case FILESYSTEM -> new FileSystemDAOFactory();
            case JDBC -> new JdbcDAOFactory();
        };
    }

    public abstract UtenteDAO createUtenteDAO();

    public abstract AulaStudioDAO createAulaStudioDAO();

    public abstract PrenotazioneDAO createPrenotazioneDAO();

    public abstract CodiceScontoDAO createCodiceScontoDAO();

    public abstract RecensioneDAO createRecensioneDAO();

    public abstract ComunicazioneDAO createComunicazioneDAO();
}
