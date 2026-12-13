package it.studyhub.model.dao;

import it.studyhub.model.domain.Comunicazione;

import java.util.List;

public interface ComunicazioneDAO {

    void save(Comunicazione comunicazione);

    List<Comunicazione> findAll();

    List<Comunicazione> findByAula(String codiceAula);
}
