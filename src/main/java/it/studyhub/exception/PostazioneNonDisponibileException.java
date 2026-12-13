package it.studyhub.exception;

import java.io.Serial;

public class PostazioneNonDisponibileException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PostazioneNonDisponibileException(String message) {
        super(message);
    }

    public PostazioneNonDisponibileException(String message, Throwable cause) {
        super(message, cause);
    }
}
