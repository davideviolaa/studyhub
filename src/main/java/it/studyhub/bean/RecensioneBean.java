package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

/**
 * Bean di input per il caso d'uso Inserisci Recensione.
 */
public record RecensioneBean(
        String codicePrenotazione,
        int punteggio,
        String commento) {

    private static final int MIN_PUNTEGGIO = 1;
    private static final int MAX_PUNTEGGIO = 5;

    public void validaSintassi() throws ValidazioneException {
        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            throw new ValidazioneException("Il codice prenotazione e' obbligatorio");
        }
        if (punteggio < MIN_PUNTEGGIO || punteggio > MAX_PUNTEGGIO) {
            throw new ValidazioneException("Il punteggio deve essere compreso tra 1 e 5");
        }
    }
}
