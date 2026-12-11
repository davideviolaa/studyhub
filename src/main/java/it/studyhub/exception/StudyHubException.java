package it.studyhub.exception;

/**
 * Eccezione base checked per gli errori di dominio e applicativi di StudyHub.
 */
public class StudyHubException extends Exception {

    private static final long serialVersionUID = 1L;

    public StudyHubException(String message) {
        super(message);
    }

    public StudyHubException(String message, Throwable cause) {
        super(message, cause);
    }
}
