package it.studyhub.model.dao;

import it.studyhub.model.domain.Recensione;

import java.util.List;

/**
 * Interfaccia DAO per la persistenza delle recensioni delle aule studio.
 */
public interface RecensioneDAO {

    void save(Recensione recensione);

    List<Recensione> findByAula(String codiceAula);

    boolean existsByPrenotazione(String codicePrenotazione);
}
