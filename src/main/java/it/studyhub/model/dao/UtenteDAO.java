package it.studyhub.model.dao;

import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;

import java.util.List;

/**
 * Interfaccia DAO per la persistenza degli utenti (Studenti e Gestori).
 */
public interface UtenteDAO {

    Utente findByEmail(String email);

    List<Studente> findAllStudenti();

    void save(Utente utente);
}
