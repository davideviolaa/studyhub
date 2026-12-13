package it.studyhub.boundary.view;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.PrenotazioneBean;

import java.util.List;

public interface PrenotazioneView extends StudyHubView {

    void mostraAuleDisponibili(List<AulaStudioBean> aule);

    void mostraRiepilogoProvvisorio(PrenotazioneBean prenotazione);

    void mostraConfermaPrenotazione(PrenotazioneBean prenotazione);

    void comunicaAvvisoEmailAccodata(String messaggio);

    void comunicaErroreOIndisponibilita(String motivo);
}
