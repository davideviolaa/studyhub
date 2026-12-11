package it.studyhub.exception;

/**
 * Segnala il rifiuto della transazione, un timeout o un errore di storno verso l'API Pagamento.
 */
public class PagamentoException extends StudyHubException {

    private static final long serialVersionUID = 1L;

    public PagamentoException(String message) {
        super(message);
    }

    public PagamentoException(String message, Throwable cause) {
        super(message, cause);
    }
}
