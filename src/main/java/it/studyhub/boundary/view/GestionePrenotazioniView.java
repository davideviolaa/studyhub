package it.studyhub.boundary.view;

import it.studyhub.bean.DettaglioPrenotazioneBean;

import java.util.List;

public interface GestionePrenotazioniView extends StudyHubView {

    void mostraElencoPrenotazioni(List<DettaglioPrenotazioneBean> attive,
                                  List<DettaglioPrenotazioneBean> storico);

    void mostraDettaglioECodice(DettaglioPrenotazioneBean dettaglio);

    void mostraEsitoCancellazione(boolean esito, String messaggio);
}
