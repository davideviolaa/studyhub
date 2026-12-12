package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.domain.CodiceSconto;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementazione In-Memory (Demo) di CodiceScontoDAO.
 */
public class DemoCodiceScontoDAO implements CodiceScontoDAO {

    private final ConcurrentMap<String, CodiceSconto> store = new ConcurrentHashMap<>();

    @Override
    public CodiceSconto findByCodice(String codice) {
        if (codice == null || codice.isBlank()) {
            return null;
        }
        return store.get(codice.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public void save(CodiceSconto codiceSconto) {
        Objects.requireNonNull(codiceSconto, "Il codice sconto da salvare non puo' essere null");
        store.put(codiceSconto.getCodice().toUpperCase(Locale.ROOT), codiceSconto);
    }

    @Override
    public void markAsUsed(String codice) {
        CodiceSconto trovato = findByCodice(codice);
        if (trovato != null) {
            trovato.segnaComeUtilizzato();
        }
    }
}
