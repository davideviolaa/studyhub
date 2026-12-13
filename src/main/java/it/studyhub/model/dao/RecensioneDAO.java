package it.studyhub.model.dao;

import it.studyhub.model.domain.Recensione;

import java.util.List;

public interface RecensioneDAO {

    void save(Recensione recensione);

    List<Recensione> findByAula(String codiceAula);

    boolean existsByPrenotazione(String codicePrenotazione);
}
