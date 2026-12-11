package it.studyhub.exception;

/**
 * Eccezione unchecked relativa a errori di caricamento o gestione del layer View.
 */
public class ViewException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ViewException(String message) {
        super(message);
    }

    public ViewException(String message, Throwable cause) {
        super(message, cause);
    }
}
