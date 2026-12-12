package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

/**
 * Bean dati per l'elaborazione di un pagamento o di uno storno verso API Pagamento.
 */
public record PagamentoBean(
        String riferimentoPrenotazione,
        double importo,
        String metodoPagamento,
        String tokenTransazione) {

    public void validaSintassi() throws ValidazioneException {
        if (riferimentoPrenotazione == null || riferimentoPrenotazione.isBlank()) {
            throw new ValidazioneException("Il riferimento prenotazione e' obbligatorio");
        }
        if (importo < 0.0) {
            throw new ValidazioneException("L'importo del pagamento non puo' essere negativo");
        }
        if (importo > 0.0 && (metodoPagamento == null || metodoPagamento.isBlank())) {
            throw new ValidazioneException("Il metodo di pagamento e' obbligatorio per importi positivi");
        }
    }
}
