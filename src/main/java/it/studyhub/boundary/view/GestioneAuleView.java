package it.studyhub.boundary.view;

import it.studyhub.bean.AulaStudioBean;

import java.util.List;

public interface GestioneAuleView extends StudyHubView {

    void mostraAuleGestite(List<AulaStudioBean> aule);

    void mostraEsitoOperazione(boolean esito, String messaggio);
}
