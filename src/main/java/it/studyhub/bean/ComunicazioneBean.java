package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

/**
 * Bean di input per il caso d'uso Invia Comunicazioni Globali.
 */
public record ComunicazioneBean(
        String codiceAula,
        String oggetto,
        String testoMessaggio,
        String tipologiaAvviso) {

    public void validaSintassi() throws ValidazioneException {
        if (oggetto == null || oggetto.isBlank()) {
            throw new ValidazioneException("L'oggetto della comunicazione e' obbligatorio");
        }
        if (testoMessaggio == null || testoMessaggio.isBlank()) {
            throw new ValidazioneException("Il testo del messaggio e' obbligatorio");
        }
        if (tipologiaAvviso == null || tipologiaAvviso.isBlank()) {
            throw new ValidazioneException("La tipologia avviso e' obbligatoria");
        }
    }
}
