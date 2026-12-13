package it.studyhub.app;

import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.external.SimulatedEmailBoundary;
import it.studyhub.boundary.external.SimulatedPagamentoBoundary;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.config.UiMode;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.demo.DemoDataSeeder;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.observer.EmailNotificaObserver;
import it.studyhub.observer.GestoreMonitorObserver;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.session.SessionManager;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Contesto applicativo centralizzato che inizializza in modo coerente
 * {@link DAOFactory}, {@link ViewFactory}, servizi esterni simulati e
 * ConcreteObserver (DP5) condivisi tra le viste.
 */
public final class AppContext {

    private final SimulatedPagamentoBoundary pagamentoBoundary;
    private final SimulatedEmailBoundary emailBoundary;
    private final EmailNotificaObserver emailObserver;
    private final GestoreMonitorObserver gestoreMonitorObserver;
    private final AtomicBoolean observersAttached;
    private final AtomicReference<SessioneBean> sessioneCorrente;

    private static final class Holder {
        private static final AppContext INSTANCE = new AppContext();
    }

    private AppContext() {
        this.pagamentoBoundary = new SimulatedPagamentoBoundary();
        this.emailBoundary = new SimulatedEmailBoundary();
        PrenotazioneEventManager eventManager = PrenotazioneEventManager.getInstance();
        this.emailObserver = new EmailNotificaObserver(eventManager, this.emailBoundary);
        this.gestoreMonitorObserver = new GestoreMonitorObserver(eventManager);
        this.observersAttached = new AtomicBoolean(false);
        this.sessioneCorrente = new AtomicReference<>();
    }

    public static AppContext getInstance() {
        return Holder.INSTANCE;
    }

    public void initialize(PersistenceMode persistenceMode, UiMode uiMode) {
        Objects.requireNonNull(persistenceMode, "PersistenceMode non puo' essere null");
        Objects.requireNonNull(uiMode, "UiMode non puo' essere null");
        AppConfig config = AppConfig.getInstance();
        config.setPersistenceMode(persistenceMode);
        config.setUiMode(uiMode);

        DAOFactory.init(persistenceMode);
        ViewFactory.init(uiMode);
        attachObserversIfNeeded();
    }

    public void initializeFromConfig() {
        AppConfig config = AppConfig.getInstance();
        initialize(config.getPersistenceMode(), config.getUiMode());
    }

    /**
     * In modalita' FILESYSTEM popola l'archivio CSV con i dati iniziali una sola volta
     * qualora la directory dati risulti ancora vuota, garantendo la disponibilita'
     * degli account Gestore, delle aule e dei codici sconto fin dal primo avvio.
     */
    public void seedFileSystemIfEmpty() {
        if (AppConfig.getInstance().getPersistenceMode() != PersistenceMode.FILESYSTEM) {
            return;
        }
        DAOFactory factory = DAOFactory.getInstance();
        UtenteDAO utenteDAO = factory.createUtenteDAO();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        if (utenteDAO.findAllStudenti().isEmpty() && aulaDAO.findAllAttive().isEmpty()) {
            DemoDataSeeder.seed(utenteDAO, aulaDAO, factory.createCodiceScontoDAO());
        }
    }

    public void shutdown() {
        sessioneCorrente.set(null);
        SessionManager.getInstance().chiudiTutteLeSessioni();
        PrenotazioneEventManager.getInstance().reset();
        observersAttached.set(false);
        ViewFactory.reset();
        DAOFactory.reset();
    }

    public SessioneBean getSessioneCorrente() {
        return sessioneCorrente.get();
    }

    public void setSessioneCorrente(SessioneBean sessione) {
        this.sessioneCorrente.set(sessione);
    }

    public void pulisciSessioneCorrente() {
        this.sessioneCorrente.set(null);
    }

    private void attachObserversIfNeeded() {
        if (observersAttached.compareAndSet(false, true)) {
            PrenotazioneEventManager manager = PrenotazioneEventManager.getInstance();
            manager.attach(emailObserver);
            manager.attach(gestoreMonitorObserver);
        }
    }

    public SimulatedPagamentoBoundary getPagamentoBoundary() {
        return pagamentoBoundary;
    }

    public SimulatedEmailBoundary getEmailBoundary() {
        return emailBoundary;
    }

    public EmailNotificaObserver getEmailObserver() {
        return emailObserver;
    }

    public GestoreMonitorObserver getGestoreMonitorObserver() {
        return gestoreMonitorObserver;
    }
}
