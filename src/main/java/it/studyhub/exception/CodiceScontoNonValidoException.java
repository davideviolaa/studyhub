package it.studyhub.exception;

/**
 * Segnala un codice sconto inesistente, scaduto, gia' utilizzato o non convenzionato.
 */
public class CodiceScontoNonValidoException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public CodiceScontoNonValidoException(String message) {
        super(message);
    }

    public CodiceScontoNonValidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
