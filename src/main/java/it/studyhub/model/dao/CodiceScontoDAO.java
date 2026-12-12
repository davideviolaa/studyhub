package it.studyhub.model.dao;

import it.studyhub.model.domain.CodiceSconto;

/**
 * Interfaccia DAO per la persistenza dei codici sconto e delle convenzioni.
 */
public interface CodiceScontoDAO {

    CodiceSconto findByCodice(String codice);

    void save(CodiceSconto codiceSconto);

    void markAsUsed(String codice);
}
