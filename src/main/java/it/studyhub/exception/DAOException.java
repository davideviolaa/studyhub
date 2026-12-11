package it.studyhub.exception;

/**
 * Eccezione unchecked del layer di persistenza (incapsula errori JDBC/FileSystem).
 */
public class DAOException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DAOException(String message) {
        super(message);
    }

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
