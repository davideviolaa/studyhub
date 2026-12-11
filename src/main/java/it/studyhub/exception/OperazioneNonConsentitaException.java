package it.studyhub.exception;

/**
 * Segnala la violazione di una regola di business o di uno stato non compatibile con l'operazione richiesta.
 */
public class OperazioneNonConsentitaException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public OperazioneNonConsentitaException(String message) {
        super(message);
    }

    public OperazioneNonConsentitaException(String message, Throwable cause) {
        super(message, cause);
    }
}
