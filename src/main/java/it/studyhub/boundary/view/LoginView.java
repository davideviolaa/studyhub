package it.studyhub.boundary.view;

import it.studyhub.bean.SessioneBean;

/**
 * Interfaccia View per i casi d'uso Login e Registrati (VOPC 01 e VOPC 02).
 */
public interface LoginView extends StudyHubView {

    void confermaAutenticazione(SessioneBean sessione);

    void comunicaErroreAutenticazione(String motivo);
}
