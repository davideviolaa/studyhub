package it.studyhub.boundary.view;

import it.studyhub.bean.SessioneBean;

public interface LoginView extends StudyHubView {

    void confermaAutenticazione(SessioneBean sessione);

    void comunicaErroreAutenticazione(String motivo);
}
