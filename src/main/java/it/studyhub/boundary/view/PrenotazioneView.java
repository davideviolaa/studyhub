package it.studyhub.boundary.view;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.PrenotazioneBean;

import java.util.List;

/**
 * Interfaccia View per il flusso Prenota Postazione e relative estensioni
 * Richiedi Servizi Extra e Applica Codice Sconto (VOPC 03, 04, 05).
 */
public interface PrenotazioneView extends StudyHubView {

    void mostraAuleDisponibili(List<AulaStudioBean> aule);

    void mostraRiepilogoProvvisorio(PrenotazioneBean prenotazione);

    void mostraConfermaPrenotazione(PrenotazioneBean prenotazione);

    void comunicaAvvisoEmailAccodata(String messaggio);

    void comunicaErroreOIndisponibilita(String motivo);
}
