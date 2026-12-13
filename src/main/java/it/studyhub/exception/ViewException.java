package it.studyhub.exception;

import java.io.Serial;

public class ViewException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ViewException(String message) {
        super(message);
    }

    public ViewException(String message, Throwable cause) {
        super(message, cause);
    }
}
