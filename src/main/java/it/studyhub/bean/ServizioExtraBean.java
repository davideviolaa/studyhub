package it.studyhub.bean;

public record ServizioExtraBean(
        String codiceServizio,
        String nome,
        String descrizione,
        double costoUnitario,
        String tipoTariffa,
        boolean disponibile) {
}
