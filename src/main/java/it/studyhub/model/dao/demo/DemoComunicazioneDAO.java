package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.domain.Comunicazione;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementazione In-Memory (Demo) di ComunicazioneDAO.
 */
public class DemoComunicazioneDAO implements ComunicazioneDAO {

    private final List<Comunicazione> store = new CopyOnWriteArrayList<>();

    @Override
    public void save(Comunicazione comunicazione) {
        Objects.requireNonNull(comunicazione, "La comunicazione da salvare non puo' essere null");
        store.add(comunicazione);
    }

    @Override
    public List<Comunicazione> findAll() {
        return List.copyOf(store);
    }

    @Override
    public List<Comunicazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        return store.stream()
                .filter(c -> c.getAulaDestinataria() != null
                        && c.getAulaDestinataria().getCodiceAula().equalsIgnoreCase(target))
                .toList();
    }
}
