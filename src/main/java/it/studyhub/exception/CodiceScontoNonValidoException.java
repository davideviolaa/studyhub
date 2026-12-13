package it.studyhub.exception;

import java.io.Serial;

public class CodiceScontoNonValidoException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public CodiceScontoNonValidoException(String message) {
        super(message);
    }

    public CodiceScontoNonValidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
