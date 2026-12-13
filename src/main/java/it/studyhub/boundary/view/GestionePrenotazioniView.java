package it.studyhub.boundary.view;

import it.studyhub.bean.DettaglioPrenotazioneBean;

import java.util.List;

/**
 * Interfaccia View per i casi d'uso Gestisci Prenotazioni e Inserisci Recensione
 * lato Studente (VOPC 06 e VOPC 07).
 */
public interface GestionePrenotazioniView extends StudyHubView {

    void mostraElencoPrenotazioni(List<DettaglioPrenotazioneBean> attive,
                                  List<DettaglioPrenotazioneBean> storico);

    void mostraDettaglioECodice(DettaglioPrenotazioneBean dettaglio);

    void mostraEsitoCancellazione(boolean esito, String messaggio);
}
