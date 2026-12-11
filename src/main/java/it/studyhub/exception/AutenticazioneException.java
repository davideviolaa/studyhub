package it.studyhub.exception;

/**
 * Segnala credenziali errate o account disattivato durante l'autenticazione.
 */
public class AutenticazioneException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public AutenticazioneException(String message) {
        super(message);
    }

    public AutenticazioneException(String message, Throwable cause) {
        super(message, cause);
    }
}
