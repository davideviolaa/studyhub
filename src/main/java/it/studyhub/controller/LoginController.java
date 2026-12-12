package it.studyhub.controller;

import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.controller.mapper.SessioneMapper;
import it.studyhub.exception.AutenticazioneException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.Utente;
import it.studyhub.session.SessionManager;
import it.studyhub.session.Sessione;

/**
 * Controller applicativo stateless per il caso d'uso Login e Logout (VOPC 02).
 */
public class LoginController {

    public SessioneBean autenticaUtente(CredenzialiBean bean)
            throws ValidazioneException, AutenticazioneException {
        if (bean == null) {
            throw new ValidazioneException("Le credenziali sono obbligatorie");
        }
        bean.validaSintassi();

        UtenteDAO utenteDAO = DAOFactory.getInstance().createUtenteDAO();
        Utente utente = utenteDAO.findByEmail(bean.email());
        if (utente == null || !utente.verificaCredenziali(bean.email(), bean.password())) {
            throw new AutenticazioneException("Credenziali non valide o account disabilitato");
        }

        Sessione sessione = SessionManager.getInstance().creaNuovaSessione(utente);
        return SessioneMapper.toBean(sessione);
    }

    public void logout(String sessionId) {
        SessionManager.getInstance().chiudiSessione(sessionId);
    }
}
