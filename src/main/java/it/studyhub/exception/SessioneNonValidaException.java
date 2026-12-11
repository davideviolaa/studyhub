package it.studyhub.exception;

/**
 * Segnala una sessione inesistente, scaduta o priva dei privilegi richiesti.
 */
public class SessioneNonValidaException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public SessioneNonValidaException(String message) {
        super(message);
    }

    public SessioneNonValidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
