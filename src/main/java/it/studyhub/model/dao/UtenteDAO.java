package it.studyhub.model.dao;

import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;

import java.util.List;

public interface UtenteDAO {

    Utente findByEmail(String email);

    List<Studente> findAllStudenti();

    void save(Utente utente);
}
