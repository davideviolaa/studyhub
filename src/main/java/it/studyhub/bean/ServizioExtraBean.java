package it.studyhub.bean;

/**
 * Bean dati per un servizio extra prenotabile in un'aula studio.
 */
public record ServizioExtraBean(
        String codiceServizio,
        String nome,
        String descrizione,
        double costoUnitario,
        String tipoTariffa,
        boolean disponibile) {
}
