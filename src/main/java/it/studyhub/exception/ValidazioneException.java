package it.studyhub.exception;

/**
 * Segnala dati di ingresso non conformi alle regole sintattiche o semantiche di validazione.
 */
public class ValidazioneException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public ValidazioneException(String message) {
        super(message);
    }

    public ValidazioneException(String message, Throwable cause) {
        super(message, cause);
    }
}
