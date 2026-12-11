package it.studyhub.exception;

/**
 * Segnala l'indisponibilita' di postazioni libere per aula, data e fascia oraria selezionate.
 */
public class PostazioneNonDisponibileException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public PostazioneNonDisponibileException(String message) {
        super(message);
    }

    public PostazioneNonDisponibileException(String message, Throwable cause) {
        super(message, cause);
    }
}
