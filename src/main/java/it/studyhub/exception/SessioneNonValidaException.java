package it.studyhub.exception;

import java.io.Serial;

public class SessioneNonValidaException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SessioneNonValidaException(String message) {
        super(message);
    }

    public SessioneNonValidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
