package it.studyhub.exception;

import java.io.Serial;

public class PagamentoException extends StudyHubException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PagamentoException(String message) {
        super(message);
    }

    public PagamentoException(String message, Throwable cause) {
        super(message, cause);
    }
}
