package it.studyhub.bean;

public record CodiceScontoBean(
        String codiceInserito,
        String tipoSconto,
        double valoreApplicato,
        boolean valido) {
}
