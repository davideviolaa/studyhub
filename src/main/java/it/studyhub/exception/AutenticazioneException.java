package it.studyhub.exception;

import java.io.Serial;

public class AutenticazioneException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public AutenticazioneException(String message) {
        super(message);
    }

    public AutenticazioneException(String message, Throwable cause) {
        super(message, cause);
    }
}
