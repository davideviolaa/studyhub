package it.studyhub.exception;

import java.io.Serial;

public class StudyHubException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public StudyHubException(String message) {
        super(message);
    }

    public StudyHubException(String message, Throwable cause) {
        super(message, cause);
    }
}
