package it.studyhub.exception;

/**
 * Eccezione unchecked relativa a errori di lettura o interpretazione della configurazione.
 */
public class ConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
