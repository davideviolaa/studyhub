package it.studyhub.model.dao;

import it.studyhub.model.domain.Comunicazione;

import java.util.List;

/**
 * Interfaccia DAO per la persistenza delle comunicazioni operative inviate dai Gestori.
 */
public interface ComunicazioneDAO {

    void save(Comunicazione comunicazione);

    List<Comunicazione> findAll();

    List<Comunicazione> findByAula(String codiceAula);
}
