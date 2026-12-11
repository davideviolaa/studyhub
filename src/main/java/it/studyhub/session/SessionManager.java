package it.studyhub.session;

import it.studyhub.model.domain.Utente;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Singleton thread-safe responsabile del ciclo di vita delle sessioni multi-utente
 * (De Angelis, Lez. 41-42 Slide 41). Mantiene una mappa di sessioni attive indicizzate
 * per {@code sessionId} consentendo ai Controller applicativi di rimanere stateless.
 */
public final class SessionManager {

    private final ConcurrentMap<String, Sessione> sessioniAttive;

    private static final class Holder {
        private static final SessionManager INSTANCE = new SessionManager();
    }

    private SessionManager() {
        this.sessioniAttive = new ConcurrentHashMap<>();
    }

    public static SessionManager getInstance() {
        return Holder.INSTANCE;
    }

    public Sessione creaNuovaSessione(Utente utente) {
        Objects.requireNonNull(utente, "Impossibile creare una sessione per un utente null");
        String sessionId = UUID.randomUUID().toString();
        Sessione sessione = new Sessione(sessionId, utente, LocalDateTime.now(ZoneId.systemDefault()));
        sessioniAttive.put(sessionId, sessione);
        return sessione;
    }

    public Sessione getSessione(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }
        Sessione sessione = sessioniAttive.get(sessionId);
        return (sessione != null && sessione.isValida()) ? sessione : null;
    }

    public boolean sessioneValida(String sessionId) {
        return getSessione(sessionId) != null;
    }

    public void chiudiSessione(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        Sessione rimossa = sessioniAttive.remove(sessionId);
        if (rimossa != null) {
            rimossa.invalida();
        }
    }

    public void chiudiTutteLeSessioni() {
        for (Sessione sessione : sessioniAttive.values()) {
            sessione.invalida();
        }
        sessioniAttive.clear();
    }
}
