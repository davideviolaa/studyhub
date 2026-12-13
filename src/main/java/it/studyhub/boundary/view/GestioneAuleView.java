package it.studyhub.boundary.view;

import it.studyhub.bean.AulaStudioBean;

import java.util.List;

/**
 * Interfaccia View per l'area Gestore: Gestisci Aule Studio, Invia Comunicazioni,
 * Monitora Prenotazioni e Valida Check-In (VOPC 08, 09, 10, 11).
 */
public interface GestioneAuleView extends StudyHubView {

    void mostraAuleGestite(List<AulaStudioBean> aule);

    void mostraEsitoOperazione(boolean esito, String messaggio);
}
