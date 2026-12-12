package it.studyhub.bean;

/**
 * Bean dati per la validazione e l'esito applicativo di un codice sconto.
 */
public record CodiceScontoBean(
        String codiceInserito,
        String tipoSconto,
        double valoreApplicato,
        boolean valido) {
}
