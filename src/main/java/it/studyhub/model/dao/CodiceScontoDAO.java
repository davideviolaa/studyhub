package it.studyhub.model.dao;

import it.studyhub.model.domain.CodiceSconto;

public interface CodiceScontoDAO {

    CodiceSconto findByCodice(String codice);

    void save(CodiceSconto codiceSconto);

    void markAsUsed(String codice);
}
