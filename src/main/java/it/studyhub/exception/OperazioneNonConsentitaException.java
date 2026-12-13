package it.studyhub.exception;

import java.io.Serial;

public class OperazioneNonConsentitaException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public OperazioneNonConsentitaException(String message) {
        super(message);
    }

    public OperazioneNonConsentitaException(String message, Throwable cause) {
        super(message, cause);
    }
}
