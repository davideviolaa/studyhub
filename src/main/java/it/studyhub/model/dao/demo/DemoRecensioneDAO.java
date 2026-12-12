package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.domain.Recensione;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementazione In-Memory (Demo) di RecensioneDAO.
 */
public class DemoRecensioneDAO implements RecensioneDAO {

    private final List<Recensione> store = new CopyOnWriteArrayList<>();

    @Override
    public void save(Recensione recensione) {
        Objects.requireNonNull(recensione, "La recensione da salvare non puo' essere null");
        store.add(recensione);
    }

    @Override
    public List<Recensione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        return store.stream()
                .filter(r -> r.getAulaStudio().getCodiceAula().equalsIgnoreCase(target))
                .toList();
    }

    @Override
    public boolean existsByPrenotazione(String codicePrenotazione) {
        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return false;
        }
        String target = codicePrenotazione.trim().toUpperCase(Locale.ROOT);
        return store.stream()
                .anyMatch(r -> r.getPrenotazione().getCodiceUnivoco() != null
                        && r.getPrenotazione().getCodiceUnivoco().equalsIgnoreCase(target));
    }
}
