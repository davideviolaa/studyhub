package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementazione In-Memory (Demo) di UtenteDAO.
 */
public class DemoUtenteDAO implements UtenteDAO {

    private final ConcurrentMap<String, Utente> store = new ConcurrentHashMap<>();

    @Override
    public Utente findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return store.get(email.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean existsByMatricola(String matricola) {
        if (matricola == null || matricola.isBlank()) {
            return false;
        }
        String target = matricola.trim();
        return store.values().stream()
                .filter(Studente.class::isInstance)
                .map(Studente.class::cast)
                .anyMatch(s -> s.haMatricola(target));
    }

    @Override
    public List<Studente> findAllStudenti() {
        return store.values().stream()
                .filter(Studente.class::isInstance)
                .map(Studente.class::cast)
                .toList();
    }

    @Override
    public void save(Utente utente) {
        Objects.requireNonNull(utente, "L'utente da salvare non puo' essere null");
        store.put(utente.getEmail().toLowerCase(Locale.ROOT), utente);
    }
}
