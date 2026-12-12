package it.studyhub.controller.mapper;

import it.studyhub.bean.SessioneBean;
import it.studyhub.session.Sessione;

import java.util.Objects;

/**
 * Converte una Sessione applicativa in SessioneBean, mantenendo il disaccoppiamento BCE.
 */
public final class SessioneMapper {

    private SessioneMapper() {
        // Classe utility
    }

    public static SessioneBean toBean(Sessione sessione) {
        Objects.requireNonNull(sessione, "La sessione da mappare non puo' essere null");
        return new SessioneBean(
                sessione.getSessionId(),
                sessione.getUtente().getEmail(),
                sessione.getUtente().determinaRuolo(),
                sessione.isValida());
    }
}
